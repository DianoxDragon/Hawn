package fr.dianox.hawn.modules.portals;

import com.cryptomorin.xseries.particles.XParticle;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.Debug;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The portals of Portals/ (since 1.7): a player who walks into the area of a portal runs its actions, once per entry
 * and at most once every Cooldown-Seconds.
 */
public final class Portals implements Listener {

	private static volatile Map<String, Portal> portals = Collections.emptyMap();
	// player -> portal -> the time it can be used again
	private static final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();
	private static Task particles;

	public static Map<String, Portal> all() {
		return portals;
	}

	/**
	 * At startup and /hawn reload: every file of Portals/.
	 */
	public static synchronized void load() {
		Map<String, Portal> loaded = new LinkedHashMap<>();
		File[] files = Portal.folder().listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
		if (files != null) {
			Arrays.sort(files);
			for (File f : files) {
				try {
					Portal p = Portal.load(f);
					loaded.put(p.name, p);
				} catch (Exception e) {
					Debug.hidden("Portals/" + f.getName(), e);
				}
			}
		}
		portals = loaded;

		PortalBlocks.start();
		if (particles == null) {
			particles = Tasks.timer(() -> Tasks.forEachPlayer(Portals::showParticles), 40L, 10L);
		}
	}

	static void put(Portal p) {
		Map<String, Portal> copy = new LinkedHashMap<>(portals);
		copy.put(p.name, p);
		portals = copy;
	}

