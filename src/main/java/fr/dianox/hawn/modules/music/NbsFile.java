package fr.dianox.hawn.modules.music;

import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads a file of Note Block Studio (since 1.9.0): the first format and the new ones, 1 to 5 and the next ones as long as
 * they keep the same order. A broken file is an IOException, never something else.
 */
final class NbsFile {

	private static final int MAX_NOTES = 500_000;

	private static final class Note {
		int tick;
		int layer;
		int instrument;
		int key;
		int velocity = 100;
		int pan = 100;
		int fine;
	}

	private final ByteBuffer in;

	private NbsFile(byte[] bytes) {
		in = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
	}

	/**
	 * @param sounds the sounds of the custom instruments given by the owner, by their name in small letters
	 */
	static Song read(String id, byte[] bytes, Map<String, String> sounds) throws IOException {
		try {
			return new NbsFile(bytes).song(id, sounds);
		} catch (BufferUnderflowException e) {
			throw new IOException("the file is cut or it is not a .nbs file");
		}
	}

	private int u8() {
		return in.get() & 0xFF;
	}

	private int u16() {
		return in.getShort() & 0xFFFF;
	}

	private String text() throws IOException {
		int length = in.getInt();
		if (length < 0 || length > in.remaining()) throw new IOException("the file is cut or it is not a .nbs file");
		byte[] bytes = new byte[length];
		in.get(bytes);
		// UTF-8 in the new files, the letters of Windows in the old ones
		String text;
		try {
			text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
		} catch (CharacterCodingException e) {
			text = new String(bytes, Charset.forName("windows-1252"));
		}
		// No colour nor line from a file
		return text.replace('\u00a7', ' ').replaceAll("\\p{Cntrl}", " ").trim();
	}

	private Song song(String id, Map<String, String> sounds) throws IOException {
		Song song = new Song(id);
		int version = 0;
		// Number of instruments of the game in the file: the next ones are its own
		int vanilla = 10;
		if (u16() == 0) {
			version = u8();
			vanilla = u8();
			if (version >= 3) u16();
		}
		int layers = u16();
		song.name = text();
		String author = text();
		String original = text();
		song.author = original.isEmpty() ? author : original;
		text();
		double tempo = u16() / 100.0;
		if (tempo <= 0) throw new IOException("its tempo is 0");
		// Auto-save, its minutes, the time signature, five counters
		in.position(Math.min(in.limit(), in.position() + 3 + 5 * 4));
		text();
		// The loop of the file: the radio and the lists decide here
		if (version >= 4) {
			u8();
			u8();
			u16();
		}

		List<Note> notes = new ArrayList<>();
		int tick = -1;
		for (int jump = u16(); jump != 0; jump = u16()) {
			tick += jump;
			int layer = -1;
			for (int down = u16(); down != 0; down = u16()) {
				layer += down;
				Note n = new Note();
				n.tick = tick;
				n.layer = layer;
				n.instrument = u8();
				n.key = u8();
				if (version >= 4) {
					n.velocity = u8();
					n.pan = u8();
					n.fine = in.getShort();
				}
				notes.add(n);
				if (notes.size() > MAX_NOTES) throw new IOException("more than " + MAX_NOTES + " notes");
			}
		}
		if (notes.isEmpty()) throw new IOException("it has no note");

		// The layers and the instruments are not in every old file
		int[] volumes = new int[layers];
		int[] pans = new int[layers];
		Arrays.fill(volumes, 100);
		Arrays.fill(pans, 100);
		List<String> custom = new ArrayList<>();
		List<Integer> keys = new ArrayList<>();
		int tempoChanger = -1;
		if (in.hasRemaining()) {
			for (int i = 0; i < layers; i++) {
				text();
				if (version >= 4) u8();
				volumes[i] = Math.min(100, u8());
				if (version >= 2) pans[i] = u8();
			}
			int count = in.hasRemaining() ? u8() : 0;
			for (int i = 0; i < count; i++) {
				String name = text();
				String file = text();
				keys.add(u8());
				u8();
				if (name.equalsIgnoreCase("Tempo Changer")) tempoChanger = vanilla + i;
				custom.add(sound(name, file, sounds));
			}
		}

		Collections.sort(notes, (a, b) -> Integer.compare(a.tick, b.tick));
		int size = notes.size();
		song.at = new int[size];
		song.instrument = new short[size];
		song.volume = new float[size];
		song.pitch = new float[size];
		song.pan = new float[size];
		song.custom = custom.toArray(new String[0]);

		int written = 0;
		double ms = 0;
		int last = 0;
		for (int i = 0; i < size; i++) {
			Note n = notes.get(i);
			ms += (n.tick - last) * 1000.0 / tempo;
			last = n.tick;
			if (ms > 6 * 3600 * 1000.0) throw new IOException("it is longer than 6 hours");
			if (n.instrument == tempoChanger) {
				// The new tempo is in the fine pitch, in beats per minute of four ticks
				if (n.fine != 0) tempo = Math.abs(n.fine) / 15.0;
				continue;
			}
			int layer = n.layer < layers ? n.layer : -1;
			float volume = Math.min(100, n.velocity) / 100F * (layer < 0 ? 1 : volumes[layer] / 100F);
			int own = n.instrument - vanilla;
			if (volume <= 0 || own >= 0 && (own >= song.custom.length || song.custom[own] == null)) continue;

			// Key 45 is F sharp, the pitch 1 of a note block
			double key = n.key - 45 + n.fine / 100.0;
			if (own >= 0) key += keys.get(own) - 45;
			// The game plays two octaves: the other notes go to the nearest one they have there
			while (key < -12) key += 12;
			while (key > 12) key -= 12;

			// Two pans: the one of the note and the one of its layer, 100 in the middle
			double pan = layer < 0 || pans[layer] == 100 ? n.pan : (n.pan + pans[layer]) / 2.0;
			song.at[written] = (int) Math.round(ms);
			song.instrument[written] = (short) (own >= 0 ? -1 - own : n.instrument);
			song.volume[written] = volume;
			song.pitch[written] = (float) Math.pow(2, key / 12);
			song.pan[written] = (float) Math.max(-1, Math.min(1, (pan - 100) / 100));
			written++;
		}
		if (written == 0) throw new IOException("it has no note that can be played");
		song.at = Arrays.copyOf(song.at, written);
		song.instrument = Arrays.copyOf(song.instrument, written);
		song.volume = Arrays.copyOf(song.volume, written);
		song.pitch = Arrays.copyOf(song.pitch, written);
		song.pan = Arrays.copyOf(song.pan, written);
		// The last note rings
		song.length = song.at[written - 1] + 2000;
		song.seconds = song.length / 1000;
		return song;
	}

	/**
	 * The sound of an instrument that is not in the game: the one of the owner, or its name when it is one (block.bell.use).
	 */
	private static String sound(String name, String file, Map<String, String> sounds) {
		String given = sounds.get(name.toLowerCase(Locale.ROOT));
		if (given != null) return given;
		for (String s : new String[] {name, file}) {
			String key = s.toLowerCase(Locale.ROOT);
			if (key.matches("([a-z0-9_.-]+:)?[a-z0-9_/-]+(\\.[a-z0-9_/-]+)+") && !key.endsWith(".ogg")) return key;
		}
		return null;
	}
}
