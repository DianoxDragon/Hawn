package fr.dianox.hawn.modules.fun;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /sit and sitting on stairs and slabs with a right click, empty hand (since 1.7.1). The seat is an invisible marker
 * armor stand, never saved with the world, removed as soon as the player stands up (sneak), leaves or the seat is broken.
 */
public final class Seats implements Listener {

	public static final String TAG = "hawn_seat";

	private static final class Seat {
		final ArmorStand stand;
		final String block;      // the stair or slab, null for /sit
		final Block seatBlock;
		final Location back;     // where the player stands up
		volatile Task task;

		Seat(ArmorStand stand, String block, Block seatBlock, Location back) {
			this.stand = stand;
			this.block = block;
			this.seatBlock = seatBlock;
			this.back = back;
		}
	}

	private static final Map<UUID, Seat> seats = new ConcurrentHashMap<>();
	private static final Set<String> taken = ConcurrentHashMap.newKeySet();
	// Getting on a seat: not a mount that Block-Mount of PlayerEvents.yml stops
	private static final Set<UUID> mounting = ConcurrentHashMap.newKeySet();

	public static boolean isMounting(Player p) {
		return mounting.contains(p.getUniqueId());
	}

	public static boolean sitting(Player p) {
		return seats.containsKey(p.getUniqueId());
	}

	/**
	 * /sit: where the player stands, when they are on the ground.
	 */
	@SuppressWarnings("deprecation")
	public static boolean sitHere(Player p) {
		if (!canSit(p) || !p.isOnGround()) {
			return false;
		}
		Location feet = p.getLocation();
		return sit(p, feet.clone(), null, null, feet.clone());
	}

	/**
	 * The top of a stair or a slab of the bottom half, with room above it.
	 */
	public static boolean sitOn(Player p, Block b) {
		if (!canSit(p) || !seat(b)) {
			return false;
		}
		String key = key(b);
		if (taken.contains(key)) {
			return false;
		}

		Location top = b.getLocation().add(0.5, 0.5, 0.5);
		BlockData data = b.getBlockData();
		if (data instanceof Stairs) {
			// Facing: the side of the high step. The player sits with their back to it
			top.setYaw(yaw(((Stairs) data).getFacing().getOppositeFace()));
		} else {
			top.setYaw(p.getLocation().getYaw());
		}
		Location back = top.clone();
		back.setYaw(p.getLocation().getYaw());
		back.setPitch(p.getLocation().getPitch());
		return sit(p, top, b, key, back);
	}

	public static boolean seat(Block b) {
		BlockData data = b.getBlockData();
		boolean bottom = (data instanceof Stairs && ((Stairs) data).getHalf() == Bisected.Half.BOTTOM)
				|| (data instanceof Slab && ((Slab) data).getType() == Slab.Type.BOTTOM);
		return bottom && b.getRelative(BlockFace.UP).isPassable();
	}

	private static boolean canSit(Player p) {
		return !sitting(p) && p.getVehicle() == null && p.getGameMode() != GameMode.SPECTATOR && !p.isFlying()
				&& !p.isGliding() && !p.isSleeping() && !p.isSwimming() && !p.isDead();
	}

	// The seat surface at y: where the armor stand goes so that the seated player is at the height of a chair
	private static boolean sit(Player p, Location surface, Block block, String key, Location back) {
		Location at = surface.clone();
		at.setPitch(0);
		// The player sits 0.3 below the surface. The game puts a passenger 0.35 below a marker armor stand before 1.20.5,
		// 0.6 below since
		boolean attachments = Main.getInstance().getVersionUtils().isAtLeast(1, 20, 5);
		at.add(0, (attachments ? 0.3 : 0.05) + LobbyFunCommandConfig.getConfig().getDouble("Sit.Height-Offset", 0.0), 0);

		ArmorStand stand;
		try {
			stand = at.getWorld().spawn(at, ArmorStand.class);
		} catch (RuntimeException e) {
			return false;
		}
		stand.setVisible(false);
		stand.setGravity(false);
		stand.setMarker(true);
		stand.setSmall(true);
		stand.setInvulnerable(true);
		stand.setSilent(true);
		stand.setBasePlate(false);
		stand.setCollidable(false);
		stand.setPersistent(false);
		stand.addScoreboardTag(TAG);

		// A protection or another plugin stopped it
		boolean on;
		mounting.add(p.getUniqueId());
		try {
			on = stand.isValid() && stand.addPassenger(p);
		} finally {
			mounting.remove(p.getUniqueId());
		}
		if (!on) {
			stand.remove();
			return false;
		}

		Seat seat = new Seat(stand, key, block, back);
		seats.put(p.getUniqueId(), seat);
		if (key != null) {
			taken.add(key);
		}
		seat.task = Tasks.timer(stand, () -> check(p, seat), 5L, 5L);
		Fun.say(p, "Sit.Sitting");
		return true;
	}