	static void remove(String name) {
		Map<String, Portal> copy = new LinkedHashMap<>(portals);
		copy.remove(name);
		portals = copy;
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onMove(PlayerMoveEvent e) {
		Location to = e.getTo();
		if (to == null || portals.isEmpty() || sameBlock(e.getFrom(), to)) {
			return;
		}
		enter(e.getPlayer(), e.getFrom(), to);
	}

	// A teleport into a portal (a warp, an ender pearl) uses it too
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onTeleport(PlayerTeleportEvent e) {
		if (e.getTo() == null || portals.isEmpty()) {
			return;
		}
		enter(e.getPlayer(), e.getFrom(), e.getTo());
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		cooldowns.remove(e.getPlayer().getUniqueId());
		Task outline = outlines.remove(e.getPlayer().getUniqueId());
		if (outline != null) Tasks.cancel(outline);
		PortalCommand.forget(e.getPlayer().getUniqueId());
	}

	private static boolean sameBlock(Location a, Location b) {
		return a.getBlockX() == b.getBlockX() && a.getBlockY() == b.getBlockY() && a.getBlockZ() == b.getBlockZ()
				&& a.getWorld() == b.getWorld();
	}

	private static void enter(Player p, Location from, Location to) {
		for (Portal portal : portals.values()) {
			if (!portal.enabled || !portal.contains(to) || portal.contains(from)) {
				continue;
			}
			if (!portal.permission.isEmpty() && !p.hasPermission(portal.permission)) {
				continue;
			}

			Map<String, Long> mine = cooldowns.computeIfAbsent(p.getUniqueId(), u -> new ConcurrentHashMap<>());
			long now = System.currentTimeMillis();
			Long until = mine.get(portal.name);
			if (until != null && now < until) {
				continue;
			}
			mine.put(portal.name, now + portal.cooldown * 1000L);

			// After the move: a [warp] or a [bungee] in the actions is not undone by the move itself
			Tasks.next(p, () -> {
				if (!p.isOnline()) return;
				for (String action : portal.actions) {
					ConfigEventUtils.ExecuteEvent(p, action, "none", "Portals", false);
				}
			});
		}
	}

	// A few particles in each portal near the player, sent to them only
	private static void showParticles(Player p) {
		Location at = p.getLocation();
		for (Portal portal : portals.values()) {
			if (!portal.enabled || portal.particle.isEmpty() || at.getWorld() == null || !at.getWorld().getName().equals(portal.world)) {
				continue;
			}
			double cx = (portal.minX + portal.maxX + 1) / 2.0, cy = (portal.minY + portal.maxY + 1) / 2.0, cz = (portal.minZ + portal.maxZ + 1) / 2.0;
			if ((at.getX() - cx) * (at.getX() - cx) + (at.getY() - cy) * (at.getY() - cy) + (at.getZ() - cz) * (at.getZ() - cz) > 48 * 48) {
				continue;
			}
			Particle particle = particle(portal.particle);
			if (particle == null) {
				continue;
			}
			ThreadLocalRandom r = ThreadLocalRandom.current();
			int count = (int) Math.min(12, Math.max(3, portal.blocks() / 4));
			try {
				for (int i = 0; i < count; i++) {
					p.spawnParticle(particle, portal.minX + r.nextDouble() * (portal.maxX - portal.minX + 1),
							portal.minY + r.nextDouble() * (portal.maxY - portal.minY + 1),
							portal.minZ + r.nextDouble() * (portal.maxZ - portal.minZ + 1), 1, 0, 0, 0, 0);
				}
			} catch (RuntimeException e) {
				// A particle that needs data (DUST...): not shown
				Debug.hidden("Portal " + portal.name + ", Particles", e);
			}
		}
	}

	// The outline shown to an admin, by player: a new one replaces the old one
	private static final Map<UUID, Task> outlines = new ConcurrentHashMap<>();

	/**
	 * The edges of an area in particles, to this admin only, for 6 seconds (after pos1/pos2, create and info).
	 */
	static void outline(Player p, int x1, int y1, int z1, int x2, int y2, int z2) {
		Particle particle = particle("HAPPY_VILLAGER");
		if (particle == null) particle = particle("VILLAGER_HAPPY");
		if (particle == null) return;
		final Particle shown = particle;
		double ax = Math.min(x1, x2), ay = Math.min(y1, y2), az = Math.min(z1, z2);
		double bx = Math.max(x1, x2) + 1, by = Math.max(y1, y2) + 1, bz = Math.max(z1, z2) + 1;
		// At most about 600 particles each time, whatever the size of the area
		double length = 4 * ((bx - ax) + (by - ay) + (bz - az));
		double step = Math.max(0.5, length / 600);
		String world = p.getWorld().getName();

		Task old = outlines.remove(p.getUniqueId());
		if (old != null) Tasks.cancel(old);
		final int[] runs = {0};
		final Task[] self = new Task[1];
		self[0] = Tasks.timer(p, () -> {
			if (!p.isOnline() || ++runs[0] > 12 || !p.getWorld().getName().equals(world)) {
				if (self[0] != null) {
					Tasks.cancel(self[0]);
					outlines.remove(p.getUniqueId(), self[0]);
				}
				return;
			}
			try {
				for (double[] e : new double[][] {
						{ax, ay, az, bx, ay, az}, {ax, by, az, bx, by, az}, {ax, ay, bz, bx, ay, bz}, {ax, by, bz, bx, by, bz},
						{ax, ay, az, ax, by, az}, {bx, ay, az, bx, by, az}, {ax, ay, bz, ax, by, bz}, {bx, ay, bz, bx, by, bz},
						{ax, ay, az, ax, ay, bz}, {bx, ay, az, bx, ay, bz}, {ax, by, az, ax, by, bz}, {bx, by, az, bx, by, bz}}) {
					double len = Math.abs(e[3] - e[0]) + Math.abs(e[4] - e[1]) + Math.abs(e[5] - e[2]);
					for (double d = 0; d <= len + 0.001; d += step) {
						double t = len == 0 ? 0 : d / len;
						p.spawnParticle(shown, e[0] + (e[3] - e[0]) * t, e[1] + (e[4] - e[1]) * t, e[2] + (e[5] - e[2]) * t, 1, 0, 0, 0, 0);
					}
				}
			} catch (RuntimeException ex) {
				Debug.hidden("Portal outline", ex);
				Tasks.cancel(self[0]);
			}
		}, 1L, 10L);
		outlines.put(p.getUniqueId(), self[0]);
	}

	private static final Map<String, Particle> particleCache = new ConcurrentHashMap<>();

	private static Particle particle(String name) {
		return particleCache.computeIfAbsent(name.toUpperCase(Locale.ROOT), n -> {
			try {
				return XParticle.of(n).map(XParticle::get).orElse(null);
			} catch (Throwable t) {
				return null;
			}
		});
	}
}
