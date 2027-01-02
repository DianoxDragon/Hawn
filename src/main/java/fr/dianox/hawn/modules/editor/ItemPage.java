package fr.dianox.hawn.modules.editor;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.profiles.builder.XSkull;
import fr.dianox.hawn.modules.editor.Editor.Kind;
import fr.dianox.hawn.modules.menus.MenuItems;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import static fr.dianox.hawn.modules.editor.Editor.button;
import static fr.dianox.hawn.modules.editor.Editor.click;
import static fr.dianox.hawn.modules.editor.Editor.raw;
import static fr.dianox.hawn.modules.editor.Editor.text;

/**
 * The page of an item, the same for the menus and the join items: its material, its name, its lore, its actions...
 */
final class ItemPage {

	private static final String[] CLICKS = {"Left-Actions", "Right-Actions", "Shift-Left-Actions", "Shift-Right-Actions", "Middle-Actions", "Drop-Actions"};
	static final String[][] SPECIALS = {
			{"Special-HidePlayers", "LIME_DYE"}, {"Special-LobbyBow", "BOW"}, {"Special-FunGun", "BLAZE_ROD"},
			{"Special-Grappling", "FISHING_ROD"}, {"Special-PearlMount", "ENDER_PEARL"}, {"Special-PvPMode", "DIAMOND_SWORD"}};

	private ItemPage() {}

	/**
	 * @param back the page of before: the menu, or the inventory of the join items
	 */
	static void open(Player p, ItemRef ref, Runnable back) {
		ConfigurationSection c = ref.section(ref.doc.yaml());
		if (c == null) {
			Editor.say(p, "gone", ref.key());
			back.run();
			return;
		}
		Runnable here = () -> open(p, ref, back);
		boolean special = ref.join && c.isString("Special-Items");

		Screen s = new Screen(p, 6, text(p, "title-item", ref.key()));
		s.button(4, look(p, ref, c), null);

		if (special) {
			s.button(20, button(XMaterial.NETHER_STAR, text(p, "special"), raw(c.getString("Special-Items")), text(p, "hint-change")), e -> {
				click(p);
				specials(p, value -> set(p, ref, here, value, "Special-Items"), here);
			});
		} else {
			look(p, s, ref, c, here);
		}
		behaviour(p, s, ref, c, special, here);

		s.button(45, Editor.back(p), e -> {
			click(p);
			back.run();
		});
		if (!ref.armor) {
			// Two clicks: nothing asks "are you sure" in another page
			s.button(53, button(XMaterial.TNT, text(p, "delete"), null, text(p, "hint-delete")), e -> {
				click(p);
				s.button(53, button(XMaterial.TNT, text(p, "delete-sure"), Collections.singletonList(text(p, "delete-copy"))), e2 -> {
					click(p);
					if (ref.doc.edit(p, y -> y.remove(ref.base))) Editor.say(p, "deleted", ref.key());
					back.run();
				});
			});
		}
		Editor.frame(s, 0);
		// An item of the inventory gives its material, its name and its lore
		s.picked(item -> {
			click(p);
			Map<String, Object> options = from(p, item, ref.join);
			ref.doc.edit(p, y -> {
				if (options.containsKey("Material")) {
					y.remove(ref.path("Special-Items"));
					y.remove(ref.path("Data-value"));
					if (!options.containsKey("Skull-Name")) y.remove(ref.path("Skull-Name"));
				}
				for (Map.Entry<String, Object> o : options.entrySet()) y.set(o.getValue(), ref.path(o.getKey()));
			});
			here.run();
		});
		s.open();
	}

