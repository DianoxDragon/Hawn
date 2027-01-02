package fr.dianox.hawn.modules.editor;

import com.cryptomorin.xseries.XMaterial;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.modules.editor.Editor.Kind;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.modules.menus.Menus;
import fr.dianox.hawn.utility.config.YamlEdit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static fr.dianox.hawn.modules.editor.Editor.button;
import static fr.dianox.hawn.modules.editor.Editor.click;
import static fr.dianox.hawn.modules.editor.Editor.raw;
import static fr.dianox.hawn.modules.editor.Editor.text;

/**
 * /hawn menu edit [menu]: the menus of Menus/, the options of one, and its items where they are.
 */
public final class MenuEditor {

	/**
	 * What the player holds between two clicks: the items of a slot to move or to copy, or an item to add.
	 */
	private static final class Held {
		final String menu;
		final int from;
		final boolean copy;
		final Map<String, Object> added;

		Held(String menu, int from, boolean copy, Map<String, Object> added) {
			this.menu = menu;
			this.from = from;
			this.copy = copy;
			this.added = added;
		}
	}

	private static final Map<UUID, Held> held = new ConcurrentHashMap<>();

	private MenuEditor() {}

	static void forget(Player p) {
		held.remove(p.getUniqueId());
	}

	static Doc doc(String menu) {
		return new Doc("Menus/" + Menus.file(menu).getName(), () -> Menus.reload(menu));
	}

	/* ------------------------------------------------------------------ the menus */

	/**
	 * /hawn menu edit [menu]
	 */
	public static void open(Player p, String menu) {
		forget(p);
		if (menu == null) {
			menus(p, 0);
		// Only a file of Menus/, not ../ something else
		} else if (!menu.contains("/") && !menu.contains("\\") && Menus.file(menu.toLowerCase(Locale.ROOT)).exists()) {
			items(p, menu.toLowerCase(Locale.ROOT));
		} else {
			Editor.say(p, "no-menu", menu);
		}
	}

	private static void menus(Player p, int page) {
		List<String> names = new ArrayList<>(Menus.all().keySet());
		Screen s = new Screen(p, 6, text(p, "title-menus"));
		for (int i = page * 45; i < Math.min(names.size(), page * 45 + 45); i++) {
			String name = names.get(i);
			YamlConfiguration c = doc(name).yaml();
			List<String> values = new ArrayList<>();
			if (c != null) {
				values.addAll(raw(c.getString("Title")));
				for (String command : Editor.strings(c, "Open", "Commands")) values.add(ChatColor.GRAY + "/" + command.replaceFirst("^/", ""));
			}
			s.button(i - page * 45, button(XMaterial.CHEST, ChatColor.WHITE + name, values, text(p, "hint-open")), e -> {
				click(p);
				items(p, name);
			});
		}
		if (page > 0) s.button(47, button(XMaterial.SPECTRAL_ARROW, text(p, "previous"), null), e -> menus(p, page - 1));
		if (names.size() > page * 45 + 45) s.button(51, button(XMaterial.SPECTRAL_ARROW, text(p, "next"), null), e -> menus(p, page + 1));
		s.button(49, button(XMaterial.LIME_DYE, text(p, "new-menu"), null), e -> {
			click(p);
			Editor.ask(p, text(p, "ask-menu-name"), null, typed -> create(p, typed.trim().toLowerCase(Locale.ROOT)), () -> menus(p, page));
		});
		Editor.frame(s, 45);
		s.open();
	}

	private static void create(Player p, String name) {
		if (!name.matches("[a-z0-9_-]{1,32}") || Menus.file(name).exists()) {
			Editor.say(p, "bad-name", name);
			menus(p, 0);
			return;
		}
		if (!Editor.allowed(p, doc(name))) return;
		String content = "# A menu of Hawn, made with /hawn menu edit. To open it: /hawn menu open " + name + ", or the action [menu]: " + name + "\n"
				+ "# Documentation: https://hawn.gitbook.io/hawn/features/menus\n"
				+ "Title: '&8" + name + "'\n"
				+ "Rows: 3\n"
				+ "Items: {}\n";
		try {
			Files.write(new File(Menus.folder(), name + ".yml").toPath(), content.getBytes(StandardCharsets.UTF_8));
		} catch (IOException e) {
			Editor.say(p, "refused", "Menus/" + name + ".yml", String.valueOf(e.getMessage()));
			return;
		}
		Menus.reload(name);
		Main.getInstance().getLogger().info(p.getName() + " created Menus/" + name + ".yml with the editor");
		items(p, name);
	}

