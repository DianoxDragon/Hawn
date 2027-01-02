package fr.dianox.hawn.utility.config.configs.messages;

import fr.dianox.hawn.utility.config.ConfigDefaults;
import fr.dianox.hawn.utility.config.LangFiles;
import fr.dianox.hawn.utility.Lang;

import fr.dianox.hawn.Main;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;

public class ConfigMAdmin {
	
	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;
	// Every language (since 1.6), see LangFiles
	private static java.util.Map<String, YamlConfiguration> byLanguage;
	
	public ConfigMAdmin() {}
	
	public static void loadConfig(Plugin plugin) {
		pl = plugin;

		// The English file too, when the server has another language: every language is loaded (since 1.6)
		if (!"en_US".equals(Lang.server())) {
			file = new File(pl.getDataFolder(), "Messages/en_US/Admin.yml");
			Config = YamlConfiguration.loadConfiguration(file);
			create();
		}
		
		file = new File(pl.getDataFolder(), "Messages/" + Main.LanguageType + "/Admin.yml");
		Config = YamlConfiguration.loadConfiguration(file);
		
		if (!pl.getDataFolder().exists()) {
			pl.getDataFolder().mkdir();
		}
		
		create();
		byLanguage = LangFiles.load(pl, "Admin.yml", Config);
	}
	
    public static File getFile() {
        return file;
    }

    public static YamlConfiguration getConfig() {
        return Config;
    }

    /**
     * The texts in the language of who receives them (since 1.6): the server one for the console.
     */
    public static YamlConfiguration getConfig(CommandSender to) {
        return LangFiles.of(byLanguage, Config, to);
    }

    public static void reloadConfig() {
        loadConfig(pl);
    }

