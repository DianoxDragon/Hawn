package fr.dianox.hawn.utility.config.configs.commands;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import java.io.File;
import java.io.IOException;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

/**
 * Commands/Announcements.yml (since 1.7.2): /bossbarannouncer and /toast, and the default look of the actions [bossbar] and [toast].
 */
public class AnnouncementsCommandConfig {

	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;

	public static final String[] SECTIONS = {"BossBarAnnouncer", "Toast"};

	public AnnouncementsCommandConfig() {}

	public static void loadConfig(Plugin plugin) {
		pl = plugin;

		file = new File(pl.getDataFolder(), "Commands/Announcements.yml");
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

		Config.set("BossBarAnnouncer.Bar.Color", "PURPLE");
		Config.set("BossBarAnnouncer.Bar.Style", "SOLID");
		Config.set("BossBarAnnouncer.Bar.Stay", 200);
		Config.set("BossBarAnnouncer.Bar.Progress", 1.0);
		Config.set("BossBarAnnouncer.Bar.Countdown", true);
		Config.set("BossBarAnnouncer.Options.Sound-For-All-Players.Enable", true);
		Config.set("BossBarAnnouncer.Options.Sound-For-All-Players.Sound", "BLOCK_NOTE_BLOCK_HARP");
		Config.set("BossBarAnnouncer.Options.Sound-For-All-Players.Volume", 1);
		Config.set("BossBarAnnouncer.Options.Sound-For-All-Players.Pitch", 1);
		Config.set("BossBarAnnouncer.Options.Write-In-The-Chat-The-Announce", false);

		Config.set("Toast.Look.Icon", "PAPER");
		Config.set("Toast.Look.Frame", "TASK");

		Config = ConfigDefaults.apply(file, loaded, Config);
	}
}
