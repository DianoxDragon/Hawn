package fr.dianox.hawn.modules.editor;

import com.cryptomorin.xseries.XMaterial;
import fr.dianox.hawn.modules.menus.Menus;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The actions an item can run, to choose in a page instead of knowing their names.
 */
final class ActionPicker {

	// The tag, its icon, the text asked in the chat (null: the action has none)
	private static final Object[][] ACTIONS = {
			{"[menu]", XMaterial.CHEST, "menu"},
			{"[bungee]", XMaterial.COMPASS, "server"},
			{"[warp]", XMaterial.ENDER_PEARL, "warp"},
			{"[spawn]", XMaterial.RED_BED, "spawn"},
			{"[command-player]", XMaterial.PLAYER_HEAD, "command"},
			{"[command-console]", XMaterial.COMMAND_BLOCK, "command"},
			{"message", XMaterial.PAPER, "message"},
			{"[send-title]", XMaterial.OAK_SIGN, "title"},
			{"[send-actionbar]", XMaterial.NAME_TAG, "message"},
			{"[sounds]", XMaterial.NOTE_BLOCK, "sound"},
			{"[cosmetics]", XMaterial.ENDER_CHEST, null},
			{"[music]", XMaterial.JUKEBOX, null},
			{"[rules]", XMaterial.BOOK, null},
			{"[back]", XMaterial.ARROW, null},
			{"[refresh]", XMaterial.CLOCK, null},
			{"[close]", XMaterial.BARRIER, null},
			{"other", XMaterial.WRITABLE_BOOK, "action"}};

	private ActionPicker() {}

	static XMaterial icon(String line, Editor.Kind kind) {
		if (kind == Editor.Kind.CONDITION) return XMaterial.COMPARATOR;
		if (kind == Editor.Kind.COMMAND) return XMaterial.COMMAND_BLOCK;
		String l = line.toLowerCase(Locale.ROOT);
		for (Object[] a : ACTIONS) {
			if (l.startsWith((String) a[0])) return (XMaterial) a[1];
		}
		return l.startsWith("[") ? XMaterial.WRITABLE_BOOK : XMaterial.PAPER;
	}

	static void open(Player p, Consumer<String> chosen, Runnable back) {
		Screen s = new Screen(p, 4, Editor.text(p, "title-actions"));
		for (int i = 0; i < ACTIONS.length; i++) {
			String tag = (String) ACTIONS[i][0];
			String asks = (String) ACTIONS[i][2];
			String key = tag.replaceAll("[\\[\\]]", "");
			List<String> values = tag.startsWith("[") ? Collections.singletonList(ChatColor.DARK_GRAY + tag) : null;
			s.button(i, Editor.button((XMaterial) ACTIONS[i][1], Editor.text(p, "action-" + key), values, Editor.text(p, "hint-choose")), e -> {
				Editor.click(p);
				if (asks == null) {
					chosen.accept(tag);
				} else if (asks.equals("menu")) {
					menus(p, menu -> chosen.accept("[menu]: " + menu), () -> open(p, chosen, back));
				} else {
					Consumer<String> then = typed -> chosen.accept(tag.startsWith("[") ? tag + ": " + typed : typed);
					Runnable again = () -> open(p, chosen, back);
					if (asks.equals("command")) Editor.askCommand(p, Editor.text(p, "ask-command"), null, then, again);
					else Editor.ask(p, Editor.text(p, "ask-" + asks), null, then, again);
				}
			});
		}
		s.button(27, Editor.back(p), e -> {
			Editor.click(p);
			back.run();
		});
		Editor.frame(s, 0);
		s.open();
	}

	private static void menus(Player p, Consumer<String> chosen, Runnable back) {
		Screen s = new Screen(p, 6, Editor.text(p, "title-menus"));
		int slot = 0;
		for (String menu : Menus.all().keySet()) {
			if (slot == 45) break;
			s.button(slot++, Editor.button(XMaterial.CHEST, ChatColor.WHITE + menu, null, Editor.text(p, "hint-choose")), e -> {
				Editor.click(p);
				chosen.accept(menu);
			});
		}
		s.button(45, Editor.back(p), e -> {
			Editor.click(p);
			back.run();
		});
		Editor.frame(s, 45);
		s.open();
	}
}
