package fr.dianox.hawn.modules.editor;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.config.YamlEdit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

/**
 * A file the editor changes: read again from the disk each time (the owner can have it open in a text editor too),
 * copied first, and only its changed lines are written.
 */
final class Doc {

	final File file;
	// From the folder of Hawn: Menus/servers.yml
	final String name;
	private final Runnable changed;

	Doc(String name, Runnable changed) {
		this.name = name;
		this.file = new File(Main.getInstance().getDataFolder(), name);
		this.changed = changed;
	}

	/**
	 * What the file says now, null when it can't be read (deleted, YAML error).
	 */
	YamlConfiguration yaml() {
		YamlConfiguration c = new YamlConfiguration();
		try {
			c.load(file);
			return c;
		} catch (IOException | InvalidConfigurationException e) {
			return null;
		}
	}

	/**
	 * @return false when nothing was written: the player is told why
	 */
	synchronized boolean edit(Player p, Consumer<YamlEdit> change) {
		if (!Editor.allowed(p, this)) {
			return false;
		}
		try {
			YamlEdit y = YamlEdit.read(file);
			String before = y.text();
			change.accept(y);
			if (!y.text().equals(before)) {
				Backups.before(file, name);
				y.save();
				changed.run();
				Main.getInstance().getLogger().info(p.getName() + " changed " + name + " with the editor");
			}
			return true;
		} catch (IOException | IllegalStateException e) {
			Editor.say(p, "refused", name, String.valueOf(e.getMessage()));
			return false;
		}
	}
}
