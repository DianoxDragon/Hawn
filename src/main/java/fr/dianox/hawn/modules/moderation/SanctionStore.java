package fr.dianox.hawn.modules.moderation;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.SQL;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Where the history is kept (since 1.8.0): StockageInfo/Moderation/&lt;uuid&gt;.yml, one file per player with a history, and
 * the table hawn_moderation with MySQL (shared by the servers of a network). Both are read and put together by id: turning
 * MySQL on later keeps the history of the files. Always on the same thread, never the main one.
 */
final class SanctionStore {

	private static final String TABLE = "hawn_moderation";

	private static ExecutorService thread;
	private static boolean tableReady;

	private SanctionStore() {}

	static synchronized void start() {
		if (thread == null || thread.isShutdown()) {
			thread = Executors.newSingleThreadExecutor(r -> {
				Thread t = new Thread(r, "Hawn - moderation");
				t.setDaemon(true);
				return t;
			});
			tableReady = false;
		}
	}

	/**
	 * Server stop: the waiting writes are done before MySQL is closed.
	 */
	static synchronized void stop() {
		if (thread == null) return;
		thread.shutdown();
		try {
			thread.awaitTermination(10, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	static synchronized void run(Runnable task) {
		if (thread == null || thread.isShutdown()) return;
		thread.execute(() -> {
			try {
				task.run();
			} catch (Throwable t) {
				Main.getInstance().getLogger().log(java.util.logging.Level.WARNING, "Moderation: the history could not be read or written", t);
			}
		});
	}

	static synchronized Future<?> submit(Runnable task) {
		return thread == null || thread.isShutdown() ? null : thread.submit(task);
	}

	static boolean mysql() {
		return Main.getInstance().getSql() != null && !Main.getInstance().getSql().useyamllistplayer;
	}

	private static File file(UUID player) {
		return new File(Main.getInstance().getDataFolder(), "StockageInfo/Moderation/" + player + ".yml");
	}

	/* ------------------------------------------------------------------ read */

	/**
	 * The history of a player, the oldest first. On the thread of the store.
	 */
	static List<Sanction> load(UUID player) {
		Map<String, Sanction> all = new LinkedHashMap<>();
		for (Sanction s : yaml(player)) all.put(s.id, s);

		if (mysql() && table()) {
			List<Sanction> rows = rows("uuid = ?", player.toString());
			if (rows != null) {
				Map<String, Sanction> shared = new HashMap<>();
				for (Sanction row : rows) {
					shared.put(row.id, row);
					Sanction own = all.get(row.id);
					if (own == null) {
						all.put(row.id, row);
					} else if (own.endedAt == 0 && row.endedAt != 0) {
						// Ended on another server
						own.endedAt = row.endedAt;
						own.endedBy = row.endedBy;
					}
				}
				// Written while MySQL was off or down: sent now
				for (Sanction s : all.values()) {
					Sanction row = shared.get(s.id);
					if (row == null) {
						insert(s);
					} else if (s.endedAt != 0 && row.endedAt == 0) {
						end(s);
					}
				}
			}
		}

		List<Sanction> list = new ArrayList<>(all.values());
		list.sort((a, b) -> Long.compare(a.at, b.at));
		return list;
	}

	private static List<Sanction> yaml(UUID player) {
		List<Sanction> list = new ArrayList<>();
		File f = file(player);
		if (!f.exists()) return list;
		YamlConfiguration c = YamlConfiguration.loadConfiguration(f);
		ConfigurationSection history = c.getConfigurationSection("History");
		if (history == null) return list;
		for (String id : history.getKeys(false)) {
			ConfigurationSection s = history.getConfigurationSection(id);
			if (s == null) continue;
			try {
				list.add(new Sanction(id, Sanction.Type.valueOf(s.getString("Type", "")), player, c.getString("Name", "?"), s.getString("Reason", ""),
						s.getString("Staff", "?"), s.getLong("At"), s.getLong("Until"), s.getLong("Ended-At"), s.getString("Ended-By", "")));
			} catch (IllegalArgumentException ignored) {
				// a type that doesn't exist
			}
		}
		return list;
	}

	/**
	 * The mutes of these players on the whole network that are not over (the ones ended by the staff too), null without
	 * MySQL or when it doesn't answer.
	 */
	static List<Sanction> mutes(Collection<UUID> players) {
		if (players.isEmpty() || !mysql() || !table()) return null;
		StringBuilder in = new StringBuilder();
		List<String> values = new ArrayList<>();
		for (UUID id : players) {
			in.append(in.length() == 0 ? "?" : ",?");
			values.add(id.toString());
		}
		return rows("type = 'MUTE' AND (until_at = 0 OR until_at > " + System.currentTimeMillis() + ") AND uuid IN (" + in + ")",
				values.toArray(new String[0]));
	}

	private static List<Sanction> rows(String where, String... values) {
		return SQL.query(conn -> {
			List<Sanction> list = new ArrayList<>();
			try (PreparedStatement s = conn.prepareStatement("SELECT id, type, uuid, name, reason, staff, given_at, until_at, ended_at, ended_by FROM " + TABLE
					+ " WHERE " + where + ";")) {
				for (int i = 0; i < values.length; i++) s.setString(i + 1, values[i]);
				try (ResultSet r = s.executeQuery()) {
					while (r.next()) {
						try {
							list.add(new Sanction(r.getString(1), Sanction.Type.valueOf(r.getString(2)), UUID.fromString(r.getString(3)), r.getString(4),
									r.getString(5), r.getString(6), r.getLong(7), r.getLong(8), r.getLong(9), r.getString(10)));
						} catch (IllegalArgumentException ignored) {
							// a line of a newer Hawn
						}
					}
				}
			}
			return list;
		}, null, 10);
	}

	private static boolean table() {
		if (!tableReady) {
			tableReady = SQL.query(conn -> {
				try (Statement s = conn.createStatement()) {
					s.executeUpdate("CREATE TABLE IF NOT EXISTS " + TABLE + " (id VARCHAR(16) NOT NULL PRIMARY KEY, type VARCHAR(8) NOT NULL, "
							+ "uuid VARCHAR(36) NOT NULL, name VARCHAR(16) NOT NULL, reason TEXT NOT NULL, staff VARCHAR(32) NOT NULL, given_at BIGINT NOT NULL, "
							+ "until_at BIGINT NOT NULL, ended_at BIGINT NOT NULL, ended_by VARCHAR(32) NOT NULL, KEY player (uuid));");
				}
				return true;
			}, false, 10);
		}
		return tableReady;
	}

	/* ------------------------------------------------------------------ write */

	/**
	 * A new line, or a line that was ended. On the thread of the store.
	 */
	static void save(Sanction s, boolean created) {
		File f = file(s.player);
		YamlConfiguration c = YamlConfiguration.loadConfiguration(f);
		c.set("Name", s.name);
		String path = "History." + s.id + ".";
		c.set(path + "Type", s.type.name());
		c.set(path + "Reason", s.reason);
		c.set(path + "Staff", s.staff);
		c.set(path + "At", s.at);
		c.set(path + "Until", s.until);
		if (s.endedAt != 0) {
			c.set(path + "Ended-At", s.endedAt);
			c.set(path + "Ended-By", s.endedBy);
		}
		try {
			f.getParentFile().mkdirs();
			c.save(f);
		} catch (Exception e) {
			Main.getInstance().getLogger().warning("StockageInfo/Moderation/" + f.getName() + " could not be written: " + e);
		}

		if (mysql() && table()) {
			if (created) insert(s); else end(s);
		}
	}

	private static void insert(Sanction s) {
		SQL.query(conn -> {
			try (PreparedStatement q = conn.prepareStatement("INSERT IGNORE INTO " + TABLE
					+ " (id, type, uuid, name, reason, staff, given_at, until_at, ended_at, ended_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);")) {
				q.setString(1, s.id);
				q.setString(2, s.type.name());
				q.setString(3, s.player.toString());
				q.setString(4, cut(s.name, 16));
				q.setString(5, s.reason);
				q.setString(6, cut(s.staff, 32));
				q.setLong(7, s.at);
				q.setLong(8, s.until);
				q.setLong(9, s.endedAt);
				q.setString(10, cut(s.endedBy, 32));
				q.executeUpdate();
			}
			return null;
		}, null, 10);
	}

	private static void end(Sanction s) {
		SQL.query(conn -> {
			try (PreparedStatement q = conn.prepareStatement("UPDATE " + TABLE + " SET ended_at = ?, ended_by = ? WHERE id = ? AND ended_at = 0;")) {
				q.setLong(1, s.endedAt);
				q.setString(2, cut(s.endedBy, 32));
				q.setString(3, s.id);
				q.executeUpdate();
			}
			return null;
		}, null, 10);
	}

	private static String cut(String text, int max) {
		return text == null ? "" : text.length() > max ? text.substring(0, max) : text;
	}
}
