package fr.dianox.hawn.modules.players;

import fr.dianox.hawn.command.CommandConflicts;
import fr.dianox.hawn.command.commands.VanishCommand;
import fr.dianox.hawn.modules.pvp.PvPMode;
import fr.dianox.hawn.modules.ranks.Ranks;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.PlayerToolsConfig;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMMsg;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The players away from their keyboard (since 1.8.1): /afk, or by itself after a while without doing anything. After a
 * longer while, the Actions of Afk.Long can send them to a spawn or to another server.
 */
public final class Afk implements Listener {

	private static final class State {
		// The last thing the player did
		volatile long last = System.currentTimeMillis();
		volatile boolean afk;
		volatile long since;
		// Back because of a command: the /afk that comes right after it must not send them away again
		volatile long woken;
		boolean longDone;
	}

	private static final Map<UUID, State> states = new ConcurrentHashMap<>();
	private static Task timer;

	private static YamlConfiguration cfg() {
		return PlayerToolsConfig.getConfig();
	}

	/**
	 * At startup and /hawn reload.
	 */
	public static void load() {
		Tasks.cancel(timer);
		timer = Tasks.timer(() -> Tasks.forEachPlayer(Afk::check), 20L, 20L);
	}

	public static boolean enabled() {
		return PlayerToolsConfig.on("Afk");
	}

	private static State state(Player p) {
		return states.computeIfAbsent(p.getUniqueId(), k -> new State());
	}

	public static boolean is(Player p) {
		State s = p == null ? null : states.get(p.getUniqueId());
		return s != null && s.afk;
	}

	/* ------------------------------------------------------------------ away and back */

	private static void check(Player p) {
		State s = state(p);
		if (!enabled()) {
			if (s.afk) back(p, s, false);
			return;
		}
		long still = System.currentTimeMillis() - s.last;

		if (!s.afk) {
			// /afk of another plugin (EssentialsX...): it has its own time, one is enough
			if (cfg().getBoolean("Afk.Auto.Enable") && still >= Math.max(5, cfg().getLong("Afk.Auto.After-Seconds", 600)) * 1000L
					&& !PvPMode.in(p) && !p.isDead() && !CommandConflicts.yielded().containsKey("afk")) {
				away(p, s);
			}
			return;
		}
		if (!s.longDone && cfg().getBoolean("Afk.Long.Enable") && still >= Math.max(5, cfg().getLong("Afk.Long.After-Seconds", 1800)) * 1000L) {
			s.longDone = true;
			if (cfg().getBoolean("Afk.Long.Bypass-With-Permission") && p.hasPermission("hawn.afk.bypass")) return;
			MessageUtils.say(p, "Player-Tools.Afk.Long");
			run(p, "Afk.Long.Actions");
		}
	}

	/**
	 * /afk: away, or back.
	 */
	public static void toggle(Player p) {
		State s = state(p);
		if (s.afk) {
			back(p, s, true);
		} else if (System.currentTimeMillis() - s.woken > 250) {
			away(p, s);
		}
	}

	private static void away(Player p, State s) {
		// The time played until now, before it stops being counted
		PlayTime.flush(p);
		s.afk = true;
		s.since = System.currentTimeMillis();
		s.longDone = false;
		MessageUtils.say(p, "Player-Tools.Afk.On");
		announce(p, "Player-Tools.Afk.Announce-On");
		shown(p);
		fr.dianox.hawn.ApiImpl.fire(new fr.dianox.hawn.api.event.HawnAfkEvent(p, true));
		run(p, "Afk.Actions");
	}

	private static void back(Player p, State s, boolean tell) {
		PlayTime.flush(p);
		s.afk = false;
		s.last = System.currentTimeMillis();
		shown(p);
		fr.dianox.hawn.ApiImpl.fire(new fr.dianox.hawn.api.event.HawnAfkEvent(p, false));
		if (!tell) return;
		MessageUtils.say(p, "Player-Tools.Afk.Off");
		announce(p, "Player-Tools.Afk.Announce-Off");
		run(p, "Afk.Back-Actions");
	}

	private static void announce(Player p, String key) {
		if (!cfg().getBoolean("Afk.Announce") || VanishCommand.player_list_vanish.contains(p)) return;
		for (Player other : Bukkit.getOnlinePlayers()) {
			if (other != p) MessageUtils.say(other, key, "%name%", p.getName());
		}
	}

