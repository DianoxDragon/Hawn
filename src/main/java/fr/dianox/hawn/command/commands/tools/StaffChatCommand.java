package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.staff.StaffChat;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /staffchat [message] (since 1.8.0): a message to the staff, or the chat of the player goes there until the next one.
 */
public class StaffChatCommand extends StaffToolCommand {

	public StaffChatCommand(String name) {
		super(name, "StaffChat", StaffChat.PERMISSION, "/staffchat [message]", "The chat of the staff", false);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return Tab.players(sender, args);
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length > 0) {
			StaffChat.talk(sender, String.join(" ", args));
		} else if (sender instanceof Player) {
			StaffChat.toggle((Player) sender);
		} else {
			usage(sender);
		}
	}
}
