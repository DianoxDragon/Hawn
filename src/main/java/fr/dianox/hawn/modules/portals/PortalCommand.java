package fr.dianox.hawn.modules.portals;

import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMAdmin;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /hawn portal (since 1.7): pos1, pos2, create, delete, list, info, addaction, removeaction, fill, clear, enable, disable.
 */
public final class PortalCommand {

	private PortalCommand() {}

	private static final List<String> SUBS = Arrays.asList("pos1", "pos2", "create", "delete", "list", "info", "addaction", "removeaction", "fill", "clear", "enable", "disable");
	// The corners set with pos1 and pos2, by player
	private static final Map<UUID, Location[]> corners = new ConcurrentHashMap<>();

	public static void run(CommandSender sender, String[] args) {
		String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";

		if (sub.equals("list")) {
			if (Portals.all().isEmpty()) {
				say(sender, "Portals.None");
			} else {
				List<String> names = new ArrayList<>(Portals.all().keySet());
				java.util.Collections.sort(names);
				say(sender, "Portals.List", String.join("&7, &e", names));
			}
			return;
		}

		if (sub.equals("pos1") || sub.equals("pos2")) {
			if (!(sender instanceof Player)) {
				say(sender, "Portals.Usage");
				return;
			}
			Player p = (Player) sender;
			Location here = p.getLocation().getBlock().getLocation();
			Location[] c = corners.computeIfAbsent(p.getUniqueId(), u -> new Location[2]);
			c[sub.equals("pos1") ? 0 : 1] = here;
			say(sender, "Portals.Pos-Set", sub.substring(3), here.getBlockX() + " " + here.getBlockY() + " " + here.getBlockZ());
			// Both corners in this world: the area is outlined
			if (c[0] != null && c[1] != null && c[0].getWorld() == c[1].getWorld() && c[0].getWorld() == p.getWorld()) {
				Portals.outline(p, c[0].getBlockX(), c[0].getBlockY(), c[0].getBlockZ(), c[1].getBlockX(), c[1].getBlockY(), c[1].getBlockZ());
			}
			return;
		}

		if (!SUBS.contains(sub) || args.length < 3) {
			say(sender, "Portals.Usage");
			return;
		}

		String name = args[2].toLowerCase(Locale.ROOT);
		Portal portal = Portals.all().get(name);

		if (sub.equals("create")) {
			if (!(sender instanceof Player)) {
				say(sender, "Portals.Usage");
				return;
			}
			if (!name.matches("[a-z0-9_-]+")) {
				say(sender, "Portals.Bad-Name");
				return;
			}
			File file = new File(Portal.folder(), name + ".yml");
			if (portal != null || file.exists()) {
				say(sender, "Portals.Exists", name);
				return;
			}
			Player p = (Player) sender;
			Location[] area = selection(p);
			if (area == null) {
				say(sender, "Portals.No-Selection");
				return;
			}
			if (area[0].getWorld() != area[1].getWorld()) {
				say(sender, "Portals.Different-Worlds");
				return;
			}
			portal = new Portal(name, file);
			portal.world = area[0].getWorld().getName();
			portal.set(area[0].getBlockX(), area[0].getBlockY(), area[0].getBlockZ(), area[1].getBlockX(), area[1].getBlockY(), area[1].getBlockZ());
			portal.actions.add(args.length > 3 ? join(args, 3) : "[send-actionbar]: &e" + name);
			// Seen by the players by default (Particles: empty in the file for none)
			portal.particle = "PORTAL";
			if (save(sender, portal)) {
				Portals.put(portal);
				corners.remove(p.getUniqueId());
				say(sender, "Portals.Created", name, String.valueOf(portal.blocks()));
				if (portal.world.equals(p.getWorld().getName())) {
					Portals.outline(p, portal.minX, portal.minY, portal.minZ, portal.maxX, portal.maxY, portal.maxZ);
				}
			}
			return;
		}

		if (portal == null) {
			say(sender, "Portals.Not-Found", name);
			return;
		}

		switch (sub) {
			case "delete":
				// Its portal blocks first: without the portal, nothing keeps them from leading to the Nether
				portal.filled = false;
				PortalBlocks.fill(portal, PortalBlocks.Mode.CLEAR, n -> {});
				Portals.remove(name);
				if (!portal.file.delete()) {
					portal.file.deleteOnExit();
				}
				say(sender, "Portals.Deleted", name);
				return;
			case "info":
				say(sender, "Portals.Info", name, String.valueOf(portal.blocks()), portal.world,
						portal.minX + " " + portal.minY + " " + portal.minZ + " > " + portal.maxX + " " + portal.maxY + " " + portal.maxZ,
						String.valueOf(portal.actions.size()));
				for (int i = 0; i < portal.actions.size(); i++) {
					say(sender, "Portals.Info-Action", String.valueOf(i + 1), portal.actions.get(i));
				}
				if (sender instanceof Player && portal.world.equals(((Player) sender).getWorld().getName())) {
					Portals.outline((Player) sender, portal.minX, portal.minY, portal.minZ, portal.maxX, portal.maxY, portal.maxZ);
				}
				return;
			case "fill":
				if (portal.blocks() > PortalBlocks.MAX) {
					say(sender, "Portals.Fill-Too-Big", name, String.valueOf(portal.blocks()), String.valueOf(PortalBlocks.MAX));
					return;
				}
				portal.filled = true;
				if (!save(sender, portal)) return;
				PortalBlocks.fill(portal, PortalBlocks.Mode.FILL, n -> say(sender, "Portals.Filled", name, String.valueOf(n)));
				return;
			case "clear":
				portal.filled = false;
				if (!save(sender, portal)) return;
				PortalBlocks.fill(portal, PortalBlocks.Mode.CLEAR, n -> say(sender, "Portals.Cleared", name, String.valueOf(n)));
				return;
			case "enable":
			case "disable":
				portal.enabled = sub.equals("enable");
				try {
					org.bukkit.configuration.file.YamlConfiguration c = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(portal.file);
					c.set("Enable", portal.enabled);
					c.save(portal.file);
				} catch (Exception e) {
					sender.sendMessage("§c[Hawn] Portals/" + portal.file.getName() + " could not be written: " + e.getMessage());
					return;
				}
				say(sender, portal.enabled ? "Portals.Enabled" : "Portals.Disabled", name);
				return;
			case "addaction":
				if (args.length < 4) {
					say(sender, "Portals.Usage");
					return;
				}
				portal.actions.add(join(args, 3));
				break;
			case "removeaction": {
				Integer n = args.length > 3 ? MessageUtils.number(sender, args[3], 1) : null;
				if (n == null) {
					return;
				}
				if (n < 1 || n > portal.actions.size()) {
					say(sender, "Portals.Bad-Action", name, String.valueOf(n));
					return;
				}
				portal.actions.remove(n - 1);
				break;
			}
			default:
				return;
		}

		if (save(sender, portal)) {
			say(sender, "Portals.Changed", name, String.valueOf(portal.actions.size()));
		}
	}

