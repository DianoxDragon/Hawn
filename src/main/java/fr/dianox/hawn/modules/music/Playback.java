package fr.dianox.hawn.modules.music;

import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.Tasks;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * A song being played, for one player or for everybody on the radio (since 1.9.0).
 *
 * The notes have their own clock: a song of 7 notes a second doesn't fit in the 20 ticks of a server, and it doesn't slow
 * down with it. Sending a sound is only sending a packet. On Folia, the notes go through the thread of the player.
 */
final class Playback {

	private static final XSound[] INSTRUMENTS = {
			XSound.BLOCK_NOTE_BLOCK_HARP, XSound.BLOCK_NOTE_BLOCK_BASS, XSound.BLOCK_NOTE_BLOCK_BASEDRUM, XSound.BLOCK_NOTE_BLOCK_SNARE,
			XSound.BLOCK_NOTE_BLOCK_HAT, XSound.BLOCK_NOTE_BLOCK_GUITAR, XSound.BLOCK_NOTE_BLOCK_FLUTE, XSound.BLOCK_NOTE_BLOCK_BELL,
			XSound.BLOCK_NOTE_BLOCK_CHIME, XSound.BLOCK_NOTE_BLOCK_XYLOPHONE, XSound.BLOCK_NOTE_BLOCK_IRON_XYLOPHONE,
			XSound.BLOCK_NOTE_BLOCK_COW_BELL, XSound.BLOCK_NOTE_BLOCK_DIDGERIDOO, XSound.BLOCK_NOTE_BLOCK_BIT, XSound.BLOCK_NOTE_BLOCK_BANJO,
			XSound.BLOCK_NOTE_BLOCK_PLING};
	private static Sound[] sounds;

	// Later than this (a pause of the whole server), the song waits instead of playing everything at once
	private static final long LATE = 250;

	private static final Set<Playback> playing = ConcurrentHashMap.newKeySet();
	private static ScheduledExecutorService clock;

	/**
	 * Who hears it. Asked for each note, from the clock.
	 */
	interface Listeners {
		Collection<Listener> get();
	}

	static final class Listener {
		final Player p;
		volatile float volume;
		// In a world without music
		volatile boolean silent;

		Listener(Player p, float volume) {
			this.p = p;
			this.volume = volume;
		}
	}

	final Song song;
	private final Listeners listeners;
	private final Runnable end;
	// Options of Music.yml, read once per song
	private final SoundCategory category;
	private final boolean stereo;
	private volatile long start;
	private int next;

	private Playback(Song song, Listeners listeners, Runnable end) {
		this.song = song;
		this.listeners = listeners;
		this.end = end;
		this.category = Music.category();
		this.stereo = Music.stereo();
	}

	/**
	 * @param end after the last note, on the main thread; not when it is stopped
	 */
	static synchronized Playback start(Song song, Listeners listeners, Runnable end) {
		if (sounds == null) {
			Sound[] found = new Sound[INSTRUMENTS.length];
			for (int i = 0; i < found.length; i++) found[i] = INSTRUMENTS[i].parseSound();
			sounds = found;
		}
		Playback playback = new Playback(song, listeners, end);
		if (song.sound != null) {
			for (Listener l : listeners.get()) sound(playback, l);
		}
		playback.start = System.nanoTime();
		playing.add(playback);
		if (clock == null) {
			clock = Executors.newSingleThreadScheduledExecutor(r -> {
				Thread thread = new Thread(r, "Hawn music");
				thread.setDaemon(true);
				return thread;
			});
			clock.scheduleAtFixedRate(Playback::tick, 5, 5, TimeUnit.MILLISECONDS);
		}
		return playback;
	}

	void stop() {
		playing.remove(this);
		if (song.sound != null) {
			for (Listener l : listeners.get()) silence(l.p);
		}
		sleep();
	}

	/**
	 * One listener leaves: a disc would go on without them.
	 */
	void silence(Player p) {
		if (song.sound != null) Tasks.sync(p, () -> p.stopSound(song.sound, category));
	}

	/**
	 * Somebody comes in the middle of the song: they hear the next notes. A disc can't start in the middle, they hear it from
	 * its beginning, until the next song.
	 */
	void late(Listener l) {
		if (song.sound != null) sound(this, l);
	}

	// Without a song, no clock
	private static synchronized void sleep() {
		if (clock != null && playing.isEmpty()) {
			clock.shutdown();
			clock = null;
		}
	}

	static void stopAll() {
		for (Playback playback : playing) playback.stop();
		sleep();
	}

	int elapsed() {
		return (int) ((System.nanoTime() - start) / 1_000_000L);
	}

	private static void tick() {
		for (Playback playback : playing) {
			try {
				playback.notes();
			} catch (Throwable t) {
				// One song is lost, not the clock of the others
				playing.remove(playback);
				Main.getInstance().getLogger().log(Level.WARNING, "The song " + playback.song.id + " was stopped", t);
			}
		}
	}

	private void notes() {
		int now = elapsed();
		int[] at = song.at;
		if (next < at.length && now - at[next] > LATE) {
			start += (now - at[next]) * 1_000_000L;
			now = at[next];
		}
		int from = next;
		while (next < at.length && at[next] <= now) next++;
		if (next > from) {
			int to = next;
			for (Listener l : listeners.get()) {
				if (l.silent || l.volume <= 0) continue;
				if (Tasks.isFolia()) Tasks.next(l.p, () -> play(l, from, to));
				else play(l, from, to);
			}
		}
		if (now >= song.length && playing.remove(this)) {
			Tasks.next(end);
			Tasks.next(Playback::sleep);
		}
	}

	private void play(Listener l, int from, int to) {
		Player p = l.p;
		if (!p.isOnline()) return;
		Location ears = p.getEyeLocation();
		// To the right of the player
		double yaw = Math.toRadians(ears.getYaw());
		double x = -Math.cos(yaw);
		double z = -Math.sin(yaw);
		for (int i = from; i < to; i++) {
			Location where = ears;
			if (stereo && song.pan[i] != 0) where = ears.clone().add(x * song.pan[i] * 2, 0, z * song.pan[i] * 2);
			float volume = song.volume[i] * l.volume;
			int instrument = song.instrument[i];
			if (instrument < 0) {
				p.playSound(where, song.custom[-1 - instrument], category, volume, song.pitch[i]);
			} else {
				// An instrument of a newer game: the harp
				Sound sound = instrument < sounds.length ? sounds[instrument] : null;
				p.playSound(where, sound == null ? sounds[0] : sound, category, volume, song.pitch[i]);
			}
		}
	}

	/* ------------------------------------------------------------------ one long sound */

	// Player.playSound(Entity, String, SoundCategory, float, float), since 1.18: the sound goes with the player
	private static final java.lang.reflect.Method FOLLOW = follow();

	private static java.lang.reflect.Method follow() {
		try {
			return Player.class.getMethod("playSound", org.bukkit.entity.Entity.class, String.class, SoundCategory.class, float.class, float.class);
		} catch (NoSuchMethodException e) {
			return null;
		}
	}

	private static void sound(Playback playback, Listener l) {
		if (l.silent || l.volume <= 0) return;
		Tasks.sync(l.p, () -> {
			try {
				if (FOLLOW != null) {
					FOLLOW.invoke(l.p, l.p, playback.song.sound, playback.category, l.volume, 1F);
					return;
				}
			} catch (ReflectiveOperationException ignored) {}
			// It stays where it starts: heard from far away
			l.p.playSound(l.p.getLocation(), playback.song.sound, playback.category, l.volume * 16, 1F);
		});
	}
}
