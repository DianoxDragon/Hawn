package fr.dianox.hawn.modules.editor;

import com.cryptomorin.xseries.XMaterial;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.modules.onjoin.cji.CustomJoinItem;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.customjoinitem.ConfigCJIGeneral;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static fr.dianox.hawn.modules.editor.Editor.button;
import static fr.dianox.hawn.modules.editor.Editor.click;
import static fr.dianox.hawn.modules.editor.Editor.text;

/**
 * /hawn items: the join items (CustomJoinItem/General.yml), placed as in the inventory of the player.
 */
public final class JoinEditor {

	private static final String[] ARMOR = {"Helmet", "Chestplate", "Leggings", "Boots"};
	private static final XMaterial[] ARMOR_ICONS = {XMaterial.LEATHER_HELMET, XMaterial.LEATHER_CHESTPLATE, XMaterial.LEATHER_LEGGINGS, XMaterial.LEATHER_BOOTS};
	private static final int OFFHAND = 40;

	// The item to move (its key), or the options of the one to add
	private static final Map<UUID, Object> held = new ConcurrentHashMap<>();

	private JoinEditor() {}

	static void forget(Player p) {
		held.remove(p.getUniqueId());
	}

	private static Doc doc() {
		return new Doc("CustomJoinItem/General.yml", () -> {
			ConfigCJIGeneral.readAgain();
			Main.getInstance().getCjiManager().load();
			Tasks.forEachPlayer(CustomJoinItem::again);
		});
	}

	public static void open(Player p) {
		forget(p);
		items(p);
	}

	// The slots of the page: the inventory (9 to 35), then the hotbar (0 to 8), then the armour and the second hand
	private static int page(int slot) {
		return slot < 9 ? slot + 27 : slot < 36 ? slot - 9 : slot == OFFHAND ? 41 : slot;
	}

	@SuppressWarnings("unchecked")
	private static void items(Player p) {
		Doc doc = doc();
		YamlConfiguration c = doc.yaml();
		if (c == null) {
			Editor.say(p, "refused", doc.name, "YAML, /hawn debug");
			return;
		}
		Object now = held.get(p.getUniqueId());
		Screen s = new Screen(p, 6, text(p, now == null ? "title-join" : now instanceof String ? "title-move" : "title-place", text(p, "join-items")));

		Map<Integer, List<String>> slots = new TreeMap<>();
		ConfigurationSection items = ItemRef.section(c, ItemRef.JOIN_ITEMS);
		if (items != null) {
			for (Map.Entry<String, Object> e : items.getValues(false).entrySet()) {
				if (e.getValue() instanceof ConfigurationSection) {
					slots.computeIfAbsent(((ConfigurationSection) e.getValue()).getInt("Slot"), k -> new ArrayList<>()).add(e.getKey());
				}
			}
		}
		for (int slot = 0; slot <= OFFHAND; slot++) {
			if (slot >= 36 && slot < OFFHAND) continue;
			int at = slot;
			List<String> keys = slots.getOrDefault(slot, Collections.emptyList());
			ItemStack item = keys.isEmpty() ? null : show(p, doc, c, keys, now);
			if (slot == OFFHAND && item == null) item = button(XMaterial.SHIELD, text(p, "offhand"), null);
			s.button(page(slot), item, e -> slot(p, at, keys, now, e));
		}
		for (int i = 0; i < ARMOR.length; i++) {
			ItemRef ref = ItemRef.armor(doc, ARMOR[i]);
			ConfigurationSection section = ref.section(c);
			String[] enable = Arrays.copyOf(ref.base, ref.base.length);
			enable[enable.length - 1] = "Enable";
			boolean on = Boolean.TRUE.equals(Editor.value(c, enable));
			ItemStack item = section == null || !on ? ARMOR_ICONS[i].parseItem() : ItemPage.look(p, ref, section);
			s.button(36 + i, Editor.dress(item, ChatColor.WHITE + ARMOR[i], Collections.singletonList(on ? ChatColor.GREEN + "true" : ChatColor.RED + "false"), text(p, "hint-edit")), section == null ? null : e -> {
				click(p);
				ItemPage.open(p, ref, () -> items(p));
			});
		}

		if (now != null) {
			s.button(45, button(XMaterial.ARROW, text(p, "cancel"), null), e -> {
				click(p);
				open(p);
			});
		} else {
			boolean on = c.getBoolean("Custom-Join-Item.Enable");
			s.button(45, button(on ? XMaterial.LIME_DYE : XMaterial.GRAY_DYE, text(p, "enabled"), Editor.raw(on), text(p, "hint-toggle")), e -> {
				click(p);
				doc.edit(p, y -> y.set(!on, "Custom-Join-Item", "Enable"));
				items(p);
			});
			s.button(47, button(XMaterial.LIME_DYE, text(p, "new-item"), null, text(p, "new-item-how")), e -> {
				click(p);
				Editor.ask(p, text(p, "ask-material"), null, typed -> typedMaterial(p, typed.trim()), () -> items(p));
			});
			s.button(48, button(XMaterial.NETHER_STAR, text(p, "special"), null, text(p, "hint-open")), e -> {
				click(p);
				ItemPage.specials(p, value -> {
					held.put(p.getUniqueId(), Collections.singletonMap("Special-Items", (Object) value));
					items(p);
				}, () -> items(p));
			});
			s.button(50, button(XMaterial.BOOK, text(p, "help"), Arrays.asList(text(p, "help-1"), text(p, "help-2"), text(p, "help-4"))), null);
			s.button(53, button(XMaterial.BARRIER, text(p, "close"), null), e -> {
				click(p);
				Tasks.next(p, p::closeInventory);
			});
		}
		s.picked(item -> {
			click(p);
			held.put(p.getUniqueId(), ItemPage.from(p, item, true));
			items(p);
		});
		Editor.frame(s, 36);
		s.open();
	}

