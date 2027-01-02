package fr.dianox.hawn.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/**
 * A player is now away, or back.
 */
public class HawnAfkEvent extends HawnPlayerEvent {

	private static final HandlerList HANDLERS = new HandlerList();
	private final boolean afk;

	public HawnAfkEvent(Player player, boolean afk) {
		super(player);
		this.afk = afk;
	}

	/**
	 * @return true: away
	 */
	public boolean isAfk() {
		return afk;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}
}
