package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.moderation.Moderation;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /unmute &lt;player&gt; (since 1.8.0): the player talks again.
 */
public class UnmuteCommand extends ModerationCommand {

	public UnmuteCommand(String name) {
		super(name, "Unmute", "hawn.command.unmute", "/unmute <player>", "Let a muted player talk again");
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
		Moderation.find(sender, args[0], false, t -> Moderation.unmute(sender, t));
	}
}
