package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.PrivateMessages;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /msg &lt;player&gt; &lt;message&gt; (since 1.8.1).
 */
public class MsgCommand extends PlayerToolCommand.Message {

	public MsgCommand(String name) {
		super(name, "Msg", "hawn.command.msg", "/msg <player> <message>", "Sends a private message", false);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.players(sender, args) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		String text = text(args, 1);
		if (text.isEmpty()) {
			usage(sender);
			return;
		}
		PrivateMessages.send(sender, args[0], text);
	}
}
