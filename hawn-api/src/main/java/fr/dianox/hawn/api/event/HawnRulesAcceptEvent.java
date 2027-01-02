package fr.dianox.hawn.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/**
 * A player accepted the rules of the server (Windows.yml).
 */
public class HawnRulesAcceptEvent extends HawnPlayerEvent {

	private static final HandlerList HANDLERS = new HandlerList();
	private final String version;

	public HawnRulesAcceptEvent(Player player, String version) {
		super(player);
		this.version = version;
	}

	/**
	 * @return the version of the rules
	 */
	public String getVersion() {
		return version;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}
}
