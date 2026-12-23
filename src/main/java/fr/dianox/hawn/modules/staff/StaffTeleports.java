package fr.dianox.hawn.modules.staff;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.command.commands.VanishCommand;
import fr.dianox.hawn.event.OnCommandEvent;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.StaffToolsConfig;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The teleports of the staff (since 1.8.0): /tp, /tphere, /tpall, /tppos and /back.
 */
public final class StaffTeleports implements Listener {

	private static final String BACK = "hawn.command.back";

	// Without the World itself: a place kept here must not hold a world that was unloaded
	private static final class Place {
		final String world;
		final double x, y, z;
		final float yaw, pitch;

		Place(Location l) {
			world = l.getWorld().getName();
			x = l.getX();
			y = l.getY();
			z = l.getZ();
			yaw = l.getYaw();
			pitch = l.getPitch();
		}
	}

	private static final Map<UUID, Place> before = new ConcurrentHashMap<>();

	/* ------------------------------------------------------------------ the teleport */

	/**
	 * Who the sender can name: connected, and not vanished for them (the same answer as for a player who is away).
	 */
	public static Player target(CommandSender sender, String name) {
		Player p = Bukkit.getPlayerExact(name);
		if (p != null && p != sender && sender instanceof Player && VanishCommand.player_list_vanish.contains(p)
				&& !VanishCommand.seesVanished((Player) sender)) {
			return null;
		}
		return p;
	}

	/**
	 * A player sent to another one. The place is read on the thread of the second one (Folia).
	 */
	public static void toPlayer(CommandSender staff, Player who, Player to, Runnable done) {
		Tasks.sync(to, () -> {
			Location place = to.getLocation();
			toPlace(staff, who, place, done);
		});
	}

	public static void toPlace(CommandSender staff, Player who, Location place, Runnable done) {
		Tasks.sync(who, () -> {
			// Off what they ride first
			if (who.isInsideVehicle()) who.leaveVehicle();
			who.setFallDistance(0);
			Tasks.teleportAsync(who, place).whenComplete((ok, error) -> {
				if (error != null || ok == null || !ok) {
					if (staff != null) MessageUtils.say(staff, "Staff-Tools.Tp.Refused", "%who%", who.getName());
					return;
				}
				if (done != null) done.run();
				if (staff != null && staff != who && StaffToolsConfig.getConfig().getBoolean("Teleport.Tell-The-Player")) {
					MessageUtils.say(who, "Staff-Tools.Tp.Told", "%staff%", staff instanceof Player ? staff.getName() : "Console");
				}
			});
		});
	}

	/* ------------------------------------------------------------------ /back */

	/**
	 * Where the player is becomes the place of /back. Only for who can use it.
	 */
	public static void remember(Player p, Location from) {
		if (from != null && from.getWorld() != null && p.hasPermission(BACK)) before.put(p.getUniqueId(), new Place(from));
	}

	/**
	 * @return false when there is no place to go back to
	 */
	public static boolean back(Player p) {
		Place b = before.get(p.getUniqueId());
		World w = b == null ? null : Bukkit.getWorld(b.world);
		if (w == null) return false;
		toPlace(p, p, new Location(w, b.x, b.y, b.z, b.yaw, b.pitch), () -> MessageUtils.say(p, "Staff-Tools.Back.Done"));
		return true;
	}

	// Folia doesn't fire it: there, Tasks.teleportAsync remembers the place
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onTeleport(PlayerTeleportEvent e) {
		if (e.getCause() != PlayerTeleportEvent.TeleportCause.PLUGIN && e.getCause() != PlayerTeleportEvent.TeleportCause.COMMAND) return;
		Location to = e.getTo();
		// The small corrections of a plugin are not a teleport
		if (to == null || to.getWorld() == e.getFrom().getWorld() && to.distanceSquared(e.getFrom()) < 4) return;
		remember(e.getPlayer(), e.getFrom());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onDeath(PlayerDeathEvent e) {
		if (StaffToolsConfig.getConfig().getBoolean("Back.After-A-Death")) remember(e.getEntity(), e.getEntity().getLocation());
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		before.remove(e.getPlayer().getUniqueId());
	}

	/* ------------------------------------------------------------------ /tp */

	/**
	 * /tp is a command of the game, used by the command blocks, the functions and the console: it stays there. Only
	 * "/tp player" and "/tp player player" typed by the staff of Hawn are taken; the rest (coordinates, @a...) goes to the
	 * game, and everything when another plugin has its own /tp.
	 */
	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onTp(PlayerCommandPreprocessEvent e) {
		String[] words = e.getMessage().trim().split("\\s+");
		if (!words[0].equalsIgnoreCase("/tp") || words.length < 2 || words.length > 3) return;
		for (int i = 1; i < words.length; i++) {
			// A name (Floodgate puts a dot before the ones of Bedrock), not a selector nor a place
			if (!words[i].matches("[.*]?\\w{1,32}") || words.length == 2 && words[i].matches("-?\\d+")) return;
		}
		Player p = e.getPlayer();
		if (!p.hasPermission("hawn.command.tp") || !StaffToolsConfig.getConfig().getBoolean("Tp.Enable")
				|| StaffToolsConfig.getConfig().getBoolean("Tp.DISABLE_THE_COMMAND_COMPLETELY") || !gameHasTp()
				// Blocked for this player (Events/OnCommands.yml): told by the command blocker
				|| OnCommandEvent.isBlocked(p, e.getMessage())) {
			return;
		}
		e.setCancelled(true);
		tp(p, Arrays.copyOfRange(words, 1, words.length));
	}

	private static boolean gameHasTp() {
		try {
			CommandMap map = (CommandMap) Bukkit.getServer().getClass().getMethod("getCommandMap").invoke(Bukkit.getServer());
			Command tp = map.getCommand("tp");
			return tp == null || tp.getClass().getName().contains("VanillaCommandWrapper");
		} catch (ReflectiveOperationException | ClassCastException ex) {
			Main.getInstance().getLogger().fine("/tp: " + ex);
			return false;
		}
	}

	private static void tp(Player staff, String[] names) {
		if (names.length == 2 && !staff.hasPermission("hawn.command.tp.others")) {
			MessageUtils.MessageNoPermission(staff, "hawn.command.tp.others");
			return;
		}
		Player who = names.length == 2 ? target(staff, names[0]) : staff;
		Player to = target(staff, names[names.length - 1]);
		if (who == null || to == null) {
			MessageUtils.say(staff, "Error.No-Players");
			return;
		}
		toPlayer(staff, who, to, () -> MessageUtils.say(staff, who == staff ? "Staff-Tools.Tp.Done" : "Staff-Tools.Tp.Other",
				"%who%", who.getName(), "%target%", to.getName()));
	}
}
