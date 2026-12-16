package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.announce.Announce;
import fr.dianox.hawn.modules.announce.BarLook;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.XParse;
import fr.dianox.hawn.utility.config.configs.commands.AnnouncementsCommandConfig;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /bossbarannouncer [color:RED] [style:SEGMENTED_10] [time:30] &lt;message&gt; or stop (since 1.7.2): an announcement in a boss
 * bar, for every player.
 */
public class BossBarAnnouncerCommand extends ToolCommand {

	private static final String OPTIONS = "BossBarAnnouncer.Options.";

	public BossBarAnnouncerCommand(String name) {
		super(name, "BossBarAnnouncer", "hawn.command.bossbarannouncer",
				"/bossbarannouncer [color:RED] [style:SEGMENTED_10] [time:<seconds>] <message> | stop", "Announce in a boss bar", false,
				AnnouncementsCommandConfig::getConfig);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		List<String> all = new ArrayList<>();
		// The options come before the message
		for (int i = 0; i < args.length - 1; i++) {
			if (!isOption(args[i])) {
				return Tab.none();
			}
		}
		String last = args[args.length - 1].toLowerCase(Locale.ROOT);
		if (last.startsWith("color:")) {
			for (BarColor color : BarColor.values()) all.add("color:" + color.name());
		} else if (last.startsWith("style:")) {
			for (BarStyle style : BarStyle.values()) all.add("style:" + style.name());
		} else if (last.startsWith("time:")) {
			for (String seconds : new String[] {"10", "30", "60"}) all.add("time:" + seconds);
		} else {
			all.add("color:");
			all.add("style:");
			all.add("time:");
			if (args.length == 1) all.add("stop");
		}
		return Tab.of(args, all);
	}

	private static boolean isOption(String arg) {
		return arg.matches("(?i)(colou?r|style|time):\\S+");
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
			int count = 0;
			for (Player p : Bukkit.getOnlinePlayers()) {
				if (Announce.hideBar(p)) count++;
			}
			say(sender, "Announcements.Stopped", "%players%", String.valueOf(count));
			return;
		}

		BarLook look = new BarLook();
		int i = 0;
		for (; i < args.length && isOption(args[i]); i++) {
			String name = args[i].substring(0, args[i].indexOf(':')).toLowerCase(Locale.ROOT);
			String value = args[i].substring(args[i].indexOf(':') + 1);
			boolean known;
			if (name.equals("style")) {
				known = look.style(value);
			} else if (name.equals("time")) {
				Integer seconds = number(value);
				known = seconds != null && look.time(Math.min(seconds, BarLook.MAX_TICKS / 20) * 20);
			} else {
				known = look.color(value);
			}
			if (!known) {
				say(sender, "Announcements.Bad-Option", "%option%", args[i]);
				return;
			}
		}

		String message = String.join(" ", java.util.Arrays.copyOfRange(args, i, args.length)).trim();
		if (message.isEmpty()) {
			usage(sender);
			return;
		}

		org.bukkit.configuration.file.YamlConfiguration c = AnnouncementsCommandConfig.getConfig();
		Sound sound = c.getBoolean(OPTIONS + "Sound-For-All-Players.Enable")
				? XParse.sound(c.getString(OPTIONS + "Sound-For-All-Players.Sound"), OPTIONS + "Sound-For-All-Players.Sound") : null;
		float volume = (float) c.getDouble(OPTIONS + "Sound-For-All-Players.Volume", 1);
		float pitch = (float) c.getDouble(OPTIONS + "Sound-For-All-Players.Pitch", 1);

		int count = 0;
		for (Player p : Bukkit.getOnlinePlayers()) {
			Announce.bar(p, message, look);
			if (sound != null) {
				Tasks.sync(p, () -> p.playSound(p.getLocation(), sound, volume, pitch));
			}
			count++;
		}
		if (c.getBoolean(OPTIONS + "Write-In-The-Chat-The-Announce")) {
			Bukkit.broadcastMessage(MessageUtils.colourTheStuff(message));
		}
		// A player sees the bar
		if (!(sender instanceof Player)) {
			say(sender, "Announcements.Sent", "%players%", String.valueOf(count));
		}
	}
}
