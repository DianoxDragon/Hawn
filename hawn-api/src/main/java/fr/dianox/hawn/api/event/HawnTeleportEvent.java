package fr.dianox.hawn.api.event;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

/**
 * Hawn is about to teleport a player to a spawn or to a warp. Cancelled: the player stays there.
 */
public class HawnTeleportEvent extends HawnPlayerEvent implements Cancellable {

	private static final HandlerList HANDLERS = new HandlerList();

	public enum Type { SPAWN, WARP }

	private final Type type;
	private final String name;
	private Location to;
	private boolean cancelled;

	public HawnTeleportEvent(Player player, Type type, String name, Location to) {
		super(player);
		this.type = type;
		this.name = name;
		this.to = to;
	}

	/**
	 * @return a spawn or a warp
	 */
	public Type getType() {
		return type;
	}

	/**
	 * @return the name of the spawn or of the warp
	 */
	public String getName() {
		return name;
	}

	/**
	 * @return where the player goes, can be changed
	 */
	public Location getTo() {
		return to;
	}

	public void setTo(Location to) {
		this.to = to;
	}

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	@Override
	public void setCancelled(boolean cancel) {
		cancelled = cancel;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}
}
