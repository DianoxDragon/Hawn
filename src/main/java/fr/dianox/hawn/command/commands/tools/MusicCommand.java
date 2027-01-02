package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.music.Music;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.MusicConfig;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /music [radio|random|shuffle|skip|stop|volume|play] (since 1.9.0): the menu of the songs, or directly what it does.
 */
public class MusicCommand extends ToolCommand {

	private static final String OTHERS = "hawn.command.music.others";

	public MusicCommand(String name) {
		super(name, "Music.Command", "hawn.command.music", "/music [radio|random|shuffle|skip|stop|volume <0-100>|play <song>] [player]", "The music of the lobby", false, MusicConfig::getConfig);
	}

	@Override
	boolean moduleOn() {
		return Music.enabled();
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (args.length == 1) return Tab.of(args, "menu", "radio", "random", "shuffle", "skip", "stop", "volume", "play");
		String word = args[0].toLowerCase(Locale.ROOT);
		if (args.length == 2 && word.equals("play")) return Tab.of(args, Music.ids().toArray(new String[0]));
		if (args.length == 2 && word.equals("volume")) return Tab.of(args, "0", "25", "50", "75", "100");
		if (sender.hasPermission(OTHERS) && (args.length == 2 && word.equals("stop") || args.length == 3 && word.equals("play"))) {
			List<String> names = new ArrayList<>();
			for (Player p : Bukkit.getOnlinePlayers()) {
				if (!(sender instanceof Player) || ((Player) sender).canSee(p)) names.add(p.getName());
			}
			return Tab.of(args, names.toArray(new String[0]));
		}
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		String word = args.length == 0 ? "menu" : args[0].toLowerCase(Locale.ROOT);
		boolean needs = word.equals("play") || word.equals("volume");
		if (!Music.words().contains(word) || needs && args.length < 2) {
			usage(sender);
			return;
		}

		// For somebody else: the last word, when it isn't the end of the name of a song
		boolean stop = word.equals("stop") || word.equals("off");
		if (word.equals("play") && args.length > 2 || stop && args.length > 1) {
			Player target = Bukkit.getPlayerExact(args[args.length - 1]);
			if (target != null && (sender.hasPermission(OTHERS) || target != sender && stop)) {
				if (!sender.hasPermission(OTHERS)) {
					MessageUtils.MessageNoPermission((Player) sender, OTHERS);
					return;
				}
				Music.other(sender, target, stop ? null : String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length - 1)));
				return;
			}
			if (stop) {
				say(sender, "Error.Not-Online");
				return;
			}
		}
		if (!(sender instanceof Player)) {
			usage(sender);
			return;
		}
		Music.action((Player) sender, String.join(" ", args));
	}
}
