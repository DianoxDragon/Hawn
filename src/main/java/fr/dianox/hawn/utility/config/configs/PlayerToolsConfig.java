package fr.dianox.hawn.utility.config.configs;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Commands/Player-Tools.yml (since 1.8.1): /afk, /ptime, /pweather, /playtime, /seen, /msg, /reply and /ignore.
 */
public final class PlayerToolsConfig {

	private PlayerToolsConfig() {}

	public static final String[] SECTIONS = {"Afk", "PTime", "PWeather", "Playtime", "Seen", "Msg", "Reply", "Ignore"};

	private static final ModuleFile FILE = new ModuleFile("Commands/Player-Tools.yml", PlayerToolsConfig::defaults);

	public static void load() {
		FILE.load();
	}

	public static YamlConfiguration getConfig() {
		return FILE.get();
	}

	/**
	 * The command of this section is on (Enable, and not taken away from the server).
	 */
	public static boolean on(String section) {
		return getConfig().getBoolean(section + ".Enable") && !getConfig().getBoolean(section + ".DISABLE_THE_COMMAND_COMPLETELY");
	}

	private static void defaults(YamlConfiguration c) {
		for (String section : SECTIONS) {
			c.set(section + ".Enable", true);
			c.set(section + ".Disable-Message", true);
			c.set(section + ".DISABLE_THE_COMMAND_COMPLETELY", false);
		}
		c.set("Afk.Announce", false);
		c.set("Afk.Show-In-Tab-List", true);
		c.set("Afk.Auto.Enable", true);
		c.set("Afk.Auto.After-Seconds", 600);
		c.set("Afk.Actions", new ArrayList<String>());
		c.set("Afk.Back-Actions", new ArrayList<String>());
		c.set("Afk.Long.Enable", false);
		c.set("Afk.Long.After-Seconds", 1800);
		c.set("Afk.Long.Bypass-With-Permission", true);
		c.set("Afk.Long.Actions", Collections.singletonList("[spawn]: lobby"));
		c.set("Sky.Keep", true);
		c.set("Playtime.Count-Afk", true);
		c.set("Msg.Use-Permission", false);
		c.set("Msg.Chat-Rules", true);
		c.set("Msg.Sound", "ENTITY_EXPERIENCE_ORB_PICKUP");
		c.set("Ignore.Hide-Chat", true);
	}
}
