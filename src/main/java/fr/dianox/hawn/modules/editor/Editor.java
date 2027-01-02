package fr.dianox.hawn.modules.editor;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.Lang;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.gui.HawnMenu;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * The editor in the game (since 1.9.0): /hawn menu edit and /hawn items. This class has what its pages share: the
 * permissions, the buttons, the texts asked in the chat, the lists.
 */
public final class Editor {

	// Not the permission of /hawn menu: an action of an item can be a command of the console
	public static final String MENUS = "hawn.admin.command.menu.edit";
	public static final String ITEMS = "hawn.admin.command.items";

	private static final class Pending {
		final Consumer<String> then;
		final Runnable back;
		// The answer is a command: written with its / too
		final boolean command;
		final long until = System.currentTimeMillis() + 5 * 60 * 1000L;

		Pending(Consumer<String> then, Runnable back, boolean command) {
			this.then = then;
			this.back = back;
			this.command = command;
		}
	}

	private static final Map<UUID, Pending> typing = new ConcurrentHashMap<>();

	private Editor() {}

	static boolean allowed(Player p, Doc doc) {
		String permission = doc.name.startsWith("Menus/") ? MENUS : ITEMS;
		if (p.hasPermission(permission)) return true;
		MessageUtils.MessageNoPermission(p, permission);
		return false;
	}

	/* ------------------------------------------------------------------ texts and buttons */

	static String text(Player p, String key, String... args) {
		return EditorTexts.get(Lang.of(p), key, args);
	}

	static void say(Player p, String key, String... args) {
		p.sendMessage(text(p, "prefix") + text(p, key, args));
	}

	/**
	 * A button: its name, the lines under it, then what the clicks do.
	 */
	static ItemStack button(XMaterial material, String name, List<String> values, String... hints) {
		ItemStack item = material.or(XMaterial.STONE).parseItem();
		return dress(item, name, values, hints);
	}

	static ItemStack dress(ItemStack item, String name, List<String> values, String... hints) {
		ItemMeta meta = item.getItemMeta();
		if (meta == null) return item;
		if (name != null) meta.setDisplayName(name);
		List<String> lore = new ArrayList<>();
		if (values != null) lore.addAll(values);
		if (hints.length > 0 && !lore.isEmpty()) lore.add(" ");
		for (String hint : hints) lore.add(ChatColor.YELLOW + hint);
		meta.setLore(lore);
		meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
		item.setItemMeta(meta);
		return item;
	}

	/**
	 * An item goes on a slot that has one already: never one behind the other without a question.
	 *
	 * @param keys the items of the slot
	 * @param put  true: in their place, false: with them
	 * @param back to choose another slot
	 */
	static void taken(Player p, List<String> keys, Consumer<Boolean> put, Runnable back) {
		List<String> names = new ArrayList<>();
		for (String key : keys) names.add(ChatColor.GRAY + cut(key));
		Screen s = new Screen(p, 3, text(p, "title-taken"));
		s.button(11, button(XMaterial.HOPPER, text(p, "replace"), names, text(p, "replace-what")), e -> {
			click(p);
			put.accept(true);
		});
		s.button(15, button(XMaterial.CHEST, text(p, "share"), names, text(p, "share-what")), e -> {
			click(p);
			put.accept(false);
		});
		s.button(18, button(XMaterial.ARROW, text(p, "other-slot"), null), e -> {
			click(p);
			back.run();
		});
		frame(s, 0);
		s.open();
	}

	static ItemStack pane(XMaterial material) {
		ItemStack item = material.parseItem();
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(" ");
		item.setItemMeta(meta);
		return item;
	}

	static void frame(Screen s, int from) {
		for (int i = from; i < s.inv.getSize(); i++) {
			if (s.inv.getItem(i) == null) s.inv.setItem(i, pane(XMaterial.BLACK_STAINED_GLASS_PANE));
		}
	}

