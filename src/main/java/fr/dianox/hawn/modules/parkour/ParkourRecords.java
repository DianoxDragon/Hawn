package fr.dianox.hawn.modules.parkour;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.SQL;
import fr.dianox.hawn.utility.Tasks;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The best time of each player on each parkour (since 1.7): StockageInfo/Parkour-Records.yml, and the table
 * hawn_parkour_records with MySQL (shared by the lobbies of a network).
 */
final class ParkourRecords {

	private ParkourRecords() {}

	static final class Record {
		final UUID uuid;
		final String name;
		final long millis;

		Record(UUID uuid, String name, long millis) {
			this.uuid = uuid;
			this.name = name;
			this.millis = millis;
		}
	}

	private static final String TABLE = "hawn_parkour_records";
	// parkour -> player -> record
	private static final Map<String, Map<UUID, Record>> records = new ConcurrentHashMap<>();
	// parkour -> records from the best
	private static final Map<String, List<Record>> tops = new ConcurrentHashMap<>();

	private static File file() {
		return new File(Main.getInstance().getDataFolder(), "StockageInfo/Parkour-Records.yml");
	}

	private static boolean mysql() {
		return Main.getInstance().getSql() != null && !Main.getInstance().getSql().useyamllistplayer;
	}

	static void load() {
		records.clear();
		tops.clear();
		YamlConfiguration c = YamlConfiguration.loadConfiguration(file());
		for (String parkour : c.getKeys(false)) {
			ConfigurationSection section = c.getConfigurationSection(parkour);
			if (section == null) continue;
			for (String id : section.getKeys(false)) {
				try {
					put(parkour, new Record(UUID.fromString(id), section.getString(id + ".Name", "?"), section.getLong(id + ".Time")));
				} catch (IllegalArgumentException ignored) {
					// not a UUID
				}
			}
		}
		for (String parkour : records.keySet()) sort(parkour);

		if (mysql()) {
			// The records of the other lobbies of the network
			Tasks.async(() -> SQL.query(conn -> {
				try (Statement s = conn.createStatement()) {
					s.executeUpdate("CREATE TABLE IF NOT EXISTS " + TABLE + " (parkour VARCHAR(64) NOT NULL, uuid VARCHAR(36) NOT NULL, "
							+ "name VARCHAR(16) NOT NULL, millis BIGINT NOT NULL, PRIMARY KEY (parkour, uuid));");
				}
				try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT parkour, uuid, name, millis FROM " + TABLE + ";")) {
					while (rs.next()) {
						try {
							Record r = new Record(UUID.fromString(rs.getString(2)), rs.getString(3), rs.getLong(4));
							Record old = get(rs.getString(1), r.uuid);
							if (old == null || r.millis < old.millis) put(rs.getString(1), r);
						} catch (IllegalArgumentException ignored) {
							// not a UUID
						}
					}
				}
				for (String parkour : records.keySet()) sort(parkour);
				return null;
			}, null, 15));
		}
	}

	static Record get(String parkour, UUID player) {
		Map<UUID, Record> map = records.get(parkour);
		return map == null ? null : map.get(player);
	}

	static List<Record> top(String parkour) {
		List<Record> list = tops.get(parkour);
		return list == null ? Collections.emptyList() : list;
	}

	static int count(String parkour) {
		Map<UUID, Record> map = records.get(parkour);
		return map == null ? 0 : map.size();
	}

	private static void put(String parkour, Record r) {
		records.computeIfAbsent(parkour, p -> new ConcurrentHashMap<>()).put(r.uuid, r);
	}

	private static void sort(String parkour) {
		List<Record> list = new ArrayList<>(records.getOrDefault(parkour, Collections.emptyMap()).values());
		list.sort((a, b) -> Long.compare(a.millis, b.millis));
		tops.put(parkour, Collections.unmodifiableList(list));
	}

	/**
	 * A finished run: kept when it is the best time of the player. Returns the time it replaces (-1: none, 0: not better).
	 */
	static long submit(String parkour, UUID player, String name, long millis) {
		Record old = get(parkour, player);
		if (old != null && old.millis <= millis) {
			return 0;
		}
		Record r = new Record(player, name, millis);
		put(parkour, r);
		sort(parkour);
		saveLater(parkour, r);
		return old == null ? -1 : old.millis;
	}

	/**
	 * /hawn parkour reset &lt;parkour&gt; [player]: the records of a parkour, or of one player on it.
	 */
	static boolean reset(String parkour, UUID player) {
		Map<UUID, Record> map = records.get(parkour);
		if (map == null) return false;
		boolean removed = player == null ? !map.isEmpty() : map.containsKey(player);
		if (player == null) map.clear(); else map.remove(player);
		sort(parkour);
		Tasks.async(() -> {
			writeYaml();
			if (mysql()) {
				SQL.query(conn -> {
					try (PreparedStatement s = conn.prepareStatement(player == null ? "DELETE FROM " + TABLE + " WHERE parkour = ?;"
							: "DELETE FROM " + TABLE + " WHERE parkour = ? AND uuid = ?;")) {
						s.setString(1, parkour);
						if (player != null) s.setString(2, player.toString());
						s.executeUpdate();
					}
					return null;
				}, null, 15);
			}
		});
		return removed;
	}

	static void forget(String parkour) {
		reset(parkour, null);
		records.remove(parkour);
		tops.remove(parkour);
	}

	private static void saveLater(String parkour, Record r) {
		Tasks.async(() -> {
			writeYaml();
			if (mysql()) {
				SQL.query(conn -> {
					try (PreparedStatement s = conn.prepareStatement("INSERT INTO " + TABLE + " (parkour, uuid, name, millis) VALUES (?, ?, ?, ?) "
							+ "ON DUPLICATE KEY UPDATE name = VALUES(name), millis = LEAST(millis, VALUES(millis));")) {
						s.setString(1, parkour);
						s.setString(2, r.uuid.toString());
						s.setString(3, r.name);
						s.setLong(4, r.millis);
						s.executeUpdate();
					}
					return null;
				}, null, 15);
			}
		});
	}

	private static synchronized void writeYaml() {
		YamlConfiguration c = new YamlConfiguration();
		for (Map.Entry<String, Map<UUID, Record>> e : records.entrySet()) {
			for (Record r : e.getValue().values()) {
				c.set(e.getKey() + "." + r.uuid + ".Name", r.name);
				c.set(e.getKey() + "." + r.uuid + ".Time", r.millis);
			}
		}
		try {
			file().getParentFile().mkdirs();
			c.save(file());
		} catch (Exception e) {
			Main.getInstance().getLogger().warning("StockageInfo/Parkour-Records.yml could not be written: " + e);
		}
	}
}
