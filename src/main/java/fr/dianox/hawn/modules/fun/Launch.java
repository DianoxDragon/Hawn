package fr.dianox.hawn.modules.fun;

import fr.dianox.hawn.utility.XParse;
import fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /launch and the action [launch] (since 1.7.1): the player is thrown where they look, Power forward and Height up.
 * With No-Fall-Damage, their next fall in the 10 seconds after is not hurting.
 */
public final class Launch implements Listener {

	// The highest values: more makes the server think the player cheats, and kick them
	private static final double MAX = 10;
	private static final long FALL_PROTECTION_MILLIS = 10_000L;

	// The players launched -> when
	private static final Map<UUID, Long> launched = new ConcurrentHashMap<>();

	public static double defaultPower() {
		return LobbyFunCommandConfig.getConfig().getDouble("Launch.Power", 2.0);
	}

	public static double defaultHeight() {
		return LobbyFunCommandConfig.getConfig().getDouble("Launch.Height", 1.0);
	}

	public static void launch(Player p, double power, double height) {
		power = Math.max(-MAX, Math.min(MAX, power));
		height = Math.max(-MAX, Math.min(MAX, height));
		Vector v = p.getLocation().getDirection().multiply(power).setY(height);
		p.setVelocity(v);

		if (LobbyFunCommandConfig.getConfig().getBoolean("Launch.No-Fall-Damage", true)) {
			launched.put(p.getUniqueId(), System.currentTimeMillis());
		}

		String sound = LobbyFunCommandConfig.getConfig().getString("Launch.Sound", "");
		if (sound != null && !sound.trim().isEmpty() && !sound.equalsIgnoreCase("none")) {
			p.getWorld().playSound(p.getLocation(), XParse.sound(sound.trim(), "Commands/Lobby-Fun.yml, Launch.Sound"), 1f, 1f);
		}
	}

	/**
	 * [launch] with the values of Lobby-Fun.yml, or [launch]: &lt;power&gt; &lt;height&gt;.
	 */
	public static void action(Player p, String args) {
		String[] parts = args.trim().isEmpty() ? new String[0] : args.trim().split("\\s+");
		launch(p, parts.length > 0 ? number(parts[0], defaultPower()) : defaultPower(),
				parts.length > 1 ? number(parts[1], defaultHeight()) : defaultHeight());
	}

	public static double number(String text, double def) {
		try {
			return Double.parseDouble(text.trim().replace(',', '.'));
		} catch (NumberFormatException e) {
			return def;
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onFall(EntityDamageEvent e) {
		if (e.getCause() != EntityDamageEvent.DamageCause.FALL || !(e.getEntity() instanceof Player)) {
			return;
		}
		Long when = launched.remove(e.getEntity().getUniqueId());
		if (when != null && System.currentTimeMillis() - when <= FALL_PROTECTION_MILLIS) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		launched.remove(e.getPlayer().getUniqueId());
	}
}
