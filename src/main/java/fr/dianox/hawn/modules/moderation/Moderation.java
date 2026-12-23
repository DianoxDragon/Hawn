package fr.dianox.hawn.modules.moderation;

import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.OfflinePermissions;
import fr.dianox.hawn.utility.PlaceHolders;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.ConfigGeneral;
import fr.dianox.hawn.utility.config.configs.ModerationConfig;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMMsg;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * The moderation module (since 1.8.0): the mutes, the kicks and the warnings, with their history. The bans are left to the
 * plugins made for them. What reads or writes the history runs on the thread of SanctionStore, never on the main one.
 */
public final class Moderation implements Listener {

	/**
	 * Who a command is about, connected or not.
	 */
	public static final class Target {
		public final UUID id;
		public final String name;

		Target(UUID id, String name) {
			this.id = id;
			this.name = name;
		}
	}

	private static final String LAST_SEEN = "moderation.last_seen";
	private static final int PAGE = 8;

	// The history of the connected players, read before they join; the lists are replaced, never changed
	private static final Map<UUID, List<Sanction>> online = new ConcurrentHashMap<>();
	private static Task refresh;

	/* ------------------------------------------------------------------ start and stop */

	public static boolean enabled() {
		return ModerationConfig.getConfig().getBoolean("Moderation.Enable");
	}

	private static YamlConfiguration cfg() {
		return ModerationConfig.getConfig();
	}

	/**
	 * At startup and /hawn reload.
	 */
	public static void load() {
		Tasks.cancel(refresh);
		refresh = null;
		if (!enabled()) {
			online.clear();
			return;
		}
		SanctionStore.start();
		for (Player p : Bukkit.getOnlinePlayers()) {
			UUID id = p.getUniqueId();
			SanctionStore.run(() -> read(id));
		}
		// The mutes given and lifted on the other servers of the network (nothing without MySQL)
		refresh = Tasks.asyncTimer(() -> SanctionStore.run(Moderation::fromNetwork), 600L, 600L);
	}

	public static void stop() {
		for (Player p : Bukkit.getOnlinePlayers()) {
			seen(p);
		}
		SanctionStore.stop();
		online.clear();
	}

	// On the thread of the store
	private static List<Sanction> read(UUID player) {
		List<Sanction> list = Collections.unmodifiableList(SanctionStore.load(player));
		if (online.containsKey(player) || Bukkit.getPlayer(player) != null) online.put(player, list);
		return list;
	}

