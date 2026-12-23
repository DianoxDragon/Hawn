package fr.dianox.hawn.utility.config.configs;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.Collections;

/**
 * The files of Cosmetics/ (since 1.8.0): the general options, and one file per category.
 */
public final class CosmeticsConfig {

	private CosmeticsConfig() {}

	private static final ModuleFile GENERAL = new ModuleFile("Cosmetics/Cosmetics.yml", CosmeticsConfig::general);
	private static final ModuleFile TRAILS = new ModuleFile("Cosmetics/Trails.yml", CosmeticsConfig::trails, "Trails.List");
	private static final ModuleFile HATS = new ModuleFile("Cosmetics/Hats.yml", CosmeticsConfig::hats, "Hats.List");

	public static void load() {
		GENERAL.load();
		TRAILS.load();
		HATS.load();
	}

	public static YamlConfiguration getConfig() {
		return GENERAL.get();
	}

	public static YamlConfiguration getTrails() {
		return TRAILS.get();
	}

	public static YamlConfiguration getHats() {
		return HATS.get();
	}

	private static void general(YamlConfiguration c) {
		c.set("Cosmetics.Enable", true);
		c.set("Cosmetics.Disabled-Worlds", new ArrayList<String>());
		c.set("Cosmetics.Menu.Show-Locked", true);
		c.set("Cosmetics.Command.Enable", true);
		c.set("Cosmetics.Command.Disable-Message", true);
		c.set("Cosmetics.Command.DISABLE_THE_COMMAND_COMPLETELY", false);
	}

	private static void trails(YamlConfiguration c) {
		c.set("Trails.Enable", true);
		c.set("Trails.Interval", 2);
		c.set("Trails.Only-When-Moving", true);
		trail(c, "flame", "BLAZE_POWDER", "FLAME", 1, 0.1, 0.01, null);
		trail(c, "soul-flame", "SOUL_TORCH", "SOUL_FIRE_FLAME", 1, 0.1, 0.01, null);
		trail(c, "hearts", "POPPY", "HEART", 1, 0.3, 0, null);
		trail(c, "notes", "NOTE_BLOCK", "NOTE", 1, 0.3, 1, null);
		trail(c, "cloud", "WHITE_WOOL", "CLOUD", 1, 0.1, 0.01, null);
		trail(c, "snow", "SNOWBALL", "ITEM_SNOWBALL", 2, 0.2, 0, null);
		trail(c, "stars", "END_ROD", "END_ROD", 1, 0.1, 0.01, null);
		trail(c, "magic", "CAULDRON", "WITCH", 2, 0.2, 0, null);
		trail(c, "letters", "ENCHANTING_TABLE", "ENCHANT", 4, 0.3, 0.5, null);
		trail(c, "emerald", "EMERALD", "HAPPY_VILLAGER", 2, 0.3, 0, null);
		trail(c, "redstone", "REDSTONE", "DUST", 2, 0.2, 0, "255,0,0");
		trail(c, "rainbow", "MAGENTA_DYE", "DUST", 2, 0.2, 0, "RAINBOW");
	}

	private static void trail(YamlConfiguration c, String id, String icon, String particle, int amount, double offset, double speed, String color) {
		String path = "Trails.List." + id + ".";
		c.set(path + "Enable", true);
		c.set(path + "Name", "{lang_text.trail-" + id + "}");
		c.set(path + "Material", icon);
		c.set(path + "Particle", particle);
		c.set(path + "Amount", amount);
		c.set(path + "Offset", offset);
		c.set(path + "Speed", speed);
		if (color != null) c.set(path + "Color", color);
	}

	private static void hats(YamlConfiguration c) {
		c.set("Hats.Enable", true);
		hat(c, "tnt", "TNT");
		hat(c, "glass", "GLASS");
		hat(c, "melon", "MELON");
		hat(c, "cake", "CAKE");
		hat(c, "slime", "SLIME_BLOCK");
		hat(c, "beacon", "BEACON");
		hat(c, "jukebox", "JUKEBOX");
		hat(c, "books", "BOOKSHELF");
		hat(c, "skeleton", "SKELETON_SKULL");
		hat(c, "creeper", "CREEPER_HEAD");
		hat(c, "dragon", "DRAGON_HEAD");
		hat(c, "twin", "head:%player%");
	}

	private static void hat(YamlConfiguration c, String id, String material) {
		String path = "Hats.List." + id + ".";
		c.set(path + "Enable", true);
		c.set(path + "Name", "{lang_text.hat-" + id + "}");
		c.set(path + "Material", material);
		c.set(path + "Lore", new ArrayList<>(Collections.emptyList()));
	}
}
