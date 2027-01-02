package fr.dianox.hawn.modules.cosmetics;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.modules.cosmetics.Cosmetic.Category;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.modules.menus.Menus;
import fr.dianox.hawn.modules.windows.Window;
import fr.dianox.hawn.modules.windows.Windows;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.CosmeticsConfig;
import fr.dianox.hawn.utility.gui.HawnMenu;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The menu of /cosmetics (since 1.8.0): a tab per category, the cosmetics in the middle of three rows, the buttons under
 * them. The texts are the ones of the language files (text.cosmetics-...).
 */
final class CosmeticMenu {

	// The cosmetics: three rows of seven, inside the frame
	private static final int FIRST = 18;
	private static final int ROWS = 3;
	private static final int PER_PAGE = ROWS * 7;
	// Five categories in the middle of the first row
	private static final int FIRST_TAB = 2;
	private static final int BACK = 45;
	private static final int PREVIOUS = 47;
	private static final int MINE = 48;
	private static final int OFF = 50;
	private static final int NEXT = 51;
	private static final int CLOSE = 53;

	// What an open menu shows
	private static final class Shown {
		final Category category;
		// The menu of Menus/ it was opened from, null without one
		final String back;
		final Map<Integer, Cosmetic> slots = new HashMap<>();
		List<Cosmetic> cosmetics;

		Shown(Category category, String back) {
			this.category = category;
			this.back = back;
		}
	}

	private CosmeticMenu() {}

	static void open(Player p, Category category, int page) {
		open(p, category, page, Menus.current(p));
	}

	private static void open(Player p, Category category, int page, String back) {
		if (Windows.forms(p)) {
			form(p, category, back);
			return;
		}
		Shown shown = new Shown(category, back);
		String title = text(p, "cosmetics-title") + " \u00bb " + title(p, category);
		Inventory inv = HawnMenu.create(54, title, HawnMenu.Type.COSMETICS, page, shown);
		fill(p, inv, shown, page);
		p.openInventory(inv);
	}

	// Bedrock (since 1.9.0): the cosmetics of the category, then the other categories
	private static void form(Player p, Category category, String back) {
		Window w = new Window(text(p, "cosmetics-title") + " \u00bb " + title(p, category));
		w.text.add(text(p, "cosmetics-worn") + worn(p, category));
		boolean locked = CosmeticsConfig.getConfig().getBoolean("Cosmetics.Menu.Show-Locked");
		String chosen = Cosmetics.chosen(p, category);
		for (Cosmetic c : Cosmetics.of(category).values()) {
			boolean has = p.hasPermission(c.permission());
			if (!has && !locked) continue;
			String name = Cosmetics.name(p, c);
			boolean on = has && c.id.equals(chosen);
			w.button(on ? ChatColor.GREEN + "\u2714 " + name : has ? name : ChatColor.GRAY + ChatColor.stripColor(name), text(p, on ? "cosmetics-on" : has ? "cosmetics-choose" : "cosmetics-locked"), XMaterial.PAPER, () -> {
				Cosmetics.toggle(p, c);
				form(p, category, back);
			}).image(MenuItems.picture(p, hidden(p, c) ? lockedIcon() : c.material, c.path));
		}
		for (Category other : Category.values()) {
			if (other != category && !Cosmetics.of(other).isEmpty()) w.button(text(p, "cosmetics-" + other.plural.toLowerCase(Locale.ROOT)), text(p, "cosmetics-show"), other.icon, () -> form(p, other, back));
		}
		w.button(text(p, "cosmetics-off"), null, XMaterial.MILK_BUCKET, () -> {
			Cosmetics.allOff(p);
			form(p, category, back);
		});
		if (back != null) w.button(text(p, "cosmetics-back"), null, XMaterial.ARROW, () -> Menus.openLater(p, back));
		Windows.show(p, w);
	}

