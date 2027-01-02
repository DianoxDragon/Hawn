package fr.dianox.hawn.modules.editor;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.Arrays;

/**
 * An item in a file: Items.&lt;key&gt; of a menu, or a join item, whose options don't have the same names.
 */
final class ItemRef {

	static final String[] JOIN_ITEMS = {"Custom-Join-Item", "Items", "Inventory", "Items"};

	final Doc doc;
	final String[] base;
	final boolean join;
	// A piece of armour of the join items: no slot
	final boolean armor;

	private ItemRef(Doc doc, String[] base, boolean join, boolean armor) {
		this.doc = doc;
		this.base = base;
		this.join = join;
		this.armor = armor;
	}

	static ItemRef menu(Doc doc, String key) {
		return new ItemRef(doc, new String[] {"Items", key}, false, false);
	}

	static ItemRef join(Doc doc, String key) {
		return new ItemRef(doc, with(JOIN_ITEMS, key), true, false);
	}

	static ItemRef armor(Doc doc, String piece) {
		return new ItemRef(doc, new String[] {"Custom-Join-Item", "Items", "Armor", piece, "Item"}, true, true);
	}

	String key() {
		return base[armor ? base.length - 2 : base.length - 1];
	}

	String nameOption() {
		return join ? "Title" : "Name";
	}

	String actionsOption() {
		return join ? "Command-List" : "Actions";
	}

	String[] path(String... option) {
		return with(base, option);
	}

	static String[] with(String[] base, String... more) {
		String[] path = Arrays.copyOf(base, base.length + more.length);
		System.arraycopy(more, 0, path, base.length, more.length);
		return path;
	}

	/**
	 * Its options in the file, null when the item is no longer there.
	 */
	ConfigurationSection section(YamlConfiguration c) {
		return c == null ? null : section(c, base);
	}

	// Option by option: a key can have a dot
	static ConfigurationSection section(ConfigurationSection c, String... path) {
		ConfigurationSection at = c;
		for (String key : path) {
			Object next = at == null ? null : at.getValues(false).get(key);
			at = next instanceof ConfigurationSection ? (ConfigurationSection) next : null;
		}
		return at;
	}
}
