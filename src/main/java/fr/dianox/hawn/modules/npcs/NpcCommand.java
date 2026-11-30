package fr.dianox.hawn.modules.npcs;

import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMAdmin;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * /hawn npc (since 1.7): create, delete, list, info, movehere, rename, skin, addaction, removeaction, enable, disable.
 */
public final class NpcCommand {

	private NpcCommand() {}

	private static final List<String> SUBS = Arrays.asList("create", "delete", "list", "info", "movehere", "rename", "skin",
			"addaction", "removeaction", "enable", "disable");

	public static void run(CommandSender sender, String[] args) {
		String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";

		if (!Npcs.available()) {
			say(sender, "Npcs.No-PacketEvents");
			return;
		}

		if (sub.equals("list")) {
			if (Npcs.all().isEmpty()) {
				say(sender, "Npcs.None");
			} else {
				List<String> names = new ArrayList<>(Npcs.all().keySet());
				Collections.sort(names);
				say(sender, "Npcs.List", String.join("&7, &e", names));
			}
			return;
		}

		if (!SUBS.contains(sub) || args.length < 3) {
			say(sender, "Npcs.Usage");
			return;
		}

		String name = args[2].toLowerCase(Locale.ROOT);
		Npc n = Npcs.all().get(name);

		if (sub.equals("create")) {
			if (!(sender instanceof Player)) {
				say(sender, "Npcs.Usage");
				return;
			}
			if (!name.matches("[a-z0-9_-]+")) {
				say(sender, "Npcs.Bad-Name");
				return;
			}
			File file = new File(Npc.folder(), name + ".yml");
			if (n != null || file.exists()) {
				say(sender, "Npcs.Exists", name);
				return;
			}
			Player p = (Player) sender;
			n = new Npc(name, file);
			place(n, p);
			// Several lines with //n, as in rename
			if (args.length > 3) n.lines.addAll(Arrays.asList(join(args, 3).split("//n"))); else n.lines.add("&e" + name);
			n.rightActions.add("[send-actionbar]: &e" + name);
			n.skinPlayer = p.getName();
			if (save(sender, n)) {
				Npcs.put(n);
				say(sender, "Npcs.Created", name);
				loadSkin(sender, n, p.getName());
			}
			return;
		}

		if (n == null) {
			say(sender, "Npcs.Not-Found", name);
			return;
		}

		switch (sub) {
			case "delete":
				Npcs.remove(name);
				if (!n.file.delete()) n.file.deleteOnExit();
				say(sender, "Npcs.Deleted", name);
				return;
			case "info":
				say(sender, "Npcs.Info", name, n.world, round(n.x) + " " + round(n.y) + " " + round(n.z),
						n.skinPlayer.isEmpty() ? "-" : n.skinPlayer, String.valueOf(n.leftActions.size()), String.valueOf(n.rightActions.size()));
				for (int i = 0; i < n.leftActions.size(); i++) say(sender, "Npcs.Info-Action", "left", String.valueOf(i + 1), n.leftActions.get(i));
				for (int i = 0; i < n.rightActions.size(); i++) say(sender, "Npcs.Info-Action", "right", String.valueOf(i + 1), n.rightActions.get(i));
				return;
			case "enable":
			case "disable":
				n.enabled = sub.equals("enable");
				try {
					org.bukkit.configuration.file.YamlConfiguration c = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(n.file);
					c.set("Enable", n.enabled);
					c.save(n.file);
				} catch (Exception e) {
					sender.sendMessage("§c[Hawn] NPCs/" + n.file.getName() + " could not be written: " + e.getMessage());
					return;
				}
				Npcs.put(n);
				say(sender, n.enabled ? "Npcs.Enabled" : "Npcs.Disabled", name);
				return;
			case "movehere":
				if (!(sender instanceof Player)) {
					say(sender, "Npcs.Usage");
					return;
				}
				place(n, (Player) sender);
				if (save(sender, n)) {
					Npcs.put(n);
					say(sender, "Npcs.Moved", name);
				}
				return;
			case "rename":
				if (args.length < 4) {
					say(sender, "Npcs.Usage");
					return;
				}
				// Several lines with //n
				n.lines = new ArrayList<>(Arrays.asList(join(args, 3).split("//n")));
				if (save(sender, n)) {
					Npcs.put(n);
					say(sender, "Npcs.Renamed", name);
				}
				return;
			case "skin":
				if (args.length < 4 || !args[3].matches("[A-Za-z0-9_]{1,16}")) {
					say(sender, "Npcs.Usage");
					return;
				}
				loadSkin(sender, n, args[3]);
				return;
			case "addaction":
			case "removeaction": {
				String side = args.length > 3 ? args[3].toLowerCase(Locale.ROOT) : "";
				if (!side.equals("left") && !side.equals("right")) {
					say(sender, "Npcs.Bad-Side");
					return;
				}
				List<String> actions = side.equals("left") ? n.leftActions : n.rightActions;
				if (sub.equals("addaction")) {
					if (args.length < 5) {
						say(sender, "Npcs.Usage");
						return;
					}
					actions.add(join(args, 4));
				} else {
					Integer number = args.length > 4 ? MessageUtils.number(sender, args[4], 1) : null;
					if (number == null) return;
					if (number < 1 || number > actions.size()) {
						say(sender, "Npcs.Bad-Action", name, side, String.valueOf(number));
						return;
					}
					actions.remove(number - 1);
				}
				if (save(sender, n)) {
					Npcs.put(n);
					say(sender, "Npcs.Actions-Changed", name, side, String.valueOf(actions.size()));
				}
				return;
			}
			default:
		}
	}

