package fr.dianox.hawn.utility.config.configs.customjoinitem;

import fr.dianox.hawn.utility.config.configs.ModuleFile;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.Collections;

/**
 * CustomJoinItem/Special-PvPMode.yml (since 1.8.0): the sword that turns the PvP on.
 */
public final class SpecialCjiPvPMode {

	private SpecialCjiPvPMode() {}

	private static final ModuleFile FILE = new ModuleFile("CustomJoinItem/Special-PvPMode.yml", SpecialCjiPvPMode::defaults);

	public static void load() {
		FILE.load();
	}

	public static YamlConfiguration getConfig() {
		return FILE.get();
	}

	private static void defaults(YamlConfiguration c) {
		c.set("PvPMode.Enable", true);
		c.set("PvPMode.Option.Hold-Seconds", 3);
		c.set("PvPMode.Option.Leave-Seconds", 3);
		c.set("PvPMode.Option.Combat-Seconds", 10);
		c.set("PvPMode.Option.Quit-In-Combat-Is-A-Death", true);
		c.set("PvPMode.Option.Open-World-PvP", true);
		c.set("PvPMode.Option.Over-Other-Plugins", false);
		c.set("PvPMode.Option.No-Fly", true);
		c.set("PvPMode.Option.Full-Health.On-Enter", true);
		c.set("PvPMode.Option.Full-Health.On-Kill", true);
		c.set("PvPMode.Option.Back-To-Spawn", true);
		c.set("PvPMode.Item.Title", "{lang_text.pvp-sword}");
		c.set("PvPMode.Item.Lore", Collections.singletonList("{lang_text.pvp-sword-lore}"));
		c.set("PvPMode.Item.Material", "IRON_SWORD");
		c.set("PvPMode.Item.Enchantments", new ArrayList<String>());
		c.set("PvPMode.Armor.Enable", true);
		for (String piece : new String[] {"Helmet", "Chestplate", "Leggings", "Boots"}) {
			c.set("PvPMode.Armor." + piece + ".Material", "IRON_" + piece.toUpperCase(java.util.Locale.ROOT));
			c.set("PvPMode.Armor." + piece + ".Enchantments", new ArrayList<String>());
		}
	}
}
