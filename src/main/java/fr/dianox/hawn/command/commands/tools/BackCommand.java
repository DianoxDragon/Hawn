package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.staff.StaffTeleports;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /back (since 1.8.0): where the player was before the last teleport, or where they died.
 */
public class BackCommand extends StaffToolCommand {

	public BackCommand(String name) {
		super(name, "Back", "hawn.command.back", "/back", "Goes back to where you were before the last teleport", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length != 0) {
			usage(sender);
		} else if (!StaffTeleports.back((Player) sender)) {
			say(sender, "Staff-Tools.Back.None");
		}
	}
}
