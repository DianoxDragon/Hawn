package fr.dianox.hawn.modules.music;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.config.configs.MusicConfig;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The songs (since 1.9.0): the .nbs files of Music/Songs, the discs of the game, and the sounds of Music.Songs.
 */
final class Songs {

	// Melodies in the public domain, arranged for Hawn
	private static final String[] OWN = {"ode-to-joy", "fur-elise", "canon-in-d", "greensleeves", "mountain-king", "gymnopedie"};

	// The disc and its seconds: what the game doesn't tell
	private static final Object[][] DISCS = {
			{"13", 178, "C418 - 13"}, {"CAT", 185, "C418 - cat"}, {"BLOCKS", 345, "C418 - blocks"}, {"CHIRP", 185, "C418 - chirp"},
			{"FAR", 174, "C418 - far"}, {"MALL", 197, "C418 - mall"}, {"MELLOHI", 96, "C418 - mellohi"}, {"STAL", 150, "C418 - stal"},
			{"STRAD", 188, "C418 - strad"}, {"WARD", 251, "C418 - ward"}, {"WAIT", 238, "C418 - wait"}, {"PIGSTEP", 149, "Lena Raine - Pigstep"},
			{"OTHERSIDE", 195, "Lena Raine - otherside"}, {"5", 178, "Samuel \u00c5berg - 5"}, {"RELIC", 218, "Aaron Cherof - Relic"},
			{"CREATOR", 176, "Lena Raine - Creator"}, {"CREATOR_MUSIC_BOX", 73, "Lena Raine - Creator (Music Box)"},
			{"PRECIPICE", 299, "Aaron Cherof - Precipice"}, {"TEARS", 175, "Amos Roddy - Tears"}, {"LAVA_CHICKEN", 134, "Hyper Potions - Lava Chicken"}};

	private Songs() {}

	static File folder() {
		return new File(Main.getInstance().getDataFolder(), "Music/Songs");
	}

	/**
	 * The songs of Hawn, only once: a deleted one doesn't come back.
	 */
	static void writeOwn() {
		File folder = folder();
		File lock = new File(Main.getInstance().getDataFolder(), "StockageInfo/Music.lock");
		if (lock.exists()) return;
		try {
			Files.createDirectories(folder.toPath());
			for (String id : OWN) {
				File file = new File(folder, id + ".nbs");
				if (file.exists()) continue;
				try (InputStream in = Main.getInstance().getResource("music/" + id + ".nbs")) {
					if (in != null) Files.copy(in, file.toPath());
				}
			}
			Files.createDirectories(lock.getParentFile().toPath());
			Files.createFile(lock.toPath());
		} catch (IOException e) {
			Main.getInstance().getLogger().warning("The songs of Hawn could not be written in Music/Songs: " + e.getMessage());
		}
	}

	/**
	 * Everything that can be played. Reads the files: not on the main thread.
	 */
	static Map<String, Song> read() {
		Map<String, Song> songs = new LinkedHashMap<>();
		ConfigurationSection options = MusicConfig.getConfig().getConfigurationSection("Music.Songs");
		Map<String, String> sounds = new HashMap<>();
		ConfigurationSection instruments = MusicConfig.getConfig().getConfigurationSection("Music.Instruments");
		if (instruments != null) {
			for (Map.Entry<String, Object> e : instruments.getValues(false).entrySet()) sounds.put(e.getKey().toLowerCase(Locale.ROOT), String.valueOf(e.getValue()));
		}

		File[] files = folder().listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".nbs"));
		if (files != null) {
			Arrays.sort(files, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
			for (File file : files) {
				String fileName = file.getName().substring(0, file.getName().length() - 4);
				String id = id(fileName);
				if (id.isEmpty() || songs.containsKey(id)) id = id + "-" + songs.size();
				try {
					if (file.length() > 20_000_000L) throw new IOException("it is bigger than 20 MB");
					Song song = NbsFile.read(id, Files.readAllBytes(file.toPath()), sounds);
					if (song.name.isEmpty()) song.name = fileName.replace('_', ' ').replace('-', ' ').trim();
					songs.put(id, song);
				} catch (IOException e) {
					Main.getInstance().getLogger().warning("The song Music/Songs/" + file.getName() + " can't be played: " + e.getMessage());
				}
			}
		}

		if (MusicConfig.getConfig().getBoolean("Music.Discs")) {
			for (Object[] disc : DISCS) {
				Optional<XSound> x = XSound.of("MUSIC_DISC_" + disc[0]);
				Sound sound = x.isPresent() ? x.get().parseSound() : null;
				// Not in this version of the game
				if (sound == null) continue;
				String name = String.valueOf(disc[0]).toLowerCase(Locale.ROOT);
				Song song = sound("disc-" + name.replace('_', '-'), "minecraft:music_disc." + name, (Integer) disc[1]);
				String[] parts = String.valueOf(disc[2]).split(" - ", 2);
				song.name = parts[1];
				song.author = parts[0];
				song.disc = XMaterial.matchXMaterial("MUSIC_DISC_" + disc[0]).orElse(null);
				songs.put(song.id, song);
			}
		}

		if (options == null) return songs;
		for (Map.Entry<String, Object> e : options.getValues(false).entrySet()) {
			if (!(e.getValue() instanceof ConfigurationSection)) continue;
			ConfigurationSection c = (ConfigurationSection) e.getValue();
			String id = id(e.getKey());
			Song song = songs.get(id);
			if (song == null && c.isString("Sound") && !id.isEmpty()) {
				song = sound(id, c.getString("Sound").toLowerCase(Locale.ROOT), Math.max(1, c.getInt("Seconds", 180)));
				song.name = e.getKey();
				songs.put(id, song);
			}
			if (song == null) continue;
			if (!c.getBoolean("Enable", true)) {
				songs.remove(id);
				continue;
			}
			song.name = c.getString("Name", song.name);
			song.author = c.getString("Author", song.author);
			song.material = c.getString("Material", null);
			song.permission = c.getBoolean("Permission");
		}
		return songs;
	}

	private static Song sound(String id, String sound, int seconds) {
		Song song = new Song(id);
		song.sound = sound;
		song.seconds = seconds;
		song.length = seconds * 1000 + 1000;
		return song;
	}

	// A word for the commands, the permissions and Music.Songs: "Nyan Cat (v2)" is nyan-cat-v2
	static String id(String name) {
		String plain = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return plain.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
	}
}
