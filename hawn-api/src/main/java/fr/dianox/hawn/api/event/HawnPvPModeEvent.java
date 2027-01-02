package fr.dianox.hawn.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/**
 * A player entered the PvP mode of the lobby, or left it.
 */
public class HawnPvPModeEvent extends HawnPlayerEvent {

	private static final HandlerList HANDLERS = new HandlerList();
	private final boolean fighting;

	public HawnPvPModeEvent(Player player, boolean fighting) {
		super(player);
		this.fighting = fighting;
	}

	/**
	 * @return true: they entered it
	 */
	public boolean isFighting() {
		return fighting;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}
}
