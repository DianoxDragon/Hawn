package fr.dianox.hawn.modules.players;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.SQL;
import fr.dianox.hawn.command.commands.VanishCommand;
import fr.dianox.hawn.modules.moderation.Durations;
import fr.dianox.hawn.modules.staff.StaffNetwork;
import fr.dianox.hawn.modules.staff.StaffTeleports;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.Debug;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.PlayerToolsConfig;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The time played and the last visit of the players (since 1.8.1), for /playtime, /seen and their placeholders. The count
 * starts from the statistic of the game, so the time before 1.8.1 is there. With MySQL, every server adds its time to the
 * same row (hawn_players), which also says where the player is.
 */
public final class PlayTime implements Listener {

	private static final String FILE = "player_playtime";
	private static final String TABLE = "hawn_players";
	// A server that crashed never said that its players left: after this time without news, they are not connected
	private static final long NEWS = 150_000L;

	private static final class Session {
		final long joined = System.currentTimeMillis();
		volatile long from = joined;
		// Milliseconds, without what was played since "from"
		volatile long total;
	}

	private static final class Row {
		String name;
		String server;
		long playtime;
		long lastSeen;
		boolean online;
	}

	private static final Map<UUID, Session> sessions = new ConcurrentHashMap<>();
	private static Task timer;
	// On the MySQL thread only
	private static boolean ready;

	public static void load() {
		Tasks.cancel(timer);
		timer = Tasks.timer(() -> Tasks.forEachPlayer(PlayTime::flush), 1200L, 1200L);
	}

	/**
	 * Server stop, before the player files and MySQL are closed.
	 */
	public static void stop() {
		Tasks.cancel(timer);
		for (Player p : Bukkit.getOnlinePlayers()) {
			write(p, true);
		}
		sessions.clear();
	}

	private static boolean mysql() {
		return Main.getInstance().getSql() != null && !Main.getInstance().getSql().useyamllistplayer;
	}

	/* ------------------------------------------------------------------ the count */

	private static boolean counts(Player p) {
		return PlayerToolsConfig.getConfig().getBoolean("Playtime.Count-Afk") || !Afk.is(p);
	}

