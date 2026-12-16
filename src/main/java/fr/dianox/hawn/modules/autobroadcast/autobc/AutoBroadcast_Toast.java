package fr.dianox.hawn.modules.autobroadcast.autobc;

import fr.dianox.hawn.modules.announce.Announce;
import fr.dianox.hawn.modules.announce.ToastLook;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.XParse;
import fr.dianox.hawn.utility.config.configs.AutoBroadcastConfig;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The toasts of the auto broadcast (since 1.7.2): Config.Toasts of AutoBroadcast.yml.
 */
public class AutoBroadcast_Toast implements Runnable {

	private final List<String> names;
	private int current = 0;

	public AutoBroadcast_Toast(ConfigurationSection messages) {
		names = new ArrayList<>(messages.getKeys(false));
	}

	@Override
	public void run() {
		if (names.isEmpty()) {
			return;
		}
		YamlConfiguration c = AutoBroadcastConfig.getConfig();
		if (c.getBoolean("Config.Toasts.Random")) {
			current = ThreadLocalRandom.current().nextInt(names.size());
		}
		String path = "Config.Toasts.messages." + names.get(current % names.size());
		current = (current + 1) % names.size();

		String message = c.getString(path + ".Message");
		if (message == null) {
			return;
		}
		ToastLook look = new ToastLook();
		look.icon(c.getString(path + ".Icon", c.getString("Config.Toasts.Options-Default.Icon", "")));
		look.frame(c.getString(path + ".Frame", c.getString("Config.Toasts.Options-Default.Frame", "")));
		Sound sound = c.isSet(path + ".Sound") ? XParse.sound(c.getString(path + ".Sound"), path + ".Sound") : null;

		boolean permission = c.getBoolean("Config.Toasts.Use-Permission-To-Get-Messages");
		boolean everywhere = c.getBoolean("Config.Toasts.World.All_World");
		List<String> worlds = c.getStringList("Config.Toasts.World.Worlds");
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (permission && !p.hasPermission("hawn.get.autobroadcast_toasts")) continue;
			if (!PlayerOptionSQLClass.GetSQLPOautobc(p).equalsIgnoreCase("TRUE")) continue;
			if (!everywhere && !AutoBroadcast.inWorlds(p.getWorld().getName(), worlds)) continue;

			Announce.toast(p, message, look);
			if (sound != null) {
				Tasks.sync(p, () -> p.playSound(p.getLocation(), sound, 1, 1));
			}
		}
	}
}
