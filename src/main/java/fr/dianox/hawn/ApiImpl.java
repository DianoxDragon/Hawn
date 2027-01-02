package fr.dianox.hawn;

import fr.dianox.hawn.api.HawnAPI;
import fr.dianox.hawn.api.HawnAction;
import fr.dianox.hawn.api.event.HawnTeleportEvent;
import fr.dianox.hawn.command.commands.VanishCommand;
import fr.dianox.hawn.modules.menus.Menus;
import fr.dianox.hawn.modules.music.Music;
import fr.dianox.hawn.modules.parkour.Parkours;
import fr.dianox.hawn.modules.players.Afk;
import fr.dianox.hawn.modules.pvp.PvPMode;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.Lang;
import fr.dianox.hawn.utility.SpawnUtils;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.ConfigSpawn;
import fr.dianox.hawn.utility.config.configs.WarpListConfig;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * What the other plugins get from {@link HawnAPI} (since 1.9.0): the module hawn-api has the interfaces, this is Hawn behind
 * them.
 */
public final class ApiImpl extends HawnAPI implements Listener {

	private static final class Registered {
		final Plugin plugin;
		final HawnAction action;

		Registered(Plugin plugin, HawnAction action) {
			this.plugin = plugin;
			this.action = action;
		}
	}

	private static final Map<String, Registered> actions = new ConcurrentHashMap<>();

	static void start(Plugin hawn) {
		ApiImpl api = new ApiImpl();
		Bukkit.getPluginManager().registerEvents(api, hawn);
		set(api);
	}

	static void stop() {
		actions.clear();
		set(null);
	}

	/* ------------------------------------------------------------------ for Hawn */

	public static void fire(Event event) {
		Bukkit.getPluginManager().callEvent(event);
	}

	/**
	 * Where the player goes after the other plugins had their word, null when one of them cancelled it.
	 */
	public static Location teleporting(Player p, HawnTeleportEvent.Type type, String name, Location to) {
		HawnTeleportEvent e = new HawnTeleportEvent(p, type, name, to);
		fire(e);
		return e.isCancelled() ? null : e.getTo();
	}

	// "coins" of "[coins]: 100" or "[coins]", null when it is not written as an action
	private static String name(String line) {
		int end = line.startsWith("[") ? line.indexOf(']') : -1;
		return end < 2 || line.length() > end + 1 && line.charAt(end + 1) != ':' ? null : line.substring(1, end).toLowerCase(Locale.ROOT);
	}

	public static boolean isAction(String line) {
		String name = actions.isEmpty() ? null : name(line);
		return name != null && actions.containsKey(name);
	}

	/**
	 * @return true when the line was the action of another plugin
	 */
	public static boolean run(Player p, String line) {
		if (!isAction(line)) return false;
		Registered r = actions.get(name(line));
		if (r == null) return true;
		int end = line.indexOf(']') + 2;
		String value = end >= line.length() ? "" : ConfigEventUtils.fill(line.substring(end).trim(), p);
		try {
			r.action.run(p, value);
		} catch (Throwable t) {
			r.plugin.getLogger().log(Level.SEVERE, "The action " + line + " used in Hawn failed", t);
		}
		return true;
	}

	@EventHandler
	public void onDisable(PluginDisableEvent e) {
		actions.values().removeIf(r -> r.plugin == e.getPlugin());
	}

	/* ------------------------------------------------------------------ the API */

	@Override
	public String getVersion() {
		return Main.getInstance().getDescription().getVersion();
	}

	private static Set<String> names(YamlConfiguration c) {
		ConfigurationSection all = c.getConfigurationSection("Coordinated");
		return all == null ? Collections.emptySet() : Collections.unmodifiableSet(new LinkedHashSet<>(all.getKeys(false)));
	}

	private static Location place(YamlConfiguration c, String name) {
		ConfigurationSection s = name == null ? null : c.getConfigurationSection("Coordinated." + name);
		World world = s == null || s.getString("World") == null ? null : Bukkit.getWorld(s.getString("World"));
		return world == null ? null : new Location(world, s.getDouble("X"), s.getDouble("Y"), s.getDouble("Z"), (float) s.getDouble("Yaw"), (float) s.getDouble("Pitch"));
	}

	@Override
	public Set<String> getSpawns() {
		return names(ConfigSpawn.getConfig());
	}

	@Override
	public Location getSpawn(String name) {
		return place(ConfigSpawn.getConfig(), name);
	}

	@Override
	public boolean teleportToSpawn(Player player, String name) {
		return getSpawn(name) != null && SpawnUtils.teleportToSpawnAsync(player, name);
	}

	@Override
	public Set<String> getWarps() {
		return names(WarpListConfig.getConfig());
	}

	@Override
	public Location getWarp(String name) {
		return place(WarpListConfig.getConfig(), name);
	}

	@Override
	public boolean teleportToWarp(Player player, String name) {
		Location to = getWarp(name);
		if (to == null) return false;
		to = teleporting(player, HawnTeleportEvent.Type.WARP, name, to);
		if (to != null) Tasks.teleportAsync(player, to);
		return true;
	}

	@Override
	public Set<String> getMenus() {
		return Collections.unmodifiableSet(new LinkedHashSet<>(Menus.all().keySet()));
	}

	@Override
	public boolean openMenu(Player player, String name) {
		return Menus.open(player, name);
	}

	@Override
	public void runAction(Player player, String line) {
		ConfigEventUtils.ExecuteEvent(player, line, "", "API", false);
	}

	@Override
	public void registerAction(Plugin plugin, String name, HawnAction action) {
		if (plugin == null || action == null) throw new IllegalArgumentException("The plugin and the action are needed");
		if (name == null || !name.matches("[A-Za-z0-9_-]{1,32}")) throw new IllegalArgumentException("The name of an action has letters, numbers, - and _: " + name);
		String key = name.toLowerCase(Locale.ROOT);
		for (String own : ConfigEventUtils.ACTIONS) {
			if (own.toLowerCase(Locale.ROOT).startsWith("[" + key + "]") || own.toLowerCase(Locale.ROOT).startsWith("[" + key + "[")) throw new IllegalArgumentException("[" + name + "] is an action of Hawn");
		}
		Registered before = actions.putIfAbsent(key, new Registered(plugin, action));
		if (before == null) return;
		if (before.plugin != plugin) throw new IllegalArgumentException("[" + name + "] is an action of " + before.plugin.getName());
		actions.put(key, new Registered(plugin, action));
	}

	@Override
	public String getLanguage(Player player) {
		return Lang.of(player);
	}

	@Override
	public boolean isAfk(Player player) {
		return Afk.is(player);
	}

	@Override
	public boolean isInPvPMode(Player player) {
		return PvPMode.in(player);
	}

	@Override
	public boolean isInParkour(Player player) {
		return Parkours.running(player);
	}

	@Override
	public boolean isVanished(Player player) {
		return VanishCommand.player_list_vanish.contains(player);
	}

	@Override
	public Set<String> getSongs() {
		return Collections.unmodifiableSet(new LinkedHashSet<>(Music.ids()));
	}

	@Override
	public boolean playSong(Player player, String song) {
		return Music.playFor(player, song);
	}

	@Override
	public void stopMusic(Player player) {
		Music.off(player);
	}
}