	// On the thread of the store: a connected player muted or unmuted from another server
	private static void fromNetwork() {
		if (!SanctionStore.mysql()) return;
		// The players who were refused after their history was read
		online.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);
		List<Sanction> rows = SanctionStore.mutes(new ArrayList<>(online.keySet()));
		if (rows == null) return;
		for (Sanction row : rows) {
			List<Sanction> list = online.get(row.player);
			if (list == null) continue;
			Sanction own = null;
			for (Sanction s : list) {
				if (s.id.equals(row.id)) own = s;
			}
			Player p = Bukkit.getPlayer(row.player);
			if (own == null && row.active()) {
				add(row);
				if (p != null) tell(p, "Moderation.Mute.Told", row);
			} else if (own != null && own.endedAt == 0 && row.endedAt != 0) {
				own.endedAt = row.endedAt;
				own.endedBy = row.endedBy;
				// Replaced by another mute: nothing to say
				if (p != null && muteOf(row.player) == null) tell(p, "Moderation.Unmute.Told", row);
			}
		}
	}

	private static void add(Sanction s) {
		List<Sanction> list = online.get(s.player);
		if (list == null) return;
		List<Sanction> copy = new ArrayList<>(list);
		copy.add(s);
		online.put(s.player, Collections.unmodifiableList(copy));
	}

	/* ------------------------------------------------------------------ who */

	/**
	 * The player of a command: connected, or who already came (looked for outside the main thread). Nothing runs when the
	 * player is unknown, or protected by hawn.moderation.exempt: the sender is told. The action runs on the thread of the
	 * store.
	 */
	public static void find(CommandSender sender, String name, boolean sanction, Consumer<Target> action) {
		Player p = Bukkit.getPlayerExact(name);
		if (p != null) {
			if (sanction && sender instanceof Player && p.hasPermission("hawn.moderation.exempt")) {
				MessageUtils.say(sender, "Moderation.Exempt", "%target%", p.getName());
				return;
			}
			Target t = new Target(p.getUniqueId(), p.getName());
			SanctionStore.run(() -> action.accept(t));
			return;
		}
		SanctionStore.run(() -> {
			@SuppressWarnings("deprecation")
			OfflinePlayer off = Bukkit.getOfflinePlayer(name);
			if (!off.hasPlayedBefore()) {
				MessageUtils.say(sender, "Moderation.Unknown-Player", "%target%", name);
				return;
			}
			String real = off.getName() == null ? name : off.getName();
			if (sanction && sender instanceof Player && OfflinePermissions.load(off.getUniqueId(), "hawn.moderation.exempt")) {
				MessageUtils.say(sender, "Moderation.Exempt", "%target%", real);
				return;
			}
			action.accept(new Target(off.getUniqueId(), real));
		});
	}

	private static String nameOf(CommandSender sender) {
		return sender instanceof Player ? sender.getName() : "Console";
	}

	/* ------------------------------------------------------------------ the sanctions (on the thread of the store) */

	private static Sanction create(Sanction.Type type, Target t, CommandSender staff, long until, String reason) {
		Sanction s = new Sanction(UUID.randomUUID().toString().replace("-", "").substring(0, 16), type, t.id, t.name, reason, nameOf(staff),
				System.currentTimeMillis(), until, 0, "");
		add(s);
		SanctionStore.save(s, true);
		return s;
	}

	private static void end(Sanction s, CommandSender staff) {
		s.endedAt = System.currentTimeMillis();
		s.endedBy = nameOf(staff);
		SanctionStore.save(s, false);
	}

	/**
	 * @param millis how long, 0 without an end. A mute replaces the one before.
	 */
	public static void mute(CommandSender staff, Target t, long millis, String reason) {
		for (Sanction old : read(t.id)) {
			if (old.type == Sanction.Type.MUTE && old.active()) end(old, staff);
		}
		Sanction s = create(Sanction.Type.MUTE, t, staff, millis == 0 ? 0 : System.currentTimeMillis() + millis, reason);
		Player p = Bukkit.getPlayer(t.id);
		if (p != null) tell(p, "Moderation.Mute.Told", s);
		announce(staff, "Mute", s);
	}

	public static void unmute(CommandSender staff, Target t) {
		Sanction ended = null;
		for (Sanction s : read(t.id)) {
			if (s.type == Sanction.Type.MUTE && s.active()) {
				end(s, staff);
				ended = s;
			}
		}
		if (ended == null) {
			MessageUtils.say(staff, "Moderation.Unmute.Not-Muted", "%target%", t.name);
			return;
		}
		Player p = Bukkit.getPlayer(t.id);
		if (p != null) tell(p, "Moderation.Unmute.Told", ended);
		announce(staff, "Unmute", ended);
	}

	public static void kick(CommandSender staff, Target t, String reason) {
		Player p = Bukkit.getPlayer(t.id);
		if (p == null) {
			MessageUtils.say(staff, "Error.No-Players");
			return;
		}
		Sanction s = create(Sanction.Type.KICK, t, staff, 0, reason);
		StringBuilder screen = new StringBuilder();
		for (String line : ConfigMMsg.getConfig(p).getStringList("Moderation.Kick.Screen")) {
			if (screen.length() > 0) screen.append('\n');
			screen.append(fill(p, line, s));
		}
		Tasks.sync(p, () -> {
			String text = MessageUtils.colourTheStuff(PlaceHolders.ReplaceMainplaceholderP(screen.toString(), p));
			p.kickPlayer(text);
		});
		announce(staff, "Kick", s);
	}

	public static void warn(CommandSender staff, Target t, String reason) {
		long expire = Durations.parse(cfg().getString("Warn.Expire-After", ""));
		Sanction s = create(Sanction.Type.WARN, t, staff, expire < 0 ? 0 : System.currentTimeMillis() + expire, reason);
		// The ones given on the other servers of the network count too
		int count = warnings(read(t.id)).size();
		Player p = Bukkit.getPlayer(t.id);
		if (p != null) tell(p, "Moderation.Warn.Told", s, "%warnings%", String.valueOf(count));
		announce(staff, "Warn", s, "%warnings%", String.valueOf(count));

		if (cfg().getBoolean("Warn.Actions.Enable")) {
			for (String command : cfg().getStringList("Warn.Actions.List." + count)) {
				String c = command.replace("%player%", t.name).replace("%warnings%", String.valueOf(count));
				Tasks.console(c.startsWith("/") ? c.substring(1) : c);
			}
		}
	}

	// The sender, then the staff (or everybody with Broadcast), and the console
	private static void announce(CommandSender staff, String what, Sanction s, String... more) {
		tell(staff, "Moderation." + what + ".Done", s, more);
		if (staff instanceof Player) tell(Bukkit.getConsoleSender(), "Moderation." + what + ".Notify", s, more);
		boolean all = cfg().getBoolean(what + ".Broadcast");
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (p.equals(staff) || p.getUniqueId().equals(s.player)) continue;
			if (all) {
				tell(p, "Moderation." + what + ".Broadcast", s, more);
			} else if (cfg().getBoolean("Moderation.Notify-Staff") && p.hasPermission("hawn.moderation.notify")) {
				tell(p, "Moderation." + what + ".Notify", s, more);
			}
		}
	}

	/* ------------------------------------------------------------------ /warnings (on the thread of the store) */

	private static List<Sanction> warnings(List<Sanction> history) {
		List<Sanction> list = new ArrayList<>();
		for (Sanction s : history) {
			if (s.type == Sanction.Type.WARN && s.active()) list.add(s);
		}
		return list;
	}

	/**
	 * The active warnings of a player (the numbers of /warnings remove), or with all, everything the staff did.
	 */
	public static void show(CommandSender to, Target t, boolean all, int page) {
		List<Sanction> list = all ? new ArrayList<>(read(t.id)) : warnings(read(t.id));
		if (list.isEmpty()) {
			MessageUtils.say(to, all ? "Moderation.Warnings.No-History" : "Moderation.Warnings.None", "%target%", t.name);
			return;
		}
		int pages = (list.size() + PAGE - 1) / PAGE;
		int shown = Math.max(1, Math.min(pages, page));
		MessageUtils.say(to, all ? "Moderation.Warnings.History-Header" : "Moderation.Warnings.Header", "%target%", t.name,
				"%count%", String.valueOf(list.size()), "%page%", String.valueOf(shown), "%pages%", String.valueOf(pages));
		for (int i = 0; i < PAGE; i++) {
			int index = (shown - 1) * PAGE + i;
			if (index >= list.size()) break;
			// The history from the newest, the warnings in the order of their numbers
			Sanction s = all ? list.get(list.size() - 1 - index) : list.get(index);
			String key = !all ? "Moderation.Warnings.Line" : s.endedAt != 0 ? "Moderation.Warnings.History-Ended" : "Moderation.Warnings.History-Line";
			tell(to, key, s, "%number%", String.valueOf(index + 1));
		}
	}

	/**
	 * @param number the number of the warning in /warnings, 0 for all of them
	 */
	public static void remove(CommandSender staff, Target t, int number) {
		List<Sanction> list = warnings(read(t.id));
		if (number == 0 ? list.isEmpty() : number > list.size()) {
			MessageUtils.say(staff, list.isEmpty() ? "Moderation.Warnings.None" : "Moderation.Warnings.Bad-Number", "%target%", t.name,
					"%number%", String.valueOf(number));
			return;
		}
		for (int i = 0; i < list.size(); i++) {
			if (number == 0 || number == i + 1) end(list.get(i), staff);
		}
		MessageUtils.say(staff, number == 0 ? "Moderation.Warnings.Cleared" : "Moderation.Warnings.Removed", "%target%", t.name,
				"%number%", String.valueOf(number));
	}

	/* ------------------------------------------------------------------ the mute */

	/**
	 * The active mute of a connected player, null when there is none. Any thread.
	 */
	private static Sanction muteOf(UUID player) {
		List<Sanction> list = online.get(player);
		if (list == null) return null;
		for (Sanction s : list) {
			if (s.type == Sanction.Type.MUTE && s.active()) return s;
		}
		return null;
	}

	public static boolean muted(Player p) {
		return enabled() && muteOf(p.getUniqueId()) != null;
	}

	/**
	 * "1h 20m" for %player_mute_left%: what is left of the mute, empty when the player can talk.
	 */
	public static String muteLeft(Player p) {
		Sanction s = enabled() ? muteOf(p.getUniqueId()) : null;
		return s == null ? "" : left(p, s);
	}

	public static int warnings(Player p) {
		List<Sanction> list = enabled() ? online.get(p.getUniqueId()) : null;
		return list == null ? 0 : warnings(list).size();
	}

	/**
	 * %player_muted% (true or false), %player_mute_left%, %player_warnings%.
	 */
	public static String placeholders(String str, Player p) {
		if (p == null || !str.contains("%player_mute") && !str.contains("%player_warnings%")) return str;
		return str.replace("%player_muted%", String.valueOf(muted(p))).replace("%player_mute_left%", muteLeft(p))
				.replace("%player_warnings%", String.valueOf(warnings(p)));
	}

	/**
	 * A muted player talks: told why and for how long. Any thread (the chat).
	 * @return true when the message must not be sent
	 */
	public static boolean blockChat(Player p) {
		Sanction s = enabled() ? muteOf(p.getUniqueId()) : null;
		if (s == null) return false;
		tell(p, "Moderation.Mute.Blocked", s);
		return true;
	}

	// The private messages, /me...: Mute.Blocked-Commands
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onCommand(PlayerCommandPreprocessEvent e) {
		if (online.isEmpty() || !muted(e.getPlayer())) return;
		String label = e.getMessage().trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
		label = label.substring(Math.max(label.lastIndexOf('/'), label.lastIndexOf(':')) + 1);
		for (String blocked : cfg().getStringList("Mute.Blocked-Commands")) {
			if (blocked.replace("/", "").trim().equalsIgnoreCase(label)) {
				e.setCancelled(true);
				blockChat(e.getPlayer());
				return;
			}
		}
	}

	/* ------------------------------------------------------------------ join and quit */

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPreLogin(AsyncPlayerPreLoginEvent e) {
		if (!enabled() || e.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;
		UUID id = e.getUniqueId();
		Future<?> read = SanctionStore.submit(() -> online.put(id, Collections.unmodifiableList(SanctionStore.load(id))));
		if (read == null) return;
		try {
			read.get(10, TimeUnit.SECONDS);
		} catch (Exception ignored) {
			// Too slow: read again on join
		}
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent e) {
		if (!enabled()) return;
		Player p = e.getPlayer();
		UUID id = p.getUniqueId();
		YamlConfiguration file = ConfigPlayerGet.getFile(id.toString());
		long seen = file.getLong(LAST_SEEN);
		SanctionStore.run(() -> {
			List<Sanction> list = online.containsKey(id) ? online.get(id) : read(id);
			if (seen == 0) return;
			// The warnings given while the player was away
			Map<String, Sanction> away = new HashMap<>();
			for (Sanction s : warnings(list)) {
				if (s.at > seen) away.put(s.id, s);
			}
			if (away.isEmpty()) return;
			String count = String.valueOf(warnings(list).size());
			// After the messages of the join
			Tasks.later(p, () -> {
				if (!p.isOnline()) return;
				for (Sanction s : list) {
					if (away.containsKey(s.id)) tell(p, "Moderation.Warn.Told", s, "%warnings%", count);
				}
			}, 40L);
		});
	}

	// Before the file of the player is written (MONITOR)
	@EventHandler(priority = EventPriority.HIGH)
	public void onQuit(PlayerQuitEvent e) {
		if (!enabled()) return;
		seen(e.getPlayer());
		online.remove(e.getPlayer().getUniqueId());
	}

	private static void seen(Player p) {
		if (enabled()) ConfigPlayerGet.writeLong(p.getUniqueId().toString(), LAST_SEEN, System.currentTimeMillis());
	}

	/* ------------------------------------------------------------------ the messages */

	private static String word(CommandSender to, String word) {
		return ConfigMMsg.getConfig(to).getString("Moderation.Words." + word, word);
	}

	// Plugin.Date-Format of general.yml, and the time
	private static String date(long at) {
		Date date = new Date(at);
		try {
			return new SimpleDateFormat(ConfigGeneral.getConfig().getString("Plugin.Date-Format", "dd/MM/yyyy") + " HH:mm").format(date);
		} catch (IllegalArgumentException e) {
			return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
		}
	}

	private static String left(CommandSender to, Sanction s) {
		return s.until == 0 ? word(to, "Permanent") : Durations.text(s.until - System.currentTimeMillis());
	}

	// "%name%", "value" pairs, in the language of who reads them
	private static String[] values(CommandSender to, Sanction s, String... more) {
		List<String> v = new ArrayList<>(java.util.Arrays.asList(more));
		Collections.addAll(v, "%target%", s.name, "%staff%", s.staff, "%ended_by%", s.endedBy == null ? "" : s.endedBy,
				"%duration%", s.until == 0 ? word(to, "Permanent") : Durations.text(s.until - s.at), "%left%", left(to, s),
				// The history: nothing for a kick and for a warning without an end
				"%period%", s.type != Sanction.Type.MUTE && s.until == 0 ? ""
						: " &8(&7" + (s.until == 0 ? word(to, "Permanent") : Durations.text(s.until - s.at)) + "&8)",
				"%type%", word(to, s.type == Sanction.Type.MUTE ? "Mute" : s.type == Sanction.Type.KICK ? "Kick" : "Warning"),
				"%date%", date(s.at),
				// The last one: what the staff typed is not searched for the others
				"%reason%", s.reason.isEmpty() ? word(to, "No-Reason") : s.reason);
		return v.toArray(new String[0]);
	}

	private static void tell(CommandSender to, String key, Sanction s, String... more) {
		MessageUtils.say(to, key, values(to, s, more));
	}

	private static String fill(Player to, String line, Sanction s) {
		String[] v = values(to, s);
		for (int i = 0; i + 1 < v.length; i += 2) line = line.replace(v[i], v[i + 1]);
		return line;
	}
}
