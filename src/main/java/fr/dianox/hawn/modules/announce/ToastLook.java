package fr.dianox.hawn.modules.announce;

import fr.dianox.hawn.hook.CustomItems;
import fr.dianox.hawn.utility.XParse;
import fr.dianox.hawn.utility.config.configs.commands.AnnouncementsCommandConfig;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.Locale;

/**
 * The look of a toast (since 1.7.2): its icon, and its frame, which is also the title the game writes above the text.
 */
public final class ToastLook {

	/**
	 * TASK: "Advancement Made!", GOAL: "Goal Reached!", CHALLENGE: "Challenge Complete!" (in purple, with a sound), each
	 * in the language of the game of the player.
	 */
	public enum Frame { TASK, GOAL, CHALLENGE }

	String icon;
	Frame frame = Frame.TASK;

	public ToastLook() {
		YamlConfiguration c = AnnouncementsCommandConfig.getConfig();
		icon = c.getString("Toast.Look.Icon", "PAPER");
		frame(c.getString("Toast.Look.Frame", "TASK"));
	}

	public boolean frame(String name) {
		try {
			frame = Frame.valueOf(name.trim().toUpperCase(Locale.ROOT));
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	/**
	 * A material, head:&lt;player or texture&gt; or nexo:&lt;id&gt;, like the menus.
	 */
	public boolean icon(String name) {
		if (problem(name) != null) {
			return false;
		}
		icon = name.trim();
		return true;
	}

	/**
	 * One option of [toast[...]], in any order: a frame, or the icon.
	 */
	boolean option(String text) {
		return text.trim().isEmpty() || frame(text) || icon(text);
	}

	/**
	 * What is wrong with an icon, null when nothing is.
	 */
	public static String problem(String name) {
		String n = name == null ? "" : name.trim();
		if (n.toLowerCase(Locale.ROOT).startsWith("head:") || n.contains("%")) {
			return null;
		}
		if (CustomItems.isCustom(n)) {
			return CustomItems.problem(n);
		}
		Material m = XParse.parseMaterial(n);
		if (m == null) {
			return "unknown material";
		}
		// Water, fire, a wall torch... are blocks without an item: nothing to show
		return m == Material.AIR || !m.isItem() ? "not an item" : null;
	}
}