	/* ------------------------------------------------------------------ the options of a menu */

	private static void options(Player p, String menu) {
		Doc doc = doc(menu);
		YamlConfiguration c = doc.yaml();
		if (c == null) {
			unreadable(p, doc);
			return;
		}
		Runnable here = () -> options(p, menu);
		Screen s = new Screen(p, 5, text(p, "title-menu", menu));

		s.button(4, button(XMaterial.CHEST, text(p, "items"), null, text(p, "hint-open")), e -> {
			click(p);
			items(p, menu);
		});
		// A menu of six rows has no room for this button under its items
		s.button(13, button(XMaterial.LIME_DYE, text(p, "new-item"), null, text(p, "hint-type")), e -> {
			click(p);
			Editor.ask(p, text(p, "ask-material"), null, typed -> typedMaterial(p, menu, typed.trim()), () -> options(p, menu));
		});
		textButton(p, s, 19, XMaterial.NAME_TAG, "title", doc, c, here, "Title");
		boolean dialog = Menus.isDialog(c);
		boolean chest = resizable(c);
		int rows = Math.max(1, Math.min(6, c.getInt("Rows", 3)));
		s.button(20, button(XMaterial.LADDER, text(p, "rows"), chest ? raw(rows) : raw(c.getString("Type")), chest ? new String[] {text(p, "hint-number")} : new String[0]), chest ? e -> {
			click(p);
			int now = Math.max(1, Math.min(6, rows + (e.isRightClick() ? -1 : 1)));
			// The items of the rows taken away stay in the file, out of the menu
			int out = outside(c, now * 9);
			if (out > 0) Editor.say(p, "items-outside", String.valueOf(out));
			doc.edit(p, y -> y.set(now, "Rows"));
			here.run();
		} : null);

		if (chest) {
			s.button(22, button(dialog ? XMaterial.OAK_SIGN : XMaterial.CHEST, text(p, "shape"), raw(text(p, dialog ? "shape-dialog" : "shape-chest")), text(p, "hint-change")), e -> {
				click(p);
				doc.edit(p, y -> y.set(dialog ? null : "DIALOG", "Type"));
				here.run();
			});
		}
		if (dialog) {
			listButton(p, s, 31, XMaterial.PAPER, "window-text", doc, c, Kind.TEXT, here, "Text");
			int columns = Math.max(1, Math.min(10, c.getInt("Columns", 2)));
			s.button(33, button(XMaterial.ITEM_FRAME, text(p, "columns"), raw(columns), text(p, "columns-what"), text(p, "hint-number")), e -> {
				click(p);
				int now = Math.max(1, Math.min(10, columns + (e.isRightClick() ? -1 : 1)));
				if (now != columns) doc.edit(p, y -> y.set(now, "Columns"));
				here.run();
			});
		}

		String fill = c.isConfigurationSection("Fill") ? c.getString("Fill.Material") : c.getString("Fill");
		s.button(21, button(XMaterial.GRAY_STAINED_GLASS_PANE, text(p, "fill"), raw(fill), text(p, "hint-material"), text(p, "hint-clear")), e -> {
			click(p);
			if (e.isRightClick()) {
				doc.edit(p, y -> y.remove("Fill"));
				here.run();
			}
		});
		s.picked(item -> {
			click(p);
			doc.edit(p, y -> {
				if (c.isConfigurationSection("Fill")) y.set(item.getType().name(), "Fill", "Material");
				else y.set(item.getType().name(), "Fill");
			});
			here.run();
		});
		listButton(p, s, 23, XMaterial.COMMAND_BLOCK, "commands", doc, c, Kind.COMMAND, here, "Open", "Commands");
		textButton(p, s, 24, XMaterial.TRIPWIRE_HOOK, "permission", doc, c, here, "Open", "Permission");
		s.button(25, button(XMaterial.FILLED_MAP, text(p, "worlds"), raw(c.getStringList("Open.Worlds")), text(p, "hint-open")), e -> {
			click(p);
			ItemPage.worlds(p, doc, new String[] {"Open", "Worlds"}, here);
		});
		listButton(p, s, 28, XMaterial.LIME_DYE, "open-actions", doc, c, Kind.ACTION, here, "Open", "Actions");
		listButton(p, s, 29, XMaterial.RED_DYE, "close-actions", doc, c, Kind.ACTION, here, "Close-Actions");
		int refresh = Math.max(0, c.getInt("Refresh", 0));
		s.button(30, button(XMaterial.CLOCK, text(p, "refresh"), raw(refresh), text(p, "refresh-what"), text(p, "hint-number")), e -> {
			click(p);
			int now = Math.max(0, refresh + (e.isRightClick() ? -1 : 1) * (e.isShiftClick() ? 20 : 5));
			doc.edit(p, y -> y.set(now, "Refresh"));
			here.run();
		});
		s.button(32, button(XMaterial.ENDER_EYE, text(p, "preview"), null, text(p, "hint-open")), e -> {
			click(p);
			Menus.openLater(p, menu);
		});
		s.button(34, button(XMaterial.TNT, text(p, "delete-menu"), null, text(p, "hint-delete")), e -> {
			click(p);
			s.button(34, button(XMaterial.TNT, text(p, "delete-sure"), Collections.singletonList(text(p, "delete-copy"))), e2 -> {
				click(p);
				delete(p, menu, doc);
			});
		});
		s.button(36, button(XMaterial.ARROW, text(p, "title-menus"), null), e -> {
			click(p);
			menus(p, 0);
		});
		Editor.frame(s, 0);
		s.open();
	}

