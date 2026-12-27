package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.PrivateMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /ignore [player] (since 1.8.1): the messages of a player are no longer shown, or shown again. Alone, the list.
 */
public class IgnoreCommand extends PlayerToolCommand.Message {

	public IgnoreCommand(String name) {
		super(name, "Ignore", "hawn.command.ignore", "/ignore [player]", "Hides the messages of a player, or shows them again", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.players(sender, args) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length > 1) {
			usage(sender);
		} else if (args.length == 0) {
			PrivateMessages.showList((Player) sender);
		} else {
			PrivateMessages.toggle((Player) sender, args[0]);
		}
	}
}
