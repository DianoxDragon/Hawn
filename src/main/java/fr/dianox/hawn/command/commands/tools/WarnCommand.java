package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.moderation.Moderation;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /warn &lt;player&gt; [reason] (since 1.8.0): a warning kept in the history of the player. A message for everybody is
 * /warning.
 */
public class WarnCommand extends ModerationCommand {

	public WarnCommand(String name) {
		super(name, "Warn", "hawn.command.warn", "/warn <player> [reason]", "Warn a player");
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.players(sender, args) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length == 0) {
			usage(sender);
			return;
		}
		Moderation.find(sender, args[0], true, t -> Moderation.warn(sender, t, text(args, 1)));
	}
}
