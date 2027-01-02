package fr.dianox.hawn.modules.windows;

import com.cryptomorin.xseries.XMaterial;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.WindowsConfig;
import fr.dianox.hawn.utility.gui.HawnMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Shows a {@link Window} the way the game of the player can (since 1.9.0).
 */
public final class Windows implements Listener {

	/**
	 * The dialogs of the server: Paper 1.21.7+ and Spigot 1.21.6+ don't have the same API.
	 */
	public interface Dialogs {
		void show(Player p, Window w);
	}

	// The first version of the game with dialogs: 1.21.6
	private static final int PROTOCOL = 771;

	private static final Dialogs DIALOGS = load();
	private static Object via;
	private static Method viaVersion;

	private static Dialogs load() {
		String[][] ways = {{"io.papermc.paper.dialog.Dialog", "fr.dianox.hawn.paper.PaperDialogs"}, {"net.md_5.bungee.api.dialog.Dialog", "fr.dianox.hawn.spigot.SpigotDialogs"}};
		for (String[] way : ways) {
			try {
				Class.forName(way[0]);
				return (Dialogs) Class.forName(way[1]).getDeclaredConstructor().newInstance();
			} catch (ClassNotFoundException e) {
				// An older server: the next way, or none
			} catch (ReflectiveOperationException | LinkageError e) {
				Main.getInstance().getLogger().warning("The dialogs of this server can't be used, the menus stay chests: " + e);
			}
		}
		return null;
	}

	/* ------------------------------------------------------------------ what the player can see */

	/**
	 * A Bedrock player who gets forms.
	 */
	public static boolean forms(Player p) {
		return WindowsConfig.getConfig().getBoolean("Bedrock.Forms") && bedrock(p);
	}

	public static boolean bedrock(Player p) {
		if (!Bukkit.getPluginManager().isPluginEnabled("floodgate")) return false;
		try {
			return Forms.bedrock(p);
		} catch (Throwable t) {
			return false;
		}
	}

	/**
	 * A Java player whose game and server have dialogs.
	 */
	public static boolean dialogs(Player p) {
		return DIALOGS != null && WindowsConfig.getConfig().getBoolean("Dialogs.Enable") && !bedrock(p) && protocol(p) >= PROTOCOL;
	}

	// The version of the client when ViaVersion lets older ones in, else the one of the server
	private static int protocol(Player p) {
		if (!Bukkit.getPluginManager().isPluginEnabled("ViaVersion")) return Integer.MAX_VALUE;
		try {
			if (viaVersion == null) {
				via = Class.forName("com.viaversion.viaversion.api.Via").getMethod("getAPI").invoke(null);
				viaVersion = Class.forName("com.viaversion.viaversion.api.ViaAPI").getMethod("getPlayerVersion", UUID.class);
			}
			int version = (Integer) viaVersion.invoke(via, p.getUniqueId());
			return version <= 0 ? Integer.MAX_VALUE : version;
		} catch (ReflectiveOperationException | LinkageError e) {
			return Integer.MAX_VALUE;
		}
	}

	/* ------------------------------------------------------------------ showing */

	public static void show(Player p, Window w) {
		Tasks.next(p, () -> {
			if (!p.isOnline()) return;
			if (forms(p)) {
				p.closeInventory();
				Forms.show(p, w);
			} else if (dialogs(p)) {
				p.closeInventory();
				DIALOGS.show(p, w);
			} else {
				chest(p, w);
			}
		});
	}

	/**
	 * A button of a dialog or of a form, from any thread.
	 */
	public static void click(Player p, Window.Button button) {
		Tasks.next(p, () -> {
			if (p.isOnline()) button.click.run();
		});
	}

	public static void closed(Player p, Window w) {
		if (!w.closable) show(p, w);
		else if (w.closed != null) Tasks.next(p, () -> {
			if (p.isOnline()) w.closed.run();
		});
	}