	private static void delete(Player p, String menu, Doc doc) {
		if (!Editor.allowed(p, doc)) return;
		try {
			// Never without its copy
			Backups.copy(doc.file, doc.name);
			Files.delete(doc.file.toPath());
			Editor.say(p, "deleted", doc.name);
			Main.getInstance().getLogger().info(p.getName() + " deleted " + doc.name + " with the editor (a copy is in StockageInfo/Backups)");
		} catch (IOException e) {
			Editor.say(p, "refused", doc.name, String.valueOf(e.getMessage()));
		}
		Menus.reload(menu);
		menus(p, 0);
	}

	private static void textButton(Player p, Screen s, int slot, XMaterial icon, String key, Doc doc, YamlConfiguration c, Runnable here, String... path) {
		String value = c.getString(String.join(".", path));
		s.button(slot, button(icon, text(p, key), raw(value), text(p, "hint-type"), text(p, "hint-clear")), e -> {
			click(p);
			if (e.isRightClick()) {
				doc.edit(p, y -> y.remove(path));
				here.run();
				return;
			}
			Editor.ask(p, text(p, key), value, typed -> {
				doc.edit(p, y -> y.set(typed, path));
				here.run();
			}, here);
		});
	}

	private static void listButton(Player p, Screen s, int slot, XMaterial icon, String key, Doc doc, YamlConfiguration c, Kind kind, Runnable here, String... path) {
		s.button(slot, button(icon, text(p, key), raw(Editor.strings(c, path)), text(p, "hint-open")), e -> {
			click(p);
			Editor.list(p, doc, ChatColor.stripColor(text(p, key)), kind, 0, here, path);
		});
	}

	private static void unreadable(Player p, Doc doc) {
		Editor.say(p, "refused", doc.name, "YAML, /hawn debug");
		menus(p, 0);
	}

	/* ------------------------------------------------------------------ the items, where they are */

