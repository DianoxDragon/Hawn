package fr.dianox.hawn.modules.editor;

import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.gui.HawnMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A page of the editor (since 1.9.0): its items and what a click on each of them does.
 */
final class Screen {

	final Player p;
	final Inventory inv;
	private final Map<Integer, Consumer<InventoryClickEvent>> buttons = new HashMap<>();
	// A click on an item of the inventory of the player, and beside the window
	private Consumer<ItemStack> picked;
	private Runnable outside;

	Screen(Player p, int rows, String title) {
		this.p = p;
		this.inv = HawnMenu.create(rows * 9, title, HawnMenu.Type.EDITOR, 0, this);
	}

	Screen button(int slot, ItemStack item, Consumer<InventoryClickEvent> click) {
		inv.setItem(slot, item);
		if (click != null) buttons.put(slot, click);
		return this;
	}

	Screen picked(Consumer<ItemStack> picked) {
		this.picked = picked;
		return this;
	}

	Screen outside(Runnable outside) {
		this.outside = outside;
		return this;
	}

	// Never inside the click of another page
	void open() {
		Tasks.next(p, () -> {
			if (p.isOnline()) p.openInventory(inv);
		});
	}

	void click(InventoryClickEvent e) {
		int slot = e.getRawSlot();
		if (e.getClickedInventory() == null) {
			if (outside != null) outside.run();
		} else if (slot >= inv.getSize()) {
			ItemStack item = e.getCurrentItem();
			if (picked != null && item != null && item.getType() != org.bukkit.Material.AIR) picked.accept(item.clone());
		} else if (slot >= 0) {
			Consumer<InventoryClickEvent> button = buttons.get(slot);
			if (button != null) button.accept(e);
		}
	}
}
