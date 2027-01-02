package fr.dianox.hawn.modules.music;

import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.ActionBar;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.MusicConfig;
import org.bukkit.ChatColor;
import org.bukkit.SoundCategory;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The music of the lobby (since 1.9.0): the radio, the same for everybody, or the songs a player chooses in /music. Each
 * player hears their own music, with their own volume.
 */
public final class Music implements Listener {

	private static final String TABLE = "player_music";
	private static final String[] WORDS = {"menu", "radio", "random", "shuffle", "skip", "stop", "off", "volume", "play"};

	enum Mode { NONE, RADIO, SHUFFLE, ONE }

	// What a player listens to
	private static final class Session {
		final Playback.Listener listener;
		volatile Mode mode = Mode.NONE;
		Playback playback;
		// SHUFFLE: the next songs
		List<Song> queue = new ArrayList<>();
		String last;

		Session(Playback.Listener listener) {
			this.listener = listener;
		}
	}

	private static volatile Map<String, Song> songs = Collections.emptyMap();
	private static final Map<UUID, Session> sessions = new ConcurrentHashMap<>();
	// Who listens to the radio; without anybody it stops
	private static final Map<UUID, Playback.Listener> audience = new ConcurrentHashMap<>();
	private static volatile Playback radio;
	private static final List<Song> radioQueue = new ArrayList<>();
	private static String radioLast;

	/* ------------------------------------------------------------------ start and stop */

	public static boolean enabled() {
		return MusicConfig.getConfig().getBoolean("Music.Enable");
	}

	/**
	 * At startup and /hawn reload. The songs are read outside the main thread: there can be hundreds of them.
	 */
	public static void load() {
		if (!enabled()) {
			stop();
			songs = Collections.emptyMap();
			return;
		}
		Songs.writeOwn();
		Tasks.async(() -> {
			Map<String, Song> read = Songs.read();
			synchronized (Music.class) {
				songs = read;
				radioQueue.clear();
			}
		});
		Tasks.forEachPlayer(Music::world);
	}

	/**
	 * Server stop, and the module turned off.
	 */
	public static synchronized void stop() {
		for (Session s : sessions.values()) s.mode = Mode.NONE;
		Playback.stopAll();
		sessions.clear();
		audience.clear();
		radio = null;
	}

	static Map<String, Song> songs() {
		return songs;
	}