	// First row: what the players see
	private static void look(Player p, Screen s, ItemRef ref, ConfigurationSection c, Runnable here) {
		s.button(19, button(XMaterial.GRASS_BLOCK, text(p, "material"), raw(c.getString("Material")), text(p, "hint-material"), text(p, "hint-type")), e -> {
			click(p);
			Editor.ask(p, text(p, "ask-material"), c.getString("Material"), typed -> material(p, ref, typed.trim(), here), here);
		});
		textButton(p, s, 20, XMaterial.NAME_TAG, "name", ref, c, ref.nameOption(), here);
		listButton(p, s, 21, XMaterial.PAPER, "lore", ref, c, Kind.TEXT, "Lore", here);

		int amount = Math.max(1, c.getInt("Amount", 1));
		s.button(22, button(XMaterial.HOPPER, text(p, "amount"), raw(amount), text(p, "hint-number")), e -> {
			click(p);
			int now = Math.max(1, Math.min(64, amount + (e.isRightClick() ? -1 : 1) * (e.isShiftClick() ? 8 : 1)));
			set(p, ref, here, now == 1 && !c.isSet("Amount") ? null : now, "Amount");
		});
		toggle(p, s, 23, XMaterial.GLOWSTONE_DUST, "glow", ref, c, "Glow", here);
		textButton(p, s, 24, XMaterial.PAINTING, "model", ref, c, "Item-Model", here);
		Object data = c.isSet("Custom-Model-Data") ? c.get("Custom-Model-Data") : null;
		s.button(25, button(XMaterial.ITEM_FRAME, text(p, "model-data"), raw(data), text(p, "hint-type"), text(p, "hint-clear")), e -> {
			click(p);
			if (e.isRightClick()) {
				set(p, ref, here, null, "Custom-Model-Data");
				return;
			}
			Editor.ask(p, text(p, "model-data"), data == null ? null : String.valueOf(data), typed -> number(p, ref, typed, here, "Custom-Model-Data"), here);
		});
	}

	// Second row: what it does and when it is there
	private static void behaviour(Player p, Screen s, ItemRef ref, ConfigurationSection c, boolean special, Runnable here) {
		if (!special) listButton(p, s, 28, XMaterial.COMMAND_BLOCK, "actions", ref, c, Kind.ACTION, ref.actionsOption(), here);

		if (ref.join) {
			s.button(29, button(XMaterial.FILLED_MAP, text(p, "worlds"), c.isSet("Worlds") ? raw(c.getStringList("Worlds")) : raw(text(p, "worlds-general")), text(p, "hint-open")), e -> {
				click(p);
				worlds(p, ref.doc, ref.path("Worlds"), here);
			});
			if (ref.armor) {
				String[] enable = Arrays.copyOf(ref.base, ref.base.length);
				enable[enable.length - 1] = "Enable";
				boolean on = Boolean.TRUE.equals(Editor.value(ref.doc.yaml(), enable));
				s.button(30, button(on ? XMaterial.LIME_DYE : XMaterial.GRAY_DYE, text(p, "enabled"), raw(on), text(p, "hint-toggle")), e -> {
					click(p);
					ref.doc.edit(p, y -> y.set(!on, enable));
					here.run();
				});
				textButton(p, s, 31, XMaterial.RED_DYE, "colour", ref, c, "Color", here);
			}
			return;
		}

		int count = 0;
		List<String> written = new ArrayList<>();
		for (String option : CLICKS) {
			if (c.isList(option)) written.add(option);
			count += c.getStringList(option).size();
		}
		s.button(29, button(XMaterial.TRIPWIRE_HOOK, text(p, "clicks"), raw(written), text(p, "hint-open")), e -> {
			click(p);
			clicks(p, ref, here);
		});
		listButton(p, s, 30, XMaterial.SPYGLASS.or(XMaterial.ENDER_EYE), "view", ref, c, Kind.CONDITION, "View-Requirements", here);

		// Written as a list, or as Conditions and Deny
		boolean section = c.isConfigurationSection("Click-Requirements");
		String[] conditions = section ? new String[] {"Click-Requirements", "Conditions"} : new String[] {"Click-Requirements"};
		listButton(p, s, 31, XMaterial.COMPARATOR, "requirements", ref, c, Kind.CONDITION, String.join(".", conditions), here);
		s.button(32, button(XMaterial.REDSTONE_TORCH, text(p, "deny"), raw(c.getStringList("Click-Requirements.Deny")), text(p, "hint-open")), e -> {
			click(p);
			if (!section) {
				Map<String, Object> both = new LinkedHashMap<>();
				both.put("Conditions", c.getStringList("Click-Requirements"));
				if (!ref.doc.edit(p, y -> y.set(both, ref.path("Click-Requirements")))) {
					here.run();
					return;
				}
			}
			Editor.list(p, ref.doc, ChatColor.stripColor(text(p, "deny")), Kind.ACTION, 0, here, ref.path("Click-Requirements", "Deny"));
		});
		toggle(p, s, 33, XMaterial.CLOCK, "update", ref, c, "Update", here);
		s.button(34, button(XMaterial.LADDER, text(p, "priority"), raw(c.isInt("Priority") ? c.get("Priority") : null), text(p, "priority-what"), text(p, "hint-type"), text(p, "hint-clear")), e -> {
			click(p);
			if (e.isRightClick()) {
				set(p, ref, here, null, "Priority");
				return;
			}
			Editor.ask(p, text(p, "priority"), c.isInt("Priority") ? c.getString("Priority") : null, typed -> number(p, ref, typed, here, "Priority"), here);
		});
	}

