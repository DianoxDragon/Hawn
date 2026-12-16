package fr.dianox.hawn.utility.config.configs;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

/**
 * Schedules.yml (since 1.7.2): the actions at a fixed time.
 */
public class SchedulesConfig {

	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;

	public SchedulesConfig() {}

	public static void loadConfig(Plugin plugin) {
		pl = plugin;

		file = new File(pl.getDataFolder(), "Schedules.yml");
		Config = YamlConfiguration.loadConfiguration(file);

		if (!pl.getDataFolder().exists()) {
			pl.getDataFolder().mkdir();
		}

		create();
	}

	public static File getFile() {
		return file;
	}

	public static YamlConfiguration getConfig() {
		return Config;
	}

	public static void reloadConfig() {
		loadConfig(pl);
	}

	public static void saveConfigFile() {
		try {
			Config.save(file);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private static void create() {
		YamlConfiguration loaded = Config;
		Config = new YamlConfiguration();

		Config.set("Schedules.Enable", false);
		Config.set("Schedules.Timezone", "");
		// The examples are only written in a new file: a schedule removed by the admin stays removed
		if (!file.exists()) {
			Config.set("Schedules.List.evening-event.Enable", true);
			Config.set("Schedules.List.evening-event.Time", Collections.singletonList("21:00"));
			Config.set("Schedules.List.evening-event.Days", Collections.singletonList("ALL"));
			Config.set("Schedules.List.evening-event.Actions", Arrays.asList(
					"[bossbar[YELLOW,SEGMENTED_10,400]]: &e&lThe event of the evening starts now!",
					"[sound]: ENTITY_PLAYER_LEVELUP 1 1",
					"%prefix% &7The event of the evening starts now, have fun &e%player%"));
			Config.set("Schedules.List.evening-event.Commands", new ArrayList<String>());
			Config.set("Schedules.List.weekend-reminder.Enable", true);
			Config.set("Schedules.List.weekend-reminder.Time", Arrays.asList("10:00", "18:30"));
			Config.set("Schedules.List.weekend-reminder.Days", Arrays.asList("SATURDAY", "SUNDAY"));
			Config.set("Schedules.List.weekend-reminder.Actions", Collections.singletonList("[toast[DIAMOND,GOAL]]: &bDouble rewards all weekend"));
			Config.set("Schedules.List.weekend-reminder.Commands", new ArrayList<String>());
		}

		times(loaded);
		Config = ConfigDefaults.apply(file, loaded, Config);
	}

	/**
	 * Time: 21:00 without quotes is a number for YAML (21 x 60): put back as a time, before the file is written again.
	 */
	private static void times(YamlConfiguration c) {
		ConfigurationSection list = c.getConfigurationSection("Schedules.List");
		if (list == null) {
			return;
		}
		for (String name : list.getKeys(false)) {
			Object time = list.get(name + ".Time");
			if (time instanceof Integer) {
				list.set(name + ".Time", clock(time));
			} else if (time instanceof List) {
				List<String> times = new ArrayList<>();
				for (Object t : (List<?>) time) {
					times.add(clock(t));
				}
				if (!times.equals(time)) {
					list.set(name + ".Time", times);
				}
			}
		}
	}

	private static String clock(Object time) {
		if (time instanceof Integer && (Integer) time >= 60 && (Integer) time < 24 * 60) {
			return String.format("%02d:%02d", (Integer) time / 60, (Integer) time % 60);
		}
		return String.valueOf(time);
	}
}
