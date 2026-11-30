package fr.dianox.hawn.modules.portals;

import fr.dianox.hawn.utility.Debug;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import org.bukkit.Axis;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Orientable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerPortalEvent;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

/**
 * The blocks of nether portal that fill a portal (since 1.7, /hawn portal fill): they show where the portal is, are put
 * back when the game breaks them (no obsidian frame), and don't lead to the Nether.
 */
public final class PortalBlocks implements Listener {

	// A wall of 64 x 64 at most
	static final int MAX = 4096;

	enum Mode { FILL, CLEAR, REPAIR }

	private static Task repair;

	/**
	 * Twice a second, the empty blocks of the filled portals become portal again: the game breaks a nether portal
	 * without its frame when a block next to it changes, and no event of Bukkit can stop it.
	 */
	static void start() {
		if (repair == null) {
			repair = Tasks.timer(() -> {
				for (Portal p : Portals.all().values()) {
					if (p.filled && p.blocks() <= MAX) fill(p, Mode.REPAIR, n -> {});
				}
			}, 40L, 10L);
		}
	}

	/**
	 * Fills the empty blocks of the area with nether portal (CLEAR: takes the nether portal away; REPAIR: like FILL, only
	 * in the loaded chunks and without touching the portal blocks there), chunk by chunk on the thread that owns it.
	 * done gets the number of blocks changed, once every chunk is done.
	 */
	static void fill(Portal portal, Mode mode, IntConsumer done) {
		boolean clear = mode == Mode.CLEAR;
		World world = Bukkit.getWorld(portal.world);
		if (world == null) {
			done.accept(0);
			return;
		}
		// The portal faces the longest side: a wall along X, or along Z
		Axis axis = (portal.maxX - portal.minX) >= (portal.maxZ - portal.minZ) ? Axis.X : Axis.Z;
		AtomicInteger changed = new AtomicInteger();
		int cx1 = portal.minX >> 4, cx2 = portal.maxX >> 4, cz1 = portal.minZ >> 4, cz2 = portal.maxZ >> 4;
		AtomicInteger pending = new AtomicInteger((cx2 - cx1 + 1) * (cz2 - cz1 + 1));

		for (int cx = cx1; cx <= cx2; cx++) {
			for (int cz = cz1; cz <= cz2; cz++) {
				final int fx = cx, fz = cz;
				if (mode == Mode.REPAIR && !world.isChunkLoaded(fx, fz)) {
					if (pending.decrementAndGet() == 0) done.accept(changed.get());
					continue;
				}
				Tasks.sync(new Location(world, (fx << 4) + 8, portal.minY, (fz << 4) + 8), () -> {
					try {
						int x1 = Math.max(portal.minX, fx << 4), x2 = Math.min(portal.maxX, (fx << 4) + 15);
						int z1 = Math.max(portal.minZ, fz << 4), z2 = Math.min(portal.maxZ, (fz << 4) + 15);
						for (int x = x1; x <= x2; x++) {
							for (int y = portal.minY; y <= portal.maxY; y++) {
								for (int z = z1; z <= z2; z++) {
									Block b = world.getBlockAt(x, y, z);
									if (clear) {
										if (b.getType() == Material.NETHER_PORTAL) {
											b.setType(Material.AIR, false);
											changed.incrementAndGet();
										}
									} else if (b.getType().isAir() || (mode == Mode.FILL && b.getType() == Material.NETHER_PORTAL)) {
										BlockData data = Material.NETHER_PORTAL.createBlockData();
										if (data instanceof Orientable) {
											((Orientable) data).setAxis(axis);
										}
										// No physics: without its obsidian frame, the block would break at once
										b.setBlockData(data, false);
										changed.incrementAndGet();
									}
								}
							}
						}
					} catch (RuntimeException e) {
						Debug.hidden("Portal " + portal.name + ", fill", e);
					} finally {
						if (pending.decrementAndGet() == 0) {
							done.accept(changed.get());
						}
					}
				});
			}
		}
	}

	private static boolean inPortal(Location l) {
		for (Portal p : Portals.all().values()) {
			if (p.contains(l)) {
				return true;
			}
		}
		return false;
	}

	// The portal blocks of a portal don't lead to the Nether (the actions of the portal run instead)
	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onPortal(PlayerPortalEvent e) {
		if (!Portals.all().isEmpty() && inPortal(e.getFrom())) {
			e.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onEntityPortal(EntityPortalEvent e) {
		if (!Portals.all().isEmpty() && inPortal(e.getFrom())) {
			e.setCancelled(true);
		}
	}
}
