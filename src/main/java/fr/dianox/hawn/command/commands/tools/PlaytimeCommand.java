package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.PlayTime;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /playtime [player] (since 1.8.1).
 */
public class PlaytimeCommand extends PlayerToolCommand {

	private static final String OTHER = "hawn.command.playtime.other";

	public PlaytimeCommand(String name) {
		super(name, "Playtime", "hawn.command.playtime", "/playtime [player]", "The time played", false);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 && sender.hasPermission(OTHER) ? Tab.players(sender, args) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length > 1 || args.length == 0 && !(sender instanceof Player)) {
			usage(sender);
			return;
		}
		String name = args.length == 0 ? sender.getName() : args[0];
		if (name.equalsIgnoreCase(sender.getName()) || allowed(sender, OTHER)) PlayTime.playtime(sender, name);
	}
}
