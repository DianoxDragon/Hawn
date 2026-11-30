package fr.dianox.hawn.modules.parkour;

import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMAdmin;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * /hawn parkour (since 1.7): create, setstart, setend, addcheckpoint, removecheckpoint, delete, list, info, top,
 * reset, enable, disable. The points are the block where the admin stands.
 */
public final class ParkourCommand {

	private ParkourCommand() {}

	private static final List<String> SUBS = Arrays.asList("create", "setstart", "setend", "addcheckpoint", "removecheckpoint",
			"delete", "list", "info", "top", "reset", "enable", "disable");

	public static void run(CommandSender sender, String[] args) {
		String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";

		if (sub.equals("list")) {
			if (Parkours.all().isEmpty()) {
				say(sender, "Parkours.None");
			} else {
				List<String> names = new ArrayList<>(Parkours.all().keySet());
				Collections.sort(names);
				say(sender, "Parkours.List", String.join("&7, &e", names));
			}
			return;
		}

		if (!SUBS.contains(sub) || args.length < 3) {
			say(sender, "Parkours.Usage");
			return;
		}

		String name = args[2].toLowerCase(Locale.ROOT);
		Parkour pk = Parkours.all().get(name);
		boolean needsPlayer = Arrays.asList("create", "setstart", "setend", "addcheckpoint").contains(sub);
		if (needsPlayer && !(sender instanceof Player)) {
			say(sender, "Parkours.Usage");
			return;
		}
		Block here = sender instanceof Player ? ((Player) sender).getLocation().getBlock() : null;

		if (sub.equals("create")) {
			if (!name.matches("[a-z0-9_-]+")) {
				say(sender, "Parkours.Bad-Name");
				return;
			}
			File file = new File(Parkour.folder(), name + ".yml");
			if (pk != null || file.exists()) {
				say(sender, "Parkours.Exists", name);
				return;
			}
			pk = new Parkour(name, file);
			pk.world = here.getWorld().getName();
			pk.start = Parkour.of(here);
			pk.finishActions.add("[send-title]: &a%time%//n&7" + name);
			if (save(sender, pk)) {
				Parkours.put(pk);
				say(sender, "Parkours.Created", name, Parkour.text(pk.start));
			}
			return;
		}

		if (pk == null) {
			say(sender, "Parkours.Not-Found", name);
			return;
		}

		if (needsPlayer && !here.getWorld().getName().equals(pk.world)) {
			say(sender, "Parkours.Other-World", name, pk.world);
			return;
		}

		switch (sub) {
			case "setstart":
				pk.start = Parkour.of(here);
				if (save(sender, pk)) say(sender, "Parkours.Start-Set", name, Parkour.text(pk.start));
				return;
			case "setend":
				pk.end = Parkour.of(here);
				if (save(sender, pk)) say(sender, "Parkours.End-Set", name, Parkour.text(pk.end));
				return;
			case "addcheckpoint":
				pk.checkpoints.add(Parkour.of(here));
				if (save(sender, pk)) say(sender, "Parkours.Checkpoint-Added", name, String.valueOf(pk.checkpoints.size()), Parkour.text(Parkour.of(here)));
				return;
			case "removecheckpoint": {
				Integer n = args.length > 3 ? MessageUtils.number(sender, args[3], 1) : null;
				if (n == null) return;
				if (n < 1 || n > pk.checkpoints.size()) {
					say(sender, "Parkours.Bad-Checkpoint", name, String.valueOf(n));
					return;
				}
				pk.checkpoints.remove(n - 1);
				if (save(sender, pk)) say(sender, "Parkours.Checkpoint-Removed", name, String.valueOf(n), String.valueOf(pk.checkpoints.size()));
				return;
			}
			case "delete":
				Parkours.remove(name);
				ParkourRecords.forget(name);
				if (!pk.file.delete()) pk.file.deleteOnExit();
				say(sender, "Parkours.Deleted", name);
				return;
			case "info":
				say(sender, "Parkours.Info", name, pk.world, pk.start == null ? "-" : Parkour.text(pk.start),
						String.valueOf(pk.checkpoints.size()), pk.end == null ? "-" : Parkour.text(pk.end), String.valueOf(ParkourRecords.count(name)));
				if (!pk.ready()) say(sender, "Parkours.Not-Ready", name);
				return;
			case "top": {
				List<ParkourRecords.Record> top = ParkourRecords.top(name);
				if (top.isEmpty()) {
					say(sender, "Parkours.Top-Empty", name);
					return;
				}
				say(sender, "Parkours.Top-Header", name);
				for (int i = 0; i < Math.min(10, top.size()); i++) {
					say(sender, "Parkours.Top-Line", String.valueOf(i + 1), top.get(i).name, Parkours.format(top.get(i).millis));
				}
				return;
			}
			case "reset": {
				if (args.length > 3) {
					// The player online, else the name kept with their record: Bukkit.getOfflinePlayer(name) can ask
					// Mojang on the main thread of an online server, and freeze it for seconds
					java.util.UUID target = null;
					Player online = Bukkit.getPlayerExact(args[3]);
					if (online != null) {
						target = online.getUniqueId();
					} else {
						for (ParkourRecords.Record r : ParkourRecords.top(name)) {
							if (r.name.equalsIgnoreCase(args[3])) {
								target = r.uuid;
								break;
							}
						}
					}
					if (target != null) ParkourRecords.reset(name, target);
					say(sender, "Parkours.Reset-Player", name, args[3]);
				} else {
					ParkourRecords.reset(name, null);
					say(sender, "Parkours.Reset", name);
				}
				return;
			}
			case "enable":
			case "disable":
				pk.enabled = sub.equals("enable");
				try {
					org.bukkit.configuration.file.YamlConfiguration c = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(pk.file);
					c.set("Enable", pk.enabled);
					c.save(pk.file);
				} catch (Exception e) {
					sender.sendMessage("§c[Hawn] Parkours/" + pk.file.getName() + " could not be written: " + e.getMessage());
					return;
				}
				say(sender, pk.enabled ? "Parkours.Enabled" : "Parkours.Disabled", name);
				return;
			default:
		}
	}

	private static boolean save(CommandSender sender, Parkour pk) {
		try {
			Parkour.folder().mkdirs();
			pk.save();
			return true;
		} catch (Exception e) {
			sender.sendMessage("§c[Hawn] Parkours/" + pk.file.getName() + " could not be written: " + e.getMessage());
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
			for (String name : Parkours.all().keySet()) {
				if (name.startsWith(args[2].toLowerCase(Locale.ROOT))) out.add(name);
			}
		} else if (args.length == 4 && args[1].equalsIgnoreCase("reset")) {
			for (Player p : Bukkit.getOnlinePlayers()) {
				if (p.getName().toLowerCase(Locale.ROOT).startsWith(args[3].toLowerCase(Locale.ROOT))) out.add(p.getName());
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
