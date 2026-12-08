package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.fun.Launch;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /launch [player] [power] [height] (since 1.7.1): throws a player where they look. The action [launch] does the same
 * from a menu, an NPC or a portal.
 */
public class LaunchCommand extends ToolCommand {

	public LaunchCommand(String name) {
		super(name, "Launch", "hawn.command.launch", "/launch [player] [power] [height]", "Throws a player where they look", false,
				LobbyFunCommandConfig::getConfig);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (args.length == 1 && sender.hasPermission("hawn.command.launch.other")) {
			return Tab.players(sender, args);
		}
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		int i = 0;
		Player target;
		if (args.length > 0 && !isDecimal(args[0])) {
			target = Bukkit.getPlayerExact(args[0]);
			i = 1;
			if (target == null) {
				say(sender, "Error.No-Players");
				return;
			}
			if (target != sender && sender instanceof Player && !sender.hasPermission("hawn.command.launch.other")) {
				MessageUtils.MessageNoPermission((Player) sender, "hawn.command.launch.other");
				return;
			}
		} else if (sender instanceof Player) {
			target = (Player) sender;
		} else {
			usage(sender);
			return;
		}

		double power = Launch.defaultPower();
		double height = Launch.defaultHeight();
		if (args.length > i) {
			if (!isDecimal(args[i])) {
				usage(sender);
				return;
			}
			power = Launch.number(args[i], power);
		}
		if (args.length > i + 1) {
			if (!isDecimal(args[i + 1])) {
				usage(sender);
				return;
			}
			height = Launch.number(args[i + 1], height);
		}

		double p = power, h = height;
		Tasks.sync(target, () -> Launch.launch(target, p, h));
		if (target != sender) {
			say(sender, "Launch.Other", "%target%", target.getName());
		}
	}

	private static boolean isDecimal(String text) {
		return text.trim().replace(',', '.').matches("-?\\d+(\\.\\d+)?");
	}
}
