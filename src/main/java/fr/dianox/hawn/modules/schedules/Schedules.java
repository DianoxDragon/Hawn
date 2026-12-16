package fr.dianox.hawn.modules.schedules;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.SchedulesConfig;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The actions at a fixed time of Schedules.yml (since 1.7.2): an announcement, a sound or a command every day at 21:00.
 * The clock of the server is read every second, and each minute is played once.
 */
public final class Schedules {

	// A server that freezes less than this still runs what it missed, not what is older
	private static final long LATE_MINUTES = 5;

	private static final Map<String, Schedule> ALL = new LinkedHashMap<>();
	// When each one ran for the last time: the hour that comes twice in autumn runs it once
	private static final Map<String, LocalDateTime> RAN = new HashMap<>();
	private static ZoneId zone = ZoneId.systemDefault();
	private static ZonedDateTime last;
	private static Task task;

	private Schedules() {}

	public static void load() {
		stop();
		ALL.clear();

		YamlConfiguration c = SchedulesConfig.getConfig();
		ZoneId configured = zone(c.getString("Schedules.Timezone", ""));
		zone = configured == null ? ZoneId.systemDefault() : configured;
		ConfigurationSection list = c.getConfigurationSection("Schedules.List");
		if (list != null) {
			for (String name : list.getKeys(false)) {
				if (list.isConfigurationSection(name)) {
					ALL.put(name, new Schedule(name, list.getConfigurationSection(name)));
				}
			}
		}

		if (!enabled()) {
			last = null;
			return;
		}
		for (String problem : check(c)) {
			Main.getInstance().getLogger().warning("Schedules.yml: " + problem);
		}
		// /hawn reload keeps the last minute played: none is missed or played twice
		task = Tasks.timer(Schedules::tick, 20, 20);
	}

	public static void stop() {
		Tasks.cancel(task);
		task = null;
	}

	static boolean enabled() {
		return SchedulesConfig.getConfig().getBoolean("Schedules.Enable");
	}

	static Collection<Schedule> all() {
		return ALL.values();
	}

	static Schedule get(String name) {
		for (Schedule s : ALL.values()) {
			if (s.name.equalsIgnoreCase(name)) return s;
		}
		return null;
	}

	static ZonedDateTime now() {
		return ZonedDateTime.now(zone);
	}

	// The default one for an empty name, null for an unknown one
	private static ZoneId zone(String name) {
		if (name == null || name.trim().isEmpty()) {
			return ZoneId.systemDefault();
		}
		try {
			return ZoneId.of(name.trim());
		} catch (DateTimeException e) {
			return null;
		}
	}

	private static void tick() {
		ZonedDateTime now = now().truncatedTo(ChronoUnit.MINUTES);
		if (last == null) {
			last = now;
			return;
		}

		long minutes = Duration.between(last, now).toMinutes();
		if (minutes == 0) {
			return;
		}
		if (minutes < 0) {
			// The clock of the machine was put back: a small correction waits, a big one starts again from there
			if (minutes < -LATE_MINUTES) {
				last = now;
				RAN.clear();
			}
			return;
		}

		last = now;
		for (long ago = Math.min(minutes, LATE_MINUTES) - 1; ago >= 0; ago--) {
			LocalDateTime minute = now.minusMinutes(ago).toLocalDateTime();
			for (Schedule s : new ArrayList<>(ALL.values())) {
				LocalDateTime ran = RAN.get(s.name);
				if (s.at(minute) && (ran == null || minute.isAfter(ran))) {
					RAN.put(s.name, minute);
					run(s);
				}
			}
		}
	}

	/**
	 * The commands once, by the console (even without a player), and the actions for each player.
	 */
	static void run(Schedule s) {
		for (String command : s.commands) {
			try {
				Tasks.console(command.startsWith("/") ? command.substring(1) : command);
			} catch (RuntimeException e) {
				// A command of another plugin that fails doesn't stop the others
				Main.getInstance().getLogger().log(java.util.logging.Level.WARNING, "Schedules.yml, " + s.name + ": the command \"" + command + "\" failed", e);
			}
		}
		for (Player p : Bukkit.getOnlinePlayers()) {
			for (String line : s.actions) {
				try {
					ConfigEventUtils.ExecuteEvent(p, line, "Schedules.yml", "Schedules.yml, " + s.name, false);
				} catch (RuntimeException e) {
					Main.getInstance().getLogger().log(java.util.logging.Level.WARNING, "Schedules.yml, " + s.name + ": the action \"" + line + "\" failed", e);
				}
			}
		}
	}

	/**
	 * What is wrong in Schedules.yml, for the console and /hawn debug.
	 */
	public static List<String> check(YamlConfiguration c) {
		List<String> errors = new ArrayList<>();
		String timezone = c.getString("Schedules.Timezone", "");
		if (zone(timezone) == null) {
			errors.add("Schedules.Timezone = " + timezone + " (unknown timezone, write it like Europe/Paris)");
		}
		ConfigurationSection list = c.getConfigurationSection("Schedules.List");
		if (list == null) {
			return errors;
		}
		for (String name : list.getKeys(false)) {
			String path = "Schedules.List." + name;
			if (!list.isConfigurationSection(name)) {
				errors.add(path + " (not a schedule: Time, Days, Actions, Commands)");
				continue;
			}
			Schedule s = new Schedule(name, list.getConfigurationSection(name));
			if (!s.enabled) {
				continue;
			}
			for (String problem : s.problems) {
				errors.add(path + "." + problem);
			}
			for (String line : s.actions) {
				// The actions run for each player: these two would be repeated as many times
				if (line.startsWith("[broadcast]: ")) {
					errors.add(path + ".Actions = " + line + " (sent once per player: write the text alone)");
				} else if (line.startsWith("[command-console]: ") && !line.contains("%")) {
					errors.add(path + ".Actions = " + line + " (run once per player: put it in Commands)");
				}
			}
			for (String command : s.commands) {
				if (command.startsWith("[")) {
					errors.add(path + ".Commands = " + command + " (a command of the console, the actions go in Actions)");
				}
			}
		}
		return errors;
	}
}
