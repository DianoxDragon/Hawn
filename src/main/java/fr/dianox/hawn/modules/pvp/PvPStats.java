package fr.dianox.hawn.modules.pvp;

import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The kills and the deaths of the PvP mode (since 1.8.0): the file of the player, and the table player_pvp with MySQL.
 */
final class PvPStats {

	static final String TABLE = "player_pvp";

	// Kills without dying, until the player leaves the server
	private static final Map<UUID, Integer> streaks = new ConcurrentHashMap<>();

	private PvPStats() {}

	static int kills(Player p) {
		return ConfigPlayerGet.getFile(p.getUniqueId().toString()).getInt(TABLE + ".Kills");
	}

	static int deaths(Player p) {
		return ConfigPlayerGet.getFile(p.getUniqueId().toString()).getInt(TABLE + ".Deaths");
	}

	static int streak(Player p) {
		return streaks.getOrDefault(p.getUniqueId(), 0);
	}

	// Kills for one death: "2.5"; never killed yet: the kills
	static String ratio(Player p) {
		return String.format(Locale.ROOT, "%.2f", kills(p) / (double) Math.max(1, deaths(p)));
	}

	static void kill(Player p) {
		streaks.merge(p.getUniqueId(), 1, Integer::sum);
		save(p, kills(p) + 1, deaths(p));
	}

	static void death(Player p) {
		streaks.remove(p.getUniqueId());
		save(p, kills(p), deaths(p) + 1);
	}

	static void forget(Player p) {
		streaks.remove(p.getUniqueId());
	}

	private static void save(Player p, int kills, int deaths) {
		PlayerOptionSQLClass.saveRow(p, TABLE, "Kills INT, Deaths INT", "Kills", kills, "Deaths", deaths);
	}
}