	private static long statistic(OfflinePlayer p) {
		try {
			// Its name is wrong since 1.13: it counts ticks
			return p.getStatistic(Statistic.PLAY_ONE_MINUTE) * 50L;
		} catch (RuntimeException e) {
			Debug.hidden("/playtime " + p.getName(), e);
			return 0;
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onJoin(PlayerJoinEvent e) {
		Player p = e.getPlayer();
		Session s = new Session();
		YamlConfiguration file = ConfigPlayerGet.getFile(p.getUniqueId().toString());
		s.total = file.isSet(FILE + ".Millis") ? file.getLong(FILE + ".Millis") : statistic(p);
		sessions.put(p.getUniqueId(), s);

		// After the vanish of the player is back: a vanished player doesn't show as connected
		Tasks.later(p, () -> {
			if (!p.isOnline()) return;
			if (mysql() && !file.getBoolean(FILE + ".In-MySQL")) {
				// What was played here before MySQL goes in the common row, once
				ConfigPlayerGet.writeBoolean(p.getUniqueId().toString(), FILE + ".In-MySQL", true);
				add(p, s, s.total, false);
			}
			flush(p);
		}, 40L);
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onQuit(PlayerQuitEvent e) {
		write(e.getPlayer(), true);
		sessions.remove(e.getPlayer().getUniqueId());
	}

	/**
	 * What was played since the last time, added. On the thread of the player.
	 */
	public static void flush(Player p) {
		write(p, false);
	}

	private static void write(Player p, boolean leaves) {
		Session s = sessions.get(p.getUniqueId());
		if (s == null) return;
		long now = System.currentTimeMillis();
		long played = counts(p) ? Math.max(0, now - s.from) : 0;
		s.from = now;
		s.total += played;

		String uuid = p.getUniqueId().toString();
		ConfigPlayerGet.writeLong(uuid, FILE + ".Millis", s.total);
		// The last visit of a vanished player stays the one before
		if (!VanishCommand.player_list_vanish.contains(p)) ConfigPlayerGet.writeLong(uuid, FILE + ".Last-Seen", now);
		if (mysql()) add(p, s, played, leaves);
	}

	private static void add(Player p, Session s, long played, boolean leaves) {
		boolean hidden = VanishCommand.player_list_vanish.contains(p);
		String uuid = p.getUniqueId().toString();
		String name = p.getName();
		String server = StaffNetwork.serverName();
		long now = System.currentTimeMillis();
		SQL.run(conn -> {
			table(conn);
			// The player may be on another server already: leaving this one must not say that they are gone
			String change = leaves ? "online = IF(server = VALUES(server), 0, online)" : "online = VALUES(online), server = VALUES(server)";
			try (PreparedStatement q = conn.prepareStatement("INSERT INTO " + TABLE + " (player_UUID, player, playtime, last_seen, server, online) VALUES (?, ?, ?, ?, ?, ?)"
					+ " ON DUPLICATE KEY UPDATE player = VALUES(player), playtime = playtime + VALUES(playtime), last_seen = GREATEST(last_seen, VALUES(last_seen)), " + change + ";")) {
				q.setString(1, uuid);
				q.setString(2, name);
				q.setLong(3, played);
				q.setLong(4, hidden ? 0 : now);
				q.setString(5, server.length() > 48 ? server.substring(0, 48) : server);
				q.setInt(6, leaves || hidden ? 0 : 1);
				q.executeUpdate();
			}
			Row row = row(conn, "player_UUID", uuid);
			if (row != null) s.total = row.playtime;
			return null;
		});
	}

	private static void table(Connection conn) throws SQLException {
		if (ready) return;
		try (Statement s = conn.createStatement()) {
			s.executeUpdate("CREATE TABLE IF NOT EXISTS " + TABLE + " (player_UUID VARCHAR(36) NOT NULL PRIMARY KEY, player VARCHAR(32) NOT NULL, "
					+ "playtime BIGINT NOT NULL, last_seen BIGINT NOT NULL, server VARCHAR(48) NOT NULL, online TINYINT NOT NULL);");
		}
		ready = true;
	}

	private static Row row(Connection conn, String column, String value) throws SQLException {
		table(conn);
		try (PreparedStatement q = conn.prepareStatement("SELECT player, server, playtime, last_seen, online FROM " + TABLE + " WHERE " + column + " = ? ORDER BY last_seen DESC LIMIT 1;")) {
			q.setString(1, value);
			try (ResultSet r = q.executeQuery()) {
				if (!r.next()) return null;
				Row row = new Row();
				row.name = r.getString(1);
				row.server = r.getString(2);
				row.playtime = r.getLong(3);
				row.lastSeen = r.getLong(4);
				row.online = r.getInt(5) == 1 && System.currentTimeMillis() - row.lastSeen < NEWS;
				return row;
			}
		}
	}

	private static long now(Player p) {
		Session s = sessions.get(p.getUniqueId());
		if (s == null) return 0;
		return s.total + (counts(p) ? Math.max(0, System.currentTimeMillis() - s.from) : 0);
	}

	/* ------------------------------------------------------------------ /playtime and /seen */

	public static void playtime(CommandSender to, String name) {
		Player p = StaffTeleports.target(to, name);
		if (p != null) {
			MessageUtils.say(to, p == to ? "Player-Tools.Playtime.Self" : "Player-Tools.Playtime.Other", "%target%", p.getName(), "%time%", Durations.text(now(p)));
			return;
		}
		find(to, name, row -> MessageUtils.say(to, "Player-Tools.Playtime.Other", "%target%", row.name, "%time%", Durations.text(row.playtime)));
	}

	public static void seen(CommandSender to, String name) {
		Player p = StaffTeleports.target(to, name);
		if (p != null) {
			Session s = sessions.get(p.getUniqueId());
			MessageUtils.say(to, "Player-Tools.Seen.Here", "%target%", p.getName(), "%time%", Durations.text(s == null ? 0 : System.currentTimeMillis() - s.joined));
			return;
		}
		find(to, name, row -> {
			String ago = Durations.text(System.currentTimeMillis() - row.lastSeen);
			if (row.online) {
				MessageUtils.say(to, "Player-Tools.Seen.Elsewhere", "%target%", row.name, "%server%", row.server);
			} else if (row.lastSeen <= 0) {
				MessageUtils.say(to, "Moderation.Unknown-Player", "%target%", row.name);
			} else if (row.server == null) {
				MessageUtils.say(to, "Player-Tools.Seen.Last", "%target%", row.name, "%time%", ago);
			} else {
				MessageUtils.say(to, "Player-Tools.Seen.Last-On", "%target%", row.name, "%time%", ago, "%server%", row.server);
			}
		});
	}

	// A player who is not here (or vanished: the answer is the one of their last visit), looked for outside the main thread
	private static void find(CommandSender to, String name, java.util.function.Consumer<Row> found) {
		Tasks.async(() -> {
			Row row = mysql() ? SQL.query(conn -> row(conn, "player", name), null, 10) : null;
			if (row == null) row = local(name);
			if (row == null) {
				MessageUtils.say(to, "Moderation.Unknown-Player", "%target%", name);
				return;
			}
			// Connected here, but not for the one who asks
			if (Bukkit.getPlayerExact(row.name) != null) row.online = false;
			found.accept(row);
		});
	}

	private static Row local(String name) {
		@SuppressWarnings("deprecation")
		OfflinePlayer off = Bukkit.getOfflinePlayer(name);
		if (!off.hasPlayedBefore()) return null;
		YamlConfiguration file = ConfigPlayerGet.getFile(off.getUniqueId().toString());
		Row row = new Row();
		row.name = off.getName() == null ? name : off.getName();
		row.playtime = file.isSet(FILE + ".Millis") ? file.getLong(FILE + ".Millis") : statistic(off);
		row.lastSeen = file.isSet(FILE + ".Last-Seen") ? file.getLong(FILE + ".Last-Seen") : off.isOnline() ? 0 : off.getLastPlayed();
		return row;
	}

	/* ------------------------------------------------------------------ placeholders */

	/**
	 * %player_playtime% (2d 5h) and %player_playtime_hours% (53).
	 */
	public static String placeholders(String str, Player p) {
		if (p == null || !str.contains("%player_playtime")) return str;
		long millis = now(p);
		return str.replace("%player_playtime%", Durations.text(millis)).replace("%player_playtime_hours%", String.valueOf(millis / 3600_000L));
	}
}
