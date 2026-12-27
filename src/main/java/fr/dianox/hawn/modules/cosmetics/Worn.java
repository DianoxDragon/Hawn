package fr.dianox.hawn.modules.cosmetics;

import fr.dianox.hawn.modules.cosmetics.Cosmetic.Category;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.JoinItemTag;
import fr.dianox.hawn.utility.ParticleUtils;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The cosmetics that are worn: the hat (since 1.8.0) and the outfit (since 1.8.1). A real piece of armour always stays: only
 * an empty place, or the one of a join item, is taken, and the join item comes back after.
 */
public final class Worn implements Listener {

	enum Place {
		HELMET("Helmet"), CHESTPLATE("Chestplate"), LEGGINGS("Leggings"), BOOTS("Boots");

		// Its name in Outfits.yml
		final String option;

		Place(String option) {
			this.option = option;
		}

		ItemStack get(PlayerInventory i) {
			switch (this) {
				case HELMET: return i.getHelmet();
				case CHESTPLATE: return i.getChestplate();
				case LEGGINGS: return i.getLeggings();
				default: return i.getBoots();
			}
		}

		void set(PlayerInventory i, ItemStack item) {
			switch (this) {
				case HELMET: i.setHelmet(item); break;
				case CHESTPLATE: i.setChestplate(item); break;
				case LEGGINGS: i.setLeggings(item); break;
				default: i.setBoots(item);
			}
		}

		// The place of a piece of armour in the hand, null for another item
		static Place of(Material material) {
			String name = material.name();
			if (name.endsWith("_HELMET")) return HELMET;
			if (name.endsWith("_CHESTPLATE") || name.equals("ELYTRA")) return CHESTPLATE;
			if (name.endsWith("_LEGGINGS")) return LEGGINGS;
			return name.endsWith("_BOOTS") ? BOOTS : null;
		}
	}

	private static final class Piece {
		final Cosmetic cosmetic;
		// The join item that was there, null without one
		final ItemStack under;
		// The skin of a head is found in the background: looked at again a few times
		int looks = 5;

		Piece(Cosmetic cosmetic, ItemStack under) {
			this.cosmetic = cosmetic;
			this.under = under;
		}
	}

	// By player, then by place
	private static final Map<UUID, Map<Place, Piece>> worn = new ConcurrentHashMap<>();

	/* ------------------------------------------------------------------ put on and taken off, on the thread of the player */

	/**
	 * @param hat    null: none
	 * @param outfit null: none
	 */
	static void update(Player p, Cosmetic hat, Cosmetic outfit) {
		if (p.isDead() || hat == null && outfit == null && !worn.containsKey(p.getUniqueId())) return;
		for (Place place : Place.values()) {
			Cosmetic wanted = outfit != null && outfit.pieces.containsKey(place) ? outfit : null;
			// The hat goes over the helmet of the outfit
			update(p, place, place == Place.HELMET && hat != null ? hat : wanted);
		}
	}

	private static void update(Player p, Place place, Cosmetic wanted) {
		Map<Place, Piece> pieces = worn.computeIfAbsent(p.getUniqueId(), k -> new ConcurrentHashMap<>());
		Piece now = pieces.get(place);
		PlayerInventory inventory = p.getInventory();
		ItemStack item = place.get(inventory);
		boolean ours = isOurs(item);

		if (wanted == null) {
			if (now != null) takeOff(p, place);
			return;
		}
		if (ours && now != null && now.cosmetic == wanted) {
			if (now.looks > 0 && wanted.category == Category.HAT && wanted.material.toLowerCase(Locale.ROOT).startsWith("head:")) {
				now.looks--;
				ItemStack again = item(p, wanted, place);
				if (!again.isSimilar(item)) place.set(inventory, again);
			}
			return;
		}
		if (!ours && item != null && item.getType() != Material.AIR && !JoinItemTag.isAny(item)) {
			pieces.remove(place);
			return;
		}
		pieces.put(place, new Piece(wanted, ours ? now == null ? null : now.under : item));
		place.set(inventory, item(p, wanted, place));
	}

