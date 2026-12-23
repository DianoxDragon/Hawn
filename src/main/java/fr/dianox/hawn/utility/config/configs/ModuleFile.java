package fr.dianox.hawn.utility.config.configs;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.config.ConfigDefaults;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.function.Consumer;

/**
 * A file of a module (since 1.8.0: Moderation/, Cosmetics/): its path, its default values and the lists filled by the
 * admin, in which a deleted example never comes back.
 */
public final class ModuleFile {

	private final String name;
	private final Consumer<YamlConfiguration> defaults;
	private final String[] collections;
	private volatile YamlConfiguration config;

	public ModuleFile(String name, Consumer<YamlConfiguration> defaults, String... collections) {
		this.name = name;
		this.defaults = defaults;
		this.collections = collections;
	}

	/**
	 * At startup and /hawn reload: the file read again, with its missing options.
	 */
	public void load() {
		File file = new File(Main.getInstance().getDataFolder(), name);
		YamlConfiguration d = new YamlConfiguration();
		defaults.accept(d);
		config = ConfigDefaults.apply(file, YamlConfiguration.loadConfiguration(file), d, collections);
	}

	public YamlConfiguration get() {
		if (config == null) {
			load();
		}
		return config;
	}

	public String name() {
		return name;
	}
}