	private static void typedMaterial(Player p, String typed) {
		org.bukkit.Material known = org.bukkit.Material.matchMaterial(typed);
		if (known == null) known = XMaterial.matchXMaterial(typed).map(XMaterial::parseMaterial).orElse(null);
		if (known == null && !typed.toLowerCase(Locale.ROOT).startsWith("nexo:")) {
			Editor.say(p, "not-material", typed);
		} else {
			held.put(p.getUniqueId(), Collections.singletonMap("Material", (Object) (known == null ? typed : known.name())));
		}
		items(p);
	}

	private static ItemStack show(Player p, Doc doc, YamlConfiguration c, List<String> keys, Object now) {
		ItemRef first = ItemRef.join(doc, keys.get(0));
		ItemStack item = ItemPage.look(p, first, first.section(c));
		ItemMeta meta = item.getItemMeta();
		List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
		lore.add(" ");
		lore.add(ChatColor.DARK_GRAY + String.join(", ", keys));
		for (String hint : now != null ? new String[] {"hint-place-swap"} : new String[] {"hint-edit", "hint-move"}) lore.add(ChatColor.YELLOW + text(p, hint));
		if (!meta.hasDisplayName()) meta.setDisplayName(ChatColor.WHITE + keys.get(0));
		meta.setLore(lore);
		item.setItemMeta(meta);
		return item;
	}

	@SuppressWarnings("unchecked")
	private static void slot(Player p, int slot, List<String> keys, Object now, InventoryClickEvent e) {
		Doc doc = doc();
		if (now != null) {
			click(p);
			YamlConfiguration c = doc.yaml();
			if (now instanceof String) {
				forget(p);
				ConfigurationSection moved = ItemRef.join(doc, (String) now).section(c);
				if (moved != null) {
					int from = moved.getInt("Slot");
					doc.edit(p, y -> {
						y.set(slot, ItemRef.join(doc, (String) now).path("Slot"));
						// The items that were there take its place
						for (String key : keys) if (!key.equals(now)) y.set(from, ItemRef.join(doc, key).path("Slot"));
					});
				}
			} else if (c != null) {
				Consumer<Boolean> put = replace -> {
					forget(p);
					Map<String, Object> item = new LinkedHashMap<>((Map<String, Object>) now);
					item.put("Slot", slot);
					String base = String.valueOf(item.containsKey("Material") ? item.get("Material") : item.get("Special-Items"));
					doc.edit(p, y -> {
						y.set(item, ItemRef.join(doc, free(c, base)).base);
						if (replace) for (String key : keys) y.remove(ItemRef.join(doc, key).base);
					});
					items(p);
				};
				if (keys.isEmpty()) put.accept(false);
				else Editor.taken(p, keys, put, () -> items(p));
				return;
			}
			items(p);
			return;
		}
		if (keys.isEmpty()) return;
		click(p);
		if (e.isRightClick()) {
			held.put(p.getUniqueId(), keys.get(0));
			items(p);
		} else if (e.isLeftClick()) {
			if (keys.size() == 1) ItemPage.open(p, ItemRef.join(doc, keys.get(0)), () -> items(p));
			else choose(p, slot, keys);
		}
	}

	// Two items of two worlds on the same slot
	private static void choose(Player p, int slot, List<String> keys) {
		Doc doc = doc();
		YamlConfiguration c = doc.yaml();
		Screen s = new Screen(p, 3, text(p, "title-several", String.valueOf(slot)));
		int i = 0;
		for (String key : keys) {
			ItemRef ref = ItemRef.join(doc, key);
			ConfigurationSection section = ref.section(c);
			if (section == null || i == 18) continue;
			List<String> values = new ArrayList<>(Collections.singletonList(ChatColor.DARK_GRAY + key));
			values.addAll(Editor.raw(section.getStringList("Worlds")));
			ItemStack look = ItemPage.look(p, ref, section);
			s.button(i++, Editor.dress(look, look.getItemMeta().hasDisplayName() ? null : ChatColor.WHITE + key, values, text(p, "hint-edit")), e -> {
				click(p);
				ItemPage.open(p, ref, () -> items(p));
			});
		}
		s.button(18, Editor.back(p), e -> {
			click(p);
			items(p);
		});
		Editor.frame(s, 18);
		s.open();
	}

	private static String free(YamlConfiguration c, String base) {
		ConfigurationSection items = ItemRef.section(c, ItemRef.JOIN_ITEMS);
		// No dot in a key: the paths of the join items are read with dots
		String name = base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "-");
		String key = name;
		for (int i = 2; items != null && items.getKeys(false).contains(key); i++) key = name + "-" + i;
		return key;
	}
}