	/**
	 * The next colour of an outfit in RAINBOW.
	 */
	static void rainbow(Player p) {
		Map<Place, Piece> pieces = worn.get(p.getUniqueId());
		if (pieces == null) return;
		for (Map.Entry<Place, Piece> e : pieces.entrySet()) {
			Cosmetic c = e.getValue().cosmetic;
			if (c.category != Category.OUTFIT || !c.rainbow()) continue;
			ItemStack item = e.getKey().get(p.getInventory());
			if (!isOurs(item) || !(item.getItemMeta() instanceof LeatherArmorMeta)) continue;
			LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
			meta.setColor(ParticleUtils.rainbow());
			item.setItemMeta(meta);
			e.getKey().set(p.getInventory(), item);
		}
	}

	static void takeOff(Player p) {
		for (Place place : Place.values()) takeOff(p, place);
		worn.remove(p.getUniqueId());
	}

	private static void takeOff(Player p, Place place) {
		Map<Place, Piece> pieces = worn.get(p.getUniqueId());
		Piece now = pieces == null ? null : pieces.remove(place);
		if (isOurs(place.get(p.getInventory()))) place.set(p.getInventory(), now == null ? null : now.under);
	}

	/**
	 * At least one piece of this cosmetic is on the player.
	 */
	static boolean wears(Player p, Cosmetic c) {
		Map<Place, Piece> pieces = worn.get(p.getUniqueId());
		if (pieces == null) return false;
		for (Piece piece : pieces.values()) {
			if (piece.cosmetic == c) return true;
		}
		return false;
	}

	private static ItemStack item(Player p, Cosmetic c, Place place) {
		boolean hat = c.category == Category.HAT;
		ItemStack item = MenuItems.base(p, hat ? c.material : c.pieces.get(place), 1, c.path);
		ItemMeta meta = item.getItemMeta();
		if (meta != null) {
			meta.setDisplayName(Cosmetics.name(p, c));
			List<String> lore = new ArrayList<>();
			for (String line : c.lore) lore.add(MenuItems.text(p, line));
			meta.setLore(lore.isEmpty() ? null : lore);
			// The model of an outfit is the one of its icon
			MenuItems.looks(meta, hat ? c.itemModel : null, hat ? c.customModelData : null, c.glow, c.path);
			colour(meta, c);
			item.setItemMeta(meta);
		}
		JoinItemTag.tag(item, hat ? JoinItemTag.HAT : JoinItemTag.OUTFIT);
		return item;
	}

	/**
	 * The colour of a leather armour, in the menu too.
	 */
	static void colour(ItemMeta meta, Cosmetic c) {
		if (c.category != Category.OUTFIT) return;
		meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
		// "Dyed", since 1.16.2
		for (ItemFlag flag : ItemFlag.values()) {
			if (flag.name().equals("HIDE_DYE")) meta.addItemFlags(flag);
		}
		if (c.color == null || !(meta instanceof LeatherArmorMeta)) return;
		Color color = c.rainbow() ? ParticleUtils.rainbow() : ParticleUtils.color(c.color);
		((LeatherArmorMeta) meta).setColor(color);
	}

	/* ------------------------------------------------------------------ the pieces stay where they are */

	private static boolean isOurs(ItemStack item) {
		return JoinItemTag.is(item, JoinItemTag.HAT) || JoinItemTag.is(item, JoinItemTag.OUTFIT);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onClick(InventoryClickEvent e) {
		boolean moved = isOurs(e.getCurrentItem()) || isOurs(e.getCursor());
		if (!moved && e.getClick() == ClickType.NUMBER_KEY && e.getHotbarButton() >= 0) {
			moved = isOurs(e.getWhoClicked().getInventory().getItem(e.getHotbarButton()));
		}
		if (moved) e.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onDrag(InventoryDragEvent e) {
		if (isOurs(e.getOldCursor())) e.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onDrop(PlayerDropItemEvent e) {
		if (isOurs(e.getItemDrop().getItemStack())) e.setCancelled(true);
	}

	// A piece of armour put on with a right click (1.19.4+: it takes the place of the one worn): the cosmetic goes first
	@EventHandler(priority = EventPriority.LOWEST)
	public void onEquip(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getItem() == null) return;
		Place place = Place.of(e.getItem().getType());
		if (place != null && worn.containsKey(e.getPlayer().getUniqueId())) takeOff(e.getPlayer(), place);
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onDeath(PlayerDeathEvent e) {
		if (!e.getKeepInventory()) {
			e.getDrops().removeIf(Worn::isOurs);
			worn.remove(e.getEntity().getUniqueId());
		}
	}
}