	/**
	 * What the file says, with its & codes seen as they are written.
	 */
	static List<String> raw(Object value) {
		List<String> out = new ArrayList<>();
		if (value instanceof Collection) {
			for (Object o : (Collection<?>) value) {
				if (out.size() == 12) {
					out.add(ChatColor.GRAY + "...");
					break;
				}
				out.add(ChatColor.DARK_GRAY + "- " + ChatColor.GRAY + cut(String.valueOf(o)));
			}
		} else if (value != null) {
			out.add(ChatColor.GRAY + cut(String.valueOf(value)));
		}
		return out;
	}

	static String cut(String s) {
		return s.length() > 60 ? s.substring(0, 60) + "..." : s;
	}

	static void click(Player p) {
		XSound.UI_BUTTON_CLICK.play(p, 0.4F, 1F);
	}

	/* ------------------------------------------------------------------ a text asked in the chat */

	/**
	 * @param current what the option says now: a click on it puts it in the chat box, to correct it
	 */
	static void ask(Player p, String what, String current, Consumer<String> then, Runnable back) {
		ask(p, what, current, then, back, false);
	}

	/**
	 * The same for a command, without its /: "/spawn" is an answer too, it doesn't run.
	 */
	static void askCommand(Player p, String what, String current, Consumer<String> then, Runnable back) {
		ask(p, what, current, typed -> then.accept(typed.trim().replaceFirst("^/", "")), back, true);
	}

