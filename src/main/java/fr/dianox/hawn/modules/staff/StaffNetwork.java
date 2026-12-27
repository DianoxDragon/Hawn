package fr.dianox.hawn.modules.staff;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.SQL;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.ConfigGeneral;
import fr.dianox.hawn.utility.config.configs.StaffToolsConfig;
import org.bukkit.Bukkit;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The staff chat and /helpop between the servers of a network (since 1.8.0), by the MySQL database they share: each server
 * writes its lines in hawn_staff_messages and reads the ones of the others every two seconds. The lines are removed after
 * an hour. Nothing without MySQL.
 */
public final class StaffNetwork {

	private static final String TABLE = "hawn_staff_messages";
	// A line written at the same time as another one can be seen after it: the last ones are looked at again
	private static final int AGAIN = 50;

	// This server, for its own lines
	private static final String SOURCE = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

	private static Task timer;
	// The next three on the thread of the reading only
	private static boolean ready;
	private static long start = -1;
	private static long last = -1;
	private static long cleaned;
	private static final Set<Long> seen = new LinkedHashSet<>();
	private static final java.util.concurrent.atomic.AtomicBoolean reading = new java.util.concurrent.atomic.AtomicBoolean();

	private StaffNetwork() {}

	/**
	 * At startup and /hawn reload.
	 */
	public static void load() {
		Tasks.cancel(timer);
		timer = null;
		// The connection is made in the background: at startup it is not there yet, each reading looks for it
		if (!StaffToolsConfig.getConfig().getBoolean("Network.Enable") || !ConfigGeneral.getConfig().getBoolean("Plugin.Use.MYSQL.Enable")) return;
		long ticks = Math.max(1, StaffToolsConfig.getConfig().getLong("Network.Interval-Seconds", 2)) * 20L;
		timer = Tasks.asyncTimer(StaffNetwork::read, 20L, ticks);
	}

	static boolean on() {
		return StaffToolsConfig.getConfig().getBoolean("Network.Enable") && Main.getInstance().getSql() != null
				&& !Main.getInstance().getSql().useyamllistplayer;
	}

	/**
	 * The name of this server for the other ones: Network.Server-Name, or its port.
	 */
	public static String serverName() {
		String name = StaffToolsConfig.getConfig().getString("Network.Server-Name", "").trim();
		return name.isEmpty() ? ":" + Bukkit.getPort() : name;
	}

	static void send(String type, String name, String text) {
		if (!on()) return;
		String server = cut(serverName(), 48);
		Tasks.async(() -> SQL.query(conn -> {
			table(conn);
			try (PreparedStatement q = conn.prepareStatement("INSERT INTO " + TABLE + " (source, server, type, name, message, at) VALUES (?, ?, ?, ?, ?, NOW());")) {
				q.setString(1, SOURCE);
				q.setString(2, server);
				q.setString(3, type);
				q.setString(4, cut(name, 32));
				q.setString(5, cut(text, 1000));
				q.executeUpdate();
			}
			return null;
		}, null, 10));
	}

	private static final class Line {
		long id;
		String server, type, name, message;
	}

	private static void read() {
		// A slow database: one reading at a time
		if (!on() || !reading.compareAndSet(false, true)) return;
		try {
			List<Line> lines = SQL.query(StaffNetwork::lines, null, 10);
			if (lines == null) return;
			for (Line l : lines) StaffChat.show(l.type, l.name, l.server, l.message);
		} finally {
			reading.set(false);
		}
	}

	private static List<Line> lines(java.sql.Connection conn) throws java.sql.SQLException {
		table(conn);
		List<Line> found = new ArrayList<>();
		if (start < 0) {
			// What was said before this server started is not for it
			try (Statement s = conn.createStatement(); ResultSet r = s.executeQuery("SELECT COALESCE(MAX(id), 0) FROM " + TABLE + ";")) {
				if (r.next()) start = last = r.getLong(1);
			}
			return found;
		}
		// Not older than a minute: the lines written while the database was away for this server only are not news
		try (PreparedStatement q = conn.prepareStatement("SELECT id, source, server, type, name, message, at > NOW() - INTERVAL 60 SECOND FROM " + TABLE
				+ " WHERE id > ? ORDER BY id;")) {
			q.setLong(1, Math.max(start, last - AGAIN));
			try (ResultSet r = q.executeQuery()) {
				while (r.next()) {
					long id = r.getLong(1);
					last = Math.max(last, id);
					if (!seen.add(id) || SOURCE.equals(r.getString(2)) || !r.getBoolean(7)) continue;
					Line l = new Line();
					l.id = id;
					l.server = r.getString(3);
					l.type = r.getString(4);
					l.name = r.getString(5);
					l.message = r.getString(6);
					if (l.type.equals("StaffChat") || l.type.equals("HelpOp")) found.add(l);
				}
			}
		}
		seen.removeIf(id -> id < last - AGAIN);

		if (System.currentTimeMillis() - cleaned > 600_000L) {
			cleaned = System.currentTimeMillis();
			// The newest line stays: an old MySQL would count from 1 again after a restart
			try (PreparedStatement q = conn.prepareStatement("DELETE FROM " + TABLE + " WHERE at < NOW() - INTERVAL 1 HOUR AND id < ?;")) {
				q.setLong(1, last);
				q.executeUpdate();
			}
		}
		return found;
	}

	private static void table(java.sql.Connection conn) throws java.sql.SQLException {
		if (ready) return;
		try (Statement s = conn.createStatement()) {
			s.executeUpdate("CREATE TABLE IF NOT EXISTS " + TABLE + " (id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, source VARCHAR(16) NOT NULL, "
					+ "server VARCHAR(48) NOT NULL, type VARCHAR(16) NOT NULL, name VARCHAR(32) NOT NULL, message TEXT NOT NULL, at DATETIME NOT NULL);");
		}
		ready = true;
	}

	private static String cut(String text, int max) {
		return text.length() > max ? text.substring(0, max) : text;
	}
}
