package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.PlayerSky;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /ptime &lt;time&gt; (since 1.8.1): the time the player sees.
 */
public class PTimeCommand extends PlayerToolCommand {

	public PTimeCommand(String name) {
		super(name, "PTime", "hawn.command.ptime", "/ptime <day|noon|sunset|night|midnight|sunrise|20:30|reset>", "The time of the day that you see", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.of(args, PlayerSky.TIMES) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length != 1 || !PlayerSky.chooseTime((Player) sender, args[0])) usage(sender);
	}
}