	private static void shown(Player p) {
		if (cfg().getBoolean("Afk.Show-In-Tab-List") && Ranks.enabled()) Ranks.refresh(p, false);
	}

	private static void run(Player p, String path) {
		for (String line : cfg().getStringList(path)) {
			if (!line.trim().isEmpty()) ConfigEventUtils.ExecuteEvent(p, line, "", "", false);
		}
	}

	// The mouse still moves a little after /afk is typed: in this time, only the chat and a command bring the player back
	private static final long SETTLE = 1500L;

	private static void moved(Player p) {
		State s = state(p);
		if (s.afk && System.currentTimeMillis() - s.since < SETTLE) return;
		active(p);
	}

	/**
	 * The player did something. From any thread.
	 */
	public static void active(Player p) {
		State s = state(p);
		s.last = System.currentTimeMillis();
		if (s.afk) {
			Tasks.sync(p, () -> {
				if (s.afk) back(p, s, true);
			});
		}
	}

	/* ------------------------------------------------------------------ what a player does */

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onMove(PlayerMoveEvent e) {
		Location from = e.getFrom();
		Location to = e.getTo();
		if (to == null) return;
		boolean looks = from.getYaw() != to.getYaw() || from.getPitch() != to.getPitch();
		if (!looks) {
			// Pushed by another player, by water or falling is slower than a step, or goes down
			double x = to.getX() - from.getX();
			double y = to.getY() - from.getY();
			double z = to.getZ() - from.getZ();
			if (x * x + z * z < 0.01 && y < 0.2 || e.getPlayer().isInsideVehicle()) return;
		}
		moved(e.getPlayer());
	}

	// A plate walked on or a field crossed is not a click
	@EventHandler(priority = EventPriority.MONITOR)
	public void onInteract(PlayerInteractEvent e) {
		if (e.getAction() != Action.PHYSICAL) moved(e.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onInteract(PlayerInteractEntityEvent e) {
		moved(e.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onCommand(PlayerCommandPreprocessEvent e) {
		State s = state(e.getPlayer());
		if (s.afk) s.woken = System.currentTimeMillis();
		active(e.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onClick(InventoryClickEvent e) {
		if (e.getWhoClicked() instanceof Player) moved((Player) e.getWhoClicked());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onDrop(PlayerDropItemEvent e) {
		moved(e.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onHeld(PlayerItemHeldEvent e) {
		moved(e.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onSneak(PlayerToggleSneakEvent e) {
		moved(e.getPlayer());
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onJoin(PlayerJoinEvent e) {
		states.put(e.getPlayer().getUniqueId(), new State());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onQuit(PlayerQuitEvent e) {
		states.remove(e.getPlayer().getUniqueId());
	}

	/* ------------------------------------------------------------------ placeholders */

	private static String tag(Player p) {
		return is(p) ? MessageUtils.colourTheStuff(ConfigMMsg.getConfig(p).getString("Player-Tools.Afk.Tag", "")) : "";
	}

	/**
	 * After the name in the tab list of the ranks, empty for who is there.
	 */
	public static String tabTag(Player p) {
		return cfg().getBoolean("Afk.Show-In-Tab-List") ? tag(p) : "";
	}

	private static long count() {
		long n = 0;
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (is(p) && !VanishCommand.player_list_vanish.contains(p)) n++;
		}
		return n;
	}

	/**
	 * %afk_players%, and %player_afk%, %player_afk_state%, %player_afk_tag%, %player_afk_time% with a player.
	 */
	public static String placeholders(String str, Player p) {
		if (!str.contains("afk_")) {
			if (p == null || !str.contains("%player_afk%")) return str;
		}
		if (str.contains("%afk_players%")) str = str.replace("%afk_players%", String.valueOf(count()));
		if (p == null || !str.contains("%player_afk")) return str;
		State s = states.get(p.getUniqueId());
		boolean afk = s != null && s.afk;
		return str.replace("%player_afk%", fr.dianox.hawn.utility.PlaceHolders.yesNo(p, afk))
				.replace("%player_afk_state%", afk ? "on" : "off")
				.replace("%player_afk_tag%", tag(p))
				.replace("%player_afk_time%", afk ? fr.dianox.hawn.modules.moderation.Durations.text(System.currentTimeMillis() - s.since) : "");
	}
}
