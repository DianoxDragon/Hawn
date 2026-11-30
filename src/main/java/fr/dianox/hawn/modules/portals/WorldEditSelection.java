package fr.dianox.hawn.modules.portals;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * The selection of the WorldEdit wand of a player (since 1.7). Only loaded when WorldEdit (or FastAsyncWorldEdit) is
 * there: the other classes ask through {@link #of(Player)}.
 */
final class WorldEditSelection {

	private WorldEditSelection() {}

	/**
	 * The two corners of the selection, null without WorldEdit or without a whole selection in the world of the player.
	 */
	static Location[] of(Player p) {
		Plugin plugin = Bukkit.getPluginManager().getPlugin("WorldEdit");
		if (plugin == null || !plugin.isEnabled()) {
			plugin = Bukkit.getPluginManager().getPlugin("FastAsyncWorldEdit");
		}
		if (plugin == null || !plugin.isEnabled()) {
			return null;
		}
		try {
			return read((WorldEditPlugin) plugin, p);
		} catch (Throwable t) {
			return null;
		}
	}

	private static Location[] read(WorldEditPlugin worldEdit, Player p) throws IncompleteRegionException {
		LocalSession session = worldEdit.getSession(p);
		Region region = session.getSelection(BukkitAdapter.adapt(p.getWorld()));
		BlockVector3 min = region.getMinimumPoint();
		BlockVector3 max = region.getMaximumPoint();
		return new Location[] {
			new Location(p.getWorld(), min.getBlockX(), min.getBlockY(), min.getBlockZ()),
			new Location(p.getWorld(), max.getBlockX(), max.getBlockY(), max.getBlockZ())
		};
	}
}