	// The WorldEdit selection when there is one, else pos1 and pos2
	private static Location[] selection(Player p) {
		Location[] area = null;
		try {
			area = WorldEditSelection.of(p);
		} catch (Throwable ignored) {
			// No WorldEdit
		}
		if (area != null) {
			return area;
		}
		Location[] c = corners.get(p.getUniqueId());
		return c == null || c[0] == null || c[1] == null ? null : c;
	}

	private static String join(String[] args, int from) {
		return String.join(" ", Arrays.copyOfRange(args, from, args.length));
	}

	private static boolean save(CommandSender sender, Portal p) {
		try {
			Portal.folder().mkdirs();
			p.save();
			return true;
		} catch (Exception e) {
			sender.sendMessage("§c[Hawn] Portals/" + p.file.getName() + " could not be written: " + e.getMessage());
			return false;
		}
	}

	public static void forget(UUID player) {
		corners.remove(player);
	}

	public static List<String> tab(String[] args) {
		List<String> out = new ArrayList<>();
		if (args.length == 2) {
			for (String s : SUBS) {
				if (s.startsWith(args[1].toLowerCase(Locale.ROOT))) out.add(s);
			}
		} else if (args.length == 3 && !Arrays.asList("create", "list", "pos1", "pos2").contains(args[1].toLowerCase(Locale.ROOT))) {
			for (String name : Portals.all().keySet()) {
				if (name.startsWith(args[2].toLowerCase(Locale.ROOT))) out.add(name);
			}
		} else if (args.length == 4 && args[1].equalsIgnoreCase("addaction")) {
			for (String a : Arrays.asList("[bungee]: ", "[warp]: ", "[menu]: ", "[spawn]: ", "[command-player]: ", "[send-title]: ")) {
				if (a.startsWith(args[3].toLowerCase(Locale.ROOT))) out.add(a.trim());
			}
		}
		return out;
	}

	static void say(CommandSender sender, String key, String... args) {
		for (String msg : ConfigMAdmin.getConfig(sender).getStringList(key)) {
			for (int i = 0; i < args.length; i++) {
				msg = msg.replace("%arg " + (i + 1) + "%", ConfigEventUtils.noAction(args[i]));
			}
			if (sender instanceof Player) {
				ConfigEventUtils.ExecuteEvent((Player) sender, msg, "", "", false);
			} else {
				MessageUtils.ConsoleMessages(msg);
			}
		}
	}
}