	/**
	 * The menu as it is, with the first item of each slot. Under it, the buttons; a menu of six rows has no room for them:
	 * a click beside the window opens the options.
	 */
	private static void items(Player p, String menu) {
		Doc doc = doc(menu);
		YamlConfiguration c = doc.yaml();
		if (c == null) {
			unreadable(p, doc);
			return;
		}
		int size = size(c);
		int rows = (size + 8) / 9;
		boolean bar = rows < 6;
		Held h = held.get(p.getUniqueId());
		Held now = h != null && h.menu.equals(menu) ? h : null;
		Screen s = new Screen(p, bar ? rows + 1 : rows, text(p, now == null ? "title-menu" : now.added != null ? "title-place" : now.copy ? "title-copy" : "title-move", menu));

		Map<Integer, List<String>> slots = bySlot(c);
		for (int slot = 0; slot < size; slot++) {
			int at = slot;
			List<String> keys = slots.getOrDefault(slot, Collections.emptyList());
			ItemStack item = keys.isEmpty() ? null : show(p, doc, c, keys, now);
			s.button(slot, item, e -> slot(p, menu, at, keys, now, e));
		}
		for (int slot = size; slot < rows * 9; slot++) s.button(slot, Editor.pane(XMaterial.BLACK_STAINED_GLASS_PANE), null);

		Runnable options = () -> {
			click(p);
			forget(p);
			options(p, menu);
		};
		boolean full = true;
		for (int slot = 0; slot < size && full; slot++) full = slots.containsKey(slot);
		if (full && now != null && (now.copy || now.added != null)) Editor.say(p, bar && resizable(c) ? "menu-full" : "menu-full-max");
		if (bar) {
			int first = rows * 9;
			if (now != null) {
				s.button(first, button(XMaterial.ARROW, text(p, "cancel"), null), e -> {
					click(p);
					forget(p);
					items(p, menu);
				});
			} else {
				s.button(first, button(XMaterial.COMPARATOR, text(p, "options"), null, text(p, "hint-open")), e -> options.run());
				s.button(first + 2, button(XMaterial.LIME_DYE, text(p, "new-item"), null, text(p, "new-item-how")), e -> {
					click(p);
					Editor.ask(p, text(p, "ask-material"), null, typed -> typedMaterial(p, menu, typed.trim()), () -> items(p, menu));
				});
				s.button(first + 4, button(XMaterial.BOOK, text(p, "help"), Arrays.asList(text(p, "help-1"), text(p, "help-2"), text(p, "help-3"), text(p, "help-4"))), null);
				s.button(first + 6, button(XMaterial.ENDER_EYE, text(p, "preview"), null, text(p, "hint-open")), e -> {
					click(p);
					Menus.openLater(p, menu);
				});
				s.button(first + 8, button(XMaterial.CHEST, text(p, "title-menus"), null), e -> {
					click(p);
					menus(p, 0);
				});
			}
			Editor.frame(s, first);
		} else if (now == null) {
			Editor.say(p, "six-rows");
		}
		s.outside(options);
		// An item of the inventory: then a click where it goes
		s.picked(item -> {
			click(p);
			held.put(p.getUniqueId(), new Held(menu, -1, false, ItemPage.from(p, item, false)));
			items(p, menu);
		});
		s.open();
	}

	private static void typedMaterial(Player p, String menu, String typed) {
		String lower = typed.toLowerCase(Locale.ROOT);
		String material = typed;
		if (!lower.startsWith("head:") && !lower.startsWith("nexo:")) {
			org.bukkit.Material known = org.bukkit.Material.matchMaterial(typed);
			if (known == null) known = XMaterial.matchXMaterial(typed).map(XMaterial::parseMaterial).orElse(null);
			if (known == null) {
				Editor.say(p, "not-material", typed);
				items(p, menu);
				return;
			}
			material = known.name();
		}
		held.put(p.getUniqueId(), new Held(menu, -1, false, Collections.singletonMap("Material", (Object) material)));
		items(p, menu);
	}

	private static ItemStack show(Player p, Doc doc, YamlConfiguration c, List<String> keys, Held now) {
		ItemRef first = ItemRef.menu(doc, keys.get(0));
		ItemStack item = ItemPage.look(p, first, first.section(c));
		ItemMeta meta = item.getItemMeta();
		List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
		lore.add(" ");
		lore.add(ChatColor.DARK_GRAY + String.join(", ", keys));
		if (now != null) {
			lore.add(ChatColor.YELLOW + text(p, "hint-place-swap"));
		} else {
			for (String hint : new String[] {"hint-edit", "hint-move", "hint-copy"}) lore.add(ChatColor.YELLOW + text(p, hint));
		}
		if (!meta.hasDisplayName()) meta.setDisplayName(ChatColor.WHITE + keys.get(0));
		meta.setLore(lore);
		item.setItemMeta(meta);
		return item;
	}

