package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.StaffToolsConfig;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * The commands of Commands/Staff-Tools.yml (since 1.8.0).
 */
abstract class StaffToolCommand extends ToolCommand {

	StaffToolCommand(String name, String section, String permission, String usage, String description, boolean playerOnly) {
		super(name, section, permission, usage, description, playerOnly, StaffToolsConfig::getConfig);
	}

	static boolean allowed(CommandSender sender, String permission) {
		if (!(sender instanceof Player) || sender.hasPermission(permission)) return true;
		MessageUtils.MessageNoPermission((Player) sender, permission);
		return false;
	}
}
