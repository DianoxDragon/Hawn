package fr.dianox.hawn.modules.windows;

import com.cryptomorin.xseries.XMaterial;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.WindowsConfig;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The rules to accept once, at the first join (since 1.9.0), and [rules] to read them again.
 */
public final class Rules implements Listener {

	private static final String TABLE = "player_rules";
	// Who has not answered yet, and when the rules were shown to them
	private static final Map<UUID, Long> waiting = new ConcurrentHashMap<>();

	private static String version() {
		return WindowsConfig.getConfig().getString("Rules.Version", "1").trim();
	}

	private static boolean accepted(Player p) {
		return version().equals(ConfigPlayerGet.getFile(p.getUniqueId().toString()).getString(TABLE + ".Accepted", ""));
	}

	/**
	 * [rules]: to read. With Enable: true and not accepted yet, to accept.
	 */
	public static void show(Player p) {
		boolean ask = WindowsConfig.getConfig().getBoolean("Rules.Enable") && !accepted(p);
		Window w = new Window(MenuItems.text(p, WindowsConfig.getConfig().getString("Rules.Title", "")));
		for (String line : WindowsConfig.getConfig().getStringList("Rules.Text")) w.text.add(MenuItems.text(p, line));
		if (ask) {
			waiting.put(p.getUniqueId(), System.currentTimeMillis());
			w.closable = false;
			w.button(Windows.text(p, "rules-accept"), null, XMaterial.LIME_WOOL, () -> {
				waiting.remove(p.getUniqueId());
				PlayerOptionSQLClass.saveRow(p, TABLE, "Accepted TEXT", "Accepted", version());
				fr.dianox.hawn.ApiImpl.fire(new fr.dianox.hawn.api.event.HawnRulesAcceptEvent(p, version()));
				run(p, "Rules.Accept-Actions");
			}).image(BedrockImages.yes());
			w.button(Windows.text(p, "rules-refuse"), null, XMaterial.RED_WOOL, () -> {
				run(p, "Rules.Refuse-Actions");
				if (WindowsConfig.getConfig().getBoolean("Rules.Refuse-Kick")) p.kickPlayer(Windows.text(p, "rules-kick"));
				else show(p);
			}).image(BedrockImages.no());
		} else {
			w.button(Windows.text(p, "cosmetics-close"), null, XMaterial.BARRIER, () -> {});
		}
		Windows.show(p, w);
	}

	private static void run(Player p, String path) {
		for (String action : WindowsConfig.getConfig().getStringList(path)) ConfigEventUtils.ExecuteEvent(p, action, "", "Windows", false);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onJoin(PlayerJoinEvent e) {
		if (!WindowsConfig.getConfig().getBoolean("Rules.Enable")) return;
		Player p = e.getPlayer();
		if (accepted(p)) return;
		waiting.put(p.getUniqueId(), System.currentTimeMillis());
		// After the resource pack and the menus of the join
		Tasks.later(p, () -> {
			if (p.isOnline() && !accepted(p)) show(p);
		}, Math.max(1, WindowsConfig.getConfig().getLong("Rules.Delay", 20)));
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		waiting.remove(e.getPlayer().getUniqueId());
	}

	// Another window took the place of the rules: they come back at the first thing the player does
	@EventHandler(priority = EventPriority.LOWEST)
	public void onCommand(PlayerCommandPreprocessEvent e) {
		// A login plugin asks its password first
		if (e.getMessage().matches("(?i)/(l|login|reg|register|2fa|captcha)( .*)?")) return;
		block(e.getPlayer(), e);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onInteract(PlayerInteractEvent e) {
		block(e.getPlayer(), e);
	}

	/**
	 * The chat (first listener): nothing is said before the rules are accepted.
	 */
	public static boolean captureChat(Player p) {
		return again(p);
	}

	private static void block(Player p, Cancellable e) {
		if (again(p)) e.setCancelled(true);
	}

	private static boolean again(Player p) {
		Long at = waiting.get(p.getUniqueId());
		if (at == null) return false;
		if (!WindowsConfig.getConfig().getBoolean("Rules.Enable")) {
			waiting.remove(p.getUniqueId());
			return false;
		}
		if (System.currentTimeMillis() - at > 2000) show(p);
		return true;
	}
}