	private static void fill(Player p, Inventory inv, Shown shown, int page) {
		inv.clear();
		boolean locked = CosmeticsConfig.getConfig().getBoolean("Cosmetics.Menu.Show-Locked");
		shown.cosmetics = new ArrayList<>();
		for (Cosmetic c : Cosmetics.of(shown.category).values()) {
			if (locked || p.hasPermission(c.permission())) shown.cosmetics.add(c);
		}

		// The frame, lighter where the cosmetics are
		for (int slot = 0; slot < inv.getSize(); slot++) {
			boolean inside = slot >= FIRST && slot < FIRST + ROWS * 9 && slot % 9 != 0 && slot % 9 != 8;
			inv.setItem(slot, pane(inside ? XMaterial.GRAY_STAINED_GLASS_PANE : XMaterial.BLACK_STAINED_GLASS_PANE));
		}

		// The tabs, a coloured pane under the open one
		for (Category category : Category.values()) tab(p, inv, FIRST_TAB + category.ordinal(), category, shown.category);
		inv.setItem(9 + FIRST_TAB + shown.category.ordinal(), pane(XMaterial.MAGENTA_STAINED_GLASS_PANE));

		int from = page * PER_PAGE;
		int[] slots = slots(Math.min(PER_PAGE, shown.cosmetics.size() - from));
		shown.slots.clear();
		String chosen = Cosmetics.chosen(p, shown.category);
		for (int i = 0; i < slots.length; i++) {
			Cosmetic c = shown.cosmetics.get(from + i);
			inv.setItem(slots[i], item(p, c, c.id.equals(chosen)));
			shown.slots.put(slots[i], c);
		}

		if (shown.back != null) inv.setItem(BACK, button(p, XMaterial.ARROW, "cosmetics-back"));
		if (page > 0) inv.setItem(PREVIOUS, button(p, XMaterial.SPECTRAL_ARROW, "cosmetics-previous"));
		if (from + PER_PAGE < shown.cosmetics.size()) inv.setItem(NEXT, button(p, XMaterial.SPECTRAL_ARROW, "cosmetics-next"));
		inv.setItem(MINE, mine(p));
		inv.setItem(OFF, button(p, XMaterial.MILK_BUCKET, "cosmetics-off"));
		inv.setItem(CLOSE, button(p, XMaterial.BARRIER, "cosmetics-close"));
	}

	/**
	 * Where the cosmetics of a page go: rows of the same length as far as possible, each one in the middle. A row of an even
	 * number leaves the column of the middle empty.
	 */
	static int[] slots(int count) {
		if (count <= 0) return new int[0];
		int rows = (count + 6) / 7;
		int[] sizes = new int[rows];
		// Odd rows look better: 12 is 7 and 5, 10 is 5 and 5, 8 is 5 and 3. Else full rows, and the rest under them
		boolean odd = rows > 1 && count % 2 == rows % 2;
		int left = count;
		for (int r = 0; r < rows; r++) {
			int size = Math.min(7, odd ? (left + rows - r - 1) / (rows - r) : left);
			if (odd && size % 2 == 0) size++;
			sizes[r] = size;
			left -= size;
		}

		int[] slots = new int[count];
		int n = 0;
		for (int r = 0; r < rows; r++) {
			// One row alone goes in the middle
			int start = FIRST + (rows == 1 ? 1 : r) * 9;
			for (int column = 4 - sizes[r] / 2; column <= 4 + sizes[r] / 2; column++) {
				if (column != 4 || sizes[r] % 2 == 1) slots[n++] = start + column;
			}
		}
		return slots;
	}

	private static String lockedIcon() {
		return CosmeticsConfig.getConfig().getString("Cosmetics.Menu.Locked-Icon", "").trim();
	}

	// A locked cosmetic that doesn't show its own item
	private static boolean hidden(Player p, Cosmetic c) {
		String icon = lockedIcon();
		return !p.hasPermission(c.permission()) && !icon.isEmpty() && !icon.equalsIgnoreCase("NONE");
	}

	private static ItemStack item(Player p, Cosmetic c, boolean chosen) {
		boolean has = p.hasPermission(c.permission());
		boolean on = has && chosen;
		String icon = lockedIcon();
		boolean hidden = hidden(p, c);

		ItemStack item = MenuItems.base(p, hidden ? icon : c.material, 1, hidden ? "Cosmetics/Cosmetics.yml Cosmetics.Menu.Locked-Icon" : c.path);
		ItemMeta meta = item.getItemMeta();
		if (meta == null) return item;
		String name = Cosmetics.name(p, c);
		meta.setDisplayName(on ? ChatColor.GREEN + "\u2714 " + name : has ? name : ChatColor.GRAY + ChatColor.stripColor(name));
		List<String> lore = new ArrayList<>();
		for (String line : c.lore) lore.add(MenuItems.text(p, line));
		lore.add(text(p, on ? "cosmetics-on" : has ? "cosmetics-choose" : "cosmetics-locked"));
		meta.setLore(lore);
		if (!hidden) {
			MenuItems.looks(meta, c.itemModel, c.customModelData, on || c.glow, c.path);
			Worn.colour(meta, c);
		}
		meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
		item.setItemMeta(meta);
		return item;
	}

