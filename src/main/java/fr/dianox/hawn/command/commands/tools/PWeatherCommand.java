package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.PlayerSky;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /pweather &lt;sun|rain|reset&gt; (since 1.8.1): the weather the player sees.
 */
public class PWeatherCommand extends PlayerToolCommand {

	public PWeatherCommand(String name) {
		super(name, "PWeather", "hawn.command.pweather", "/pweather <sun|rain|reset>", "The weather that you see", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.of(args, PlayerSky.WEATHERS) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length != 1 || !PlayerSky.chooseWeather((Player) sender, args[0])) usage(sender);
	}
}