	private static void slot(Player p, String menu, int slot, List<String> keys, Held now, InventoryClickEvent e) {
		Doc doc = doc(menu);
		if (now != null) {
			click(p);
			Consumer<Boolean> put = replace -> {
				forget(p);
				if (now.added != null) add(p, doc, now.added, slot, replace);
				else if (now.from != slot) move(p, doc, now, slot, replace);
				items(p, menu);
			};
			// Two items that change places need no question
			if (keys.isEmpty() || now.from == slot || (now.added == null && !now.copy)) put.accept(false);
			else Editor.taken(p, keys, put, () -> items(p, menu));
			return;
		}
		if (keys.isEmpty()) return;
		click(p);
		if (e.isShiftClick() && e.isLeftClick()) {
			held.put(p.getUniqueId(), new Held(menu, slot, true, null));
			items(p, menu);
		} else if (e.isRightClick()) {
			held.put(p.getUniqueId(), new Held(menu, slot, false, null));
			items(p, menu);
		} else if (e.isLeftClick()) {
			if (keys.size() == 1) ItemPage.open(p, ItemRef.menu(doc, keys.get(0)), () -> items(p, menu));
			else choose(p, menu, slot);
		}
	}

	/**
	 * Several items on one slot (each player sees the first one whose conditions are met): which one?
	 */
	private static void choose(Player p, String menu, int slot) {
		Doc doc = doc(menu);
		YamlConfiguration c = doc.yaml();
		List<String> keys = c == null ? Collections.<String>emptyList() : bySlot(c).getOrDefault(slot, Collections.emptyList());
		if (keys.isEmpty()) {
			items(p, menu);
			return;
		}
		Screen s = new Screen(p, 3, text(p, "title-several", String.valueOf(slot)));
		for (int i = 0; i < Math.min(18, keys.size()); i++) {
			ItemRef ref = ItemRef.menu(doc, keys.get(i));
			ConfigurationSection section = ref.section(c);
			List<String> values = new ArrayList<>();
			values.add(ChatColor.DARK_GRAY + ref.key());
			values.addAll(raw(section.getStringList("View-Requirements")));
			ItemStack look = ItemPage.look(p, ref, section);
			s.button(i, Editor.dress(look, look.getItemMeta().hasDisplayName() ? null : ChatColor.WHITE + ref.key(), values, text(p, "hint-edit")), e -> {
				click(p);
				ItemPage.open(p, ref, () -> choose(p, menu, slot));
			});
		}
		s.button(18, Editor.back(p), e -> {
			click(p);
			items(p, menu);
		});
		Editor.frame(s, 18);
		s.open();
	}

	/* ------------------------------------------------------------------ the changes */

	private static void add(Player p, Doc doc, Map<String, Object> options, int slot, boolean replace) {
		YamlConfiguration c = doc.yaml();
		if (c == null) return;
		Map<String, Object> item = new LinkedHashMap<>();
		item.put("Slot", slot);
		item.putAll(options);
		doc.edit(p, y -> {
			y.set(item, "Items", free(c, String.valueOf(options.get("Material"))));
			if (replace) clear(y, c, slot);
		});
	}

	/**
	 * The items of the slot leave it. The ones that are on other slots too stay there.
	 */
	private static void clear(YamlEdit y, YamlConfiguration c, int slot) {
		for (String key : bySlot(c).getOrDefault(slot, Collections.emptyList())) {
			List<Integer> others = new ArrayList<>(all(ItemRef.section(c, "Items", key)));
			others.removeIf(other -> other == slot);
			if (others.isEmpty()) y.remove("Items", key);
			else place(y, c, key, others);
		}
	}