    public static void saveConfigFile() {
        try {
            Config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private static void create() {
        YamlConfiguration loaded = Config;
        Config = new YamlConfiguration();

        /* -------------- *
			 * SPAWN COMMANDS *
			 * -------------- */
        Config.set("Error.Console.Not-A-Player", java.util.Arrays.asList("&cYou are not a player"));
        Config.set("Error.Command.Hawn", java.util.Arrays.asList("&cError, Try to do /hawn"));
        Config.set("Error.Command.Delspawn", java.util.Arrays.asList("&c/hawn delspawn <spawn>"));
        Config.set("Error.Command.Name-already-exist", java.util.Arrays.asList("&cThe name already exist"));
        Config.set("Error.Argument-Missing", java.util.Arrays.asList("&cI'm sorry, but there must be one or two arguments missing."));
        Config.set("Error.No-Spawn", java.util.Arrays.asList("&cSpawn doesn't exist"));

	        /* ------------ *
	         * HELP COMMAND *
	         * ------------ */

	        Config.set("Command.Help.Hawn-SpawnManager", "Manage the spawn");
	        Config.set("Command.Help.Hawn-Reload", "Reload some config files");
	        Config.set("Command.Help.Hawn-Version", "See the version of the plugin");
	        Config.set("Command.Help.Hawn-Tps", "See the TPS of the server");
	        Config.set("Command.Help.Hawn-Info", "See the infos of the server");
	        Config.set("Command.Help.Hawn-Build", "To bypass protection temporary");
	        Config.set("Command.Help.Hawn-Hooks", "To check the plugin's sub-dependencies, if they are enabled");
	        Config.set("Command.Help.Hawn-Urgent", "To use the urgent mode");
	        Config.set("Command.Help.Hawn-Maintenance", "To use the maintenance mode");
	        Config.set("Command.Help.Hawn-Donors", "See those who donated for the plugin");
	        Config.set("Command.Help.Hawn-About", "Just show some informations");
	        Config.set("Command.Help.Hawn-Parse", "See what a placeholder return");
	        Config.set("Command.Help.Hawn-NightVision", "See in the dark");
	        Config.set("Command.Help.Hawn-NoClip", "Go through the blocks while staying creative");
	        Config.set("Command.Help.Hawn-SlotView", "See the slot number by clicking on it");
	        Config.set("Command.Help.Hawn-EditPlayer", "Edit a player");
	        Config.set("Command.Help.Hawn-Setup", "Setup your configuration of Hawn for the first time");
	        Config.set("Command.Help.Hawn-Debug", "The mistakes of the configuration files and the hidden errors");
	        Config.set("Command.Help.Hawn-Rank", "Give, remove or check the rank of a player (Ranks.yml)");
	        Config.set("Command.Help.Broadcast", "Broadcast a message");
	        Config.set("Command.Help.Warning", "Broadcast a warning");
	        Config.set("Command.Help.Broadcast-Title", "Broadcast a title message");
	        Config.set("Command.Help.Broadcast-ActionBar", "Broadcast an actionbar message");
	        Config.set("Command.Help.AdminPanel", "Access to the admin panel");
	        Config.set("Command.Help.CheckAccount", "Check a player");
	        Config.set("Command.Help.ClearInv", "Reset player inv");
	        Config.set("Command.Help.InvSee", "See the inventory of a player");
	        Config.set("Command.Help.Ip", "See the ip of a player");
	        Config.set("Command.Help.List", "Get the list of players on the lobby");
	        Config.set("Command.Help.Spawn", "Go to the spawn");
	        Config.set("Command.Help.Spawn-Tp", "Tp a player to a spawn");
	        Config.set("Command.Help.DelSpawn", "Remove a spawn");
	        Config.set("Command.Help.SpawnList", "See the list of spawns");
	        Config.set("Command.Help.SetSpawn", "Set a spawn");
	        Config.set("Command.Help.SetWarp", "Set a warp");
	        Config.set("Command.Help.Warp", "Go to the warp");
	        Config.set("Command.Help.WarpList", "See the list of warps");
	        Config.set("Command.Help.DelWarp", "Remove the warp");
	        Config.set("Command.Help.EditWarp", "Edit warp location");
	        Config.set("Command.Help.Sun", "Clear the weather");
	        Config.set("Command.Help.Rain", "To make the world raining");
	        Config.set("Command.Help.Thunder", "If you like a bad weather");
	        Config.set("Command.Help.Day", "Put the day");
	        Config.set("Command.Help.Night", "Put the night");
	        Config.set("Command.Help.Fly", "Put the flight mode");
	        Config.set("Command.Help.FlySpeed", "Change the fly speed of a player");
	        Config.set("Command.Help.Speed", "Change or enable/disable speed");
	        Config.set("Command.Help.Heal", "Heal a player");
	        Config.set("Command.Help.Feed", "Feed a player");
	        Config.set("Command.Help.Ping", "Show the ping of a player");
	        Config.set("Command.Help.Vanish", "Vanish a player");
	        Config.set("Command.Help.Gamemode", "Set to player a gamemode");
	        Config.set("Command.Help.Burn", "Burn a player");
	        Config.set("Command.Help.Cleargrounditems", "Clear items on the ground");
	        Config.set("Command.Help.Clearmobs", "Clear mobs");
	        Config.set("Command.Help.EnderChest", "Open EnderChest");
	        Config.set("Command.Help.Exp", "Edit player exp");
	        Config.set("Command.Help.Getpos", "Get the location of a player");
	        Config.set("Command.Help.Hat", "Get a hat");
	        Config.set("Command.Help.Kickall", "Kick everyone");
	        Config.set("Command.Help.Repair", "Repair an item");
	        Config.set("Command.Help.Skull", "Get the head of a player");
	        Config.set("Command.Help.Suicide", "Kill yourself");
	        Config.set("Command.Help.Workbench", "Open player's workbench");
	        Config.set("Command.Help.ClearChat", "Show the help of the clearchat");
	        Config.set("Command.Help.DelayChat", "Put a delay on the chat");
	        Config.set("Command.Help.Gmute", "Mute the chat");
	        Config.set("Command.Help.Help", "Show the custom help, if enabled");
	        Config.set("Command.Help.Gotop", "Go to the highest block of your position");
	        Config.set("Command.Help.Emoji", "See the gui of emojis");
	        Config.set("Command.Help.Scoreboard", "Toggle off or on the scoreboard");
	        Config.set("Command.Help.Scoreboard-Set", "To change the actual scoreboard");
	        Config.set("Command.Help.Scoreboard-Keep", "Keep the scoreboard between servers");
	        Config.set("Command.Help.Scoreboard-List", "See all registered scoreboards");
	        Config.set("Command.Help.Option", "For main player's options");
	        Config.set("Command.Help.Hworld", "Manage world system");

        /* ----------------- *
			 * COMMANDS COMMANDS *
			 * ----------------- */
        Config.set("Command.Server-Info.General", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lServer information (All)",
		            "        &3created by Dianox",
		            "",
		            "  &8→ &6&lServer",
		            "&7&lTps&r&8:&r %tps%",
		            "&7&lJava version&r&8:&r %javaversion%",
		            "&7&lOS&r&8:&r %osversion%",
		            "&7&lHawn check update&r&8:&r %checkupdatehawn%",
		            "&7&lServer version&r&8:&r %serverversion%",
		            "",
		            "  &8→ &6&lMemory",
		            "&7&lMemory max &o(java)&r&8:&r %maxmemory%&8MB",
		            "&a&lFree&7&l/&c&lTotal&r&8:&r %freememory%&8MB&7/&7%totalmemory%&8MB",
		            "&8Bar-[%barmemory%&8]",
		            "",
		            "  &8→ &6&lCPU (Processor)",
		            "&7&lAverage load&8:&r %averagecpuload%&8%",
		            "&7&lActual load&8:&r %cpuload%&8%",
		            "&8Bar-[%barcpu%&8]",
		            "",
		            "  &8→ &6&lDisk space",
		            "&7&lTotal disk&r&8:&r %totalspace%&8MB",
		            "&a&lFree disk&7&l/&c&lTotal disk&7&l usable&r&8:&r %freespace%&8MB&7/&7%totalspace%&8MB",
		            "&8Bar-[%bardisk%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Memory", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lServer information (Memory)",
		            "",
		            "  &8→ &6&lMemory",
		            "&7&lMemory max &o(java)&r&8:&r %maxmemory%&8MB",
		            "&a&lFree&7&l/&c&lTotal&r&8:&r %freememory%&8MB&7/&7%totalmemory%&8MB",
		            "&8Bar-[%barmemory%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.CPU", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lServer information (CPU)",
		            "",
		            "  &8→ &6&lCPU (Processor)",
		            "&7&lAverage load&8:&r %averagecpuload%&8%",
		            "&7&lActual load&8:&r %cpuload%&8%",
		            "&8Bar-[%barcpu%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Disk", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lServer information (Disk)",
		            "",
		            "  &8→ &6&lDisk space",
		            "&7&lTotal disk&r&8:&r %totalspace%&8MB",
		            "&a&lFree disk&7&l/&c&lTotal disk&7&l usable&r&8:&r %freespace%&8MB&7/&7%totalspace%&8MB",
		            "&8Bar-[%bardisk%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Server", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lServer information (Server)",
		            "",
		            "  &8→ &6&lServer",
		            "&7&lTps&r&8:&r %tps%",
		            "&7&lJava version&r&8:&r %javaversion%",
		            "&7&lOS&r&8:&r %osversion%",
		            "&7&lHawn check update&r&8:&r %checkupdatehawn%",
		            "&7&lServer version&r&8:&r %serverversion%",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Tps", java.util.Arrays.asList("  &8→ &6&lTps&8: &r%tps%"));

        Config.set("Command.Version", java.util.Arrays.asList("  &8→ &6&lHawn version (created by Dianox)&8: &r%gethawnversion%"));

        // Since 1.4.8: /hawn debug
        Config.set("Debug.Header", java.util.Arrays.asList("&8&m-----&r &6Hawn debug &8&m-----"));
        Config.set("Debug.No-Config-Error", java.util.Arrays.asList("&aNo mistake found in the configuration files."));
        Config.set("Debug.Config-Errors", java.util.Arrays.asList("&e%arg 1% &7mistake(s) in the configuration files:"));
        Config.set("Debug.Auto", java.util.Arrays.asList("&e%arg 1% &7option(s) in AUTO left to another plugin:"));
        Config.set("Debug.No-Hidden-Error", java.util.Arrays.asList("&aNo hidden error since the start."));
        Config.set("Debug.Hidden-Errors", java.util.Arrays.asList("&e%arg 1% &7error(s) Hawn went on without since the start:"));
        Config.set("Debug.Tip", java.util.Arrays.asList("&7Plugin.Debug: true in general.yml writes them in the console, with their details."));
        // Since 1.4.8: /hawn rank
        Config.set("Ranks.Usage", java.util.Arrays.asList("%prefix% &7/hawn rank set <player> <rank> &8| &7remove <player> &8| &7info <player> &8| &7list"));
        Config.set("Ranks.Off", java.util.Arrays.asList("%prefix% &cThe ranks are off (Ranks.yml, Ranks.Enable: false)"));
        Config.set("Ranks.Unknown-Rank", java.util.Arrays.asList("%prefix% &cThe rank &e%arg 1% &cdoesn't exist or is off. Ranks: &7%arg 2%"));
        Config.set("Ranks.LuckPerms-Source", java.util.Arrays.asList("%prefix% &7The ranks come from LuckPerms (Ranks.Source): change the group of &e%arg 1% &7in LuckPerms (&e/lp user %arg 1% parent set <group>&7)"));
        Config.set("Ranks.Set", java.util.Arrays.asList("%prefix% &e%arg 1% &7has the rank &e%arg 2% &7now"));
        Config.set("Ranks.Removed", java.util.Arrays.asList("%prefix% &e%arg 1% &7no longer has a rank given by hand"));
        Config.set("Ranks.No-Rank-By-Hand", java.util.Arrays.asList("%prefix% &e%arg 1% &chas no rank given by hand (the permissions or LuckPerms give it)"));
        // 123: a Bedrock name with a dot (since 1.5.6)
        Config.set("Ranks.Name-With-Dot", java.util.Arrays.asList("%prefix% &e%arg 1% &chas a dot in their name (Bedrock): they must be online to get a rank, kept under their UUID"));
        Config.set("Ranks.Info", java.util.Arrays.asList("%prefix% &e%arg 1%&7: rank &e%arg 2% &7(%arg 3%) &8| &r%arg 4%"));
        Config.set("Ranks.Info-Offline", java.util.Arrays.asList("%prefix% &e%arg 1% &7is offline. Rank given by hand: &e%arg 2%"));
        Config.set("Ranks.List-Header", java.util.Arrays.asList("%prefix% &e%arg 1% &7rank(s), the first one at the top of the tab list:"));
        Config.set("Ranks.List-Line", java.util.Arrays.asList("&8- &e%arg 1% &7(priority %arg 2%) &r%arg 3% &8| &7online: &f%arg 4%"));
        Config.set("Ranks.Source.HAND", "given by hand");
        Config.set("Ranks.Source.PERMISSION", "by permission");
        Config.set("Ranks.Source.LUCKPERMS", "from LuckPerms");
        Config.set("Ranks.Source.DEFAULT", "the default rank");
        Config.set("Ranks.Source.NONE", "none");
        // Since 1.5: /hawn menu
        Config.set("Command.Help.Hawn-Menu", "Open a menu of the Menus folder for you or a player, or list them");
        // The holograms (since 1.6)
        Config.set("Holograms.Usage", java.util.Arrays.asList("%prefix% &7/hawn hologram create <name> [text] &8| &7delete <name> &8| &7movehere <name> &8| &7addline <name> <text> &8| &7setline <name> <line> <text> &8| &7removeline <name> <line> &8| &7list &8| &7enable <name> &8| &7disable <name>"));
        Config.set("Holograms.Created", java.util.Arrays.asList("%prefix% &7The hologram &e%arg 1% &7is created where you are"));
        Config.set("Holograms.Exists", java.util.Arrays.asList("%prefix% &cThe hologram &e%arg 1% &calready exists"));
        Config.set("Holograms.Not-Found", java.util.Arrays.asList("%prefix% &cThe hologram &e%arg 1% &cdoesn't exist"));
        Config.set("Holograms.Deleted", java.util.Arrays.asList("%prefix% &7The hologram &e%arg 1% &7is deleted"));
        Config.set("Holograms.Moved", java.util.Arrays.asList("%prefix% &7The hologram &e%arg 1% &7is now where you are"));
        Config.set("Holograms.Changed", java.util.Arrays.asList("%prefix% &7The hologram &e%arg 1% &7now has &e%arg 2% &7line(s)"));
        Config.set("Holograms.Bad-Line", java.util.Arrays.asList("%prefix% &cThe hologram &e%arg 1% &chas no line &e%arg 2%"));
        Config.set("Holograms.List", java.util.Arrays.asList("%prefix% &7Holograms: &e%arg 1%"));
        Config.set("Holograms.None", java.util.Arrays.asList("%prefix% &7No hologram in the Holograms folder"));
        Config.set("Holograms.Enabled", java.util.Arrays.asList("%prefix% &7The hologram &e%arg 1% &7is on: it is shown"));
        Config.set("Holograms.Disabled", java.util.Arrays.asList("%prefix% &7The hologram &e%arg 1% &7is off: it is hidden"));
        Config.set("Holograms.Off-Tag", java.util.Arrays.asList("&8(off)"));
        Config.set("Holograms.No-PacketEvents", java.util.Arrays.asList("%prefix% &cThe holograms need the plugin &ePacketEvents&c: modrinth.com/plugin/packetevents"));
        Config.set("Holograms.Bad-Name", java.util.Arrays.asList("%prefix% &cThe name of a hologram: letters, numbers, _ and -"));
        Config.set("Command.Help.Hawn-Hologram", "Show text at a place, in the language of each player");
        Config.set("Menus.Usage", java.util.Arrays.asList("%prefix% &7/hawn menu open <menu> [player] &8| &7edit [menu] &8| &7list"));
        Config.set("Menus.Opened", java.util.Arrays.asList("%prefix% &7The menu &e%arg 1% &7is open for &e%arg 2%"));
        Config.set("Menus.Not-Opened", java.util.Arrays.asList("%prefix% &cThe menu &e%arg 1% &cwas not opened for &e%arg 2% &c(permission or world)"));
        Config.set("Menus.List", java.util.Arrays.asList("%prefix% &7Menus: &e%arg 1%"));
        Config.set("Menus.None", java.util.Arrays.asList("%prefix% &7No menu in the Menus folder"));
        Config.set("TPS.Check.15", java.util.Arrays.asList("&cYour TPS is under %arg 1%, do something to improve the stability of your Lobby"));
        Config.set("TPS.Check.5", java.util.Arrays.asList("&cYour TPS is under %arg 1%, your server may shut down, do /stop to avoid any problems.", "&cCRITICAL SERVER CRITICAL STATE ATTENTION"));

        /* --------------- *
         * RELOAD COMMANDS *
         * --------------- */
        Config.set("Command.Reload", java.util.Arrays.asList("&aReloaded configuration"));

        Config.set("Command.Build-Bypass.On", java.util.Arrays.asList("&bYou can now bypass all the build restriction"));
        Config.set("Command.Build-Bypass.Off", java.util.Arrays.asList("&cYou can no longer bypass all the build restriction"));


        /*
         * Vanish
         */
        Config.set("Vanish.Vanish-On.Enable", true);
        Config.set("Vanish.Vanish-On.Messages", java.util.Arrays.asList("&7[ %player% is now vanished ]"));

        Config.set("Vanish.Vanish-Off.Enable", true);
        Config.set("Vanish.Vanish-Off.Messages", java.util.Arrays.asList("&7[ %player% is now no longer vanished ]"));
        Config.set("Vanish.Vanish-On-Others", java.util.Arrays.asList("&7[ %target% is now vanished by %player% ]"));
        Config.set("Vanish.Vanish-Off-Others", java.util.Arrays.asList("&7[ %target% is now no longer vanished by %player% ]"));

        Config.set("Maintenance.On", java.util.Arrays.asList("%prefix% &7You &aenabled&7 the maintenance"));
        Config.set("Maintenance.Off", java.util.Arrays.asList("%prefix% &7You &cdisabled&7 the maintenance"));
        Config.set("Maintenance.Broadcast.On", java.util.Arrays.asList(" &4* &cThe maintenance is &eon&4 *"));
        Config.set("Maintenance.Broadcast.Off", java.util.Arrays.asList(" &4* &cThe maintenance is &eoff&4 *"));

        Config.set("Urgent-mode.On", java.util.Arrays.asList("%prefix% &7You &aenabled&7 the urgent mode"));
        Config.set("Urgent-mode.Off", java.util.Arrays.asList("%prefix% &7You &cdisabled&7 the urgent mode"));
        Config.set("Urgent-mode.Broadcast.On", java.util.Arrays.asList(" &4* &cThe urgent mode is &eon&4 *"));
        Config.set("Urgent-mode.Broadcast.Off", java.util.Arrays.asList(" &4* &cThe urgent mode is &eoff&4 *"));
        Config.set("Urgent-mode.Zip", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &c&cA backup of Hawn has been made"));
        Config.set("Urgent-mode.Error-Disable", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cError, you need to be on the console to disable the urgent mode"));
        Config.set("Urgent-mode.Error-cant-use-the-command", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &c&cSorry but you can't use the command"));
        Config.set("Urgent-mode.Hawn-Watch-Panel-Admin", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cA modification has been detected by %player% on the admin panel",
		            "%arg1% in the file %arg2%"));
        Config.set("Urgent-mode.Disabled-Plugin-function", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cAll plugins have been disabled"));
        Config.set("Urgent-mode.Ops-Removed", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &c%arg1% operator(s) removed until the end of the urgent mode"));
        Config.set("Urgent-mode.Ops-Restored", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &7%arg1% operator(s) given back"));
        Config.set("Urgent-mode.Lockdown-Command", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cThe server is in urgent mode: the commands are disabled"));
        Config.set("Urgent-mode.Lockdown-Chat", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cThe server is in urgent mode: the chat is disabled"));
        Config.set("Urgent-mode.Zip-Failed", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cThe backup failed, see the console"));
        Config.set("Urgent-mode.Console-Only", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cThe urgent mode can only be started from the console"));
        Config.set("Urgent-mode.Back-To-Normal-For-All-Plugins", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &7All plugins have been &aenabled",
		            "&ePlease, a restart is needed to avoid any problems"));

        Config.set("Command-Blocker.Notify-Staff", java.util.Arrays.asList("%prefix% &e%player% tried to do this command: &b%arg1%"));

        Config.set("Command.SlotView.On", java.util.Arrays.asList("%prefix% &7You can now &asee&7 every slot of a gui or an inventory when you click on it"));
        Config.set("Command.SlotView.Off", java.util.Arrays.asList("%prefix% &7The SlotView is &cdisabled"));

        Config.set("Command.IP", java.util.Arrays.asList("%prefix% &7The player's ip is: &e%getplayerip%"));

        Config.set("Command.Kickall", java.util.Arrays.asList("%prefix% &7All player has been kick"));

        Config.set("Command.ClearGroundItems", java.util.Arrays.asList("%prefix% &7All items have been cleared"));

        Config.set("Command.ClearMobs", java.util.Arrays.asList("%prefix% &7All mobs have been cleared"));

        Config.set("Command.CheckAccount", java.util.Arrays.asList("",
		            "  &8→ &r&lPlayer info for&8:&r &b%target%",
		            "&7&lJoin date&r&8:&e %hawn_player_join_date%",
		            "&7&lFirst join date&r&8:&e %hawn_player_first_join_date%",
		            "&7&lIp&r&8:&e %player_ip%",
		            "",
		            "  &8→ &r&lOptions&8:&r &8(&aGreen &8=&7 true / &cRed&8 = &7false&8)",
		            "&7&lPlayer visibility: %pv_point%",
		            "&7&lSpeed: %ps_point% &7(&e%ps_number%&7)",
		            "&7&lFly: %pof_point%",
		            "&7&lDouble jump: %dj_point%",
		            "&7&lAuto broadcast: %ab_point%",
		            "&7&lVanished: %v_point%",
		            "&7&lKeep scoreboard: %ksb_point% &8(&e%scorename%&8)",
		            "&7&lJump Boost: %jb_point%",
		            "",
		            "&7&lGamemode: &e%gm_number%",
		            ""));

        // List

        Config.set("Command.List.Part-One", java.util.Arrays.asList("§8//§7§m---------------§r§8\\\\ §3[§bList§3] §8//§7§m---------------§r§8\\\\",
		            " ",
		            "  &8→ &6&lPage %number%",
		            " "));

        Config.set("Command.List.Part-Two", java.util.Arrays.asList("§8\\\\§7§m---------------§r§8// §3[§bList§3] §8\\\\§7§m---------------§r§8//"));

        Config.set("Command.List.Gui.Other.Page.Next", "&bNext");
        Config.set("Command.List.Gui.Other.Page.Back", "&bPrevious");
        Config.set("Command.List.Gui.Other.Back.PanelAdmin", "&c&lBack to the panel admin");
        Config.set("Command.List.Gui.Player.Survival", "&cSURVIVAL");
        Config.set("Command.List.Gui.Player.Spectator", "&eSPECTATOR");
        Config.set("Command.List.Gui.Player.Creative", "&6CREATIVE");
        Config.set("Command.List.Gui.Player.Adventure", "&aADVENTURE");
        Config.set("Command.List.Gui.Player.Gamemode", "&7Gamemode: ");
        Config.set("Command.List.Gui.Player.World", "&7World: &e");
        Config.set("Command.List.Gui.Player.LeftClick", "&eLeft-Click&7 to edit the player");

        // EDIT PLAYER

        Config.set("Command.EditPlayer.Gui.Gamemode.LeftClick", "&eLeft-Click&7 to edit the player's gamemode");
        Config.set("Command.EditPlayer.Gui.Gamemode.Survival", "&cSURVIVAL");
        Config.set("Command.EditPlayer.Gui.Gamemode.Spectator", "&eSPECTATOR");
        Config.set("Command.EditPlayer.Gui.Gamemode.Creative", "&6CREATIVE");
        Config.set("Command.EditPlayer.Gui.Gamemode.Adventure", "&aADVENTURE");

        Config.set("Command.EditPlayer.Gui.ClearInv.LeftClick", "&eLeft-Click&7 to clear the player's inventory/armor");
        Config.set("Command.EditPlayer.Gui.ClearInv.Item-Name", "&6Clear inventory");

        Config.set("Command.EditPlayer.Gui.Teleport.LeftClick", "&eLeft-Click&7 to be teleported to be the player");
        Config.set("Command.EditPlayer.Gui.Teleport.Item-Name", "&6Teleport to this player");

        Config.set("Command.EditPlayer.Gui.MoreSoon.Item-Name", "More soon");

        Config.set("Command.EditPlayer.Gui.BackToPlayerList.Item-Name", "&cBack to player list");

        // Since 1.5.3: the new items of Edit Player
        Config.set("Command.EditPlayer.Gui.Gamemode.Lore", java.util.Arrays.asList("", "&7Left click: the next gamemode", "&7Right click: the one before"));
        Config.set("Command.EditPlayer.Gui.Head.Lore", java.util.Arrays.asList("&7World: &f%world%", "&7Gamemode: &f%gamemode%", "&7Rank: &f%rank%"));
        Config.set("Command.EditPlayer.Gui.On", "&aon");
        Config.set("Command.EditPlayer.Gui.Off", "&coff");
        Config.set("Command.EditPlayer.Gui.Toggle.Lore", java.util.Arrays.asList("", "&7Click to switch it"));
        Config.set("Command.EditPlayer.Gui.Fly.Item-Name", "&eFly: %value%");
        Config.set("Command.EditPlayer.Gui.Vanish.Item-Name", "&eVanish: %value%");
        Config.set("Command.EditPlayer.Gui.Walk-Speed.Item-Name", "&eWalking speed: &f%value%/10");
        Config.set("Command.EditPlayer.Gui.Fly-Speed.Item-Name", "&eFlying speed: &f%value%/10");
        Config.set("Command.EditPlayer.Gui.Speed.Lore", java.util.Arrays.asList("", "&7Left click: &a+1&7, right click: &c-1", "&7Shift + click: back to normal"));
        Config.set("Command.EditPlayer.Gui.Heal.Item-Name", "&eHeal and feed");
        Config.set("Command.EditPlayer.Gui.Heal.Lore", java.util.Arrays.asList("", "&7Left click: heal", "&7Right click: feed"));
        Config.set("Command.EditPlayer.Gui.Teleport-Here.Item-Name", "&6Bring this player to you");
        Config.set("Command.EditPlayer.Gui.Teleport-Here.LeftClick", "&eLeft-Click&7 to teleport the player to you");
        Config.set("Command.EditPlayer.Gui.Rank.Item-Name", "&eRank given by hand: &f%value%");
        Config.set("Command.EditPlayer.Gui.Rank.Lore", java.util.Arrays.asList("", "&7Left click: the next rank", "&7Right click: the one before", "&7(- : no rank by hand)"));
        Config.set("Command.EditPlayer.Gui.Rank.LuckPerms", java.util.Arrays.asList("", "&7The ranks come from LuckPerms:", "&7change the group of the player there"));
        Config.set("Command.EditPlayer.Gui.Hider.Item-Name", "&eWho the player sees: %value%");
        Config.set("Command.EditPlayer.Gui.Hider.Everyone", "&aeveryone");
        Config.set("Command.EditPlayer.Gui.Hider.Staff", "&estaff and VIP");
        Config.set("Command.EditPlayer.Gui.Hider.Nobody", "&cnobody");
        Config.set("Command.EditPlayer.Gui.Hider.Lore", java.util.Arrays.asList("", "&7Click: the next state"));
        Config.set("Command.EditPlayer.Changed", java.util.Arrays.asList("%prefix% &e%arg2% &8» %arg1%"));

        //

        Config.set("Command.No-Clip.Enable", java.util.Arrays.asList("%prefix% &7The No clip is &aenabled"));

        Config.set("Command.No-Clip.Disable", java.util.Arrays.asList("%prefix% &7The No clip is &cdisabled"));

        Config.set("Command.NightVision", java.util.Arrays.asList("%prefix% &7You can see in the night"));
        Config.set("Command.NightVision-Off", java.util.Arrays.asList("%prefix% &7You no longer see in the night"));

        /* -------------- *
			 * SPAWN COMMANDS *
			 * -------------- */
        Config.set("Command.Spawn.Spawn-Set.Default", java.util.Arrays.asList("&cYou have not put a name for this spawn, an automatic name has been chosen",
		            "§eSpawn set on behalf of %spawnName%"));

        Config.set("Command.Spawn.Spawn-Set.Other", java.util.Arrays.asList("§eSpawn set on behalf of %spawnName%"));

        Config.set("Command.Del.Spawn-Delete", java.util.Arrays.asList("&bThe spawn &e%spawn%&b has been deleted"));

        // Since 1.7: portals, parkours, NPCs
        Config.set("Portals.Usage", java.util.Arrays.asList("%prefix% &7/hawn portal pos1 &8| &7pos2 &8| &7create <name> [action] &8| &7delete <name> &8| &7list &8| &7info <name> &8| &7addaction <name> <action> &8| &7removeaction <name> <number> &8| &7fill <name> &8| &7clear <name> &8| &7enable <name> &8| &7disable <name>"));
        Config.set("Portals.None", java.util.Arrays.asList("%prefix% &7No portal in the Portals folder"));
        Config.set("Portals.List", java.util.Arrays.asList("%prefix% &7Portals: &e%arg 1%"));
        Config.set("Portals.Pos-Set", java.util.Arrays.asList("%prefix% &7Corner &e%arg 1% &7of the portal: &e%arg 2%"));
        Config.set("Portals.Bad-Name", java.util.Arrays.asList("%prefix% &cThe name of a portal: letters, numbers, _ and -"));
        Config.set("Portals.Exists", java.util.Arrays.asList("%prefix% &cThe portal &e%arg 1% &calready exists"));
        Config.set("Portals.No-Selection", java.util.Arrays.asList("%prefix% &cSelect the area first: the WorldEdit wand, or /hawn portal pos1 and pos2"));
        Config.set("Portals.Different-Worlds", java.util.Arrays.asList("%prefix% &cThe two corners are in two worlds"));
        Config.set("Portals.Created", java.util.Arrays.asList("%prefix% &7The portal &e%arg 1% &7is created (&e%arg 2% &7blocks). Add its actions with /hawn portal addaction"));
        Config.set("Portals.Not-Found", java.util.Arrays.asList("%prefix% &cThe portal &e%arg 1% &cdoesn't exist"));
        Config.set("Portals.Deleted", java.util.Arrays.asList("%prefix% &7The portal &e%arg 1% &7is deleted"));
        Config.set("Portals.Info", java.util.Arrays.asList("%prefix% &e%arg 1%&7: &e%arg 2% &7blocks in &e%arg 3% &7(%arg 4%), &e%arg 5% &7action(s)"));
        Config.set("Portals.Info-Action", java.util.Arrays.asList("&8 %arg 1%. &7%arg 2%"));
        Config.set("Portals.Enabled", java.util.Arrays.asList("%prefix% &7The portal &e%arg 1% &7is on"));
        Config.set("Portals.Disabled", java.util.Arrays.asList("%prefix% &7The portal &e%arg 1% &7is off"));
        Config.set("Portals.Bad-Action", java.util.Arrays.asList("%prefix% &cThe portal &e%arg 1% &chas no action &e%arg 2%"));
        Config.set("Portals.Changed", java.util.Arrays.asList("%prefix% &7The portal &e%arg 1% &7now has &e%arg 2% &7action(s)"));
        Config.set("Portals.Filled", java.util.Arrays.asList("%prefix% &7The portal &e%arg 1% &7is filled with &e%arg 2% &7portal blocks: they don't break and don't lead to the Nether"));
        Config.set("Portals.Cleared", java.util.Arrays.asList("%prefix% &e%arg 2% &7portal blocks taken out of &e%arg 1%"));
        Config.set("Portals.Fill-Too-Big", java.util.Arrays.asList("%prefix% &cThe portal &e%arg 1% &chas &e%arg 2% &cblocks: &e%arg 3% &cat most can be filled"));
        Config.set("Parkours.Usage", java.util.Arrays.asList("%prefix% &7/hawn parkour create <name> &8| &7setstart <name> &8| &7setend <name> &8| &7addcheckpoint <name> &8| &7removecheckpoint <name> <number> &8| &7delete <name> &8| &7list &8| &7info <name> &8| &7top <name> &8| &7reset <name> [player] &8| &7enable <name> &8| &7disable <name>"));
        Config.set("Parkours.None", java.util.Arrays.asList("%prefix% &7No parkour in the Parkours folder"));
        Config.set("Parkours.List", java.util.Arrays.asList("%prefix% &7Parkours: &e%arg 1%"));
        Config.set("Parkours.Bad-Name", java.util.Arrays.asList("%prefix% &cThe name of a parkour: letters, numbers, _ and -"));
        Config.set("Parkours.Exists", java.util.Arrays.asList("%prefix% &cThe parkour &e%arg 1% &calready exists"));
        Config.set("Parkours.Created", java.util.Arrays.asList("%prefix% &7The parkour &e%arg 1% &7starts on the block where you are (&e%arg 2%&7). Add its checkpoints, then its end with /hawn parkour setend"));
        Config.set("Parkours.Not-Found", java.util.Arrays.asList("%prefix% &cThe parkour &e%arg 1% &cdoesn't exist"));
        Config.set("Parkours.Other-World", java.util.Arrays.asList("%prefix% &cThe parkour &e%arg 1% &cis in the world &e%arg 2%"));
        Config.set("Parkours.Start-Set", java.util.Arrays.asList("%prefix% &7The start of &e%arg 1% &7is here: &e%arg 2%"));
        Config.set("Parkours.End-Set", java.util.Arrays.asList("%prefix% &7The end of &e%arg 1% &7is here: &e%arg 2%"));
        Config.set("Parkours.Checkpoint-Added", java.util.Arrays.asList("%prefix% &7Checkpoint &e%arg 2% &7of &e%arg 1% &7added here: &e%arg 3%"));
        Config.set("Parkours.Bad-Checkpoint", java.util.Arrays.asList("%prefix% &cThe parkour &e%arg 1% &chas no checkpoint &e%arg 2%"));
        Config.set("Parkours.Checkpoint-Removed", java.util.Arrays.asList("%prefix% &7Checkpoint &e%arg 2% &7of &e%arg 1% &7removed, &e%arg 3% &7left"));
        Config.set("Parkours.Deleted", java.util.Arrays.asList("%prefix% &7The parkour &e%arg 1% &7and its records are deleted"));
        Config.set("Parkours.Info", java.util.Arrays.asList("%prefix% &e%arg 1% &7in &e%arg 2%&7: start &e%arg 3%&7, &e%arg 4% &7checkpoint(s), end &e%arg 5%&7, &e%arg 6% &7record(s)"));
        Config.set("Parkours.Not-Ready", java.util.Arrays.asList("%prefix% &cThe parkour &e%arg 1% &chas no end yet: /hawn parkour setend %arg 1%"));
        Config.set("Parkours.Top-Empty", java.util.Arrays.asList("%prefix% &7Nobody has finished &e%arg 1% &7yet"));
        Config.set("Parkours.Top-Header", java.util.Arrays.asList("%prefix% &7The best times on &e%arg 1%&7:"));
        Config.set("Parkours.Top-Line", java.util.Arrays.asList("&8 %arg 1%. &e%arg 2% &7- &a%arg 3%"));
        Config.set("Parkours.Reset", java.util.Arrays.asList("%prefix% &7The records of &e%arg 1% &7are deleted"));
        Config.set("Parkours.Reset-Player", java.util.Arrays.asList("%prefix% &7The record of &e%arg 2% &7on &e%arg 1% &7is deleted"));
        Config.set("Parkours.Enabled", java.util.Arrays.asList("%prefix% &7The parkour &e%arg 1% &7is on"));
        Config.set("Parkours.Disabled", java.util.Arrays.asList("%prefix% &7The parkour &e%arg 1% &7is off"));
        Config.set("Npcs.No-PacketEvents", java.util.Arrays.asList("%prefix% &cThe NPCs need the plugin &ePacketEvents&c: modrinth.com/plugin/packetevents"));
        Config.set("Npcs.Usage", java.util.Arrays.asList("%prefix% &7/hawn npc create <name> [name above] &8| &7delete <name> &8| &7list &8| &7info <name> &8| &7movehere <name> &8| &7rename <name> <text> &8| &7skin <name> <player> &8| &7addaction <name> <left|right> <action> &8| &7removeaction <name> <left|right> <number> &8| &7enable <name> &8| &7disable <name>"));
        Config.set("Npcs.None", java.util.Arrays.asList("%prefix% &7No NPC in the NPCs folder"));
        Config.set("Npcs.List", java.util.Arrays.asList("%prefix% &7NPCs: &e%arg 1%"));
        Config.set("Npcs.Bad-Name", java.util.Arrays.asList("%prefix% &cThe name of an NPC: letters, numbers, _ and -"));
        Config.set("Npcs.Exists", java.util.Arrays.asList("%prefix% &cThe NPC &e%arg 1% &calready exists"));
        Config.set("Npcs.Created", java.util.Arrays.asList("%prefix% &7The NPC &e%arg 1% &7is created where you are, with your skin"));
        Config.set("Npcs.Not-Found", java.util.Arrays.asList("%prefix% &cThe NPC &e%arg 1% &cdoesn't exist"));
        Config.set("Npcs.Deleted", java.util.Arrays.asList("%prefix% &7The NPC &e%arg 1% &7is deleted"));
        Config.set("Npcs.Info", java.util.Arrays.asList("%prefix% &e%arg 1% &7in &e%arg 2% &7(%arg 3%), skin of &e%arg 4%&7, &e%arg 5% &7left click action(s), &e%arg 6% &7right click action(s)"));
        Config.set("Npcs.Info-Action", java.util.Arrays.asList("&8 %arg 1% %arg 2%. &7%arg 3%"));
        Config.set("Npcs.Enabled", java.util.Arrays.asList("%prefix% &7The NPC &e%arg 1% &7is on"));
        Config.set("Npcs.Disabled", java.util.Arrays.asList("%prefix% &7The NPC &e%arg 1% &7is off"));
        Config.set("Npcs.Moved", java.util.Arrays.asList("%prefix% &7The NPC &e%arg 1% &7is now where you are"));
        Config.set("Npcs.Renamed", java.util.Arrays.asList("%prefix% &7The name of &e%arg 1% &7is changed"));
        Config.set("Npcs.Bad-Side", java.util.Arrays.asList("%prefix% &cWrite left or right"));
        Config.set("Npcs.Bad-Action", java.util.Arrays.asList("%prefix% &cThe NPC &e%arg 1% &chas no %arg 2% click action &e%arg 3%"));
        Config.set("Npcs.Actions-Changed", java.util.Arrays.asList("%prefix% &7The NPC &e%arg 1% &7now has &e%arg 3% %arg 2% &7click action(s)"));
        Config.set("Npcs.Skin-Loading", java.util.Arrays.asList("%prefix% &7Looking for the skin of &e%arg 1%&7..."));
        Config.set("Npcs.Skin-Not-Found", java.util.Arrays.asList("%prefix% &cNo skin found for &e%arg 1% &c(the account doesn't exist, or Mojang doesn't answer)"));
        Config.set("Npcs.Skin-Set", java.util.Arrays.asList("%prefix% &7The NPC &e%arg 1% &7wears the skin of &e%arg 2%"));
        Config.set("Command.Help.Hawn-Portal", "Areas that run actions when a player walks in");
        Config.set("Command.Help.Hawn-Parkour", "Parkours with a clock, checkpoints and records");
        Config.set("Command.Help.Hawn-Npc", "NPCs with a skin that run actions on a click");

        // Since 1.7.2: /hawn schedule
        Config.set("Schedules.List", java.util.Arrays.asList("%prefix% &7Schedules, it is &e%arg 1% &7(%arg 2%):"));
        Config.set("Schedules.Next", java.util.Arrays.asList(" &8- &e%arg 1%&7, next: &e%arg 2%"));
        Config.set("Schedules.Never", java.util.Arrays.asList(" &8- &e%arg 1%&7, never"));
        Config.set("Schedules.None", java.util.Arrays.asList("%prefix% &7No schedule in Schedules.yml"));
        Config.set("Schedules.Off", java.util.Arrays.asList("%prefix% &cSchedules.Enable is false in Schedules.yml: nothing runs on its own"));
        Config.set("Schedules.Run", java.util.Arrays.asList("%prefix% &7The schedule &e%arg 1% &7has just run"));
        Config.set("Schedules.Unknown", java.util.Arrays.asList("%prefix% &cNo schedule is named &e%arg 1%"));
        Config.set("Schedules.Usage", java.util.Arrays.asList("%prefix% &7/hawn schedule list &8| &7run <name>"));
        Config.set("Command.Help.Hawn-Schedule", "Actions at a fixed time");

        Config = ConfigDefaults.apply(file, loaded, Config);
    }
}