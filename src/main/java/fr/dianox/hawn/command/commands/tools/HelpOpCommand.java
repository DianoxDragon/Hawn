package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.staff.StaffChat;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /helpop &lt;message&gt; (since 1.8.0): a message of a player to the staff.
 */
public class HelpOpCommand extends StaffToolCommand {

	public HelpOpCommand(String name) {
		super(name, "HelpOp", "hawn.command.helpop", "/helpop <message>", "Asks the staff for help", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return Tab.players(sender, args);
	}

	@Override
	void run(CommandSender sender, String[] args) {
		String text = String.join(" ", args).trim();
		if (text.isEmpty()) {
			usage(sender);
			return;
		}
		long wait = StaffChat.help((Player) sender, text);
		if (wait > 0) say(sender, "Staff-Tools.HelpOp.Wait", "%seconds%", String.valueOf(wait));
	}
}