	/* ------------------------------------------------------------------ the kinds of buttons */

	private static void textButton(Player p, Screen s, int slot, XMaterial icon, String key, ItemRef ref, ConfigurationSection c, String option, Runnable here) {
		String value = c.isSet(option) ? c.getString(option) : null;
		s.button(slot, button(icon, text(p, key), raw(value), text(p, "hint-type"), text(p, "hint-clear")), e -> {
			click(p);
			if (e.isRightClick()) {
				set(p, ref, here, null, option);
			} else {
				Editor.ask(p, text(p, key), value, typed -> set(p, ref, here, typed, option), here);
			}
		});
	}

	private static void listButton(Player p, Screen s, int slot, XMaterial icon, String key, ItemRef ref, ConfigurationSection c, Kind kind, String option, Runnable here) {
		s.button(slot, button(icon, text(p, key), raw(c.getStringList(option)), text(p, "hint-open")), e -> {
			click(p);
			Editor.list(p, ref.doc, ChatColor.stripColor(text(p, key)), kind, 0, here, ref.path(option.split("\\.")));
		});
	}

	private static void toggle(Player p, Screen s, int slot, XMaterial icon, String key, ItemRef ref, ConfigurationSection c, String option, Runnable here) {
		boolean on = c.getBoolean(option);
		ItemStack item = button(icon, text(p, key), Collections.singletonList(on ? ChatColor.GREEN + "true" : ChatColor.RED + "false"), text(p, "hint-toggle"));
		if (on) {
			ItemMeta meta = item.getItemMeta();
			MenuItems.looks(meta, null, null, true, "editor");
			item.setItemMeta(meta);
		}
		s.button(slot, item, e -> {
			click(p);
			set(p, ref, here, on ? null : Boolean.TRUE, option);
		});
	}

	private static void set(Player p, ItemRef ref, Runnable here, Object value, String option) {
		// Deleted by somebody else in the meantime: not written again half empty
		if (ref.section(ref.doc.yaml()) != null) {
			ref.doc.edit(p, y -> y.set(value, ref.path(option)));
		}
		here.run();
	}

	private static void number(Player p, ItemRef ref, String typed, Runnable here, String option) {
		try {
			set(p, ref, here, Integer.parseInt(typed.trim()), option);
		} catch (NumberFormatException e) {
			Editor.say(p, "not-number", typed);
			here.run();
		}
	}

