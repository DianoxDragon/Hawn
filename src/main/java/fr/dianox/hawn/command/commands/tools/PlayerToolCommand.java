package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.PlayerToolsConfig;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * The commands of Commands/Player-Tools.yml (since 1.8.1).
 */
abstract class PlayerToolCommand extends ToolCommand {

	PlayerToolCommand(String name, String section, String permission, String usage, String description, boolean playerOnly) {
		super(name, section, permission, usage, description, playerOnly, PlayerToolsConfig::getConfig);
	}

	static boolean allowed(CommandSender sender, String permission) {
		if (!(sender instanceof Player) || sender.hasPermission(permission)) return true;
		MessageUtils.MessageNoPermission((Player) sender, permission);
		return false;
	}

	static String text(String[] args, int from) {
		return args.length <= from ? "" : String.join(" ", java.util.Arrays.copyOfRange(args, from, args.length)).trim();
	}

	/**
	 * /msg, /reply and /ignore: open to everybody like the /msg of the game, unless Msg.Use-Permission is on. A player
	 * who was refused the /msg of the game (minecraft.command.msg set to false) doesn't get this one.
	 */
	abstract static class Message extends PlayerToolCommand {

		Message(String name, String section, String permission, String usage, String description, boolean playerOnly) {
			super(name, section, permission, usage, description, playerOnly);
			if (!PlayerToolsConfig.getConfig().getBoolean("Msg.Use-Permission")) setPermission(null);
		}

		@Override
		boolean permitted(CommandSender sender, String permission) {
			if (PlayerToolsConfig.getConfig().getBoolean("Msg.Use-Permission")) return super.permitted(sender, permission);
			return !sender.isPermissionSet("minecraft.command.msg") || sender.hasPermission("minecraft.command.msg");
		}
	}
}
