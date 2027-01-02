package fr.dianox.hawn.api.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

/**
 * An event of Hawn about a player, since 1.9.0.
 */
public abstract class HawnPlayerEvent extends Event {

	private final Player player;

	protected HawnPlayerEvent(Player player) {
		super(!Bukkit.isPrimaryThread());
		this.player = player;
	}

	/**
	 * @return the player of this event
	 */
	public final Player getPlayer() {
		return player;
	}
}
