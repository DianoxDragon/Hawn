package fr.dianox.hawn.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

/**
 * A player is about to open a menu of the Menus folder. Cancelled: it doesn't open.
 */
public class HawnMenuOpenEvent extends HawnPlayerEvent implements Cancellable {

	private static final HandlerList HANDLERS = new HandlerList();
	private final String menu;
	private boolean cancelled;

	public HawnMenuOpenEvent(Player player, String menu) {
		super(player);
		this.menu = menu;
	}

	/**
	 * @return the name of the menu
	 */
	public String getMenu() {
		return menu;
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