	// diamond_sword, then diamond_sword-2...
	private static String free(YamlConfiguration c, String base) {
		ConfigurationSection items = c.getConfigurationSection("Items");
		Set<String> keys = items == null ? Collections.<String>emptySet() : items.getKeys(false);
		String name = base.toLowerCase(Locale.ROOT).startsWith("head:") ? "head" : base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "-").replaceAll("-[0-9]+$", "");
		String key = name;
		for (int i = 2; keys.contains(key); i++) key = name + "-" + i;
		return key;
	}

	/**
	 * Everything on the slot goes to the other one, whose items come here: the items of one slot are made to be together.
	 */
	private static void move(Player p, Doc doc, Held h, int to, boolean replace) {
		YamlConfiguration c = doc.yaml();
		if (c == null) return;
		Map<Integer, List<String>> slots = bySlot(c);
		List<String> moved = slots.getOrDefault(h.from, Collections.emptyList());
		List<String> there = slots.getOrDefault(to, Collections.emptyList());
		doc.edit(p, y -> {
			if (h.copy) {
				YamlConfiguration names = doc.yaml();
				for (String key : moved) {
					ConfigurationSection item = ItemRef.section(names, "Items", key);
					Map<String, Object> copy = plain(item);
					copy.remove("Slots");
					copy.remove("Slot");
					Map<String, Object> placed = new LinkedHashMap<>();
					placed.put("Slot", to);
					placed.putAll(copy);
					String name = free(names, key);
					y.set(placed, "Items", name);
					names.set("Items." + name + ".Slot", to);
				}
				if (replace) clear(y, c, to);
				return;
			}
			Set<String> both = new LinkedHashSet<>(moved);
			both.addAll(there);
			for (String key : both) {
				List<Integer> now = new ArrayList<>();
				List<Integer> written = all(ItemRef.section(c, "Items", key));
				for (int slot : written.isEmpty() ? Collections.singletonList(moved.contains(key) ? h.from : to) : written) {
					int next = slot == h.from ? to : slot == to ? h.from : slot;
					if (!now.contains(next)) now.add(next);
				}
				place(y, c, key, now);
			}
		});
	}

	private static Map<String, Object> plain(ConfigurationSection section) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<String, Object> e : section.getValues(false).entrySet()) {
			out.put(e.getKey(), e.getValue() instanceof ConfigurationSection ? plain((ConfigurationSection) e.getValue()) : e.getValue());
		}
		return out;
	}

	private static void place(YamlEdit y, YamlConfiguration c, String key, List<Integer> slots) {
		ConfigurationSection item = ItemRef.section(c, "Items", key);
		if (!item.isSet("Slots") && slots.size() == 1) {
			y.set(slots.get(0), "Items", key, "Slot");
			return;
		}
		// 0, 1, 2, 5 are written 0-2 and 5
		List<Object> written = new ArrayList<>();
		List<Integer> sorted = new ArrayList<>(slots);
		Collections.sort(sorted);
		for (int i = 0; i < sorted.size(); i++) {
			int start = sorted.get(i);
			int end = start;
			while (i + 1 < sorted.size() && sorted.get(i + 1) == end + 1) {
				end++;
				i++;
			}
			if (end - start >= 2) {
				written.add(start + "-" + end);
			} else {
				for (int n = start; n <= end; n++) written.add(n);
			}
		}
		y.set(written, "Items", key, "Slots");
		if (item.isSet("Slot")) y.remove("Items", key, "Slot");
	}

	/* ------------------------------------------------------------------ what the file says */

	// Not a hopper, a dispenser...
	private static boolean resizable(YamlConfiguration c) {
		return Menus.isDialog(c) || !c.isString("Type");
	}

	private static int size(YamlConfiguration c) {
		return Menus.size(c);
	}

	private static List<Integer> all(ConfigurationSection item) {
		return Menus.slots(item);
	}

	// The items of each slot, the first one the players can see on top
	private static Map<Integer, List<String>> bySlot(YamlConfiguration c) {
		Map<Integer, List<String>> out = new TreeMap<>();
		ConfigurationSection items = c.getConfigurationSection("Items");
		if (items == null) return out;
		List<String> keys = new ArrayList<>();
		for (Map.Entry<String, Object> e : items.getValues(false).entrySet()) {
			if (e.getValue() instanceof ConfigurationSection) keys.add(e.getKey());
		}
		Map<String, Integer> order = new LinkedHashMap<>();
		for (String key : keys) {
			ConfigurationSection item = ItemRef.section(items, key);
			order.put(key, item.isInt("Priority") ? item.getInt("Priority") : 100000 + order.size());
		}
		keys.sort((a, b) -> Integer.compare(order.get(a), order.get(b)));
		for (String key : keys) {
			List<Integer> slots = all(ItemRef.section(items, key));
			for (int slot = 0; slots.isEmpty() && Menus.isDialog(c) && slot < 54; slot++) {
				// Without a Slot in a dialog: the first empty one
				if (!out.containsKey(slot)) slots = Collections.singletonList(slot);
			}
			for (int slot : slots) out.computeIfAbsent(slot, s -> new ArrayList<>()).add(key);
		}
		return out;
	}

	private static int outside(YamlConfiguration c, int size) {
		Set<String> out = new LinkedHashSet<>();
		for (Map.Entry<Integer, List<String>> e : bySlot(c).entrySet()) {
			if (e.getKey() >= size) out.addAll(e.getValue());
		}
		return out.size();
	}
}
