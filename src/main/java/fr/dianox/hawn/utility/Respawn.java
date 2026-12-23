package fr.dianox.hawn.utility;

import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * The respawn of a player without the death screen (since 1.8.0).
 */
public final class Respawn {

	private Respawn() {}

	/**
	 * On the thread of the player. The recent servers protect a dead player until their game asks for the respawn,
	 * and Spigot and Folia forget to end it when a plugin does the respawn: nothing could hurt the player any more until
	 * they left the server. Paper ends it by itself.
	 */
	public static void now(Player p) {
		p.spigot().respawn();

		try {
			Object handle = p.getClass().getMethod("getHandle").invoke(p);
			Field connection = handle.getClass().getField("connection");
			Object listener = connection.get(handle);
			for (Class<?> c = listener.getClass(); c != null; c = c.getSuperclass()) {
				for (Method m : c.getDeclaredMethods()) {
					if (m.getName().equals("restartClientLoadTimerAfterRespawn") && m.getParameterCount() == 0) {
						m.setAccessible(true);
						m.invoke(listener);
						return;
					}
				}
			}
		} catch (ReflectiveOperationException | RuntimeException ignored) {
			// A version without this protection, or whose names are hidden
		}
	}
}
