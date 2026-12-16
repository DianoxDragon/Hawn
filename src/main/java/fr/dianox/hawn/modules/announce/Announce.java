package fr.dianox.hawn.modules.announce;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.hook.HooksManager;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.ActionBar;
import fr.dianox.hawn.utility.Debug;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.PlaceHolders;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The announcements in a boss bar and in a toast, the little window at the top right of the screen (since 1.7.2): the
 * commands /bossbarannouncer and /toast, the actions [bossbar] and [toast], and the toasts of the auto broadcast.
 */
public final class Announce {

	private Announce() {}

	/* ------------------------------------------------------------------ the boss bar */

	private static final class Shown {
		final BossBar bar;
		Task task;

		Shown(BossBar bar) {
			this.bar = bar;
		}
	}

	// Its own bar, under the one of the join or of the auto broadcast (BossBarApi): an announcement never removes them
	private static final Map<UUID, Shown> BARS = new ConcurrentHashMap<>();

	// The bar goes down this often, the client smooths it
	private static final int STEP = 5;

	/**
	 * A bar for this player, with their placeholders, in place of the announcement still on their screen.
	 */
	public static void bar(Player p, String text, BarLook look) {
		Tasks.sync(p, () -> {
			if (!p.isOnline()) {
				return;
			}
			hideBar(p);

			BossBar bar = Bukkit.createBossBar(fill(p, text), look.color, look.style);
			bar.setProgress(look.progress);
			bar.addPlayer(p);
			Shown shown = new Shown(bar);
			BARS.put(p.getUniqueId(), shown);

			if (!look.countdown) {
				shown.task = Tasks.later(p, () -> end(p, shown), look.ticks);
				return;
			}
			int[] left = {look.ticks};
			shown.task = Tasks.timer(p, () -> {
				left[0] -= STEP;
				if (left[0] <= 0) {
					end(p, shown);
				} else {
					bar.setProgress(look.progress * left[0] / look.ticks);
				}
			}, STEP, STEP);
		});
	}

	private static void end(Player p, Shown shown) {
		BARS.remove(p.getUniqueId(), shown);
		remove(shown);
	}

	private static void remove(Shown shown) {
		Tasks.cancel(shown.task);
		shown.bar.removeAll();
	}

	/**
	 * @return true when an announcement was on the screen of the player
	 */
	public static boolean hideBar(Player p) {
		Shown shown = BARS.remove(p.getUniqueId());
		if (shown == null) {
			return false;
		}
		remove(shown);
		return true;
	}

	public static void hideBars() {
		for (Shown shown : BARS.values()) {
			remove(shown);
		}
		BARS.clear();
	}

	/* ------------------------------------------------------------------ the toast */

	public static boolean toastAvailable() {
		return Bukkit.getPluginManager().isPluginEnabled("packetevents");
	}

	/**
	 * A toast for this player, with their placeholders. Without the plugin PacketEvents, the text goes in the action bar.
	 */
	public static void toast(Player p, String text, ToastLook look) {
		Tasks.sync(p, () -> {
			if (!p.isOnline()) {
				return;
			}
			String title = fill(p, text);

			if (toastAvailable()) {
				try {
					ToastPackets.send(p, title, icon(p, look), look.frame);
					return;
				} catch (RuntimeException | LinkageError e) {
					// A PacketEvents older than its advancements, an item it can't write...
					Debug.hidden("Toast " + look.icon, e);
				}
			} else if (Debug.firstTime("toast", "packetevents")) {
				Main.getInstance().getLogger().warning("The toasts need the plugin PacketEvents (https://modrinth.com/plugin/packetevents): their text is shown in the action bar");
			}
			ActionBar.sendActionBar(Main.getInstance(), p, title, 100);
		});
	}

	// Never an empty item: the client would leave the server
	private static ItemStack icon(Player p, ToastLook look) {
		ItemStack item = null;
		if (ToastLook.problem(look.icon) == null) {
			try {
				item = MenuItems.base(p, look.icon, 1, "Toast " + look.icon);
			} catch (RuntimeException e) {
				Debug.hidden("Toast " + look.icon, e);
			}
		}
		return item == null || item.getType() == Material.AIR || !item.getType().isItem() ? new ItemStack(Material.PAPER) : item;
	}

	/* ------------------------------------------------------------------ the actions */

	/**
	 * [bossbar]: text or [bossbar[RED,SEGMENTED_10,200]]: text, [toast]: text or [toast[DIAMOND,CHALLENGE]]: text.
	 * @return true when the line was one of them
	 */
	public static boolean action(Player p, String line) {
		if (line.startsWith("[bossbar]: ")) {
			bar(p, line.substring("[bossbar]: ".length()), new BarLook());
			return true;
		}
		if (line.startsWith("[toast]: ")) {
			toast(p, line.substring("[toast]: ".length()), new ToastLook());
			return true;
		}

		String[] parts = split(line, "[bossbar[");
		if (parts != null) {
			// A wrong option is left out (and shown by /hawn debug): the announcement is still made
			BarLook look = new BarLook();
			for (String option : parts[0].split("[,;]")) {
				look.option(option);
			}
			bar(p, parts[1], look);
			return true;
		}
		parts = split(line, "[toast[");
		if (parts != null) {
			ToastLook look = new ToastLook();
			for (String option : parts[0].split("[,;]")) {
				look.option(option);
			}
			toast(p, parts[1], look);
			return true;
		}
		return false;
	}

	/**
	 * For /hawn debug: what is wrong with one of these actions, null when nothing is.
	 */
	public static String problem(String line) {
		boolean bar = line.startsWith("[bossbar[");
		if (!bar && !line.startsWith("[toast[")) {
			return null;
		}
		String[] parts = split(line, bar ? "[bossbar[" : "[toast[");
		if (parts == null) {
			return "\"]]: \" missing after " + (bar ? "[bossbar[" : "[toast[");
		}
		BarLook barLook = new BarLook();
		ToastLook toastLook = new ToastLook();
		for (String option : parts[0].split("[,;]")) {
			if (bar ? !barLook.option(option) : !toastLook.option(option)) {
				return "unknown option " + option.trim();
			}
		}
		return null;
	}

	private static String[] split(String line, String start) {
		if (!line.startsWith(start)) {
			return null;
		}
		int end = line.indexOf("]]: ", start.length());
		return end < 0 ? null : new String[] {line.substring(start.length(), end), line.substring(end + 4)};
	}

	private static String fill(Player p, String text) {
		text = PlaceHolders.ReplaceMainplaceholderP(text, p);
		if (HooksManager.papi()) {
			text = PlaceholderAPI.setPlaceholders(p, text);
		}
		return MessageUtils.plain(MessageUtils.colourTheStuff(text));
	}
}