	private static void material(Player p, ItemRef ref, String typed, Runnable here) {
		String value = typed;
		String lower = typed.toLowerCase(Locale.ROOT);
		if (!lower.startsWith("head:") && !lower.startsWith("nexo:") && !typed.contains("%") && !typed.contains("{")) {
			java.util.Optional<XMaterial> known = XMaterial.matchXMaterial(typed.replaceFirst("^minecraft:", ""));
			Material bukkit = Material.matchMaterial(typed);
			if (!known.isPresent() && bukkit == null) {
				Editor.say(p, "not-material", typed);
				here.run();
				return;
			}
			value = bukkit != null ? bukkit.name() : known.get().name();
		} else if (lower.startsWith("head:") && ref.join) {
			// The join items have their own option for the heads
			String owner = typed.substring("head:".length()).trim();
			ref.doc.edit(p, y -> y.set("PLAYER_HEAD", ref.path("Material")).set(owner, ref.path("Skull-Name")));
			here.run();
			return;
		}
		set(p, ref, here, value, "Material");
	}

	/* ------------------------------------------------------------------ the pages opened from it */

	private static void clicks(Player p, ItemRef ref, Runnable back) {
		ConfigurationSection c = ref.section(ref.doc.yaml());
		if (c == null) {
			back.run();
			return;
		}
		Screen s = new Screen(p, 3, ChatColor.stripColor(text(p, "clicks")));
		for (int i = 0; i < CLICKS.length; i++) {
			String option = CLICKS[i];
			s.button(10 + i, button(XMaterial.TRIPWIRE_HOOK, ChatColor.WHITE + option, raw(c.getStringList(option)), text(p, "hint-open")), e -> {
				click(p);
				Editor.list(p, ref.doc, option, Kind.ACTION, 0, () -> clicks(p, ref, back), ref.path(option));
			});
		}
		s.button(18, Editor.back(p), e -> {
			click(p);
			back.run();
		});
		Editor.frame(s, 0);
		s.open();
	}

	static void worlds(Player p, Doc doc, String[] path, Runnable back) {
		List<String> chosen = Editor.strings(doc.yaml(), path);
		Screen s = new Screen(p, 6, ChatColor.stripColor(text(p, "worlds")));
		int slot = 0;
		List<String> all = new ArrayList<>();
		for (World w : Bukkit.getWorlds()) all.add(w.getName());
		// Written in the file, not loaded now
		for (String w : chosen) if (all.stream().noneMatch(w::equalsIgnoreCase)) all.add(w);
		for (String world : all) {
			if (slot == 45) break;
			boolean on = chosen.stream().anyMatch(world::equalsIgnoreCase);
			s.button(slot++, button(on ? XMaterial.LIME_DYE : XMaterial.GRAY_DYE, ChatColor.WHITE + world, null, text(p, "hint-toggle")), e -> {
				click(p);
				List<String> now = new ArrayList<>(chosen);
				if (on) now.removeIf(world::equalsIgnoreCase);
				else now.add(world);
				doc.edit(p, y -> {
					if (now.isEmpty()) y.remove(path);
					else y.set(now, path);
				});
				worlds(p, doc, path, back);
			});
		}
		s.button(45, Editor.back(p), e -> {
			click(p);
			back.run();
		});
		s.button(49, button(XMaterial.BOOK, text(p, "worlds"), Collections.singletonList(text(p, "worlds-none"))), null);
		Editor.frame(s, 45);
		s.open();
	}

	static void specials(Player p, Consumer<String> chosen, Runnable back) {
		Screen s = new Screen(p, 3, ChatColor.stripColor(text(p, "special")));
		for (int i = 0; i < SPECIALS.length; i++) {
			String value = SPECIALS[i][0];
			s.button(10 + i, button(XMaterial.matchXMaterial(SPECIALS[i][1]).orElse(XMaterial.STONE), ChatColor.WHITE + value, null, text(p, "hint-choose")), e -> {
				click(p);
				chosen.accept(value);
			});
		}
		s.button(16, button(XMaterial.WRITTEN_BOOK, ChatColor.WHITE + "Special-Book:<book>", null, text(p, "hint-type")), e -> {
			click(p);
			Editor.ask(p, text(p, "ask-book"), null, typed -> chosen.accept("Special-Book:" + typed.trim()), () -> specials(p, chosen, back));
		});
		s.button(18, Editor.back(p), e -> {
			click(p);
			back.run();
		});
		Editor.frame(s, 0);
		s.open();
	}

