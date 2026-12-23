package fr.dianox.hawn.utility.config.configs;

import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Commands/Staff-Tools.yml (since 1.8.0): the teleports of the staff, /back, /sendall, /staffchat and /helpop.
 */
public final class StaffToolsConfig {

	private StaffToolsConfig() {}

	public static final String[] SECTIONS = {"Tp", "TpHere", "TpAll", "TpPos", "Back", "SendAll", "StaffChat", "HelpOp"};

	private static final ModuleFile FILE = new ModuleFile("Commands/Staff-Tools.yml", StaffToolsConfig::defaults);

	public static void load() {
		FILE.load();
	}

	public static YamlConfiguration getConfig() {
		return FILE.get();
	}

	private static void defaults(YamlConfiguration c) {
		for (String section : SECTIONS) {
			c.set(section + ".Enable", true);
			c.set(section + ".Disable-Message", true);
			c.set(section + ".DISABLE_THE_COMMAND_COMPLETELY", false);
		}
		c.set("Teleport.Tell-The-Player", true);
		c.set("Back.After-A-Death", true);
		c.set("SendAll.Per-Second", 20);
		c.set("SendAll.Tell-The-Players", true);
		c.set("HelpOp.Delay-Seconds", 30);
		c.set("HelpOp.Sound", "BLOCK_NOTE_BLOCK_PLING");
		c.set("Network.Enable", true);
		c.set("Network.Server-Name", "");
		c.set("Network.Interval-Seconds", 2);
	}
}
