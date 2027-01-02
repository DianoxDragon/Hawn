package fr.dianox.hawn.utility.config.configs;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;

/**
 * Music/Music.yml (since 1.9.0). The .nbs files are in Music/Songs.
 */
public final class MusicConfig {

	private MusicConfig() {}

	private static final ModuleFile FILE = new ModuleFile("Music/Music.yml", MusicConfig::defaults, "Music.Songs", "Music.Instruments");

	public static void load() {
		FILE.load();
	}

	public static YamlConfiguration getConfig() {
		return FILE.get();
	}

	private static void defaults(YamlConfiguration c) {
		c.set("Music.Enable", true);
		c.set("Music.Disabled-Worlds", new ArrayList<String>());
		c.set("Music.Volume", 60);
		c.set("Music.Sound-Category", "RECORDS");
		c.set("Music.Stereo", true);
		c.set("Music.Now-Playing", "ACTIONBAR");
		c.set("Music.On-Join.Play", "NONE");
		c.set("Music.On-Join.Delay", 40);
		c.set("Music.On-Join.Keep-Choice", true);
		c.set("Music.Radio.Enable", true);
		c.set("Music.Radio.Shuffle", true);
		c.set("Music.Radio.Songs", new ArrayList<String>());
		c.set("Music.Discs", true);
		c.set("Music.Menu.Show-Locked", true);
		c.set("Music.Command.Enable", true);
		c.set("Music.Command.Disable-Message", true);
		c.set("Music.Command.DISABLE_THE_COMMAND_COMPLETELY", false);
		c.set("Music.Songs.ode-to-joy.Name", "&eOde to Joy");
		c.set("Music.Songs.ode-to-joy.Author", "Ludwig van Beethoven");
		c.set("Music.Songs.ode-to-joy.Permission", false);
		c.createSection("Music.Instruments");
	}
}
