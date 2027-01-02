package fr.dianox.hawn.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Set;

/**
 * The API of Hawn, since 1.9.0. In plugin.yml: {@code depend: [Hawn]} or {@code softdepend: [Hawn]}, then:
 * <pre>
 * HawnAPI.get().openMenu(player, "servers");
 * </pre>
 * The methods that take a player are called on the main thread, or on the thread of this player on Folia.
 */
public abstract class HawnAPI {

	private static volatile HawnAPI instance;

	/**
	 * @return the API, once Hawn is enabled
	 * @throws IllegalStateException Hawn is not enabled
	 */
	public static HawnAPI get() {
		HawnAPI api = instance;
		if (api == null) throw new IllegalStateException("Hawn is not enabled: add it to depend or softdepend in plugin.yml");
		return api;
	}

	/**
	 * @return true when Hawn is enabled
	 */
	public static boolean isAvailable() {
		return instance != null;
	}

	/**
	 * For Hawn only.
	 */
	protected static void set(HawnAPI api) {
		instance = api;
	}

	/**
	 * @return the version of Hawn, "1.9.0-Beta"
	 */
	public abstract String getVersion();

	/* ------------------------------------------------------------------ spawns and warps */

	/**
	 * @return the names of the spawns of Hawn
	 */
	public abstract Set<String> getSpawns();

	/**
	 * @return where this spawn is, null when it doesn't exist or its world is not loaded
	 */
	public abstract Location getSpawn(String name);

	/**
	 * @return false when this spawn doesn't exist or its world is not loaded
	 */
	public abstract boolean teleportToSpawn(Player player, String name);

	/**
	 * @return the names of the warps of Hawn
	 */
	public abstract Set<String> getWarps();

	/**
	 * @return where this warp is, null when it doesn't exist or its world is not loaded
	 */
	public abstract Location getWarp(String name);

	/**
	 * Without the message of /warp.
	 *
	 * @return false when this warp doesn't exist or its world is not loaded
	 */
	public abstract boolean teleportToWarp(Player player, String name);

	/* ------------------------------------------------------------------ menus and actions */

	/**
	 * @return the names of the menus of the Menus folder
	 */
	public abstract Set<String> getMenus();

	/**
	 * Opens a menu, with its permission and its worlds: a chest, a dialog or a form, as for a command.
	 *
	 * @return false when it doesn't exist or the player can't open it (they are told why)
	 */
	public abstract boolean openMenu(Player player, String name);

	/**
	 * Runs a line as in the files of Hawn: an action ("[sound]: ENTITY_PLAYER_LEVELUP") or a message.
	 */
	public abstract void runAction(Player player, String line);

	/**
	 * Adds an action to the menus, the join items, the NPCs... {@code registerAction(this, "coins", (player, value) -> ...)}
	 * runs for {@code [coins]} and {@code [coins]: 100}. It goes away with your plugin.
	 *
	 * @param name letters, numbers, - and _
	 * @throws IllegalArgumentException this name is written wrong, or it is an action of Hawn or of another plugin
	 */
	public abstract void registerAction(Plugin plugin, String name, HawnAction action);

	/* ------------------------------------------------------------------ players */

	/**
	 * @return the language of the player in Hawn, "fr_FR"
	 */
	public abstract String getLanguage(Player player);

	/**
	 * @return true when the player is away (/afk, or automatically)
	 */
	public abstract boolean isAfk(Player player);

	/**
	 * @return true when the player is in the PvP mode of the lobby
	 */
	public abstract boolean isInPvPMode(Player player);

	/**
	 * @return true when the player runs a parkour of Hawn
	 */
	public abstract boolean isInParkour(Player player);

	/**
	 * @return true when the player is vanished with Hawn
	 */
	public abstract boolean isVanished(Player player);

	/* ------------------------------------------------------------------ music */

	/**
	 * @return the words of the songs, as in /music play
	 */
	public abstract Set<String> getSongs();

	/**
	 * Plays a song for this player only, in place of what they listen to.
	 *
	 * @return false when there is no such song, or the music is off in Hawn
	 */
	public abstract boolean playSong(Player player, String song);

	/**
	 * Stops the music of the player, the radio too.
	 */
	public abstract void stopMusic(Player player);
}