	private static void tab(Player p, Inventory inv, int slot, Category category, Category open) {
		Map<String, Cosmetic> all = Cosmetics.of(category);
		if (all.isEmpty()) return;
		int unlocked = 0;
		for (Cosmetic c : all.values()) {
			if (p.hasPermission(c.permission())) unlocked++;
		}

		ItemStack item = button(p, category.icon, "cosmetics-" + category.plural.toLowerCase(Locale.ROOT));
		ItemMeta meta = item.getItemMeta();
		List<String> lore = new ArrayList<>();
		lore.add(text(p, "cosmetics-worn") + worn(p, category));
		lore.add(text(p, "cosmetics-unlocked") + unlocked + "/" + all.size());
		if (category != open) lore.add(text(p, "cosmetics-show"));
		meta.setLore(lore);
		MenuItems.looks(meta, null, null, category == open, "/cosmetics");
		item.setItemMeta(meta);
		inv.setItem(slot, item);
	}

	// The name of what the player wears in a category, or "nothing"
	private static String worn(Player p, Category category) {
		Cosmetic c = Cosmetics.current(p, category);
		return c == null ? text(p, "cosmetics-none") : Cosmetics.name(p, c);
	}

	// The head of the player: what they wear in each category
	private static ItemStack mine(Player p) {
		ItemStack item = MenuItems.base(p, "head:%player%", 1, "/cosmetics");
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(text(p, "cosmetics-mine"));
		List<String> lore = new ArrayList<>();
		for (Category category : Category.values()) {
			if (!Cosmetics.of(category).isEmpty()) lore.add(ChatColor.GRAY + title(p, category) + ChatColor.DARK_GRAY + " \u00bb " + worn(p, category));
		}
		meta.setLore(lore);
		item.setItemMeta(meta);
		return item;
	}

	private static String title(Player p, Category category) {
		return ChatColor.stripColor(text(p, "cosmetics-" + category.plural.toLowerCase(Locale.ROOT)));
	}

	private static ItemStack pane(XMaterial material) {
		ItemStack item = material.parseItem();
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(" ");
		item.setItemMeta(meta);
		return item;
	}

	private static ItemStack button(Player p, XMaterial material, String text) {
		ItemStack item = material.parseItem();
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(text(p, text));
		meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
		item.setItemMeta(meta);
		return item;
	}

	private static String text(Player p, String key) {
		return MenuItems.text(p, "{lang_text." + key + "}");
	}

	// The click itself is already cancelled (HawnMenu.Protection)
	static void click(InventoryClickEvent e) {
		Inventory inv = e.getView().getTopInventory();
		if (HawnMenu.typeOf(inv) != HawnMenu.Type.COSMETICS || !(e.getWhoClicked() instanceof Player)) return;
		Player p = (Player) e.getWhoClicked();
		Shown shown = (Shown) HawnMenu.dataOf(inv);
		int page = HawnMenu.pageOf(inv);
		int slot = e.getRawSlot();
		if (slot < 0 || slot >= inv.getSize() || inv.getItem(slot) == null) return;

		int tab = slot - FIRST_TAB;
		if (shown.slots.containsKey(slot)) {
			Cosmetics.toggle(p, shown.slots.get(slot));
			fill(p, inv, shown, page);
		} else if (tab >= 0 && tab < Category.values().length) {
			Category category = Category.values()[tab];
			if (category == shown.category || Cosmetics.of(category).isEmpty()) return;
			later(p, shown, category, 0);
		} else if (slot == PREVIOUS && page > 0) {
			later(p, shown, shown.category, page - 1);
		} else if (slot == NEXT && (page + 1) * PER_PAGE < shown.cosmetics.size()) {
			later(p, shown, shown.category, page + 1);
		} else if (slot == BACK && shown.back != null) {
			Menus.openLater(p, shown.back);
		} else if (slot == OFF) {
			Cosmetics.allOff(p);
			fill(p, inv, shown, page);
		} else if (slot == CLOSE) {
			Tasks.next(p, p::closeInventory);
			return;
		} else {
			return;
		}
		XSound.UI_BUTTON_CLICK.play(p, 0.5F, 1F);
	}

	// Not in the click itself: the server doesn't like a menu opened there
	private static void later(Player p, Shown shown, Category category, int page) {
		Tasks.next(p, () -> {
			if (p.isOnline()) open(p, category, page, shown.back);
		});
	}
}
