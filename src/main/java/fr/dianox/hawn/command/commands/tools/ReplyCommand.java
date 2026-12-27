package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.PrivateMessages;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /reply &lt;message&gt; (since 1.8.1): to the last player of a private message.
 */
public class ReplyCommand extends PlayerToolCommand.Message {

	public ReplyCommand(String name) {
		super(name, "Reply", "hawn.command.reply", "/reply <message>", "Answers the last private message", false);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		String text = text(args, 0);
		if (text.isEmpty()) {
			usage(sender);
			return;
		}
		PrivateMessages.reply(sender, text);
	}
}
