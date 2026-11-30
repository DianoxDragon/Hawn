package fr.dianox.hawn.modules.parkour;

import fr.dianox.hawn.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A parkour of Parkours/&lt;name&gt;.yml (since 1.7): a start, checkpoints in order and an end, each a block (a pressure
 * plate is the usual choice) that the player walks on.
 */
final class Parkour {

	final String name;
	final File file;

	boolean enabled = true;
	String world;
	int[] start;
	int[] end;
	final List<int[]> checkpoints = new ArrayList<>();
	int fallDistance = 8;
	String permission = "";
	List<String> finishActions = new ArrayList<>();
	List<String> recordActions = new ArrayList<>();
	boolean items = true;
	int checkpointSlot = 3;
	int quitSlot = 5;

	Parkour(String name, File file) {
		this.name = name;
		this.file = file;
	}

	static File folder() {
		return new File(Main.getInstance().getDataFolder(), "Parkours");
	}

	static Parkour load(File file) throws Exception {
		YamlConfiguration c = new YamlConfiguration();
		c.load(file);
		Parkour p = new Parkour(file.getName().substring(0, file.getName().length() - 4).toLowerCase(Locale.ROOT), file);
		p.enabled = c.getBoolean("Enable", true);
		p.world = c.getString("World", "world");
		p.start = point(c.getString("Start"));
		p.end = point(c.getString("End"));
		for (String s : c.getStringList("Checkpoints")) {
			int[] point = point(s);
			if (point != null) p.checkpoints.add(point);
		}
		p.fallDistance = Math.max(1, c.getInt("Fall-Distance", 8));
		p.permission = c.getString("Permission", "");
		p.finishActions = new ArrayList<>(c.getStringList("Finish-Actions"));
		p.recordActions = new ArrayList<>(c.getStringList("Record-Actions"));
		p.items = c.getBoolean("Items.Enable", true);
		p.checkpointSlot = Math.max(0, Math.min(8, c.getInt("Items.Checkpoint-Slot", 3)));
		p.quitSlot = Math.max(0, Math.min(8, c.getInt("Items.Quit-Slot", 5)));
		return p;
	}

	// "x y z"
	static int[] point(String s) {
		if (s == null) return null;
		String[] parts = s.trim().split("[ ,;]+");
		if (parts.length != 3) return null;
		try {
			return new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])};
		} catch (NumberFormatException e) {
			return null;
		}
	}

	static String text(int[] point) {
		return point == null ? null : point[0] + " " + point[1] + " " + point[2];
	}

	static int[] of(Block b) {
		return new int[] {b.getX(), b.getY(), b.getZ()};
	}

	static boolean same(int[] point, Block b) {
		return point != null && point[0] == b.getX() && point[1] == b.getY() && point[2] == b.getZ();
	}

	boolean ready() {
		return enabled && start != null && end != null && world != null;
	}

	World bukkitWorld() {
		return Bukkit.getWorld(world);
	}

	/**
	 * Where a player goes back to: the middle of the block, looking where they looked.
	 */
	Location location(int[] point, Location look) {
		World w = bukkitWorld();
		if (w == null || point == null) return null;
		return new Location(w, point[0] + 0.5, point[1], point[2] + 0.5, look.getYaw(), look.getPitch());
	}

	void save() throws IOException {
		YamlConfiguration c = file.exists() ? YamlConfiguration.loadConfiguration(file) : new YamlConfiguration();
		if (!file.exists()) {
			c.options().header("A parkour of Hawn (since 1.7): /hawn parkour, or edit this file then /hawn reload.\n"
					+ "Start, Checkpoints (in order) and End: the blocks the player walks on (\"x y z\"), a pressure plate is the usual choice.\n"
					+ "Fall-Distance: blocks under the last checkpoint before the player goes back to it.\n"
					+ "Finish-Actions: run at the end (actions, %time% is the time). Record-Actions: also run for a new best time.\n"
					+ "Items: the items given during the run (back to the checkpoint, leave). Permission: empty for everyone.\n"
					+ "Documentation: https://hawn.gitbook.io/hawn/features/parkour");
			c.set("Enable", enabled);
			c.set("Fall-Distance", fallDistance);
			c.set("Permission", permission);
			c.set("Finish-Actions", finishActions);
			c.set("Record-Actions", recordActions);
			c.set("Items.Enable", items);
			c.set("Items.Checkpoint-Slot", checkpointSlot);
			c.set("Items.Quit-Slot", quitSlot);
		}
		c.set("World", world);
		c.set("Start", text(start));
		c.set("End", text(end));
		List<String> points = new ArrayList<>();
		for (int[] point : checkpoints) points.add(text(point));
		c.set("Checkpoints", points);
		c.save(file);
	}
}
