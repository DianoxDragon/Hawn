package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.PlayTime;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /seen &lt;player&gt; (since 1.8.1): when the player was last here.
 */
public class SeenCommand extends PlayerToolCommand {

	public SeenCommand(String name) {
		super(name, "Seen", "hawn.command.seen", "/seen <player>", "When a player was last here", false);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.players(sender, args) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length != 1) {
			usage(sender);
			return;
		}
		PlayTime.seen(sender, args[0]);
	}
}