	public static String text(Player p, String key) {
		return MenuItems.text(p, "{lang_text." + key + "}");
	}

	/* ------------------------------------------------------------------ the chest */

	private static final class Chest {
		final Window window;
		boolean chosen;

		Chest(Window window) {
			this.window = window;
		}
	}

	// The text on a book in the first row, the buttons in the third one
	private static void chest(Player p, Window w) {
		int rows = 2 + Math.min(4, Math.max(1, (w.buttons.size() + 8) / 9));
		Inventory inv = HawnMenu.create(rows * 9, w.title, HawnMenu.Type.WINDOW, 0, new Chest(w));
		if (!w.text.isEmpty()) inv.setItem(4, item(XMaterial.BOOK, w.text.get(0), w.text.subList(1, w.text.size())));
		int count = Math.min(w.buttons.size(), (rows - 2) * 9);
		for (int i = 0; i < count; i++) {
			Window.Button b = w.buttons.get(i);
			inv.setItem(slot(i, count), item(b.icon, b.label, b.tooltip == null ? new ArrayList<>() : Arrays.asList(b.tooltip.split("\n"))));
		}
		// The window before this one is replaced, not closed by the player: a window that must be answered would come back for ever
		Object before = HawnMenu.dataOf(p.getOpenInventory().getTopInventory());
		if (before instanceof Chest) ((Chest) before).chosen = true;
		p.openInventory(inv);
	}

	// One row alone is centred, with a space between the buttons when there is room
	private static int slot(int i, int count) {
		if (count > 9) return 18 + i;
		if (count <= 4) return 18 + 4 - (count - 1) + i * 2;
		return 18 + (9 - count) / 2 + i;
	}

	private static ItemStack item(XMaterial material, String name, List<String> lore) {
		ItemStack item = material.or(XMaterial.PAPER).parseItem();
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(name);
		meta.setLore(new ArrayList<>(lore));
		item.setItemMeta(meta);
		return item;
	}

	// Already cancelled by HawnMenu.Protection
	@EventHandler
	public void onClick(InventoryClickEvent e) {
		Inventory inv = e.getView().getTopInventory();
		if (HawnMenu.typeOf(inv) != HawnMenu.Type.WINDOW || !(e.getWhoClicked() instanceof Player)) return;
		Chest chest = (Chest) HawnMenu.dataOf(inv);
		Window w = chest.window;
		int count = Math.min(w.buttons.size(), inv.getSize() - 18);
		for (int i = 0; i < count; i++) {
			if (slot(i, count) != e.getRawSlot() || chest.chosen) continue;
			chest.chosen = true;
			Window.Button button = w.buttons.get(i);
			Player p = (Player) e.getWhoClicked();
			Tasks.next(p, () -> {
				if (!p.isOnline()) return;
				p.closeInventory();
				button.click.run();
			});
			return;
		}
	}

	@EventHandler
	public void onClose(InventoryCloseEvent e) {
		if (HawnMenu.typeOf(e.getInventory()) != HawnMenu.Type.WINDOW || !(e.getPlayer() instanceof Player)) return;
		Chest chest = (Chest) HawnMenu.dataOf(e.getInventory());
		if (!chest.chosen) closed((Player) e.getPlayer(), chest.window);
	}

	/* ------------------------------------------------------------------ [confirm[...]] */

	/**
	 * Yes runs what follows, No does nothing.
	 */
	public static void confirm(Player p, String question, Runnable yes) {
		String[] lines = question.split("//n");
		Window w = new Window(text(p, "confirm-title"));
		for (String line : lines) w.text.add(MenuItems.text(p, line.trim()));
		w.button(text(p, "confirm-yes"), null, XMaterial.LIME_WOOL, yes).image(BedrockImages.yes());
		w.button(text(p, "confirm-no"), null, XMaterial.RED_WOOL, () -> {}).image(BedrockImages.no());
		show(p, w);
	}
}
