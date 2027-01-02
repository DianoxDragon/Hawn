package fr.dianox.hawn.utility.config.configs;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Windows.yml (since 1.9.0): the forms of Bedrock, the dialogs of the game, the rules to accept.
 */
public final class WindowsConfig {

	private WindowsConfig() {}

	private static final ModuleFile FILE = new ModuleFile("Windows.yml", WindowsConfig::defaults);

	public static void load() {
		FILE.load();
	}

	public static YamlConfiguration getConfig() {
		return FILE.get();
	}

	private static void defaults(YamlConfiguration c) {
		c.set("Bedrock.Forms", true);
		c.set("Bedrock.Images", true);
		c.set("Dialogs.Enable", true);
		c.set("Rules.Enable", false);
		c.set("Rules.Version", 1);
		c.set("Rules.Title", "{lang_text.rules-title}");
		c.set("Rules.Text", Arrays.asList("{lang_text.rules-1}", "{lang_text.rules-2}", "{lang_text.rules-3}", "", "{lang_text.rules-4}"));
		c.set("Rules.Delay", 20);
		c.set("Rules.Accept-Actions", new ArrayList<String>());
		c.set("Rules.Refuse-Kick", true);
		c.set("Rules.Refuse-Actions", new ArrayList<String>());
	}
}
