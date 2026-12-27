package fr.dianox.hawn.utility;

import fr.dianox.hawn.Main;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/**
 * Marks the items given by Hawn (join items and special items).
 * A renamed item from an anvil has the same name, but not this tag.
 */
public final class JoinItemTag {

	public static final String FUNGUN = "special-fungun";
	public static final String LOBBYBOW = "special-lobbybow";
	public static final String HIDEPLAYERS = "special-hideplayers";
	public static final String GRAPPLING = "special-grappling";
	public static final String PEARLMOUNT = "special-pearlmount";
	// Since 1.8.0: the sword and the armour of the PvP mode, the hat of the cosmetics
	public static final String PVPMODE = "special-pvpmode";
	public static final String PVPARMOR = "special-pvpmode-armor";
	public static final String HAT = "cosmetic-hat";
	// Since 1.8.1
	public static final String OUTFIT = "cosmetic-outfit";

	private static NamespacedKey key;

	private JoinItemTag() {}

	private static NamespacedKey key() {
		if (key == null) {
			key = new NamespacedKey(Main.getInstance(), "join_item");
		}
		return key;
	}

	public static void tag(ItemStack item, String id) {
		if (item == null) {
			return;
		}

		ItemMeta meta = item.getItemMeta();
		if (meta == null) {
			return;
		}

		meta.getPersistentDataContainer().set(key(), PersistentDataType.STRING, id);
		item.setItemMeta(meta);
	}

	/**
	 * Any item given by Hawn: a join item or a special item.
	 */
	public static boolean isAny(ItemStack item) {
		return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(key(), PersistentDataType.STRING);
	}

	/**
	 * What the tag says: the path of the join item in its file, or the name of a special item. Null without a tag.
	 */
	public static String id(ItemStack item) {
		if (item == null || !item.hasItemMeta()) {
			return null;
		}

		return item.getItemMeta().getPersistentDataContainer().get(key(), PersistentDataType.STRING);
	}

	public static boolean is(ItemStack item, String id) {
		if (item == null || id == null || !item.hasItemMeta()) {
			return false;
		}

		return id.equals(item.getItemMeta().getPersistentDataContainer().get(key(), PersistentDataType.STRING));
	}

}
