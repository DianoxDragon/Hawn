package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.moderation.Moderation;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /kick &lt;player&gt; [reason] (since 1.8.0): the player leaves the server, with a screen in their language.
 */
public class KickCommand extends ModerationCommand {

	public KickCommand(String name) {
		super(name, "Kick", "hawn.command.kick", "/kick <player> [reason]", "Kick a player");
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
		if (Bukkit.getPlayerExact(args[0]) == null) {
			say(sender, "Error.No-Players");
			return;
		}
		Moderation.find(sender, args[0], true, t -> Moderation.kick(sender, t, text(args, 1)));
	}
}
