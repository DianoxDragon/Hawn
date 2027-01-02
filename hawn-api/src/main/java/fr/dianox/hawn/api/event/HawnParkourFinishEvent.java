package fr.dianox.hawn.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/**
 * A player finished a parkour of Hawn.
 */
public class HawnParkourFinishEvent extends HawnPlayerEvent {

	private static final HandlerList HANDLERS = new HandlerList();
	private final String parkour;
	private final long millis;

	public HawnParkourFinishEvent(Player player, String parkour, long millis) {
		super(player);
		this.parkour = parkour;
		this.millis = millis;
	}

	/**
	 * @return the name of the parkour
	 */
	public String getParkour() {
		return parkour;
	}

	/**
	 * @return the time of the player, in milliseconds
	 */
	public long getMillis() {
		return millis;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}
}
