package fr.dianox.hawn.modules.cosmetics;

import fr.dianox.hawn.utility.ParticleUtils;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

/**
 * A cosmetic of Cosmetics/ (since 1.8.0): a particle trail or a hat, with its place in the menu.
 */
final class Cosmetic {

	enum Category {
		TRAIL("trail", "Trails"), HAT("hat", "Hats");

		// In the choice of the player and in the permissions
		final String key;
		// The file, its main section and the word of the command
		final String plural;

		Category(String key, String plural) {
			this.key = key;
			this.plural = plural;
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
	// The trails only
	final ParticleUtils.Effect effect;

	Cosmetic(Category category, String id, ConfigurationSection c, ParticleUtils.Effect effect) {
		this.category = category;
		this.id = id;
		this.path = "Cosmetics/" + category.plural + ".yml " + category.plural + ".List." + id;
		this.name = c.getString("Name", id);
		this.material = c.getString("Material", "STONE");
		this.lore = c.getStringList("Lore");
		this.itemModel = c.getString("Item-Model");
		this.customModelData = c.isSet("Custom-Model-Data") ? Integer.valueOf(c.getInt("Custom-Model-Data")) : null;
		this.glow = c.getBoolean("Glow");
		this.effect = effect;
	}

	String permission() {
		return "hawn.cosmetic." + category.key + "." + id;
	}
}
