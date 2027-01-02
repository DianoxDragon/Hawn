package fr.dianox.hawn.utility.config.configs.customjoinitem;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import java.io.File;
import java.io.IOException;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public class ConfigCJIGeneral {
	
	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;
	
	public ConfigCJIGeneral() {}
	
	public static void loadConfig(Plugin plugin) {
		pl = plugin;
		
		file = new File(pl.getDataFolder(), "CustomJoinItem/General.yml");
		Config = YamlConfiguration.loadConfiguration(file);
		
		if (!pl.getDataFolder().exists()) {
			pl.getDataFolder().mkdir();
		}
		
		create();
	}
	
    public static File getFile() {
        return file;
    }

    public static YamlConfiguration getConfig() {
        return Config;
    }

    public static void reloadConfig() {
        loadConfig(pl);
    }

    /**
     * The file as it is, without adding anything in it (since 1.9.0, after a change with the editor).
     */
    public static void readAgain() {
        Config = YamlConfiguration.loadConfiguration(file);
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

        /*
         * General configuration
         */
        Config.set("Custom-Join-Item.Enable", true);
        Config.set("Custom-Join-Item.General-Option.Use_Permission_Per_Item", false);
        Config.set("Custom-Join-Item.General-Option.Use_In_Creative_Mode_In_Any_Case", false);
        Config.set("Custom-Join-Item.General-Option.Inventory-Click", true);
        Config.set("Custom-Join-Item.General-Option.Block-Drop", "ALL");
        Config.set("Custom-Join-Item.General-Option.World.All_World", false);
        Config.set("Custom-Join-Item.General-Option.World.Worlds", java.util.Arrays.asList(new String[] {
                "world",
                "world_nether"
            }));
        // Since 1.5: the join items given and removed when the player changes world (with Worlds: per item).
        // On for the new files only, the others keep the items of the join
        Config.set("Custom-Join-Item.General-Option.Change-World.Enable", !file.exists());

        /*
         * For armor
         */
        Config.set("Custom-Join-Item.Items.Armor.Helmet.Enable", true);
        Config.set("Custom-Join-Item.Items.Armor.Helmet.Item.Material", "DIAMOND_HELMET");
        Config.set("Custom-Join-Item.Items.Armor.Chestplate.Enable", true);
        Config.set("Custom-Join-Item.Items.Armor.Chestplate.Item.Material", "DIAMOND_CHESTPLATE");
        Config.set("Custom-Join-Item.Items.Armor.Chestplate.Item.Amount", 50);
        Config.set("Custom-Join-Item.Items.Armor.Chestplate.Item.Lore", java.util.Arrays.asList(new String[] {
                " ",
                "&a&lLook ! I have a lore, and 50"
            }));
        Config.set("Custom-Join-Item.Items.Armor.Chestplate.Item.Command-List", java.util.Arrays.asList(new String[] {
                "[command-player]: heal"
            }));

        Config.set("Custom-Join-Item.Items.Armor.Leggings.Enable", true);
        Config.set("Custom-Join-Item.Items.Armor.Leggings.Item.Material", "DIAMOND_LEGGINGS");
        Config.set("Custom-Join-Item.Items.Armor.Leggings.Item.Data-value", 0);
        Config.set("Custom-Join-Item.Items.Armor.Leggings.Item.Amount", 50);
        Config.set("Custom-Join-Item.Items.Armor.Leggings.Item.Lore", java.util.Arrays.asList(new String[] {
                " ",
                "&a&lIf you are not 1.13",
                "You can still, use Data-value for ID",
                "&cTo get a red wool for example"
            }));
        Config.set("Custom-Join-Item.Items.Armor.Leggings.Item.Command-List", java.util.Arrays.asList(new String[] {
                "classic message"
            }));

        Config.set("Custom-Join-Item.Items.Armor.Boots.Enable", true);
        Config.set("Custom-Join-Item.Items.Armor.Boots.Item.Material", "DIAMOND_BOOTS");
        Config.set("Custom-Join-Item.Items.Armor.Boots.Item.Data-value", 0);
        Config.set("Custom-Join-Item.Items.Armor.Boots.Item.Amount", 1);
        Config.set("Custom-Join-Item.Items.Armor.Boots.Item.Title", "&6Yes I have a title");
        Config.set("Custom-Join-Item.Items.Armor.Boots.Item.Lore", java.util.Arrays.asList(new String[] {}));
        Config.set("Custom-Join-Item.Items.Armor.Boots.Item.Command-List", java.util.Arrays.asList(new String[] {
                "[customcommand-player]: website",
                "[sounds]: BLOCK_ANVIL_LAND"
            }));

        /*
         * For inventory item
         */
        Config.set("Custom-Join-Item.Items.Inventory.Enable", true);

        Config.set("Custom-Join-Item.Items.Inventory.Items.CompassSelectyourServer.Material", "COMPASS");
        Config.set("Custom-Join-Item.Items.Inventory.Items.CompassSelectyourServer.Slot", 0);
        Config.set("Custom-Join-Item.Items.Inventory.Items.CompassSelectyourServer.Title", "&cServers");
        Config.set("Custom-Join-Item.Items.Inventory.Items.CompassSelectyourServer.Command-List", java.util.Arrays.asList(new String[] {
                "[menu]: servers",
                "[sounds]: NOTE_PIANO"
            }));

        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Material.Material", "SKULL_ITEM");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Material.Skull-Name", "%player%");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Material.Slot", 1);
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Material.Title", "&cProfil");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Material.Lore", java.util.Arrays.asList(new String[] {
                " ",
                "&7Right click: your profile"
            }));
        // Since 1.5: the profile menu (Menus/profile.yml)
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Material.Command-List", java.util.Arrays.asList(new String[] {
                "[menu]: profile",
                "[sounds]: NOTE_PIANO"
            }));

        // Since 1.8.1, for the new installations
        Config.set("Custom-Join-Item.Items.Inventory.Items.Cosmetics.Material", "ENDER_CHEST");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Cosmetics.Slot", 4);
        Config.set("Custom-Join-Item.Items.Inventory.Items.Cosmetics.Title", "{lang_text.cosmetics-item}");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Cosmetics.Lore", java.util.Arrays.asList(new String[] {"{lang_text.cosmetics-item-lore}"}));
        Config.set("Custom-Join-Item.Items.Inventory.Items.Cosmetics.Command-List", java.util.Arrays.asList(new String[] {"[cosmetics]"}));
        // Since 1.9.0, for the new installations
        Config.set("Custom-Join-Item.Items.Inventory.Items.Music.Material", "JUKEBOX");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Music.Slot", 5);
        Config.set("Custom-Join-Item.Items.Inventory.Items.Music.Title", "{lang_text.music-item}");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Music.Lore", java.util.Arrays.asList(new String[] {"{lang_text.music-item-lore}"}));
        Config.set("Custom-Join-Item.Items.Inventory.Items.Music.Command-List", java.util.Arrays.asList(new String[] {"[music]"}));
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-LobbyBow.Special-Items", "Special-LobbyBow");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-LobbyBow.Slot", 7);

        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Visibility.Special-Items", "Special-HidePlayers");
        Config.set("Custom-Join-Item.Items.Inventory.Items.Player-Visibility.Slot", 8);

        Config = ConfigDefaults.apply(file, loaded, Config, "Custom-Join-Item.Items");
    }

}