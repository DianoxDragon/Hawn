package fr.dianox.hawn.modules.portals;

import fr.dianox.hawn.Main;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A portal of Portals/&lt;name&gt;.yml (since 1.7): a box of blocks that runs actions when a player walks in it.
 */
final class Portal {

	final String name;
	final File file;

	String world;
	int minX, minY, minZ, maxX, maxY, maxZ;
	List<String> actions = new ArrayList<>();
	int cooldown = 3;
	String permission = "";
	String particle = "";
	boolean enabled = true;
	// Kept filled with nether portal (/hawn portal fill): an empty block of the area becomes portal again
	volatile boolean filled;

	Portal(String name, File file) {
		this.name = name;
		this.file = file;
	}

	static File folder() {
		return new File(Main.getInstance().getDataFolder(), "Portals");
	}

	static Portal load(File file) throws Exception {
		YamlConfiguration c = new YamlConfiguration();
		c.load(file);
		Portal p = new Portal(file.getName().substring(0, file.getName().length() - 4).toLowerCase(Locale.ROOT), file);
		p.enabled = c.getBoolean("Enable", true);
		p.world = c.getString("Area.World", "world");
		p.set(c.getInt("Area.From.X"), c.getInt("Area.From.Y"), c.getInt("Area.From.Z"),
				c.getInt("Area.To.X"), c.getInt("Area.To.Y"), c.getInt("Area.To.Z"));
		p.actions = new ArrayList<>(c.getStringList("Actions"));
		p.cooldown = Math.max(0, c.getInt("Cooldown-Seconds", 3));
		p.permission = c.getString("Permission", "");
		p.particle = c.getString("Particles", "");
		p.filled = c.getBoolean("Filled", false);
		return p;
	}

	void set(int x1, int y1, int z1, int x2, int y2, int z2) {
		minX = Math.min(x1, x2);
		minY = Math.min(y1, y2);
		minZ = Math.min(z1, z2);
		maxX = Math.max(x1, x2);
		maxY = Math.max(y1, y2);
		maxZ = Math.max(z1, z2);
	}

	boolean contains(Location l) {
		if (l.getWorld() == null || !l.getWorld().getName().equals(world)) {
			return false;
		}
		int x = l.getBlockX(), y = l.getBlockY(), z = l.getBlockZ();
		return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
	}

	long blocks() {
		return (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
	}

	/**
	 * Writes the area and the actions (the other options of the file are kept).
	 */
	void save() throws IOException {
		YamlConfiguration c = file.exists() ? YamlConfiguration.loadConfiguration(file) : new YamlConfiguration();
		if (!file.exists()) {
			c.options().header("A portal of Hawn (since 1.7): /hawn portal, or edit this file then /hawn reload.\n"
					+ "Actions: run when a player walks in the area (see the wiki page Actions): [bungee]: <server>, [warp]: <warp>,\n"
					+ "[menu]: <menu>, [command-player]: <command>... Cooldown-Seconds: before the same player can use it again.\n"
					+ "Permission: only the players with it (empty: everyone). Particles: a particle shown in the area (empty: none),\n"
					+ "e.g. PORTAL, END_ROD, HAPPY_VILLAGER, FLAME. Filled: kept filled with nether portal (/hawn portal fill and clear).\n"
					+ "Documentation: https://hawn.gitbook.io/hawn/features/portals");
			c.set("Enable", enabled);
			c.set("Cooldown-Seconds", cooldown);
			c.set("Permission", permission);
			c.set("Particles", particle);
		}
		c.set("Area.World", world);
		c.set("Area.From.X", minX);
		c.set("Area.From.Y", minY);
		c.set("Area.From.Z", minZ);
		c.set("Area.To.X", maxX);
		c.set("Area.To.Y", maxY);
		c.set("Area.To.Z", maxZ);
		c.set("Actions", actions);
		c.set("Filled", filled);
		c.save(file);
	}
}