	/* ------------------------------------------------------------------ an item seen, an item taken */

	/**
	 * The item as the player will see it, without its placeholders when they fail.
	 */
	static ItemStack look(Player p, ItemRef ref, ConfigurationSection c) {
		ItemStack item;
		if (ref.join && c.isString("Special-Items")) {
			String special = c.getString("Special-Items");
			String icon = "WRITTEN_BOOK";
			for (String[] known : SPECIALS) if (special.contains(known[0])) icon = known[1];
			return button(XMaterial.matchXMaterial(icon).orElse(XMaterial.STONE), ChatColor.WHITE + special, null);
		}
		String material = String.valueOf(c.getString("Material", "STONE"));
		if (ref.join && c.isString("Skull-Name")) material = "head:" + c.getString("Skull-Name");
		item = MenuItems.base(p, material, Math.max(1, Math.min(64, c.getInt("Amount", 1))), ref.doc.name);
		ItemMeta meta = item.getItemMeta();
		if (meta == null) {
			// Material: AIR
			item = XMaterial.BARRIER.parseItem();
			meta = item.getItemMeta();
		}
		if (c.isSet(ref.nameOption())) meta.setDisplayName(MenuItems.text(p, c.getString(ref.nameOption())));
		List<String> lore = new ArrayList<>();
		for (String line : c.getStringList("Lore")) lore.add(MenuItems.text(p, line));
		meta.setLore(lore);
		MenuItems.looks(meta, c.getString("Item-Model"), c.isInt("Custom-Model-Data") ? c.getInt("Custom-Model-Data") : null, c.getBoolean("Glow"), ref.doc.name);
		item.setItemMeta(meta);
		return item;
	}

	/**
	 * The options of an item of the inventory of the player: its material, and its name, lore, model when it has them.
	 */
	static Map<String, Object> from(Player p, ItemStack item, boolean join) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("Material", item.getType().name());
		ItemMeta meta = item.getItemMeta();
		if (meta == null) return out;

		if (meta instanceof SkullMeta) {
			String owner = owner(p, item, (SkullMeta) meta);
			// The join items only know the name of a player
			if (join) {
				if (owner != null && owner.length() <= 16) out.put("Skull-Name", owner);
			} else if (owner != null) out.put("Material", "head:" + owner);
		}
		if (item.getAmount() > 1) out.put("Amount", item.getAmount());
		if (meta.hasDisplayName()) out.put(join ? "Title" : "Name", codes(meta.getDisplayName()));
		if (meta.hasLore()) {
			List<String> lore = new ArrayList<>();
			for (String line : meta.getLore()) lore.add(codes(line));
			out.put("Lore", lore);
		}
		if (meta.hasCustomModelData()) out.put("Custom-Model-Data", meta.getCustomModelData());
		return out;
	}

	@SuppressWarnings("deprecation")
	private static String owner(Player p, ItemStack item, SkullMeta meta) {
		String name = meta.getOwningPlayer() == null ? null : meta.getOwningPlayer().getName();
		// The own head of who edits: the head of who looks
		if (p.getName().equals(name)) return "%player%";
		if (name != null && name.matches("[A-Za-z0-9_]{1,16}")) return name;
		try {
			return XSkull.of(item).getProfileValue();
		} catch (Throwable t) {
			return null;
		}
	}

	// The colours as they are written in the files of Hawn: &a, and &#rrggbb for the hex ones
	static String codes(String s) {
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("\u00a7x((?:\u00a7[0-9a-fA-F]){6})").matcher(s);
		StringBuffer out = new StringBuffer();
		while (m.find()) m.appendReplacement(out, "&#" + m.group(1).replace("\u00a7", ""));
		m.appendTail(out);
		return out.toString().replace('\u00a7', '&');
	}
}
