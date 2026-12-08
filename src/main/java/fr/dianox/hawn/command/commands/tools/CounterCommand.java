package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.fun.Countdown;
import fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * /counter &lt;seconds|stop&gt; [radius] (since 1.7.1): a countdown for the players around (Counter.Radius of
 * Lobby-Fun.yml by default), or for every player from the console.
 */
public class CounterCommand extends ToolCommand {

	public CounterCommand(String name) {
		super(name, "Counter", "hawn.command.counter", "/counter <seconds|stop> [radius]", "A countdown for the players around", false,
				LobbyFunCommandConfig::getConfig);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (args.length == 1) {
			return Tab.of(args, "3", "5", "10", "stop");
		}
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length == 0) {
			usage(sender);
			return;
		}

		boolean stop = args[0].equalsIgnoreCase("stop");
		Integer seconds = stop ? Integer.valueOf(0) : number(args[0]);
		Integer radius = args.length > 1 ? number(args[1]) : Integer.valueOf(Countdown.defaultRadius());
		if (seconds == null || radius == null || (!stop && seconds < 1) || radius < 1) {
			usage(sender);
			return;
		}
		int shown = Math.min(Countdown.MAX_SECONDS, seconds);

		List<Player> players = sender instanceof Player ? Countdown.near(((Player) sender).getLocation(), radius)
				: new ArrayList<>(Bukkit.getOnlinePlayers());
		int count = 0;
		for (Player p : players) {
			if (stop) {
				if (Countdown.stop(p)) count++;
			} else {
				Countdown.start(p, shown);
				count++;
			}
		}

		if (stop) {
			say(sender, "Counter.Stopped", "%players%", String.valueOf(count));
		} else {
			say(sender, "Counter.Started", "%seconds%", String.valueOf(shown), "%players%", String.valueOf(count));
		}
	}
}
