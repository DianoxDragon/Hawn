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
	// Since 1.8.1
	private static final ModuleFile OUTFITS = new ModuleFile("Cosmetics/Outfits.yml", CosmeticsConfig::outfits, "Outfits.List");
	private static final ModuleFile AURAS = new ModuleFile("Cosmetics/Auras.yml", CosmeticsConfig::auras, "Auras.List");
	private static final ModuleFile ARRIVALS = new ModuleFile("Cosmetics/Arrivals.yml", CosmeticsConfig::arrivals, "Arrivals.List");

	public static void load() {
		GENERAL.load();
		TRAILS.load();
		HATS.load();
		OUTFITS.load();
		AURAS.load();
		ARRIVALS.load();
	}

	public static YamlConfiguration getConfig() {
		return GENERAL.get();
	}

	/**
	 * The file of a category: Trails, Hats, Outfits, Auras or Arrivals.
	 */
	public static YamlConfiguration get(String category) {
		switch (category) {
			case "Trails": return TRAILS.get();
			case "Hats": return HATS.get();
			case "Outfits": return OUTFITS.get();
			case "Auras": return AURAS.get();
			default: return ARRIVALS.get();
		}
	}

	private static void general(YamlConfiguration c) {
		c.set("Cosmetics.Enable", true);
		c.set("Cosmetics.Disabled-Worlds", new ArrayList<String>());
		c.set("Cosmetics.Menu.Show-Locked", true);
		c.set("Cosmetics.Menu.Locked-Icon", "GRAY_DYE");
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

	/* ------------------------------------------------------------------ since 1.8.1 */

	private static void outfits(YamlConfiguration c) {
		c.set("Outfits.Enable", true);
		c.set("Outfits.Rainbow-Interval", 4);
		outfit(c, "red", "LEATHER", "200,30,30");
		outfit(c, "orange", "LEATHER", "240,130,20");
		outfit(c, "yellow", "LEATHER", "250,220,50");
		outfit(c, "green", "LEATHER", "70,180,50");
		outfit(c, "blue", "LEATHER", "50,90,220");
		outfit(c, "purple", "LEATHER", "140,50,190");
		outfit(c, "black", "LEATHER", "20,20,20");
		outfit(c, "white", "LEATHER", "250,250,250");
		outfit(c, "gold", "GOLDEN", null);
		outfit(c, "rainbow", "LEATHER", "RAINBOW");
	}

	private static void outfit(YamlConfiguration c, String id, String armour, String color) {
		String path = "Outfits.List." + id + ".";
		c.set(path + "Enable", true);
		c.set(path + "Name", "{lang_text.outfit-" + id + "}");
		c.set(path + "Chestplate", armour + "_CHESTPLATE");
		c.set(path + "Leggings", armour + "_LEGGINGS");
		c.set(path + "Boots", armour + "_BOOTS");
		if (color != null) c.set(path + "Color", color);
	}

	private static void auras(YamlConfiguration c) {
		c.set("Auras.Enable", true);
		c.set("Auras.Interval", 3);
		c.set("Auras.Show-To-Self", true);
		aura(c, "fire", "CAMPFIRE", "RING", 0.8, "FLAME", 1, 0, 0, null);
		aura(c, "magic", "BREWING_STAND", "HELIX", 0.7, "WITCH", 1, 0, 0, null);
		aura(c, "halo", "GLOWSTONE_DUST", "HALO", 0.35, "DUST", 1, 0, 0, "255,215,0");
		aura(c, "rain", "WATER_BUCKET", "CLOUD", 0, "CLOUD", 3, 0.25, 0, null);
		c.set("Auras.List.rain.Second.Shape", "CLOUD");
		c.set("Auras.List.rain.Second.Particle", "FALLING_WATER");
		c.set("Auras.List.rain.Second.Amount", 1);
		c.set("Auras.List.rain.Second.Offset", 0.25);
		c.set("Auras.List.rain.Second.Speed", 0);
		aura(c, "star", "END_ROD", "ORBIT", 0.9, "END_ROD", 1, 0, 0, null);
		aura(c, "love", "RED_DYE", "BODY", 0, "HEART", 1, 0.5, 0, null);
		aura(c, "letters", "ENCHANTED_BOOK", "BODY", 0, "ENCHANT", 6, 0.6, 0.5, null);
		aura(c, "rainbow", "MAGENTA_DYE", "HELIX", 0.7, "DUST", 1, 0, 0, "RAINBOW");
	}

	private static void aura(YamlConfiguration c, String id, String icon, String shape, double radius, String particle, int amount, double offset, double speed, String color) {
		String path = "Auras.List." + id + ".";
		c.set(path + "Enable", true);
		c.set(path + "Name", "{lang_text.aura-" + id + "}");
		c.set(path + "Material", icon);
		c.set(path + "Shape", shape);
		c.set(path + "Radius", radius);
		c.set(path + "Particle", particle);
		c.set(path + "Amount", amount);
		c.set(path + "Offset", offset);
		c.set(path + "Speed", speed);
		if (color != null) c.set(path + "Color", color);
	}

	private static void arrivals(YamlConfiguration c) {
		c.set("Arrivals.Enable", true);
		c.set("Arrivals.Delay", 20);
		c.set("Arrivals.Cooldown-Seconds", 30);
		arrival(c, "fireworks", "FIREWORK_ROCKET", "BODY", 0, 0, "FIREWORK", 80, 0.3, 0.2, "ENTITY_FIREWORK_ROCKET_BLAST", 0.7);
		arrival(c, "portal", "OBSIDIAN", "BODY", 0, 0, "PORTAL", 150, 0.4, 1, "ENTITY_ENDERMAN_TELEPORT", 0.5);
		arrival(c, "fire-spiral", "BLAZE_ROD", "HELIX", 1, 50, "FLAME", 1, 0, 0, "ENTITY_BLAZE_SHOOT", 0.4);
		arrival(c, "hearts", "POPPY", "BODY", 0, 0, "HEART", 15, 0.7, 0, "ENTITY_PLAYER_LEVELUP", 0.5);
		arrival(c, "dragon", "DRAGON_BREATH", "RING", 1.2, 30, "DRAGON_BREATH", 1, 0, 0.01, "ENTITY_ENDER_DRAGON_FLAP", 0.6);
		arrival(c, "totem", "TOTEM_OF_UNDYING", "BODY", 0, 0, "TOTEM_OF_UNDYING", 80, 0.4, 0.4, "ITEM_TOTEM_USE", 0.4);
	}

	private static void arrival(YamlConfiguration c, String id, String icon, String shape, double radius, int duration, String particle, int amount, double offset, double speed,
			String sound, double volume) {
		String path = "Arrivals.List." + id + ".";
		c.set(path + "Enable", true);
		c.set(path + "Name", "{lang_text.arrival-" + id + "}");
		c.set(path + "Material", icon);
		c.set(path + "Shape", shape);
		if (radius > 0) c.set(path + "Radius", radius);
		if (duration > 0) c.set(path + "Duration", duration);
		c.set(path + "Particle", particle);
		c.set(path + "Amount", amount);
		c.set(path + "Offset", offset);
		c.set(path + "Speed", speed);
		c.set(path + "Sound", sound);
		c.set(path + "Volume", volume);
	}

	private static void hat(YamlConfiguration c, String id, String material) {
		String path = "Hats.List." + id + ".";
		c.set(path + "Enable", true);
		c.set(path + "Name", "{lang_text.hat-" + id + "}");
		c.set(path + "Material", material);
		c.set(path + "Lore", new ArrayList<>(Collections.emptyList()));
	}
}
