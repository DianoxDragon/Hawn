package fr.dianox.hawn.utility.config.configs.messages.nl_nl;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;

/**
 * The Dutch messages (Messages/nl_NL), since Hawn 1.5.4: the texts of ConfigMMsg translated.
 */
public class NLConfigMMsg {

	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;

	public NLConfigMMsg() {}

	public static void loadConfig(Plugin plugin) {
		pl = plugin;

		file = new File(pl.getDataFolder(), "Messages/nl_NL/Messages.yml");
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
         * Chat stuff
         */
        Config.set("ClearChat.No-Reason", "geen reden");
        Config.set("ClearChat.Anonymously", java.util.Arrays.asList(new String[] {" &4&l* &cDe chat is leeggemaakt &7(reden: %reason%&7) &4&l*"}));
        Config.set("ClearChat.Normal", java.util.Arrays.asList(new String[] {" &4&l* &cDe chat is leeggemaakt door &6%player% &7(reden: %reason%&7) &4&l*"}));
        Config.set("ClearChat.Own", java.util.Arrays.asList(new String[] {"%prefix% &e%player%&7, je chat is leeggemaakt"}));
        Config.set("ClearChat.Other.Target", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7, je chat is leeggemaakt"}));
        Config.set("ClearChat.Other.Sender", java.util.Arrays.asList(new String[] {"%prefix% &7De chat van &e%player%&7 is leeggemaakt"}));

        Config.set("MuteChat.Can-t-Speak", java.util.Arrays.asList(new String[] {"%prefix% &cJe kunt niet praten: de chat is gedempt"}));
        Config.set("MuteChat.Admin.On", java.util.Arrays.asList(new String[] {" &4&m&l-<-=->-&r &cDe chat is gedempt door &6%player% &4&m&l-<-=->-"}));
        Config.set("MuteChat.Admin.On-Time", java.util.Arrays.asList(new String[] {" &4&m&l-<-=->-&r &cDe chat is gedempt door &6%player%&c voor &6%minutes% minuten &4&m&l-<-=->-"}));
        Config.set("MuteChat.Admin.Off", java.util.Arrays.asList(new String[] {" &3&m&l->-=-<-&r &bDe chat is &aweer open &bgezet door &e%player% &3&m&l->-=-<-"}));

        Config.set("Ping.Self", java.util.Arrays.asList(new String[] {"%prefix% &7Je ping is &e%ping%&7 ms"}));
        Config.set("Ping.Other", java.util.Arrays.asList(new String[] {"%prefix% &7De ping van &b%target%&7 is &e%ping%&7 ms"}));

        Config.set("ChatDelay.Delay", java.util.Arrays.asList(new String[] {"%prefix% &cJe kunt nog niet praten: wacht &6%DELAY%&c seconde(n) tussen twee berichten"}));
        Config.set("ChatDelay.Admin.Set", java.util.Arrays.asList(new String[] {"%prefix% &7De vertraging van de chat is op &e%DELAY%&7 seconde(n) gezet",
        		"          &7&oVergeet niet deze waarde in de configuratie te wijzigen",
        		"          &7&oAnders is ze weg bij de volgende herstart"}));
        Config.set("ChatDelay.Admin.Removed", java.util.Arrays.asList(new String[] {"%prefix% &7De vertraging van de chat is &cuitgezet"}));

        Config.set("Broadcast", java.util.Arrays.asList(new String[] {"&8[&eBroadcast&8]&r %broadcast%"}));

        /*
         * Weather and Time
         */
        Config.set("Weather.Set.Sun.Enable", true);
        Config.set("Weather.Set.Sun.Message", java.util.Arrays.asList(new String[] {"%prefix% &7Geen regen en onweer meer, &eleve de zon&7!"}));
        Config.set("Weather.Set.Rain.Enable", true);
        Config.set("Weather.Set.Rain.Message", java.util.Arrays.asList(new String[] {"%prefix% &7Het &bregent&7 nu in deze wereld, &bpas op dat je niet nat wordt&7!"}));
        Config.set("Weather.Set.Thunder.Enable", true);
        Config.set("Weather.Set.Thunder.Message", java.util.Arrays.asList(new String[] {"%prefix% &6&k!!!!&7 &eEr komt onweer aan&7... &ePas op voor de bliksem &6&k!!!!"}));

        Config.set("Time.Set.Day.Enable", true);
        Config.set("Time.Set.Day.Message", java.util.Arrays.asList(new String[] {"%prefix% &7Het is &eochtend&7, tijd voor school"}));
        Config.set("Time.Set.Night.Enable", true);
        Config.set("Time.Set.Night.Message", java.util.Arrays.asList(new String[] {"%prefix% &f&lHet wordt donker. Pas op, de nacht is donker en vol verschrikkingen!"}));

        /*
         * FLY COMMANDS
         */
        Config.set("Fly.Enable.Enable", true);
        Config.set("Fly.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vliegen is &aaangezet"}));
        Config.set("Fly.Enable-Other.Enable", true);
        Config.set("Fly.Enable-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vliegen is &aaangezet &7door &e%player%"}));
        Config.set("Fly.Enable-Other-Executor.Enable", true);
        Config.set("Fly.Enable-Other-Executor.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vliegen van &e%target%&7 is &aaangezet"}));

        Config.set("Fly.Disable.Enable", true);
        Config.set("Fly.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vliegen is &cuitgezet"}));
        Config.set("Fly.Disable-Other.Enable", true);
        Config.set("Fly.Disable-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vliegen is &cuitgezet &7door &e%player%"}));
        Config.set("Fly.Disable-Other-Executor.Enable", true);
        Config.set("Fly.Disable-Other-Executor.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vliegen van &e%target%&7 is &cuitgezet"}));

        /* ----------------- *
			 * GAMEMODE COMMANDS *
			 * ----------------- */
        Config.set("Gamemode.Self.Survival.Enable", true);
        Config.set("Gamemode.Self.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is nu &eSurvival"}));
        Config.set("Gamemode.Self.Creative.Enable", true);
        Config.set("Gamemode.Self.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is nu &eCreatief"}));
        Config.set("Gamemode.Self.Adventure.Enable", true);
        Config.set("Gamemode.Self.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is nu &eAvontuur"}));
        Config.set("Gamemode.Self.Spectator.Enable", true);
        Config.set("Gamemode.Self.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is nu &eToeschouwer"}));

        Config.set("Gamemode.Other.Survival.Enable", true);
        Config.set("Gamemode.Other.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is door &b%player%&7 op &eSurvival&7 gezet"}));
        Config.set("Gamemode.Other.Creative.Enable", true);
        Config.set("Gamemode.Other.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is door &b%player%&7 op &eCreatief&7 gezet"}));
        Config.set("Gamemode.Other.Adventure.Enable", true);
        Config.set("Gamemode.Other.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is door &b%player%&7 op &eAvontuur&7 gezet"}));
        Config.set("Gamemode.Other.Spectator.Enable", true);
        Config.set("Gamemode.Other.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je spelmodus is door &b%player%&7 op &eToeschouwer&7 gezet"}));

        Config.set("Gamemode.Other-Sender.Survival.Enable", true);
        Config.set("Gamemode.Other-Sender.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De spelmodus van &b%player%&7 is nu &eSurvival"}));
        Config.set("Gamemode.Other-Sender.Creative.Enable", true);
        Config.set("Gamemode.Other-Sender.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De spelmodus van &b%player%&7 is nu &eCreatief"}));
        Config.set("Gamemode.Other-Sender.Adventure.Enable", true);
        Config.set("Gamemode.Other-Sender.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De spelmodus van &b%player%&7 is nu &eAvontuur"}));
        Config.set("Gamemode.Other-Sender.Spectator.Enable", true);
        Config.set("Gamemode.Other-Sender.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De spelmodus van &b%player%&7 is nu &eToeschouwer"}));

        Config.set("Gamemode.Error.Alread-In-The-Good-GM.Enable", true);
        Config.set("Gamemode.Error.Alread-In-The-Good-GM.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe bent al in deze spelmodus"}));
        Config.set("Gamemode.Error.Alread-In-The-Good-GM-Others.Enable", true);
        Config.set("Gamemode.Error.Alread-In-The-Good-GM-Others.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe speler %target% is al in deze spelmodus"}));

        /* -------------- *
			 * GOTOP COMMANDS *
			 * -------------- */
        Config.set("Gotop.Enable", true);
        Config.set("Gotop.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent naar het hoogste blok op je plek geteleporteerd"}));

        /* ------------- *
			 * FEED COMMANDS *
			 * ------------- */
        Config.set("Feed.Self.Enable", true);
        Config.set("Feed.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent gevoed"}));

        Config.set("Feed.Other.Enable", true);
        Config.set("Feed.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent gevoed door &e%player%"}));
        Config.set("Feed.Other-Sender.Enable", true);
        Config.set("Feed.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7 is gevoed"}));

        /* ------------- *
			 * HEAL COMMANDS *
			 * ------------- */
        Config.set("Heal.Self.Enable", true);
        Config.set("Heal.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent genezen"}));

        Config.set("Heal.Other.Enable", true);
        Config.set("Heal.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent genezen door &e%player%"}));
        Config.set("Heal.Other-Sender.Enable", true);
        Config.set("Heal.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7 is genezen"}));

        /* ------------------- *
			 * ENDERCHEST COMMANDS *
			 * ------------------- */

        Config.set("EnderChest.Self.Enable", true);
        Config.set("EnderChest.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt je enderkist geopend"}));

        Config.set("EnderChest.Other-Sender.Enable", true);
        Config.set("EnderChest.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt de enderkist van &e%target%&7 geopend"}));

        /* --------------- *
			 * INVSEE COMMANDS *
			 * --------------- */

        Config.set("InvSee.Other-Sender.Enable", true);
        Config.set("InvSee.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt de inventaris van &e%target%&7 geopend"}));

        /* ------------------- *
			 * SCOREBOARD COMMANDS *
			 * ------------------- */
        Config.set("Scoreboard.Toggle.On.Enable", true);
        Config.set("Scoreboard.Toggle.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Het scoreboard is &aaangezet"}));
        Config.set("Scoreboard.Toggle.Off.Enable", true);
        Config.set("Scoreboard.Toggle.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Het scoreboard is &cuitgezet"}));

        Config.set("Scoreboard.Changes.Enable", true);
        Config.set("Scoreboard.Changes.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je scoreboard is nu &e%arg1%"}));
        Config.set("Scoreboard.Error-Changes.Enable", true);
        Config.set("Scoreboard.Error-Changes.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cHet scoreboard &6%arg1%&c bestaat niet"}));

        Config.set("Scoreboard.Keep-On.Enable", true);
        Config.set("Scoreboard.Keep-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je houdt nu dit scoreboard"}));
        Config.set("Scoreboard.Keep-Off.Enable", true);
        Config.set("Scoreboard.Keep-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je houdt dit scoreboard &cniet meer"}));

        Config.set("Scoreboard.Error-No-Perm-For-Any-Score.Enable", true);
        Config.set("Scoreboard.Error-No-Perm-For-Any-Score.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe hebt voor geen enkel scoreboard de permissie"}));

        /* ------------- *
			 * WARP COMMANDS *
			 * ------------- */
        Config.set("Warp.Tp.Self.Enable", true);
        Config.set("Warp.Tp.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent naar de warp &e%warp%&7 geteleporteerd"}));
        Config.set("Warp.Tp.Self-Delay.Enable", true);
        Config.set("Warp.Tp.Self-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%second%&c seconde(n)&7 voor je wordt geteleporteerd"}));

        Config.set("Warp.Tp.Other.Enable", true);
        Config.set("Warp.Tp.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent door &b%player%&7 naar de warp &e%warp%&7 geteleporteerd"}));
        Config.set("Warp.Tp.Other-Sender.Enable", true);
        Config.set("Warp.Tp.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt &b%target%&7 naar de warp &e%warp%&7 geteleporteerd"}));
        Config.set("Warp.Tp.Other-Sender-Delay.Enable", true);
        Config.set("Warp.Tp.Other-Sender-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%second%&c seconde(n)&7 tot deze speler wordt geteleporteerd"}));

        Config.set("Warp.List.Enable", true);
        Config.set("Warp.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &bWarps:&e %warplist%"}));

        Config.set("Warp.No-Warp.Enable", true);
        Config.set("Warp.No-Warp.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEr is geen warp"}));

        Config.set("Warp.Set.Warp-Set.Enable", true);
        Config.set("Warp.Set.Warp-Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De warp &e%arg%&7 is gemaakt"}));
        Config.set("Warp.Set.Warp-Already-Exist.Enable", true);
        Config.set("Warp.Set.Warp-Already-Exist.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDeze naam bestaat al"}));

        Config.set("Warp.Del.Warp-Doesnt-Exist.Enable", true);
        Config.set("Warp.Del.Warp-Doesnt-Exist.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDeze warp bestaat niet"}));
        Config.set("Warp.Del.Warp-Delete.Enable", true);
        Config.set("Warp.Del.Warp-Delete.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De warp &e%warp%&7 is &cverwijderd"}));

        Config.set("Warp.Edit.Warp-Edited.Enable", true);
        Config.set("Warp.Edit.Warp-Edited.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De plek van de warp &e%warp%&7 is bijgewerkt"}));

        /* ---------------- *
			 * SUICIDE COMMANDS *
			 * ---------------- */

        Config.set("Suicide.Self.Enable", true);
        Config.set("Suicide.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt jezelf gedood"}));

        Config.set("Suicide.Broadcast.Enable", true);
        Config.set("Suicide.Broadcast.Messages", java.util.Arrays.asList(new String[] {"&7%player% heeft afscheid genomen van de wereld"}));

        /* --------------- *
			 * REPAIR COMMANDS *
			 * --------------- */

        Config.set("Repair.Repaired.Enable", true);
        Config.set("Repair.Repaired.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Het voorwerp &e%item% &7is gerepareerd"}));

        Config.set("Repair.Can-t-Repair.Enable", true);
        Config.set("Repair.Can-t-Repair.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDit voorwerp kan niet worden gerepareerd"}));

        /* ------------ *
			 * EXP COMMANDS *
			 * ------------ */

        Config.set("Exp.Add.Sender.Enable", true);
        Config.set("Exp.Add.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%number_exp% &7ervaringspunten gegeven aan &b%target%"}));
        Config.set("Exp.Add.Target.Enable", true);
        Config.set("Exp.Add.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt &e%number_exp% &7ervaringspunten gekregen"}));

        Config.set("Exp.Set.Sender.Enable", true);
        Config.set("Exp.Set.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De ervaringspunten van &b%target%&7 zijn op &e%number_exp%&7 gezet"}));
        Config.set("Exp.Set.Target.Enable", true);
        Config.set("Exp.Set.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je ervaringspunten zijn op &e%number_exp%&7 gezet"}));

        Config.set("Exp.Take.Sender.Enable", true);
        Config.set("Exp.Take.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &b%target%&7 is &e%number_exp%&7 ervaringspunten kwijt"}));
        Config.set("Exp.Take.Target.Enable", true);
        Config.set("Exp.Take.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent &e%number_exp%&7 ervaringspunten kwijt"}));
        Config.set("Exp.Take.Sender-Error.Enable", true);
        Config.set("Exp.Take.Sender-Error.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe kunt &e%target%&c niet meer dan &6%target_exp_points%&c ervaringspunten afnemen"}));

        Config.set("Exp.Clear.Sender.Enable", true);
        Config.set("Exp.Clear.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &b%target%&7 heeft nu 0 ervaringspunten"}));
        Config.set("Exp.Clear.Target.Enable", true);
        Config.set("Exp.Clear.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je ervaringspunten zijn op nul gezet"}));

        /* ------------------ *
			 * WORKBENCH COMMANDS *
			 * ------------------ */
        Config.set("WorkBench.Self.Enable", true);
        Config.set("WorkBench.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt je werkbank geopend"}));

        Config.set("WorkBench.Target.Enable", true);
        Config.set("WorkBench.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je werkbank is geopend door &e%player%"}));
        Config.set("WorkBench.Sender.Enable", true);
        Config.set("WorkBench.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt de werkbank voor &e%target%&7 geopend"}));

        /* ------------- *
			 * BURN COMMANDS *
			 * ------------- */
        Config.set("Burn.Target.Enable", true);
        Config.set("Burn.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je brandt &b%duration%&7 seconden door &e%player%"}));
        Config.set("Burn.Sender.Enable", true);
        Config.set("Burn.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je laat &e%target%&7 &b%duration%&7 seconden branden"}));

        /* -------------- *
			 * SKULL COMMANDS *
			 * -------------- */
        Config.set("Skull.Self.Enable", true);
        Config.set("Skull.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt je eigen hoofd gekregen"}));

        Config.set("Skull.Sender.Enable", true);
        Config.set("Skull.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt het hoofd van &e%target%&7 gekregen"}));
        Config.set("Skull.Target.Enable", false);
        Config.set("Skull.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%player%&7 heeft je hoofd genomen"}));

        /*
         * Hat
         */
        Config.set("Hat.Self.Set.Enable", true);
        Config.set("Hat.Self.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Je nieuwe hoed staat op"}));
        Config.set("Hat.Self.Removed.Enable", true);
        Config.set("Hat.Self.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Je hoed is afgezet"}));

        Config.set("Hat.Other-Target.Set.Enable", true);
        Config.set("Hat.Other-Target.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Je hebt een nieuwe hoed gekregen van &e%player%"}));
        Config.set("Hat.Other-Target.Removed.Enable", true);
        Config.set("Hat.Other-Target.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Je hoed is afgezet door &e%player%"}));

        Config.set("Hat.Other-Sender.Set.Enable", true);
        Config.set("Hat.Other-Sender.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Je hebt &e%target%&7 een nieuwe hoed opgezet"}));
        Config.set("Hat.Other-Sender.Removed.Enable", true);
        Config.set("Hat.Other-Sender.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Je hebt de hoed van &e%target%&7 afgezet"}));

        Config.set("Hat.Error.No-Hat-Can-Be-Set.Enable", true);
        Config.set("Hat.Error.No-Hat-Can-Be-Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &cDit voorwerp kan niet als hoed worden opgezet"}));
        Config.set("Hat.Error.Need-Have-NoEmpty-Helmet.Enable", true);
        Config.set("Hat.Error.Need-Have-NoEmpty-Helmet.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &cJe draagt geen hoed die kan worden afgezet"}));

        /*
         * GetPos
         */
        Config.set("GetPos.Enable", true);
        Config.set("GetPos.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De positie van de speler is: &e%X% %Y% %Z%&7 in de wereld &b%world%"}));

        /*
         * Vanish stuff
         */
        Config.set("Vanish.Self.Enable", true);
        Config.set("Vanish.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish is &aaangezet"}));
        Config.set("Vanish.Self-Disabled.Enable", true);
        Config.set("Vanish.Self-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish is &cuitgezet"}));
        /*Config.set("Vanish.Self-Still.Enable", true);
        Config.set("Vanish.Self-Still.Messages", java.util.Arrays.asList(new String[] {"&bVanish staat nog aan"}));*/
        Config.set("Vanish.Other-Target.Enable", true);
        Config.set("Vanish.Other-Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish is &aaangezet &7door &e%player%"}));
        Config.set("Vanish.Other-Target-Disabled.Enable", true);
        Config.set("Vanish.Other-Target-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish is &cuitgezet &7door &e%player%"}));
        Config.set("Vanish.Other-Sender.Enable", true);
        Config.set("Vanish.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish van &b%target%&7 is &aaangezet &7door &e%player%"}));
        Config.set("Vanish.Other-Sender-Disabled.Enable", true);
        Config.set("Vanish.Other-Sender-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish van &b%target%&7 is &cuitgezet &7door &e%player%"}));
        Config.set("Vanish.Action-Bar", java.util.Arrays.asList(new String[] {"&aJe bent onzichtbaar (vanish)"}));

        /*
         * Clear inv stuff
         */
        Config.set("ClearInv.Self.Enable", true);
        Config.set("ClearInv.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je inventaris is leeggemaakt"}));
        Config.set("ClearInv.Other-Target.Enable", true);
        Config.set("ClearInv.Other-Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je inventaris is leeggemaakt door &e%player%"}));
        Config.set("ClearInv.Other-Sender.Enable", true);
        Config.set("ClearInv.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De inventaris van &e%target%&7 is leeggemaakt"}));

        /*
         * Spawn stuff
         */
        Config.set("Spawn.Tp.Self-Delay.Enable", true);
        Config.set("Spawn.Tp.Self-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%second%&c seconde(n)&7 voor je wordt geteleporteerd"}));
        Config.set("Spawn.Tp.Other-Sender-Delay.Enable", true);
        Config.set("Spawn.Tp.Other-Sender-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%second%&c seconde(n)&7 tot deze speler wordt geteleporteerd"}));

        Config.set("Spawn.List.Enable", true);
        Config.set("Spawn.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &bSpawns:&e %spawnlist%"}));

        Config.set("Spawn.No-Spawn.Enable", true);
        Config.set("Spawn.No-Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEr is geen spawn"}));

        /*
         * Warning stuff
         */
        Config.set("Warning", java.util.Arrays.asList(new String[] {
        		"<--center--> &4&m>-----------------------<",
        		"",
        		"%broadcast%",
        		"",
        		"<--center--> &4&m>-----------------------<"}));

        /*
         *
         *
         * EVENTS
         *
         *
         */

        Config.set("Teleport.VoidTP", java.util.Arrays.asList(new String[] {"%prefix% &7O nee, je bent in de leegte gevallen"}));
        Config.set("Anti-Swear.Notify-Staff", java.util.Arrays.asList(new String[] {"&8[&eAnti&7-&eScheldwoorden&8] &b%player% &7schreef &e%message%"}));
        Config.set("Anti-Spam.Repeat", java.util.Arrays.asList(new String[] {"%prefix% &cStuur niet twee keer hetzelfde bericht"}));
        Config.set("Anti-Spam.Caps", java.util.Arrays.asList(new String[] {"%prefix% &cTe veel hoofdletters in je bericht"}));
        Config.set("Anti-Advertising.Blocked", java.util.Arrays.asList(new String[] {"%prefix% &cGeen reclame in de chat: adressen van andere servers mogen niet"}));
        Config.set("Anti-Advertising.Notify-Staff", java.util.Arrays.asList(new String[] {"&8[&eAnti&7-&eReclame&8] &b%player% &7wilde sturen: &e%message%"}));

        Config.set("LaunchPad.Cant-Use-Cooldown.Enable", true);
        Config.set("LaunchPad.Cant-Use-Cooldown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je kunt de launchpads nog niet opnieuw gebruiken"}));

        Config.set("Cancel-Tp.Warp.Enable", true);
        Config.set("Cancel-Tp.Warp.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Teleportatie &cgeannuleerd"}));
        Config.set("Cancel-Tp.Spawn.Enable", true);
        Config.set("Cancel-Tp.Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Teleportatie &cgeannuleerd"}));

        Config.set("Custom-Join-Item.Error.FunGun.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.FunGun.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%timedelayfunguncji% &c&lseconde(n)&7!"}));
        // The grappling hook (since 1.5.5)
        Config.set("Custom-Join-Item.Error.Grappling.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.Grappling.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%timedelaygrapplingcji% &c&lseconde(n)&7!"}));
        Config.set("Custom-Join-Item.Error.Grappling.Too-Far.Enable", true);
        Config.set("Custom-Join-Item.Error.Grappling.Too-Far.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe haak is te ver weg!"}));
        // The pearl mount (since 1.5.6)
        Config.set("Custom-Join-Item.Error.PearlMount.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.PearlMount.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%timedelaypearlmountcji% &c&lseconde(n)&7!"}));
        Config.set("Custom-Join-Item.Error.PearlMount.Height.Enable", true);
        Config.set("Custom-Join-Item.Error.PearlMount.Height.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe parelrit werkt alleen tussen de hoogtes &e%arg1% &cen &e%arg2%"}));

        /*
         *
         *
         * PLAYER OPTION
         *
         *
         */

        Config.set("PlayerOption.Help.Enable", true);
        Config.set("PlayerOption.Help.Messages", java.util.Arrays.asList(new String[] {
        		"&8//&7&m---------------&r&8\\\\ &3[&bPlayerOption&3] &8//&7&m---------------&r&8\\\\",
        		"",
        		"     &l>> &e&o&lHulp bij de opties van de speler",
        		"",
        		" &8>> &7/option fly - &eVliegen aan- of uitzetten",
        		" &8>> &7/option doublejump - &eDubbele sprong aan- of uitzetten",
        		" &8>> &7/option speed - &eSnelheid aan- of uitzetten",
        		" &8>> &7/option flyspeed - &eVliegsnelheid aan- of uitzetten",
        		" &8>> &7/option jumpboost - &eSprongkracht aan- of uitzetten",
        		" &8>> &7/option autobc - &eAutomatische aankondigingen tonen of verbergen",
        		" &8>> &7/option pv - &eDe andere spelers tonen of verbergen",
        		" &8>> &7/option time - &eDe tijd kiezen die je ziet",
        		" &8>> &7/option weather - &eHet weer kiezen dat je ziet",
        		"",
        		"&8\\\\&7&m---------------&r&8// &3[&bPlayerOption&3] &8\\\\&7&m---------------&r&8//"}));

        Config.set("PlayerOption.DoubleJump.Enable.Enable", true);
        Config.set("PlayerOption.DoubleJump.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je dubbele sprong is &aaangezet"}));
        Config.set("PlayerOption.DoubleJump.Disable.Enable", true);
        Config.set("PlayerOption.DoubleJump.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je dubbele sprong is &cuitgezet"}));

        Config.set("PlayerOption.Speed.Enable.Enable", true);
        Config.set("PlayerOption.Speed.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je snelheid is &aaangezet"}));
        Config.set("PlayerOption.Speed.Disable.Enable", true);
        Config.set("PlayerOption.Speed.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je snelheid is &cuitgezet"}));
        Config.set("PlayerOption.Speed.Set.Enable", true);
        Config.set("PlayerOption.Speed.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je snelheid is op &e%arg1%&7 gezet"}));

        Config.set("PlayerOption.FlySpeed.Enable.Enable", true);
        Config.set("PlayerOption.FlySpeed.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je vliegsnelheid is &aaangezet"}));
        Config.set("PlayerOption.FlySpeed.Disable.Enable", true);
        Config.set("PlayerOption.FlySpeed.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je vliegsnelheid is &cuitgezet"}));
        Config.set("PlayerOption.FlySpeed.Set.Enable", true);
        Config.set("PlayerOption.FlySpeed.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je vliegsnelheid is op &e%arg1%&7 gezet"}));

        Config.set("PlayerOption.JumpBoost.Enable.Enable", true);
        Config.set("PlayerOption.JumpBoost.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je sprongkracht is &aaangezet"}));
        Config.set("PlayerOption.JumpBoost.Disable.Enable", true);
        Config.set("PlayerOption.JumpBoost.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je sprongkracht is &cuitgezet"}));

        Config.set("PlayerOption.AutoBroadcast.Enable.Enable", true);
        Config.set("PlayerOption.AutoBroadcast.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De automatische aankondigingen worden &agetoond"}));
        Config.set("PlayerOption.AutoBroadcast.Disable.Enable", true);
        Config.set("PlayerOption.AutoBroadcast.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De automatische aankondigingen worden &cverborgen"}));

        Config.set("PlayerOption.PlayerVisibility.ON.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.ON.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Poef! De spelers zijn verdwenen"}));
        Config.set("PlayerOption.PlayerVisibility.OFF.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.OFF.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De spelers zijn nu zichtbaar"}));
        // Since 1.4.9: the third state of the player hider
        Config.set("PlayerOption.PlayerVisibility.STAFF.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.STAFF.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Alleen de staff en de VIP's zijn nu zichtbaar"}));
        // Since 1.5: the menus
        Config.set("Menus.Not-Found", java.util.Arrays.asList("%prefix% &cHet menu &e%arg% &cbestaat niet"));
        Config.set("Menus.Not-In-This-World", java.util.Arrays.asList("%prefix% &cDit menu kan in deze wereld niet worden geopend"));

        Config.set("PlayerOption.Error.DoubleJump-Disabled.Enable", true);
        Config.set("PlayerOption.Error.DoubleJump-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe dubbele sprong staat uit in &6Cosmetics-Fun/DoubleJump.yml"}));
        Config.set("PlayerOption.Error.DoubleJump-Not-Good-World.Enable", true);
        Config.set("PlayerOption.Error.DoubleJump-Not-Good-World.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe dubbele sprong mag niet in deze wereld"}));

        // Since 1.5.7: /speed <n> and /flyspeed <n> while the option is off, with the command that turns it on
        Config.set("PlayerOption.Error.Turn-On-First.Enable", true);
        Config.set("PlayerOption.Error.Turn-On-First.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDeze optie staat uit: zet haar eerst aan met &e%arg1%"}));
        //Config.set("PlayerOption.Error.Option-Already-Set.Enable", Boolean.valueOf(true));
        //Config.set("PlayerOption.Error.Option-Already-Set.Messages", java.util.Arrays.asList(new String[] {"&cDeze optie staat al zo"}));
        Config.set("PlayerOption.Error.Player-Visibility.Time.Enable", true);
        Config.set("PlayerOption.Error.Player-Visibility.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &4&l%timedelaypvcji% &c&lseconde(n)&7!"}));

        Config.set("PlayerOption.Error.Not-Enable-In-A-World.Enable", true);
        Config.set("PlayerOption.Error.Not-Enable-In-A-World.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe opties van de speler staan in deze wereld niet aan"}));
        /*Config.set("PlayerOption.Error.Player-Visibility.Time-Command", java.util.Arrays.asList(new String[] {"&c&lWacht &4%timedelaypvcommands% &c&lseconden!"}));*/

        /*
         *
         * OTHER STUFF
         *
         */

        Config.set("Error.No-Permissions.Enable", true);
        Config.set("Error.No-Permissions.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe mist de permissie: %noperm%"}));
        Config.set("Error.No-Spawn.Enable", true);
        Config.set("Error.No-Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDeze spawn bestaat niet"}));
        Config.set("Error.Change-Me.Enable", true);
        Config.set("Error.Change-Me.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe moet de spawn/warp/enz. wijzigen bij &6%arg1%&c in &e%arg2%"}));
        Config.set("Error.No-Players.Enable", true);
        Config.set("Error.No-Players.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe speler is niet online of bestaat niet"}));
        Config.set("Error.No-Page-Found.Enable", true);
        Config.set("Error.No-Page-Found.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe pagina is niet gevonden"}));
        Config.set("Error.No-Category.Enable", true);
        Config.set("Error.No-Category.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDeze categorie bestaat niet"}));
        Config.set("Error.Use-Number.Enable", true);
        Config.set("Error.Use-Number.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cGeef een getal"}));
        Config.set("Error.Command-Disable.Enable", true);
        Config.set("Error.Command-Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDit commando staat uit"}));
        // Since 1.4.5: an error in a command (written in the console), instead of "An internal error occurred"
        Config.set("Error.Command-Failed.Enable", true);
        Config.set("Error.Command-Failed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDit commando is mislukt: de fout staat in de console, zeg het tegen een admin"}));
        Config.set("Error.Command-Wrong-Arguments.Enable", true);
        Config.set("Error.Command-Wrong-Arguments.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVerkeerde argumenten. Gebruik: &e%usage%"}));
        Config.set("Error.Argument-Missing.Enable", true);
        Config.set("Error.Argument-Missing.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEr ontbreken een of meer argumenten"}));
        Config.set("Error.Not-A-Player.Enable", true);
        Config.set("Error.Not-A-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe bent geen speler"}));
        Config.set("Protection.Anti-Place", java.util.Arrays.asList(new String[] {"%prefix% &cJe kunt hier geen blokken plaatsen!"}));
        // The language menu (since 1.6)
        Config.set("Language.Changed.Enable", true);
        Config.set("Language.Changed.Messages", java.util.Arrays.asList("%prefix% &7Je taal is nu &e%arg1%"));
        Config.set("Language.Client.Enable", true);
        Config.set("Language.Client.Messages", java.util.Arrays.asList("%prefix% &7Je krijgt de berichten nu in de taal van je spel &8(&e%arg1%&8)"));
        Config.set("Protection.Anti-Break", java.util.Arrays.asList(new String[] {"%prefix% &cJe kunt hier geen blokken breken!"}));

        // Since 1.6.2: /lag, /maxplayers, /setmotd, /colors, /itemframe, /editsign
        Config.set("Lag.Show.Enable", true);
        Config.set("Lag.Show.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7TPS (1, 5, 15 min): %tps_1m%&7, %tps_5m%&7, %tps_15m%", "%prefix% &7Geheugen: &e%ram_used% &7/ &e%ram_max% &7MB"}));
        Config.set("MaxPlayers.Show.Enable", true);
        Config.set("MaxPlayers.Show.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De server heeft &e%number% &7plaatsen"}));
        Config.set("MaxPlayers.Set.Enable", true);
        Config.set("MaxPlayers.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De server heeft nu &e%number% &7plaatsen, bewaard in ServerList.yml"}));
        Config.set("MaxPlayers.Not-Supported.Enable", true);
        Config.set("MaxPlayers.Not-Supported.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDeze server kan zijn plaatsen niet wijzigen terwijl hij draait (1.17+): zet max-players in server.properties"}));
        Config.set("SetMotd.Set.Enable", true);
        Config.set("SetMotd.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Regel %line% van de MOTD: &r%motd%"}));
        Config.set("SetMotd.Random-Off.Enable", true);
        Config.set("SetMotd.Random-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De willekeurige MOTD's staan uit, zodat deze wordt getoond"}));
        Config.set("Colors.Header.Enable", true);
        Config.set("Colors.Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De kleuren en opmaak, met hun code:"}));
        Config.set("ItemFrame.Invisible.Enable", true);
        Config.set("ItemFrame.Invisible.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De lijst is onzichtbaar: alleen het voorwerp is te zien"}));
        Config.set("ItemFrame.Visible.Enable", true);
        Config.set("ItemFrame.Visible.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De lijst is weer zichtbaar"}));
        Config.set("ItemFrame.Fixed.Enable", true);
        Config.set("ItemFrame.Fixed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De lijst is vastgezet: het voorwerp kan niet worden gepakt of gedraaid"}));
        Config.set("ItemFrame.Unfixed.Enable", true);
        Config.set("ItemFrame.Unfixed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De lijst is niet meer vastgezet"}));
        Config.set("ItemFrame.No-Frame.Enable", true);
        Config.set("ItemFrame.No-Frame.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cKijk naar een voorwerplijst (hooguit 5 blokken)"}));
        Config.set("EditSign.Done.Enable", true);
        Config.set("EditSign.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Regel %line% van het bord: &r%text%"}));
        Config.set("EditSign.No-Sign.Enable", true);
        Config.set("EditSign.No-Sign.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cKijk naar een bord (hooguit 5 blokken)"}));
        Config.set("EditSign.Wrong-Line.Enable", true);
        Config.set("EditSign.Wrong-Line.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEen bord heeft 4 regels: 1, 2, 3 of 4"}));

        // Since 1.7: the parkours
        Config.set("Parkour.Start.Enable", true);
        Config.set("Parkour.Start.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je start &e%parkour%&7: &e%checkpoints% &7checkpoint(s), go!"}));
        Config.set("Parkour.Checkpoint.Enable", true);
        Config.set("Parkour.Checkpoint.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Checkpoint &e%checkpoint%&7/&e%checkpoints% &7in &a%time%"}));
        Config.set("Parkour.Missing-Checkpoints.Enable", true);
        Config.set("Parkour.Missing-Checkpoints.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe hebt checkpoint &e%checkpoint% &cgemist"}));
        Config.set("Parkour.Finish.Enable", true);
        Config.set("Parkour.Finish.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt &e%parkour% &7gehaald in &a%time%"}));
        Config.set("Parkour.Record.Enable", true);
        Config.set("Parkour.Record.Messages", java.util.Arrays.asList(new String[] {"%prefix% &6Nieuw record op &e%parkour%&6: &a%time% &7(eerst: %old%)"}));
        Config.set("Parkour.Left.Enable", true);
        Config.set("Parkour.Left.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt de parkour &e%parkour% &7verlaten"}));
        Config.set("Parkour.Flight.Enable", true);
        Config.set("Parkour.Flight.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVliegen beëindigt de parkour &e%parkour%"}));
        Config.set("Parkour.Quit.Enable", true);
        Config.set("Parkour.Quit.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je stopt met de parkour &e%parkour%"}));
        Config.set("Parkour.No-Fly.Enable", true);
        Config.set("Parkour.No-Fly.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cOm &e%parkour% &cte starten: stop met vliegen en verlaat de creatieve of toeschouwersmodus"}));
        Config.set("Parkour.Timer.Enable", true);
        Config.set("Parkour.Timer.Messages", java.util.Arrays.asList(new String[] {"&e%parkour% &8| &a%time% &8| &7checkpoint &e%checkpoint%&7/&e%checkpoints%"}));
        Config.set("Parkour.Item-Checkpoint.Enable", true);
        Config.set("Parkour.Item-Checkpoint.Messages", java.util.Arrays.asList(new String[] {"&aTerug naar de checkpoint &7(rechtsklik)", "&7Terug naar je laatste checkpoint"}));
        Config.set("Parkour.Item-Quit.Enable", true);
        Config.set("Parkour.Item-Quit.Messages", java.util.Arrays.asList(new String[] {"&cDe parkour verlaten &7(rechtsklik)", "&7Stopt je poging"}));

        // Since 1.7.1: /launch, /counter, /sit and /glow
        Config.set("Launch.Other.Enable", true);
        Config.set("Launch.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7werd weggeschoten"}));
        Config.set("Counter.Tick.Enable", true);
        Config.set("Counter.Tick.Messages", java.util.Arrays.asList(new String[] {"[title[0,25,5]]: &e%seconds%", "[sound]: BLOCK_NOTE_BLOCK_HAT 1 1"}));
        Config.set("Counter.Go.Enable", true);
        Config.set("Counter.Go.Messages", java.util.Arrays.asList(new String[] {"[title[0,30,10]]: &aGa!", "[sound]: ENTITY_PLAYER_LEVELUP 1 1"}));
        Config.set("Counter.Started.Enable", true);
        Config.set("Counter.Started.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Een aftelling van &e%seconds% s &7is gestart voor &e%players% &7speler(s)"}));
        Config.set("Counter.Stopped.Enable", true);
        Config.set("Counter.Stopped.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De aftelling is gestopt voor &e%players% &7speler(s)"}));
        Config.set("Sit.Sitting.Enable", true);
        Config.set("Sit.Sitting.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7Sluip om op te staan"}));
        Config.set("Sit.Cannot.Enable", true);
        Config.set("Sit.Cannot.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe kunt hier niet zitten: sta op de grond, zonder te vliegen"}));
        Config.set("Glow.On.Enable", true);
        Config.set("Glow.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je gloeit"}));
        Config.set("Glow.On-Colour.Enable", true);
        Config.set("Glow.On-Colour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je gloeit in %colour%"}));
        Config.set("Glow.Off.Enable", true);
        Config.set("Glow.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je gloeit niet meer"}));
        Config.set("Glow.Colour-Not-Shown.Enable", true);
        Config.set("Glow.Colour-Not-Shown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je gloeit, in de kleur van je team in &e%plugin%"}));
        Config.set("Glow.Bad-Colour.Enable", true);
        Config.set("Glow.Bad-Colour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cOnbekende kleur &e%colour%&c. De kleuren: %colours%"}));
        Config.set("Glow.Other-On.Enable", true);
        Config.set("Glow.Other-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7gloeit"}));
        Config.set("Glow.Other-Off.Enable", true);
        Config.set("Glow.Other-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7gloeit niet meer"}));

        // Since 1.7.2: /bossbarannouncer and /toast
        Config.set("Announcements.Sent.Enable", true);
        Config.set("Announcements.Sent.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Aankondiging verzonden naar &e%players% &7speler(s)"}));
        Config.set("Announcements.Stopped.Enable", true);
        Config.set("Announcements.Stopped.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De aankondiging is van het scherm van &e%players% &7speler(s) gehaald"}));
        Config.set("Announcements.Bad-Option.Enable", true);
        Config.set("Announcements.Bad-Option.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cOnbekende optie &e%option%"}));

        // Since 1.8.0: the moderation, the PvP mode and the cosmetics
        Config.set("Staff-Tools.Tp.Done.Enable", true);
        Config.set("Staff-Tools.Tp.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Geteleporteerd naar &e%target%"}));
        Config.set("Staff-Tools.Tp.Other.Enable", true);
        Config.set("Staff-Tools.Tp.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7is geteleporteerd naar &e%target%"}));
        Config.set("Staff-Tools.Tp.Told.Enable", true);
        Config.set("Staff-Tools.Tp.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7heeft je geteleporteerd"}));
        Config.set("Staff-Tools.Tp.Here.Enable", true);
        Config.set("Staff-Tools.Tp.Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7is naar jou geteleporteerd"}));
        Config.set("Staff-Tools.Tp.All.Enable", true);
        Config.set("Staff-Tools.Tp.All.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%count% &7speler(s) naar jou geteleporteerd"}));
        Config.set("Staff-Tools.Tp.Pos.Enable", true);
        Config.set("Staff-Tools.Tp.Pos.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Geteleporteerd naar &e%x% %y% %z% &8(&7%world%&8)"}));
        Config.set("Staff-Tools.Tp.Pos-Other.Enable", true);
        Config.set("Staff-Tools.Tp.Pos-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7is geteleporteerd naar &e%x% %y% %z% &8(&7%world%&8)"}));
        Config.set("Staff-Tools.Tp.No-World-Or-Player.Enable", true);
        Config.set("Staff-Tools.Tp.No-World-Or-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7is geen wereld en geen verbonden speler"}));
        Config.set("Staff-Tools.Tp.Refused.Enable", true);
        Config.set("Staff-Tools.Tp.Refused.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDe teleportatie van &e%who% &cis door de server geweigerd"}));
        Config.set("Staff-Tools.Back.Done.Enable", true);
        Config.set("Staff-Tools.Back.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Terug waar je was"}));
        Config.set("Staff-Tools.Back.None.Enable", true);
        Config.set("Staff-Tools.Back.None.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Er is geen plek om naar terug te gaan"}));
        Config.set("Staff-Tools.Nobody.Enable", true);
        Config.set("Staff-Tools.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Er is hier niemand anders"}));
        Config.set("Staff-Tools.SendAll.Done.Enable", true);
        Config.set("Staff-Tools.SendAll.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%count% &7speler(s) worden naar &e%server% &7gestuurd"}));
        Config.set("Staff-Tools.SendAll.Told.Enable", true);
        Config.set("Staff-Tools.SendAll.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je wordt naar &e%server% &7gestuurd"}));
        Config.set("Staff-Tools.SendAll.Unknown.Enable", true);
        Config.set("Staff-Tools.SendAll.Unknown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%server% &7is geen server van de proxy: &f%servers%"}));
        Config.set("Staff-Tools.StaffChat.Format.Enable", true);
        Config.set("Staff-Tools.StaffChat.Format.Messages", java.util.Arrays.asList(new String[] {"&8[&cStaff&8] &e%name%%at%&7: &f%message%"}));
        Config.set("Staff-Tools.StaffChat.On.Enable", true);
        Config.set("Staff-Tools.StaffChat.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je schrijft nu in de &cstaffchat&7. &f/staffchat &7om te stoppen"}));
        Config.set("Staff-Tools.StaffChat.Off.Enable", true);
        Config.set("Staff-Tools.StaffChat.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je schrijft weer in de normale chat"}));
        Config.set("Staff-Tools.HelpOp.Format.Enable", true);
        Config.set("Staff-Tools.HelpOp.Format.Messages", java.util.Arrays.asList(new String[] {"&8[&6Hulp&8] &e%name%%at%&7: &f%message%"}));
        Config.set("Staff-Tools.HelpOp.Sent.Enable", true);
        Config.set("Staff-Tools.HelpOp.Sent.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bericht is naar de staff gestuurd"}));
        Config.set("Staff-Tools.HelpOp.Nobody.Enable", true);
        Config.set("Staff-Tools.HelpOp.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Er is geen stafflid verbonden"}));
        Config.set("Staff-Tools.HelpOp.Wait.Enable", true);
        Config.set("Staff-Tools.HelpOp.Wait.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Wacht &e%seconds% &7seconde(n) voor het volgende bericht"}));
        Config.set("Moderation.Exempt.Enable", true);
        Config.set("Moderation.Exempt.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7kan niet worden gestraft"}));
        Config.set("Moderation.Unknown-Player.Enable", true);
        Config.set("Moderation.Unknown-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is nog nooit op deze server geweest"}));
        Config.set("Moderation.Bad-Duration.Enable", true);
        Config.set("Moderation.Bad-Duration.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%duration% &7is geen duur: 30s, 10m, 1h30m, 7d, 2w, 1mo, 1y of permanent"}));
        Config.set("Moderation.Mute.Done.Enable", true);
        Config.set("Moderation.Mute.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is gedempt &8(&e%duration%&8)&7: &f%reason%"}));
        Config.set("Moderation.Mute.Notify.Enable", true);
        Config.set("Moderation.Mute.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7heeft &e%target% &7gedempt &8(&e%duration%&8)&7: &f%reason%"}));
        Config.set("Moderation.Mute.Broadcast.Enable", true);
        Config.set("Moderation.Mute.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is gedempt &8(&e%duration%&8)&7: &f%reason%"}));
        Config.set("Moderation.Mute.Told.Enable", true);
        Config.set("Moderation.Mute.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe kunt niet meer praten &8(&e%duration%&8)&c: &f%reason%"}));
        Config.set("Moderation.Mute.Blocked.Enable", true);
        Config.set("Moderation.Mute.Blocked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe bent gedempt &8(&e%left%&8)&c: &f%reason%"}));
        Config.set("Moderation.Unmute.Done.Enable", true);
        Config.set("Moderation.Unmute.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7kan weer praten"}));
        Config.set("Moderation.Unmute.Notify.Enable", true);
        Config.set("Moderation.Unmute.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%ended_by% &7laat &e%target% &7weer praten"}));
        Config.set("Moderation.Unmute.Told.Enable", true);
        Config.set("Moderation.Unmute.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &aJe kunt weer praten"}));
        Config.set("Moderation.Unmute.Not-Muted.Enable", true);
        Config.set("Moderation.Unmute.Not-Muted.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is niet gedempt"}));
        Config.set("Moderation.Kick.Done.Enable", true);
        Config.set("Moderation.Kick.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is gekickt: &f%reason%"}));
        Config.set("Moderation.Kick.Notify.Enable", true);
        Config.set("Moderation.Kick.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7heeft &e%target% &7gekickt: &f%reason%"}));
        Config.set("Moderation.Kick.Broadcast.Enable", true);
        Config.set("Moderation.Kick.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is gekickt: &f%reason%"}));
        Config.set("Moderation.Warn.Done.Enable", true);
        Config.set("Moderation.Warn.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is gewaarschuwd &8(&e%warnings%&8)&7: &f%reason%"}));
        Config.set("Moderation.Warn.Notify.Enable", true);
        Config.set("Moderation.Warn.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7heeft &e%target% &7gewaarschuwd &8(&e%warnings%&8)&7: &f%reason%"}));
        Config.set("Moderation.Warn.Broadcast.Enable", true);
        Config.set("Moderation.Warn.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is gewaarschuwd: &f%reason%"}));
        Config.set("Moderation.Warn.Told.Enable", true);
        Config.set("Moderation.Warn.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe bent gewaarschuwd door &e%staff%&c: &f%reason% &8(&7waarschuwingen: &e%warnings%&8)"}));
        Config.set("Moderation.Warnings.Header.Enable", true);
        Config.set("Moderation.Warnings.Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Waarschuwingen van &e%target%&7: &e%count% &8(%page%/%pages%)"}));
        Config.set("Moderation.Warnings.Line.Enable", true);
        Config.set("Moderation.Warnings.Line.Messages", java.util.Arrays.asList(new String[] {" &8#%number% &7%date% &8- &e%staff%&7: &f%reason%"}));
        Config.set("Moderation.Warnings.None.Enable", true);
        Config.set("Moderation.Warnings.None.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7heeft geen waarschuwing"}));
        Config.set("Moderation.Warnings.Bad-Number.Enable", true);
        Config.set("Moderation.Warnings.Bad-Number.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7heeft geen waarschuwing nummer &e%number%"}));
        Config.set("Moderation.Warnings.Removed.Enable", true);
        Config.set("Moderation.Warnings.Removed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Waarschuwing &e%number% &7van &e%target% &7is verwijderd"}));
        Config.set("Moderation.Warnings.Cleared.Enable", true);
        Config.set("Moderation.Warnings.Cleared.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Alle waarschuwingen van &e%target% &7zijn verwijderd"}));
        Config.set("Moderation.Warnings.History-Header.Enable", true);
        Config.set("Moderation.Warnings.History-Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Geschiedenis van &e%target%&7: &e%count% &8(%page%/%pages%)"}));
        Config.set("Moderation.Warnings.History-Line.Enable", true);
        Config.set("Moderation.Warnings.History-Line.Messages", java.util.Arrays.asList(new String[] {" &8- &7%date% &c%type%%period% &8- &e%staff%&7: &f%reason%"}));
        Config.set("Moderation.Warnings.History-Ended.Enable", true);
        Config.set("Moderation.Warnings.History-Ended.Messages", java.util.Arrays.asList(new String[] {" &8- &7%date% &8&m%type%&r%period% &8- &e%staff%&7: &f%reason% &8(beëindigd door %ended_by%)"}));
        Config.set("Moderation.Warnings.No-History.Enable", true);
        Config.set("Moderation.Warnings.No-History.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7heeft geen geschiedenis"}));
        Config.set("PvP-Mode.Entering.Enable", true);
        Config.set("PvP-Mode.Entering.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7PvP in &c%seconds%&7..."}));
        Config.set("PvP-Mode.Leaving.Enable", true);
        Config.set("PvP-Mode.Leaving.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7PvP eindigt over &a%seconds%&7..."}));
        Config.set("PvP-Mode.On.Enable", true);
        Config.set("PvP-Mode.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cPvP aan&7: je kunt vechten tegen de spelers die ook het zwaard vasthouden"}));
        Config.set("PvP-Mode.Off.Enable", true);
        Config.set("PvP-Mode.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &aPvP uit"}));
        Config.set("PvP-Mode.Kill.Enable", true);
        Config.set("PvP-Mode.Kill.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt &e%killed% &7gedood &8(&7kills: &e%kills%&7, op rij: &e%streak%&8)"}));
        Config.set("PvP-Mode.Killed-By.Enable", true);
        Config.set("PvP-Mode.Killed-By.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent gedood door &e%killer%"}));
        Config.set("PvP-Mode.Death.Enable", true);
        Config.set("PvP-Mode.Death.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent gestorven"}));
        Config.set("Cosmetics.On.Enable", true);
        Config.set("Cosmetics.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je draagt nu &r%cosmetic%"}));
        Config.set("Cosmetics.Off.Enable", true);
        Config.set("Cosmetics.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt &r%cosmetic% &7afgedaan"}));
        Config.set("Cosmetics.All-Off.Enable", true);
        Config.set("Cosmetics.All-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt al je cosmetica afgedaan"}));
        Config.set("Cosmetics.Locked.Enable", true);
        Config.set("Cosmetics.Locked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe hebt &r%cosmetic% &cniet"}));
        Config.set("Cosmetics.Not-Here.Enable", true);
        Config.set("Cosmetics.Not-Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je cosmetica zijn hier niet te zien, ze komen vanzelf terug"}));
        Config.set("Cosmetics.Helmet.Enable", true);
        Config.set("Cosmetics.Helmet.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Doe je helm af om de hoed te zien"}));
        // Since 1.9.0
        Config.set("Music.Now-Playing.Enable", true);
        Config.set("Music.Now-Playing.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Nu te horen: &b%song% &8- &7%author%"}));
        Config.set("Music.Off.Enable", true);
        Config.set("Music.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De muziek is uit"}));
        Config.set("Music.Volume.Enable", true);
        Config.set("Music.Volume.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Volume van de muziek: &e%volume%%"}));
        Config.set("Music.Unknown.Enable", true);
        Config.set("Music.Unknown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEr is geen nummer &e%song%"}));
        Config.set("Music.Locked.Enable", true);
        Config.set("Music.Locked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cJe hebt het nummer &r%song% &cniet"}));
        Config.set("Music.Empty.Enable", true);
        Config.set("Music.Empty.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEr is geen nummer om te spelen"}));
        Config.set("Music.No-Radio.Enable", true);
        Config.set("Music.No-Radio.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEr is hier geen radio"}));
        Config.set("Music.Skip-Radio.Enable", true);
        Config.set("Music.Skip-Radio.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De radio is voor iedereen dezelfde. &e/music shuffle &7speelt de nummers alleen voor jou"}));
        Config.set("Music.Other-Play.Enable", true);
        Config.set("Music.Other-Play.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%player% &7hoort &b%song%"}));
        Config.set("Music.Other-Off.Enable", true);
        Config.set("Music.Other-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7De muziek van &e%player% &7is uit"}));
        Config.set("Moderation.Kick.Screen", java.util.Arrays.asList(new String[] {"&cJe bent gekickt door &e%staff%", "", "&f%reason%"}));
        Config.set("Moderation.Words.Permanent", "permanent");
        Config.set("Moderation.Words.No-Reason", "geen reden gegeven");
        Config.set("Moderation.Words.Mute", "gedempt");
        Config.set("Moderation.Words.Kick", "kick");
        Config.set("Moderation.Words.Warning", "waarschuwing");
        // Since 1.8.1: the tools of the players
        Config.set("Player-Tools.Afk.On.Enable", true);
        Config.set("Player-Tools.Afk.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent nu &eAFK"}));
        Config.set("Player-Tools.Afk.Off.Enable", true);
        Config.set("Player-Tools.Afk.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent niet meer &eAFK"}));
        Config.set("Player-Tools.Afk.Long.Enable", true);
        Config.set("Player-Tools.Afk.Long.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je bent al lang AFK"}));
        Config.set("Player-Tools.Afk.Announce-On.Enable", true);
        Config.set("Player-Tools.Afk.Announce-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7is AFK"}));
        Config.set("Player-Tools.Afk.Announce-Off.Enable", true);
        Config.set("Player-Tools.Afk.Announce-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7is terug"}));
        Config.set("Player-Tools.Sky.Time.Enable", true);
        Config.set("Player-Tools.Sky.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Jouw lucht: %time% &8(alleen jij ziet dit)"}));
        Config.set("Player-Tools.Sky.Time-Reset.Enable", true);
        Config.set("Player-Tools.Sky.Time-Reset.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Jouw tijd volgt de wereld weer"}));
        Config.set("Player-Tools.Sky.Weather.Enable", true);
        Config.set("Player-Tools.Sky.Weather.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Jouw lucht: %weather% &8(alleen jij ziet dit)"}));
        Config.set("Player-Tools.Sky.Weather-Reset.Enable", true);
        Config.set("Player-Tools.Sky.Weather-Reset.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Jouw weer volgt de wereld weer"}));
        Config.set("Player-Tools.Playtime.Self.Enable", true);
        Config.set("Player-Tools.Playtime.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je hebt &e%time% &7gespeeld"}));
        Config.set("Player-Tools.Playtime.Other.Enable", true);
        Config.set("Player-Tools.Playtime.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7heeft &e%time% &7gespeeld"}));
        Config.set("Player-Tools.Seen.Here.Enable", true);
        Config.set("Player-Tools.Seen.Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is hier sinds &e%time%"}));
        Config.set("Player-Tools.Seen.Elsewhere.Enable", true);
        Config.set("Player-Tools.Seen.Elsewhere.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is op een andere server: &e%server%"}));
        Config.set("Player-Tools.Seen.Last.Enable", true);
        Config.set("Player-Tools.Seen.Last.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7was hier &e%time% &7geleden voor het laatst"}));
        Config.set("Player-Tools.Seen.Last-On.Enable", true);
        Config.set("Player-Tools.Seen.Last-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is &e%time% &7geleden voor het laatst gezien, op &e%server%"}));
        Config.set("Player-Tools.Msg.To.Enable", true);
        Config.set("Player-Tools.Msg.To.Messages", java.util.Arrays.asList(new String[] {"&8[&7jij &8→ &e%target%&8] &f%message%"}));
        Config.set("Player-Tools.Msg.From.Enable", true);
        Config.set("Player-Tools.Msg.From.Messages", java.util.Arrays.asList(new String[] {"&8[&e%name% &8→ &7jij&8] &f%message%"}));
        Config.set("Player-Tools.Msg.Is-Afk.Enable", true);
        Config.set("Player-Tools.Msg.Is-Afk.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7is AFK en antwoordt misschien later"}));
        Config.set("Player-Tools.Msg.Ignored.Enable", true);
        Config.set("Player-Tools.Msg.Ignored.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ontvangt je berichten niet"}));
        Config.set("Player-Tools.Msg.Nobody.Enable", true);
        Config.set("Player-Tools.Msg.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Er is niemand om op te antwoorden"}));
        Config.set("Player-Tools.Msg.Yourself.Enable", true);
        Config.set("Player-Tools.Msg.Yourself.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je kunt niet naar jezelf schrijven"}));
        Config.set("Player-Tools.Ignore.On.Enable", true);
        Config.set("Player-Tools.Ignore.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je ziet de berichten van &e%target% &7niet meer"}));
        Config.set("Player-Tools.Ignore.Off.Enable", true);
        Config.set("Player-Tools.Ignore.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je ziet de berichten van &e%target% &7weer"}));
        Config.set("Player-Tools.Ignore.Refused.Enable", true);
        Config.set("Player-Tools.Ignore.Refused.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7kan niet worden genegeerd"}));
        Config.set("Player-Tools.Ignore.Nobody.Enable", true);
        Config.set("Player-Tools.Ignore.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je negeert niemand"}));
        Config.set("Player-Tools.Ignore.List.Enable", true);
        Config.set("Player-Tools.Ignore.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je negeert &e%count% &7speler(s): &f%players%"}));
        Config.set("Player-Tools.Ignore.Full.Enable", true);
        Config.set("Player-Tools.Ignore.Full.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Je kunt niet meer dan &e%count% &7spelers negeren"}));
        Config.set("Cosmetics.Armour.Enable", true);
        Config.set("Cosmetics.Armour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Doe je harnas af om de outfit te zien"}));
        Config.set("Player-Tools.Afk.Tag", " &8[&7AFK&8]");

        Config = ConfigDefaults.apply(file, loaded, Config);
    }

}
