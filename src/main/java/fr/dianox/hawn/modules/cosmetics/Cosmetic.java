package fr.dianox.hawn.modules.cosmetics;

import com.cryptomorin.xseries.XMaterial;
import fr.dianox.hawn.modules.cosmetics.Worn.Place;
import fr.dianox.hawn.utility.ParticleUtils;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A cosmetic of Cosmetics/ (since 1.8.0): a particle trail or a hat, and since 1.8.1 an outfit, an aura or an arrival, with
 * its place in the menu.
 */
final class Cosmetic {

	enum Category {
		TRAIL("trail", "Trails", XMaterial.GOLDEN_BOOTS), HAT("hat", "Hats", XMaterial.GOLDEN_HELMET),
		// Since 1.8.1
		OUTFIT("outfit", "Outfits", XMaterial.GOLDEN_CHESTPLATE), AURA("aura", "Auras", XMaterial.NETHER_STAR),
		ARRIVAL("arrival", "Arrivals", XMaterial.FIREWORK_ROCKET);

		// In the choice of the player and in the permissions
		final String key;
		// The file, its main section and the word of the command
		final String plural;
		// The tab of the menu
		final XMaterial icon;

		Category(String key, String plural, XMaterial icon) {
			this.key = key;
			this.plural = plural;
			this.icon = icon;
		}

		static Category of(String word) {
			for (Category c : values()) {
				if (c.plural.equalsIgnoreCase(word)) return c;
			}
			return null;
		}
	}

	final Category category;
	final String id;
	final String path;
	final String name;
	final String material;
	final List<String> lore;
	final String itemModel;
	final Integer customModelData;
	final boolean glow;
	// The trails, the auras and the arrivals
	final ParticleUtils.Effect effect;
	final Shape shape;
	final double radius;
	// A second effect of an aura: the rain under the cloud
	Cosmetic second;
	// The arrivals: how long, in ticks, and the sound
	final int duration;
	final String sound;
	final float volume;
	// The outfits: the material of each piece, their colour (null: the one of the leather)
	final Map<Place, String> pieces;
	final String color;

	Cosmetic(Category category, String id, ConfigurationSection c, ParticleUtils.Effect effect) {
		this.category = category;
		this.id = id;
		this.path = "Cosmetics/" + category.plural + ".yml " + category.plural + ".List." + id;
		this.name = c.getString("Name", id);
		this.pieces = category == Category.OUTFIT ? pieces(c) : Collections.emptyMap();
		this.material = c.getString("Material", pieces.getOrDefault(Place.CHESTPLATE, "STONE"));
		this.lore = c.getStringList("Lore");
		this.itemModel = c.getString("Item-Model");
		this.customModelData = c.isSet("Custom-Model-Data") ? Integer.valueOf(c.getInt("Custom-Model-Data")) : null;
		this.glow = c.getBoolean("Glow");
		this.effect = effect;
		this.shape = Shape.of(c.getString("Shape"));
		this.radius = c.getDouble("Radius", 0.8);
		this.duration = Math.min(200, c.getInt("Duration", 0));
		this.sound = c.getString("Sound", "").trim();
		this.volume = (float) c.getDouble("Volume", 0.7);
		this.color = c.getString("Color");
	}

	private static Map<Place, String> pieces(ConfigurationSection c) {
		Map<Place, String> found = new EnumMap<>(Place.class);
		for (Place place : Place.values()) {
			String material = c.getString(place.option, "").trim();
			if (!material.isEmpty() && !material.equalsIgnoreCase("NONE")) found.put(place, material);
		}
		return found;
	}

	boolean rainbow() {
		return color != null && color.trim().equalsIgnoreCase("RAINBOW");
	}

	String permission() {
		return "hawn.cosmetic." + category.key + "." + id;
	}
}
