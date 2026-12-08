package fr.dianox.hawn.utility.config.configs.commands;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import java.io.File;
import java.io.IOException;
import java.util.Collections;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

/**
 * Commands/Lobby-Fun.yml (since 1.7.1): /launch, /counter, /sit and /glow, with their options.
 */
public class LobbyFunCommandConfig {

	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;

	public static final String[] SECTIONS = {"Launch", "Counter", "Sit", "Glow"};

	public LobbyFunCommandConfig() {}

	public static void loadConfig(Plugin plugin) {
		pl = plugin;

		file = new File(pl.getDataFolder(), "Commands/Lobby-Fun.yml");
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

		for (String section : SECTIONS) {
			Config.set(section + ".Enable", true);
			Config.set(section + ".Disable-Message", true);
			Config.set(section + ".DISABLE_THE_COMMAND_COMPLETELY", false);
		}

		Config.set("Launch.Power", 2.0);
		Config.set("Launch.Height", 1.0);
		Config.set("Launch.Sound", "ENTITY_BAT_TAKEOFF");
		Config.set("Launch.No-Fall-Damage", true);

		Config.set("Counter.Radius", 30);

		Config.set("Sit.Stairs-And-Slabs.Enable", true);
		Config.set("Sit.Stairs-And-Slabs.Use-Permission", true);
		Config.set("Sit.Stairs-And-Slabs.All-Worlds", true);
		Config.set("Sit.Stairs-And-Slabs.Worlds", Collections.singletonList("world"));
		Config.set("Sit.Height-Offset", 0.0);

		Config = ConfigDefaults.apply(file, loaded, Config);
	}
}
