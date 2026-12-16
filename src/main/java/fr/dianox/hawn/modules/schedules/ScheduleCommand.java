package fr.dianox.hawn.modules.schedules;

import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMAdmin;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * /hawn schedule (since 1.7.2): list (with the next time of each one), run &lt;name&gt; to try one now.
 */
public final class ScheduleCommand {

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ROOT);

	private ScheduleCommand() {}

	public static void run(CommandSender sender, String[] args) {
		String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";

		if (sub.equals("list")) {
			if (!Schedules.enabled()) {
				say(sender, "Schedules.Off");
			}
			if (Schedules.all().isEmpty()) {
				say(sender, "Schedules.None");
				return;
			}
			ZonedDateTime now = Schedules.now();
			say(sender, "Schedules.List", now.format(DATE), now.getZone().getId());
			for (Schedule s : Schedules.all()) {
				ZonedDateTime next = s.next(now);
				if (next == null) {
					say(sender, "Schedules.Never", s.name);
				} else {
					say(sender, "Schedules.Next", s.name, next.format(DATE));
				}
			}
			return;
		}

		if (sub.equals("run") && args.length == 3) {
			Schedule s = Schedules.get(args[2]);
			if (s == null) {
				say(sender, "Schedules.Unknown", args[2]);
				return;
			}
			Schedules.run(s);
			say(sender, "Schedules.Run", s.name);
			return;
		}

		say(sender, "Schedules.Usage");
	}

	public static List<String> tab(String[] args) {
		List<String> names = new ArrayList<>();
		if (args.length == 2) {
			names.addAll(Arrays.asList("list", "run"));
		} else if (args.length == 3 && args[1].equalsIgnoreCase("run")) {
			for (Schedule s : Schedules.all()) names.add(s.name);
		}
		names.removeIf(n -> !n.toLowerCase(Locale.ROOT).startsWith(args[args.length - 1].toLowerCase(Locale.ROOT)));
		return names;
	}

	private static void say(CommandSender sender, String key, String... args) {
		for (String msg : ConfigMAdmin.getConfig(sender).getStringList(key)) {
			for (int i = 0; i < args.length; i++) {
				msg = msg.replace("%arg " + (i + 1) + "%", ConfigEventUtils.noAction(args[i]));
			}
			if (sender instanceof Player) {
				ConfigEventUtils.ExecuteEvent((Player) sender, msg, "", "", false);
			} else {
				MessageUtils.ConsoleMessages(msg);
			}
		}
	}
}