	// Stood up (sneak), died, teleported, the stair broken or replaced...: the seat goes away
	private static void check(Player p, Seat seat) {
		boolean blockGone = seat.seatBlock != null && !seat(seat.seatBlock);
		if (!blockGone && seat.stand.isValid() && p.isOnline() && seat.stand.getPassengers().contains(p)) {
			return;
		}
		if (blockGone) {
			seat.stand.removePassenger(p);
			remove(p.getUniqueId(), seat);
			return;
		}
		boolean stoodUp = p.isOnline() && !p.isDead() && p.getVehicle() == null
				&& p.getWorld().equals(seat.back.getWorld()) && p.getLocation().distanceSquared(seat.back) < 4;
		remove(p.getUniqueId(), seat);
		if (stoodUp) {
			// On the seat, not next to it where the game puts them
			Location back = seat.back.clone();
			back.setYaw(p.getLocation().getYaw());
			back.setPitch(p.getLocation().getPitch());
			Tasks.teleport(p, back);
		}
	}

	private static void remove(UUID id, Seat seat) {
		seats.remove(id, seat);
		if (seat.block != null) {
			taken.remove(seat.block);
		}
		if (seat.task != null) {
			Tasks.cancel(seat.task);
		}
		Tasks.sync(seat.stand, () -> {
			seat.stand.eject();
			seat.stand.remove();
		});
	}

	/**
	 * /sit again: the player stands up.
	 */
	public static void standUp(Player p) {
		Seat seat = seats.get(p.getUniqueId());
		if (seat != null) {
			seat.stand.removePassenger(p);
			check(p, seat);
		}
	}

	/**
	 * Reload and stop: every seat removed.
	 */
	public static void standAll() {
		for (Map.Entry<UUID, Seat> e : seats.entrySet()) {
			Seat seat = e.getValue();
			if (seat.task != null) Tasks.cancel(seat.task);
			try {
				seat.stand.eject();
				seat.stand.remove();
			} catch (RuntimeException ignored) {
				// Folia at the stop: the seats are not saved anyway
			}
		}
		seats.clear();
		taken.clear();
	}

	private static String key(Block b) {
		return b.getWorld().getName() + ":" + b.getX() + ":" + b.getY() + ":" + b.getZ();
	}

	private static float yaw(BlockFace face) {
		switch (face) {
			case NORTH: return 180f;
			case EAST: return -90f;
			case WEST: return 90f;
			default: return 0f;
		}
	}

	/* ------------------------------------------------------------------ events */

	@EventHandler(priority = EventPriority.HIGH)
	public void onClick(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getHand() != EquipmentSlot.HAND || e.getClickedBlock() == null) {
			return;
		}
		Player p = e.getPlayer();
		if (p.isSneaking() || p.getInventory().getItemInMainHand().getType() != Material.AIR) {
			return;
		}
		org.bukkit.configuration.file.YamlConfiguration c = LobbyFunCommandConfig.getConfig();
		if (!c.getBoolean("Sit.Stairs-And-Slabs.Enable", true)) {
			return;
		}
		if (!c.getBoolean("Sit.Stairs-And-Slabs.All-Worlds", true)
				&& !c.getStringList("Sit.Stairs-And-Slabs.Worlds").contains(p.getWorld().getName())) {
			return;
		}
		if (c.getBoolean("Sit.Stairs-And-Slabs.Use-Permission", true) && !p.hasPermission("hawn.fun.sit")) {
			return;
		}
		Block b = e.getClickedBlock();
		if (!seat(b) || p.getLocation().distanceSquared(b.getLocation().add(0.5, 0.5, 0.5)) > 9) {
			return;
		}
		if (sitOn(p, b)) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		Seat seat = seats.get(e.getPlayer().getUniqueId());
		if (seat != null) {
			remove(e.getPlayer().getUniqueId(), seat);
		}
	}
}