	private static void loadSkin(CommandSender sender, Npc n, String player) {
		say(sender, "Npcs.Skin-Loading", player);
		Npcs.fetchSkin(player, skin -> {
			if (skin == null) {
				say(sender, "Npcs.Skin-Not-Found", player);
				return;
			}
			n.skinPlayer = player;
			n.skinValue = skin[0];
			n.skinSignature = skin[1];
			if (save(sender, n)) {
				Npcs.put(n);
				say(sender, "Npcs.Skin-Set", n.name, player);
			}
		});
	}

	private static void place(Npc n, Player p) {
		Location l = p.getLocation();
		n.world = l.getWorld().getName();
		n.x = round(l.getX());
		n.y = round(l.getY());
		n.z = round(l.getZ());
		n.yaw = (float) round(l.getYaw());
		n.pitch = 0f;
	}

	private static double round(double d) {
		return Math.round(d * 100.0) / 100.0;
	}

	private static String join(String[] args, int from) {
		return String.join(" ", Arrays.copyOfRange(args, from, args.length));
	}

	private static boolean save(CommandSender sender, Npc n) {
		try {
			Npc.folder().mkdirs();
			n.save();
			return true;
		} catch (Exception e) {
			sender.sendMessage("§c[Hawn] NPCs/" + n.file.getName() + " could not be written: " + e.getMessage());
			return false;
		}
	}

	public static List<String> tab(String[] args) {
		List<String> out = new ArrayList<>();
		if (args.length == 2) {
			for (String s : SUBS) {
				if (s.startsWith(args[1].toLowerCase(Locale.ROOT))) out.add(s);
			}
		} else if (args.length == 3 && !args[1].equalsIgnoreCase("create") && !args[1].equalsIgnoreCase("list")) {
			for (String name : Npcs.all().keySet()) {
				if (name.startsWith(args[2].toLowerCase(Locale.ROOT))) out.add(name);
			}
		} else if (args.length == 4 && (args[1].equalsIgnoreCase("addaction") || args[1].equalsIgnoreCase("removeaction"))) {
			for (String side : Arrays.asList("left", "right")) {
				if (side.startsWith(args[3].toLowerCase(Locale.ROOT))) out.add(side);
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
