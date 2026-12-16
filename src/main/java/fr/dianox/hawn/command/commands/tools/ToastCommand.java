package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.announce.Announce;
import fr.dianox.hawn.modules.announce.ToastLook;
import fr.dianox.hawn.utility.config.configs.commands.AnnouncementsCommandConfig;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * /toast &lt;player|all&gt; [icon:DIAMOND] [frame:CHALLENGE] &lt;message&gt; (since 1.7.2): the window of the advancements, at the top
 * right of the screen, with your text.
 */
public class ToastCommand extends ToolCommand {

	public ToastCommand(String name) {
		super(name, "Toast", "hawn.command.toast", "/toast <player|all> [icon:DIAMOND] [frame:TASK|GOAL|CHALLENGE] <message>",
				"Announce in a toast", false, AnnouncementsCommandConfig::getConfig);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (args.length == 1) {
			List<String> names = new ArrayList<>(Tab.of(args, "all"));
			names.addAll(Tab.players(sender, args));
			return names;
		}
		for (int i = 1; i < args.length - 1; i++) {
			if (!isOption(args[i])) {
				return Tab.none();
			}
		}
		String last = args[args.length - 1].toLowerCase(Locale.ROOT);
		List<String> all = new ArrayList<>();
		if (last.startsWith("frame:")) {
			for (ToastLook.Frame frame : ToastLook.Frame.values()) all.add("frame:" + frame.name());
		} else if (last.startsWith("icon:")) {
			for (Material m : Material.values()) {
				if (!m.name().startsWith("LEGACY_") && m != Material.AIR && m.isItem()) all.add("icon:" + m.name());
			}
		} else {
			all.add("icon:");
			all.add("frame:");
		}
		return Tab.of(args, all);
	}

	private static boolean isOption(String arg) {
		return arg.matches("(?i)(icon|frame):\\S+");
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length < 2) {
			usage(sender);
			return;
		}

		Collection<? extends Player> players;
		if (args[0].equalsIgnoreCase("all")) {
			players = Bukkit.getOnlinePlayers();
		} else {
			Player target = Bukkit.getPlayerExact(args[0]);
			if (target == null) {
				say(sender, "Error.No-Players");
				return;
			}
			players = Collections.singletonList(target);
		}

		ToastLook look = new ToastLook();
		int i = 1;
		for (; i < args.length && isOption(args[i]); i++) {
			String value = args[i].substring(args[i].indexOf(':') + 1);
			if (args[i].regionMatches(true, 0, "icon", 0, 4) ? !look.icon(value) : !look.frame(value)) {
				say(sender, "Announcements.Bad-Option", "%option%", args[i]);
				return;
			}
		}

		String message = String.join(" ", java.util.Arrays.copyOfRange(args, i, args.length)).trim();
		if (message.isEmpty()) {
			usage(sender);
			return;
		}
		for (Player p : players) {
			Announce.toast(p, message, look);
		}
		say(sender, "Announcements.Sent", "%players%", String.valueOf(players.size()));
	}
}
