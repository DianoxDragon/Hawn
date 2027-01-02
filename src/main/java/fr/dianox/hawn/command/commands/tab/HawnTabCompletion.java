package fr.dianox.hawn.command.commands.tab;

import fr.dianox.hawn.utility.config.configs.ConfigSpawn;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class HawnTabCompletion implements TabCompleter {

	@Override
	public List<String> onTabComplete(CommandSender commandSender, Command command, String s, String[] args) {

		// Same permission as the command: the players who can't use /hawn don't see its sub commands
		if (commandSender instanceof Player && !commandSender.hasPermission("hawn.admin") && !commandSender.hasPermission("hawn.admin.*")) {
			return Tab.none();
		}

		if (args.length == 1) {
			return Tab.of(args, "parse", "nightvision", "noclip", "spawnmanager", "urgent", "reload", "slotview", "editplayer",
				"hooks", "debug", "rank", "menu", "items", "hologram", "portal", "parkour", "npc", "schedule", "setup", "info", "version", "about", "donors", "tps", "build", "maintenance", "help");
		}

		if (args.length >= 2 && (args[0].equalsIgnoreCase("menu") || args[0].equalsIgnoreCase("menus"))) {
			return fr.dianox.hawn.modules.menus.MenuCommand.tab(args);
		}

		if (args.length >= 2 && (args[0].equalsIgnoreCase("hologram") || args[0].equalsIgnoreCase("holo"))) {
			return fr.dianox.hawn.modules.holograms.HologramCommand.tab(args);
		}

		// Since 1.7
		if (args.length >= 2 && (args[0].equalsIgnoreCase("portal") || args[0].equalsIgnoreCase("portals"))) {
			return fr.dianox.hawn.modules.portals.PortalCommand.tab(args);
		}
		if (args.length >= 2 && (args[0].equalsIgnoreCase("parkour") || args[0].equalsIgnoreCase("parkours"))) {
			return fr.dianox.hawn.modules.parkour.ParkourCommand.tab(args);
		}
		if (args.length >= 2 && (args[0].equalsIgnoreCase("npc") || args[0].equalsIgnoreCase("npcs"))) {
			return fr.dianox.hawn.modules.npcs.NpcCommand.tab(args);
		}
		// Since 1.7.2
		if (args.length >= 2 && (args[0].equalsIgnoreCase("schedule") || args[0].equalsIgnoreCase("schedules"))) {
			return fr.dianox.hawn.modules.schedules.ScheduleCommand.tab(args);
		}

		if (args.length >= 2 && (args[0].equalsIgnoreCase("rank") || args[0].equalsIgnoreCase("ranks"))) {
			return fr.dianox.hawn.modules.ranks.RankCommand.tab(args);
		}

		if (args.length == 2) {
			if (args[0].equalsIgnoreCase("editplayer")) {
				return Tab.players(commandSender, args);
			} else if (args[0].equalsIgnoreCase("pholders") || args[0].equalsIgnoreCase("pholder") || args[0].equalsIgnoreCase("parse")) {
				List<String> tab = Tab.players(commandSender, args);
				tab.addAll(Tab.of(args, "me"));
				return tab;
			} else if (args[0].equalsIgnoreCase("spawnmanager")) {
				return Tab.of(args, "remove", "setspawn");
			} else if (args[0].equalsIgnoreCase("info")) {
				return Tab.of(args, "all", "memory", "cpu", "disk", "tps", "server", "version");
			}
		} else if (args.length == 3) {
			if (args[0].equalsIgnoreCase("spawnmanager") && args[1].equalsIgnoreCase("remove")) {
				return Tab.keys(ConfigSpawn.getConfig(), "Coordinated", args);
			}
		}

		return Tab.none();
	}
}
