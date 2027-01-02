package fr.dianox.hawn.api;

import org.bukkit.entity.Player;

/**
 * An action added to Hawn with {@link HawnAPI#registerAction}.
 */
@FunctionalInterface
public interface HawnAction {

	/**
	 * @param player who clicked, joined...
	 * @param value  what is after the colon, with its placeholders replaced; empty without one
	 */
	void run(Player player, String value);
}
