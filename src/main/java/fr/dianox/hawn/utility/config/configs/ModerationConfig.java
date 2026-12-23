package fr.dianox.hawn.utility.config.configs;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.Arrays;
import java.util.Collections;

/**
 * Moderation/Moderation.yml (since 1.8.0): /mute, /unmute, /kick, /warn and /warnings.
 */
public final class ModerationConfig {

	private ModerationConfig() {}

	public static final String[] SECTIONS = {"Mute", "Unmute", "Kick", "Warn", "Warnings"};

	private static final ModuleFile FILE = new ModuleFile("Moderation/Moderation.yml", ModerationConfig::defaults, "Warn.Actions.List");

	public static void load() {
		FILE.load();
	}

	public static YamlConfiguration getConfig() {
		return FILE.get();
	}

	private static void defaults(YamlConfiguration c) {
		c.set("Moderation.Enable", true);
		c.set("Moderation.Notify-Staff", true);
		for (String section : SECTIONS) {
			c.set(section + ".Enable", true);
			c.set(section + ".Disable-Message", true);
			c.set(section + ".DISABLE_THE_COMMAND_COMPLETELY", false);
		}
		c.set("Mute.Broadcast", false);
		c.set("Mute.Blocked-Commands", Arrays.asList("msg", "tell", "w", "whisper", "m", "dm", "pm", "r", "reply", "me", "say", "teammsg", "tm", "mail"));
		c.set("Kick.Broadcast", false);
		c.set("Warn.Broadcast", false);
		c.set("Warn.Expire-After", "");
		c.set("Warn.Actions.Enable", false);
		c.set("Warn.Actions.List.3", Collections.singletonList("mute %player% 1h 3 warnings"));
		c.set("Warn.Actions.List.5", Collections.singletonList("kick %player% 5 warnings"));
	}
}
