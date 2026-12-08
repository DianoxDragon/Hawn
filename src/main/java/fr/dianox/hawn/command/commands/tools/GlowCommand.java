package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.ranks.Glow;
import fr.dianox.hawn.modules.ranks.Ranks;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /glow [colour|off] [player] (since 1.7.1): the player glows, seen through the walls, in the colour asked for.
 */
public class GlowCommand extends ToolCommand {

	public GlowCommand(String name) {
		super(name, "Glow", "hawn.command.glow", "/glow [colour|off] [player]", "Glow, in a colour", false, LobbyFunCommandConfig::getConfig);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (args.length == 1) {
			List<String> options = new ArrayList<>();
			options.add("off");
			for (String c : Ranks.COLOURS) options.add(c.toLowerCase(Locale.ROOT));
			return Tab.of(args, options);
		}
		if (args.length == 2 && sender.hasPermission("hawn.command.glow.other")) {
			return Tab.players(sender, args);
		}
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		Player target;
		if (args.length > 1) {
			target = Bukkit.getPlayerExact(args[1]);
			if (target == null) {
				say(sender, "Error.No-Players");
				return;
			}
			if (target != sender && sender instanceof Player && !sender.hasPermission("hawn.command.glow.other")) {
				MessageUtils.MessageNoPermission((Player) sender, "hawn.command.glow.other");
				return;
			}
		} else if (sender instanceof Player) {
			target = (Player) sender;
		} else {
			usage(sender);
			return;
		}

		boolean off;
		String colour = null;
		if (args.length == 0) {
			off = Glow.glowing(target);
		} else if (args[0].equalsIgnoreCase("off")) {
			off = true;
		} else {
			off = false;
			colour = Glow.colour(args[0]);
			if (colour == null) {
				List<String> names = new ArrayList<>();
				for (String c : Ranks.COLOURS) names.add(shown(c));
				say(sender, "Glow.Bad-Colour", "%colour%", args[0], "%colours%", String.join("§7, ", names));
				return;
			}
		}

		String c = colour;
		Player t = target;
		Tasks.sync(target, () -> {
			if (off) {
				Glow.off(t);
				if (t != sender) say(sender, "Glow.Other-Off", "%target%", t.getName());
				say(t, "Glow.Off");
				return;
			}
			boolean colourShown = Glow.on(t, c);
			if (t != sender) say(sender, "Glow.Other-On", "%target%", t.getName());
			if (c == null) {
				say(t, "Glow.On");
			} else if (colourShown) {
				say(t, "Glow.On-Colour", "%colour%", shown(c));
			} else {
				say(t, "Glow.Colour-Not-Shown", "%plugin%", String.valueOf(Ranks.tabPlugin()));
			}
		});
	}

	// "§6gold", "§4dark red"
	private static String shown(String colour) {
		return ChatColor.valueOf(colour) + colour.toLowerCase(Locale.ROOT).replace('_', ' ');
	}
}
