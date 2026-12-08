package fr.dianox.hawn.utility;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XPotion;
import com.cryptomorin.xseries.XSound;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffectType;

import java.util.Optional;
import java.util.logging.Level;

/**
 * Parses materials, sounds and potion types written in the configuration files,
 * whatever the server version is (legacy names are accepted too thanks to XSeries).
 * Unknown values are logged and replaced by a fallback instead of throwing.
 */
public final class XParse {

	private XParse() {}

	public static Material material(String name, String additionalMessage) {
		Material material = parseMaterial(name);

		if (material == null) {
			warn("material", name, additionalMessage);
			return Material.BARRIER;
		}

		return material;
	}

	/**
	 * The material of that name, null when the server has none. XMaterial knows the old names (legacy ones too), but its
	 * list stops at the version it was made for: the blocks and items of the newer versions (26.x) come from the server.
	 */
	public static Material parseMaterial(String name) {
		if (name == null) {
			return null;
		}
		Material material = XMaterial.matchXMaterial(name).map(XMaterial::parseMaterial).orElse(null);
		if (material == null) {
			material = Material.matchMaterial(name.trim());
		}
		return material;
	}

	public static Sound sound(String name, String additionalMessage) {
		Optional<XSound> xSound = name == null ? Optional.empty() : XSound.matchXSound(name);
		Sound sound = xSound.map(XSound::parseSound).orElse(null);

		if (sound == null) {
			warn("sound", name, additionalMessage);
			return XSound.AMBIENT_CAVE.parseSound();
		}

		return sound;
	}

	public static PotionEffectType potion(String name, String additionalMessage) {
		PotionEffectType type = parsePotion(name);

		if (type == null) {
			warn("potion type", name, additionalMessage);
			return XPotion.HUNGER.get();
		}

		return type;
	}

	/**
	 * The potion effect of that name, null when the server has none. Like the materials, XPotion does not know the
	 * effects of the newer versions (FREEZING of 26.4): they come from the server.
	 */
	@SuppressWarnings("deprecation")
	public static PotionEffectType parsePotion(String name) {
		if (name == null) {
			return null;
		}
		PotionEffectType type = XPotion.matchXPotion(name).map(XPotion::get).orElse(null);
		if (type == null) {
			String plain = name.trim();
			if (plain.regionMatches(true, 0, "minecraft:", 0, 10)) {
				plain = plain.substring(10);
			}
			try {
				type = PotionEffectType.getByName(plain.toUpperCase(java.util.Locale.ROOT));
			} catch (RuntimeException ignored) {
				// Not a name the server knows
			}
		}
		return type;
	}

	private static void warn(String what, String name, String additionalMessage) {
		// Once per value, not at each use (a wrong sound of a jump pad warned at every jump); all of them in /hawn debug
		if (!Debug.firstTime(what, name + " " + additionalMessage)) {
			return;
		}
		Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): The " + what + " " + name + " is not recognized, it has been replaced by another " + what);
		Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): Notes: " + additionalMessage);
	}
}