	static SoundCategory category() {
		try {
			return SoundCategory.valueOf(MusicConfig.getConfig().getString("Music.Sound-Category", "RECORDS").trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return SoundCategory.RECORDS;
		}
	}

	static boolean stereo() {
		return MusicConfig.getConfig().getBoolean("Music.Stereo", true);
	}

	static boolean radioOn() {
		return MusicConfig.getConfig().getBoolean("Music.Radio.Enable");
	}

	/* ------------------------------------------------------------------ what a player listens to */

	private static Session session(Player p) {
		return sessions.computeIfAbsent(p.getUniqueId(), id -> {
			Session s = new Session(new Playback.Listener(p, volume(p) / 100F));
			s.listener.silent = !here(p);
			return s;
		});
	}

	static Mode mode(Player p) {
		Session s = sessions.get(p.getUniqueId());
		return s == null ? Mode.NONE : s.mode;
	}

	/**
	 * The song the player hears now, null without one.
	 */
	static Playback playing(Player p) {
		Session s = sessions.get(p.getUniqueId());
		return s == null || s.mode == Mode.NONE ? null : s.mode == Mode.RADIO ? radio : s.playback;
	}

	static boolean allowed(Player p, Song song) {
		return !song.permission || p.hasPermission(song.permission());
	}

	private static boolean here(Player p) {
		return !MusicConfig.getConfig().getStringList("Music.Disabled-Worlds").contains(p.getWorld().getName());
	}

	// What was playing for the player stops, their mode too
	private static void leave(Player p, Session s) {
		s.mode = Mode.NONE;
		if (s.playback != null) s.playback.stop();
		s.playback = null;
		if (audience.remove(p.getUniqueId()) != null) {
			Playback now = radio;
			if (now != null) {
				now.silence(p);
				if (audience.isEmpty()) {
					now.stop();
					radio = null;
				}
			}
		}
	}

	public static synchronized void off(Player p) {
		Session s = sessions.get(p.getUniqueId());
		if (s != null) leave(p, s);
	}

	/**
	 * One song, then nothing.
	 */
	static synchronized void play(Player p, Song song) {
		Session s = session(p);
		leave(p, s);
		s.mode = Mode.ONE;
		start(p, s, song);
	}

	static synchronized boolean shuffle(Player p) {
		Session s = session(p);
		leave(p, s);
		s.queue.clear();
		s.mode = Mode.SHUFFLE;
		return next(p, s);
	}

	// The next song of the shuffle. False: there is nothing to play
	private static boolean next(Player p, Session s) {
		if (s.playback != null) s.playback.stop();
		s.playback = null;
		s.queue.removeIf(song -> !allowed(p, song));
		if (s.queue.isEmpty()) {
			for (Song song : songs.values()) if (allowed(p, song)) s.queue.add(song);
			mix(s.queue, s.last);
		}
		if (s.queue.isEmpty()) {
			s.mode = Mode.NONE;
			return false;
		}
		start(p, s, s.queue.remove(0));
		return true;
	}

	// Never the same song twice in a row
	private static void mix(List<Song> list, String last) {
		Collections.shuffle(list);
		if (list.size() > 1 && list.get(0).id.equals(last)) Collections.swap(list, 0, list.size() - 1);
	}

	private static void start(Player p, Session s, Song song) {
		s.last = song.id;
		List<Playback.Listener> alone = Collections.singletonList(s.listener);
		Playback[] started = new Playback[1];
		started[0] = Playback.start(song, () -> alone, () -> ended(p, s, started[0]));
		s.playback = started[0];
		tell(p, song);
		refresh(p);
	}

	private static synchronized void ended(Player p, Session s, Playback playback) {
		if (s.playback != playback || !p.isOnline()) return;
		s.playback = null;
		if (s.mode == Mode.SHUFFLE) next(p, s);
		else s.mode = Mode.NONE;
		refresh(p);
	}

	/* ------------------------------------------------------------------ the radio */

	static synchronized boolean radio(Player p) {
		if (!radioOn()) return false;
		Session s = session(p);
		leave(p, s);
		audience.put(p.getUniqueId(), s.listener);
		s.mode = Mode.RADIO;
		if (radio == null) {
			if (nextOnRadio()) return true;
			audience.remove(p.getUniqueId());
			s.mode = Mode.NONE;
			return false;
		}
		radio.late(s.listener);
		tell(p, radio.song);
		return true;
	}

	/**
	 * The next song, for everybody who listens. False: no song, or nobody listens.
	 */
	static synchronized boolean nextOnRadio() {
		Playback before = radio;
		radio = null;
		if (before != null) before.stop();
		if (audience.isEmpty() || !radioOn()) return false;
		if (radioQueue.isEmpty()) {
			List<String> chosen = MusicConfig.getConfig().getStringList("Music.Radio.Songs");
			if (chosen.isEmpty()) {
				// Not the songs somebody has to unlock
				for (Song song : songs.values()) if (!song.permission) radioQueue.add(song);
			} else {
				for (String id : chosen) {
					Song song = songs.get(Songs.id(id));
					if (song != null) radioQueue.add(song);
				}
			}
			if (MusicConfig.getConfig().getBoolean("Music.Radio.Shuffle")) mix(radioQueue, radioLast);
		}
		if (radioQueue.isEmpty()) return false;
		Song song = radioQueue.remove(0);
		radioLast = song.id;
		Playback[] started = new Playback[1];
		started[0] = Playback.start(song, audience::values, () -> radioEnded(started[0]));
		radio = started[0];
		for (Playback.Listener l : audience.values()) {
			tell(l.p, song);
			refresh(l.p);
		}
		return true;
	}

	private static synchronized void radioEnded(Playback playback) {
		if (radio != playback) return;
		if (!nextOnRadio()) {
			for (UUID id : audience.keySet()) {
				Session s = sessions.get(id);
				if (s != null) s.mode = Mode.NONE;
			}
			audience.clear();
		}
	}

	/* ------------------------------------------------------------------ the texts */

	static String name(Player p, Song song) {
		return MenuItems.text(p, song.name);
	}

	static String author(Player p, Song song) {
		return MenuItems.text(p, song.author);
	}

	// The name of the song when it starts
	private static void tell(Player p, Song song) {
		String where = MusicConfig.getConfig().getString("Music.Now-Playing", "ACTIONBAR").trim();
		if (where.equalsIgnoreCase("NONE") || where.equalsIgnoreCase("false")) return;
		Tasks.sync(p, () -> {
			if (!p.isOnline() || !here(p)) return;
			String author = ChatColor.stripColor(author(p, song));
			if (where.equalsIgnoreCase("CHAT")) {
				MessageUtils.say(p, "Music.Now-Playing", "%song%", name(p, song), "%author%", author);
			} else {
				ActionBar.sendActionBar(p, MenuItems.text(p, "{lang_text.music-now}") + name(p, song) + (author.isEmpty() ? "" : ChatColor.GRAY + " - " + author));
			}
		});
	}

	private static void refresh(Player p) {
		Tasks.sync(p, () -> MusicMenu.refresh(p));
	}

	/* ------------------------------------------------------------------ the choice of the player: "volume=60;play=radio" */

	private static String choice(Player p, String key) {
		for (String part : ConfigPlayerGet.getFile(p.getUniqueId().toString()).getString(TABLE + ".Choices", "").split(";")) {
			if (part.startsWith(key + "=")) return part.substring(key.length() + 1);
		}
		return null;
	}

	private static void choose(Player p, String key, String value) {
		StringBuilder out = new StringBuilder();
		for (String part : ConfigPlayerGet.getFile(p.getUniqueId().toString()).getString(TABLE + ".Choices", "").split(";")) {
			if (!part.isEmpty() && !part.startsWith(key + "=")) out.append(part).append(';');
		}
		out.append(key).append('=').append(value);
		PlayerOptionSQLClass.saveRow(p, TABLE, "Choices TEXT", "Choices", out.toString());
	}

	static int volume(Player p) {
		String chosen = choice(p, "volume");
		int volume = MusicConfig.getConfig().getInt("Music.Volume", 60);
		try {
			if (chosen != null) volume = Integer.parseInt(chosen);
		} catch (NumberFormatException ignored) {}
		return Math.max(0, Math.min(100, volume));
	}

	static void volume(Player p, int volume) {
		int now = Math.max(0, Math.min(100, volume));
		choose(p, "volume", String.valueOf(now));
		Session s = sessions.get(p.getUniqueId());
		if (s != null) s.listener.volume = now / 100F;
	}

	/* ------------------------------------------------------------------ /music and [music] */

	/**
	 * What a player asks: "" or menu, radio, random, shuffle, skip, stop, volume 50, play nyan-cat.
	 */
	public static void action(Player p, String what) {
		if (!enabled()) return;
		String[] words = what.trim().split("\\s+", 2);
		String rest = words.length > 1 ? words[1].trim() : "";
		switch (words[0].toLowerCase(Locale.ROOT)) {
			case "radio":
				// Again: off, one join item is enough
				if (mode(p) == Mode.RADIO) turnOff(p);
				else if (radio(p)) choose(p, "play", "radio");
				else MessageUtils.say(p, radioOn() ? "Music.Empty" : "Music.No-Radio");
				break;
			case "random":
				List<Song> list = new ArrayList<>();
				Playback now = playing(p);
				for (Song song : songs.values()) if (allowed(p, song)) list.add(song);
				if (list.isEmpty()) {
					MessageUtils.say(p, "Music.Empty");
					break;
				}
				mix(list, now == null ? null : now.song.id);
				play(p, list.get(0));
				break;
			case "shuffle":
				if (mode(p) == Mode.SHUFFLE) turnOff(p);
				else if (shuffle(p)) choose(p, "play", "shuffle");
				else MessageUtils.say(p, "Music.Empty");
				break;
			case "skip":
				skip(p);
				break;
			case "stop":
			case "off":
				turnOff(p);
				break;
			case "volume":
				try {
					String number = rest.replace("%", "").trim();
					// +10 and -10 too
					boolean step = number.startsWith("+") || number.startsWith("-");
					volume(p, (step ? volume(p) : 0) + Integer.parseInt(number));
					MessageUtils.say(p, "Music.Volume", "%volume%", String.valueOf(volume(p)));
				} catch (NumberFormatException e) {
					MessageUtils.UseNumber(p);
				}
				break;
			case "play":
				Song song = find(rest);
				if (song == null) MessageUtils.say(p, "Music.Unknown", "%song%", rest);
				else if (!allowed(p, song)) MessageUtils.say(p, "Music.Locked", "%song%", name(p, song));
				else play(p, song);
				break;
			default:
				MusicMenu.open(p, 0);
		}
	}

	private static void turnOff(Player p) {
		off(p);
		choose(p, "play", "off");
		MessageUtils.say(p, "Music.Off");
	}

	private static void skip(Player p) {
		synchronized (Music.class) {
			Session s = sessions.get(p.getUniqueId());
			if (s != null && s.mode == Mode.SHUFFLE) {
				next(p, s);
				return;
			}
		}
		// The radio is everybody's
		if (mode(p) == Mode.RADIO && !p.hasPermission("hawn.command.music.radio")) {
			MessageUtils.say(p, "Music.Skip-Radio");
		} else if (mode(p) == Mode.RADIO) {
			nextOnRadio();
		} else {
			action(p, "random");
		}
	}

	/**
	 * A song by its word (nyan-cat), its name, or the beginning of one of them.
	 */
	static Song find(String typed) {
		String id = Songs.id(typed);
		if (id.isEmpty()) return null;
		Song exact = songs.get(id);
		if (exact != null) return exact;
		for (Song song : songs.values()) if (Songs.id(ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', song.name))).equals(id)) return song;
		for (Song song : songs.values()) if (song.id.startsWith(id)) return song;
		return null;
	}

	/**
	 * For the API: one song for this player, whatever its permission.
	 */
	public static boolean playFor(Player p, String word) {
		Song song = enabled() ? find(word) : null;
		if (song != null) play(p, song);
		return song != null;
	}

	public static Collection<String> ids() {
		return songs.keySet();
	}

	public static List<String> words() {
		return Arrays.asList(WORDS);
	}

	/**
	 * /music play &lt;song&gt; &lt;player&gt; and /music stop &lt;player&gt;: for somebody else, also from the console.
	 */
	public static void other(CommandSender sender, Player target, String song) {
		if (song == null) {
			off(target);
			MessageUtils.say(sender, "Music.Other-Off", "%player%", target.getName());
			return;
		}
		Song found = find(song);
		if (found == null) {
			MessageUtils.say(sender, "Music.Unknown", "%song%", song);
			return;
		}
		play(target, found);
		MessageUtils.say(sender, "Music.Other-Play", "%player%", target.getName(), "%song%", MessageUtils.colourTheStuff(found.name));
	}

	/* ------------------------------------------------------------------ events */

	@EventHandler(priority = EventPriority.MONITOR)
	public void onJoin(PlayerJoinEvent e) {
		if (!enabled()) return;
		Player p = e.getPlayer();
		Tasks.later(p, () -> {
			if (!p.isOnline() || mode(p) != Mode.NONE) return;
			String play = MusicConfig.getConfig().getString("Music.On-Join.Play", "NONE").trim().toLowerCase(Locale.ROOT);
			String chosen = MusicConfig.getConfig().getBoolean("Music.On-Join.Keep-Choice") ? choice(p, "play") : null;
			if (chosen != null) play = chosen;
			switch (play) {
				case "radio": radio(p); break;
				case "shuffle": shuffle(p); break;
				case "random": action(p, "random"); break;
				default:
					// The name of a song: always the same one
					Song song = play.equals("none") || play.equals("off") || play.equals("false") ? null : find(play);
					if (song != null) play(p, song);
			}
		}, Math.max(1, MusicConfig.getConfig().getLong("Music.On-Join.Delay", 40)));
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onQuit(PlayerQuitEvent e) {
		off(e.getPlayer());
		sessions.remove(e.getPlayer().getUniqueId());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onWorld(PlayerChangedWorldEvent e) {
		world(e.getPlayer());
	}

	// Silent in Disabled-Worlds, and the music comes back by itself after
	private static void world(Player p) {
		Session s = sessions.get(p.getUniqueId());
		if (s == null) return;
		boolean before = s.listener.silent;
		s.listener.silent = !here(p);
		Playback now = playing(p);
		if (now == null || before == s.listener.silent) return;
		if (s.listener.silent) now.silence(p);
		else now.late(s.listener);
	}

	@EventHandler
	public void onMenu(InventoryClickEvent e) {
		MusicMenu.click(e);
	}

	/* ------------------------------------------------------------------ placeholders */

	/**
	 * %music_song%, %music_author% (empty without music), %music_mode% (radio, shuffle, song, off) and %music_volume%.
	 */
	public static String placeholders(String str, Player p) {
		if (!str.contains("%music_") || p == null) return str;
		Playback now = playing(p);
		Mode mode = mode(p);
		return str.replace("%music_song%", now == null ? "" : name(p, now.song))
				.replace("%music_author%", now == null ? "" : author(p, now.song))
				.replace("%music_mode%", mode == Mode.NONE ? "off" : mode == Mode.ONE ? "song" : mode.name().toLowerCase(Locale.ROOT))
				.replace("%music_volume%", String.valueOf(volume(p)));
	}
}