	private static void ask(Player p, String what, String current, Consumer<String> then, Runnable back, boolean command) {
		typing.put(p.getUniqueId(), new Pending(then, back, command));
		Tasks.next(p, () -> {
			p.closeInventory();
			p.sendMessage(" ");
			say(p, "ask", what);
			if (current != null && !current.isEmpty()) {
				TextComponent line = new TextComponent(TextComponent.fromLegacyText(text(p, "ask-current") + ChatColor.WHITE + cut(current)));
				// A chat message has 256 characters
				if (current.length() <= 256) line.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, current));
				p.spigot().sendMessage(line);
			}
			p.sendMessage(text(p, "ask-cancel"));
		});
	}

	/**
	 * The chat (first listener): true when the message was for the editor.
	 */
	public static boolean captureChat(Player p, String message) {
		Pending pending = typing.remove(p.getUniqueId());
		if (pending == null || System.currentTimeMillis() > pending.until) {
			return false;
		}
		Tasks.next(p, () -> {
			if (!p.isOnline()) return;
			if (message.trim().equalsIgnoreCase("cancel")) {
				say(p, "cancelled");
				pending.back.run();
			} else {
				pending.then.accept(message);
			}
		});
		return true;
	}

	public static void forget(Player p) {
		typing.remove(p.getUniqueId());
		MenuEditor.forget(p);
		JoinEditor.forget(p);
	}

	/* ------------------------------------------------------------------ a list: lore, actions, conditions, commands */

	enum Kind { TEXT, ACTION, CONDITION, COMMAND }

	/**
	 * The lines of a list, one item each.
	 * @param path  the option in the file
	 * @param again the page of before
	 */
	static void list(Player p, Doc doc, String title, Kind kind, int page, Runnable again, String... path) {
		List<String> lines = strings(doc.yaml(), path);
		int from = page * 45;
		Screen s = new Screen(p, 6, text(p, "title-list", title));
		Consumer<List<String>> save = now -> {
			// Written by somebody else since this page was opened: shown again as it is
			if (strings(doc.yaml(), path).equals(lines)) {
				doc.edit(p, y -> {
					if (now.isEmpty()) y.remove(path);
					else y.set(now, path);
				});
			} else {
				say(p, "changed-meanwhile");
			}
			list(p, doc, title, kind, Math.min(page, Math.max(0, now.size() - 1) / 45), again, path);
		};
		Runnable here = () -> list(p, doc, title, kind, page, again, path);

		for (int i = from; i < Math.min(lines.size(), from + 45); i++) {
			int at = i;
			String line = lines.get(i);
			List<String> values = new ArrayList<>();
			// How the players see it, then what is written
			values.add(ChatColor.GRAY + cut(line));
			String shown = kind == Kind.TEXT && !line.trim().isEmpty() ? ChatColor.WHITE + MenuItems.text(p, line) : ChatColor.WHITE + String.valueOf(i + 1);
			s.button(i - from, button(kind == Kind.TEXT ? XMaterial.PAPER : ActionPicker.icon(line, kind), shown, values,
					text(p, "hint-edit"), text(p, "hint-remove"), text(p, "hint-up"), text(p, "hint-down")), e -> {
				click(p);
				List<String> now = new ArrayList<>(lines);
				if (e.getClick() == ClickType.SHIFT_LEFT) {
					if (at > 0) java.util.Collections.swap(now, at, at - 1);
				} else if (e.getClick() == ClickType.SHIFT_RIGHT) {
					if (at < now.size() - 1) java.util.Collections.swap(now, at, at + 1);
				} else if (e.isRightClick()) {
					now.remove(at);
				} else if (e.isLeftClick()) {
					Consumer<String> changed = typed -> {
						now.set(at, typed);
						save.accept(now);
					};
					if (kind == Kind.COMMAND) askCommand(p, title, line, changed, here);
					else ask(p, title, line, changed, here);
					return;
				} else {
					return;
				}
				save.accept(now);
			});
		}

		Consumer<String> add = typed -> {
			List<String> now = new ArrayList<>(lines);
			now.add(typed);
			save.accept(now);
		};
		s.button(45, back(p), e -> {
			click(p);
			again.run();
		});
		if (page > 0) s.button(47, button(XMaterial.SPECTRAL_ARROW, text(p, "previous"), null), e -> list(p, doc, title, kind, page - 1, again, path));
		if (lines.size() > from + 45) s.button(51, button(XMaterial.SPECTRAL_ARROW, text(p, "next"), null), e -> list(p, doc, title, kind, page + 1, again, path));
		s.button(49, button(XMaterial.LIME_DYE, text(p, "add"), null, text(p, "add-" + kind.name().toLowerCase(java.util.Locale.ROOT))), e -> {
			click(p);
			if (kind == Kind.ACTION) ActionPicker.open(p, add, here);
			else if (kind == Kind.COMMAND) askCommand(p, title, null, add, here);
			else ask(p, title, null, add, here);
		});
		frame(s, 45);
		s.open();
	}

	static ItemStack back(Player p) {
		return button(XMaterial.ARROW, text(p, "back"), null);
	}

	/**
	 * A list of texts, also when the file has only one text.
	 */
	static List<String> strings(YamlConfiguration c, String... path) {
		Object value = value(c, path);
		List<String> out = new ArrayList<>();
		if (value instanceof Collection) {
			for (Object o : (Collection<?>) value) out.add(String.valueOf(o));
		} else if (value instanceof String && !((String) value).isEmpty()) {
			out.add((String) value);
		}
		return out;
	}

	static Object value(YamlConfiguration c, String... path) {
		org.bukkit.configuration.ConfigurationSection at = c == null ? null : ItemRef.section(c, java.util.Arrays.copyOf(path, path.length - 1));
		return at == null ? null : at.getValues(false).get(path[path.length - 1]);
	}

	/* ------------------------------------------------------------------ events */

	public static final class Events implements Listener {

		// Before the command protections of Hawn: it isn't a command
		@EventHandler(priority = EventPriority.LOWEST)
		public void onCommand(org.bukkit.event.player.PlayerCommandPreprocessEvent e) {
			Pending pending = typing.get(e.getPlayer().getUniqueId());
			if (pending != null && pending.command && captureChat(e.getPlayer(), e.getMessage())) {
				e.setCancelled(true);
			}
		}

		// Already cancelled by HawnMenu.Protection
		@EventHandler(priority = EventPriority.HIGH)
		public void onClick(InventoryClickEvent e) {
			if (HawnMenu.typeOf(e.getView().getTopInventory()) != HawnMenu.Type.EDITOR || !(e.getWhoClicked() instanceof Player)) return;
			// The second click of a double click comes with its own two clicks
			if (e.getClick() == ClickType.DOUBLE_CLICK) return;
			Object screen = HawnMenu.dataOf(e.getView().getTopInventory());
			if (screen instanceof Screen) ((Screen) screen).click(e);
		}
	}
}
