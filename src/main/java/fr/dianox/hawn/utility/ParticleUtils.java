package fr.dianox.hawn.utility;

import com.cryptomorin.xseries.particles.XParticle;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.logging.Level;

/**
 * The particles written in the configuration files (since 1.5.6): a section with Particle, Amount, Offset, Speed and,
 * for DUST, Color ("255,0,255"). Legacy names are accepted too thanks to XSeries.
 */
public final class ParticleUtils {

	private ParticleUtils() {}

	/**
	 * Shows the particles of the section at this location, to every player nearby. Nothing if the particle is unknown.
	 */
	public static void spawn(Location loc, ConfigurationSection section, String path) {
		if (section == null || loc.getWorld() == null) {
			return;
		}

		Particle particle = particle(section.getString("Particle"), path + ".Particle");
		if (particle == null) {
			return;
		}

		int amount = section.getInt("Amount", 1);
		double offset = section.getDouble("Offset", 0);
		double speed = section.getDouble("Speed", 0);

		Class<?> data = particle.getDataType();
		if (data == Particle.DustOptions.class) {
			loc.getWorld().spawnParticle(particle, loc, amount, offset, offset, offset, speed,
					new Particle.DustOptions(color(section.getString("Color", "255,255,255")), 1));
		} else if (data == Void.class) {
			loc.getWorld().spawnParticle(particle, loc, amount, offset, offset, offset, speed);
		} else if (Debug.firstTime("particle data", path)) {
			Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): The particle " + particle + " needs a block or an item, choose another one");
			Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): Notes: " + path);
		}
	}

	/**
	 * The particles of a section, read once (since 1.8.0: the trails of the cosmetics), shown to one player at a time.
	 */
	public static final class Effect {
		private final Particle particle;
		private final int amount;
		private final double offset;
		private final double speed;
		private final Object data;
		private final boolean rainbow;

		private Effect(Particle particle, ConfigurationSection section, Object data, boolean rainbow) {
			this.particle = particle;
			this.amount = section.getInt("Amount", 1);
			this.offset = section.getDouble("Offset", 0);
			this.speed = section.getDouble("Speed", 0);
			this.data = data;
			this.rainbow = rainbow;
		}

		/**
		 * The data of the next particles: the colour, another one at each call for RAINBOW.
		 */
		public Object data() {
			return rainbow ? new Particle.DustOptions(rainbow(), 1)
					: data;
		}

		public void show(Player viewer, Location loc, Object data) {
			viewer.spawnParticle(particle, loc, amount, offset, offset, offset, speed, data);
		}
	}

	/**
	 * @return null when the server doesn't have this particle, or when it needs a block or an item (the console is told)
	 */
	public static Effect effect(ConfigurationSection section, String path) {
		Particle particle = particle(section.getString("Particle"), path + ".Particle");
		if (particle == null) {
			return null;
		}

		String color = section.getString("Color", "255,255,255").trim();
		Class<?> type = particle.getDataType();
		if (type == Void.class) return new Effect(particle, section, null, false);
		if (type == Particle.DustOptions.class) {
			return new Effect(particle, section, new Particle.DustOptions(color(color), 1), color.equalsIgnoreCase("RAINBOW"));
		}
		// The newer versions: a colour (ENTITY_EFFECT, FLASH) or a size (DRAGON_BREATH)
		if (type == Color.class) return new Effect(particle, section, color(color), false);
		if (type == Float.class) return new Effect(particle, section, 1F, false);

		if (Debug.firstTime("particle data", path)) {
			Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): The particle " + particle + " needs a block or an item, choose another one");
			Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): Notes: " + path);
		}
		return null;
	}

	private static Particle particle(String name, String path) {
		Optional<XParticle> xParticle = name == null ? Optional.empty() : XParticle.of(name);
		Particle particle = xParticle.map(XParticle::get).orElse(null);

		if (particle == null && Debug.firstTime("particle", name + " " + path)) {
			Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): The particle " + name + " is not recognized, no particle is shown");
			Bukkit.getLogger().log(Level.WARNING, "Hawn | (Configuration error): Notes: " + path);
		}

		return particle;
	}

	/**
	 * The colour of RAINBOW now: all of them in three seconds.
	 */
	public static Color rainbow() {
		return Color.fromRGB(java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000L / 3000F, 1F, 1F) & 0xFFFFFF);
	}

	// "255,0,255": white if it can't be read
	public static Color color(String rgb) {
		try {
			String[] parts = rgb.replace(" ", "").split(",");
			return Color.fromRGB(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
		} catch (RuntimeException e) {
			return Color.WHITE;
		}
	}
}
