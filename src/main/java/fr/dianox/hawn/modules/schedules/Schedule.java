package fr.dianox.hawn.modules.schedules;

import org.bukkit.configuration.ConfigurationSection;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One schedule of Schedules.yml (since 1.7.2): its times, its days, the actions for each player and the commands of the console.
 */
final class Schedule {

	private static final Pattern TIME = Pattern.compile("(\\d{1,2}|\\*):(\\d{2})");

	final String name;
	final boolean enabled;
	// Minutes since midnight
	final TreeSet<Integer> times = new TreeSet<>();
	final Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
	final List<String> actions;
	final List<String> commands;
	// What is wrong in the file: "Time = 25:00 (...)"
	final List<String> problems = new ArrayList<>();

	Schedule(String name, ConfigurationSection c) {
		this.name = name;
		this.enabled = c.getBoolean("Enable", true);
		this.actions = c.getStringList("Actions");
		this.commands = c.getStringList("Commands");

		for (String time : strings(c, "Time")) {
			if (!time(time.trim())) {
				problems.add("Time = " + time + " (write it \"21:00\", or \"*:30\" for every hour)");
			}
		}
		List<String> names = strings(c, "Days");
		for (String day : names) {
			if (!day(day.trim().toUpperCase(Locale.ROOT))) {
				problems.add("Days = " + day + " (MONDAY, TUESDAY..., WEEKDAYS, WEEKEND or ALL)");
			}
		}
		if (names.isEmpty()) {
			Collections.addAll(days, DayOfWeek.values());
		}
		if (times.isEmpty()) {
			problems.add("Time (no time: it never runs)");
		}
	}

	// One value or a list of them
	private static List<String> strings(ConfigurationSection c, String key) {
		return c.isList(key) ? c.getStringList(key) : c.isSet(key) ? Collections.singletonList(String.valueOf(c.get(key))) : Collections.emptyList();
	}

	private boolean time(String text) {
		// 21:00 without quotes is 21 x 60 for YAML (SchedulesConfig puts it back in the file, /hawn debug reads it as it is)
		if (text.matches("\\d{2,4}") && Integer.parseInt(text) >= 60 && Integer.parseInt(text) < 24 * 60) {
			times.add(Integer.parseInt(text));
			return true;
		}
		Matcher m = TIME.matcher(text);
		if (!m.matches()) {
			return false;
		}
		int minute = Integer.parseInt(m.group(2));
		if (minute > 59) {
			return false;
		}
		if (m.group(1).equals("*")) {
			for (int hour = 0; hour < 24; hour++) {
				times.add(hour * 60 + minute);
			}
			return true;
		}
		int hour = Integer.parseInt(m.group(1));
		return hour < 24 && (times.add(hour * 60 + minute) || true);
	}

	private boolean day(String text) {
		if (text.equals("ALL")) {
			Collections.addAll(days, DayOfWeek.values());
			return true;
		}
		if (text.equals("WEEKEND")) {
			Collections.addAll(days, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
			return true;
		}
		if (text.equals("WEEKDAYS")) {
			days.addAll(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
			return true;
		}
		try {
			days.add(DayOfWeek.valueOf(text));
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	boolean at(LocalDateTime minute) {
		return enabled && days.contains(minute.getDayOfWeek()) && times.contains(minute.getHour() * 60 + minute.getMinute());
	}

	/**
	 * The next time after now, null when it never runs.
	 */
	ZonedDateTime next(ZonedDateTime now) {
		if (!enabled) {
			return null;
		}
		// 7 days: today, when the only time of its only day is over
		for (int day = 0; day <= 7; day++) {
			ZonedDateTime midnight = now.plusDays(day).truncatedTo(ChronoUnit.DAYS);
			if (!days.contains(midnight.getDayOfWeek())) {
				continue;
			}
			for (int time : times) {
				ZonedDateTime at = midnight.withHour(time / 60).withMinute(time % 60);
				if (at.isAfter(now)) {
					return at;
				}
			}
		}
		return null;
	}
}
