package fr.dianox.hawn.modules.cosmetics;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.modules.cosmetics.Cosmetic.Category;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.CosmeticsConfig;
import fr.dianox.hawn.utility.gui.HawnMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * The menu of /cosmetics (since 1.8.0): a tab per category, the cosmetics on four rows, the pages under them. The texts are
 * the ones of the language files (text.cosmetics-...).
 */
final class CosmeticMenu {

	private static final int FIRST = 9;
	private static final int PER_PAGE = 36;
	private static final int PREVIOUS = 45;
	private static final int OFF = 48;
	private static final int CLOSE = 50;
	private static final int NEXT = 53;

	// What an open menu shows
	private static final class Shown {
		final Category category;
		List<Cosmetic> cosmetics;

		Shown(Category category) {
			this.category = category;
		}
	}

	private CosmeticMenu() {}

	static void open(Player p, Category category, int page) {
		Shown shown = new Shown(category);
		Inventory inv = HawnMenu.create(54, text(p, "cosmetics-title"), HawnMenu.Type.COSMETICS, page, shown);
		fill(p, inv, shown, page);
		p.openInventory(inv);
	}

	private static void fill(Player p, Inventory inv, Shown shown, int page) {
		inv.clear();
		boolean locked = CosmeticsConfig.getConfig().getBoolean("Cosmetics.Menu.Show-Locked");
		shown.cosmetics = new ArrayList<>();
		for (Cosmetic c : Cosmetics.of(shown.category).values()) {
			if (locked || p.hasPermission(c.permission())) shown.cosmetics.add(c);
		}

		// The tabs
		tab(p, inv, 3, Category.TRAIL, XMaterial.BLAZE_POWDER, shown.category);
		tab(p, inv, 5, Category.HAT, XMaterial.GOLDEN_HELMET, shown.category);

		String chosen = Cosmetics.chosen(p, shown.category);
		for (int i = 0; i < PER_PAGE; i++) {
			int index = page * PER_PAGE + i;
			if (index >= shown.cosmetics.size()) break;
			Cosmetic c = shown.cosmetics.get(index);
			boolean has = p.hasPermission(c.permission());
			boolean on = has && c.id.equals(chosen);

			ItemStack item = MenuItems.base(p, c.material, 1, c.path);
			ItemMeta meta = item.getItemMeta();
			if (meta != null) {
				meta.setDisplayName(Cosmetics.name(p, c));
				List<String> lore = new ArrayList<>();
				for (String line : c.lore) lore.add(MenuItems.text(p, line));
				lore.add(text(p, on ? "cosmetics-on" : has ? "cosmetics-choose" : "cosmetics-locked"));
				meta.setLore(lore);
				MenuItems.looks(meta, c.itemModel, c.customModelData, on || c.glow, c.path);
				meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
				item.setItemMeta(meta);
			}
			inv.setItem(FIRST + i, item);
		}

		if (page > 0) inv.setItem(PREVIOUS, button(p, XMaterial.ARROW, "cosmetics-previous"));
		if ((page + 1) * PER_PAGE < shown.cosmetics.size()) inv.setItem(NEXT, button(p, XMaterial.ARROW, "cosmetics-next"));
		inv.setItem(OFF, button(p, XMaterial.MILK_BUCKET, "cosmetics-off"));
		inv.setItem(CLOSE, button(p, XMaterial.BARRIER, "cosmetics-close"));
	}

	private static void tab(Player p, Inventory inv, int slot, Category category, XMaterial icon, Category open) {
		if (Cosmetics.of(category).isEmpty()) return;
		ItemStack item = button(p, icon, "cosmetics-" + category.plural.toLowerCase(java.util.Locale.ROOT));
		ItemMeta meta = item.getItemMeta();
		MenuItems.looks(meta, null, null, category == open, "/cosmetics");
		item.setItemMeta(meta);
		inv.setItem(slot, item);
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

		if (slot >= FIRST && slot < FIRST + PER_PAGE) {
			int index = page * PER_PAGE + slot - FIRST;
			if (index >= shown.cosmetics.size()) return;
			Cosmetics.toggle(p, shown.cosmetics.get(index));
			fill(p, inv, shown, page);
		} else if (slot == 3 || slot == 5) {
			later(p, slot == 3 ? Category.TRAIL : Category.HAT, 0);
		} else if (slot == PREVIOUS || slot == NEXT) {
			later(p, shown.category, slot == NEXT ? page + 1 : page - 1);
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
	private static void later(Player p, Category category, int page) {
		Tasks.next(p, () -> {
			if (p.isOnline()) open(p, category, page);
		});
	}
}
