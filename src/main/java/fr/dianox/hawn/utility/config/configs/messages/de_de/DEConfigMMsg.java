package fr.dianox.hawn.utility.config.configs.messages.de_de;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;

/**
 * The German messages (Messages/de_DE), since Hawn 1.4.6: the texts of ConfigMMsg translated.
 */
public class DEConfigMMsg {
	
	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;
	
	public DEConfigMMsg() {}
	
	public static void loadConfig(Plugin plugin) {
		pl = plugin;
		
		file = new File(pl.getDataFolder(), "Messages/de_DE/Messages.yml");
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
        Config.set("ClearChat.No-Reason", "kein Grund");
        Config.set("ClearChat.Anonymously", java.util.Arrays.asList(new String[] {" &4&l* &cDer Chat wurde geleert &7(Grund: %reason%&7) &4&l*"}));
        Config.set("ClearChat.Normal", java.util.Arrays.asList(new String[] {" &4&l* &cDer Chat wurde von &6%player% &cgeleert &7(Grund: %reason%&7) &4&l*"}));
        Config.set("ClearChat.Own", java.util.Arrays.asList(new String[] {"%prefix% &e%player%&7, dein Chat wurde geleert"}));
        Config.set("ClearChat.Other.Target", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7, dein Chat wurde geleert"}));
        Config.set("ClearChat.Other.Sender", java.util.Arrays.asList(new String[] {"%prefix% &7Der Chat von &e%player%&7 wurde geleert"}));

        Config.set("MuteChat.Can-t-Speak", java.util.Arrays.asList(new String[] {"%prefix% &cDu kannst nicht schreiben: der Chat ist gesperrt"}));
        Config.set("MuteChat.Admin.On", java.util.Arrays.asList(new String[] {" &4&m&l-<-=->-&r &cDer Chat wurde von &6%player% &cgesperrt &4&m&l-<-=->-"}));
        Config.set("MuteChat.Admin.On-Time", java.util.Arrays.asList(new String[] {" &4&m&l-<-=->-&r &cDer Chat wurde von &6%player%&c für &6%minutes% Minuten &cgesperrt &4&m&l-<-=->-"}));
        Config.set("MuteChat.Admin.Off", java.util.Arrays.asList(new String[] {" &3&m&l->-=-<-&r &bDer Chat wurde von &e%player% &aentsperrt &3&m&l->-=-<-"}));

        Config.set("Ping.Self", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Ping beträgt &e%ping%&7 ms"}));
        Config.set("Ping.Other", java.util.Arrays.asList(new String[] {"%prefix% &7Der Ping von &b%target%&7 beträgt &e%ping%&7 ms"}));

        Config.set("ChatDelay.Delay", java.util.Arrays.asList(new String[] {"%prefix% &cDu kannst noch nicht schreiben: warte &6%DELAY%&c Sekunde(n) zwischen zwei Nachrichten"}));
        Config.set("ChatDelay.Admin.Set", java.util.Arrays.asList(new String[] {"%prefix% &7Die Chat-Verzögerung wurde auf &e%DELAY%&7 Sekunde(n) gesetzt", 
        		"          &7&oVergiss nicht, diesen Wert in der Konfiguration zu ändern", 
        		"          &7&oSonst geht er beim nächsten Neustart verloren"}));
        Config.set("ChatDelay.Admin.Removed", java.util.Arrays.asList(new String[] {"%prefix% &7Die Chat-Verzögerung wurde &cdeaktiviert"}));

        Config.set("Broadcast", java.util.Arrays.asList(new String[] {"&8[&eBroadcast&8]&r %broadcast%"}));

        /*
         * Weather and Time
         */
        Config.set("Weather.Set.Sun.Enable", true);
        Config.set("Weather.Set.Sun.Message", java.util.Arrays.asList(new String[] {"%prefix% &7Regen und Gewitter sind vorbei, &ees lebe die Sonne&7!"}));
        Config.set("Weather.Set.Rain.Enable", true);
        Config.set("Weather.Set.Rain.Message", java.util.Arrays.asList(new String[] {"%prefix% &7In dieser Welt &bregnet&7 es jetzt, &bpass auf, dass du nicht nass wirst&7!"}));
        Config.set("Weather.Set.Thunder.Enable", true);
        Config.set("Weather.Set.Thunder.Message", java.util.Arrays.asList(new String[] {"%prefix% &6&k!!!!&7 &eEin Gewitter zieht auf&7... &ePass auf, dass dich kein Blitz trifft &6&k!!!!"}));

        Config.set("Time.Set.Day.Enable", true);
        Config.set("Time.Set.Day.Message", java.util.Arrays.asList(new String[] {"%prefix% &7Es ist &eMorgen&7, Zeit für die Schule"}));
        Config.set("Time.Set.Night.Enable", true);
        Config.set("Time.Set.Night.Message", java.util.Arrays.asList(new String[] {"%prefix% &f&lEs wird dunkel. Vorsicht, die Nacht ist dunkel und voller Schrecken!"}));

        /*
         * FLY COMMANDS
         */
        Config.set("Fly.Enable.Enable", true);
        Config.set("Fly.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Flugmodus wurde &aaktiviert"}));
        Config.set("Fly.Enable-Other.Enable", true);
        Config.set("Fly.Enable-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Flugmodus wurde von &e%player% &aaktiviert"}));
        Config.set("Fly.Enable-Other-Executor.Enable", true);
        Config.set("Fly.Enable-Other-Executor.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Flugmodus von &e%target%&7 wurde &aaktiviert"}));

        Config.set("Fly.Disable.Enable", true);
        Config.set("Fly.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Flugmodus wurde &cdeaktiviert"}));
        Config.set("Fly.Disable-Other.Enable", true);
        Config.set("Fly.Disable-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Flugmodus wurde von &e%player% &cdeaktiviert"}));
        Config.set("Fly.Disable-Other-Executor.Enable", true);
        Config.set("Fly.Disable-Other-Executor.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Flugmodus von &e%target%&7 wurde &cdeaktiviert"}));

        /* ----------------- *
			 * GAMEMODE COMMANDS *
			 * ----------------- */
        Config.set("Gamemode.Self.Survival.Enable", true);
        Config.set("Gamemode.Self.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde auf &eÜberleben&7 gesetzt"}));
        Config.set("Gamemode.Self.Creative.Enable", true);
        Config.set("Gamemode.Self.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde auf &eKreativ&7 gesetzt"}));
        Config.set("Gamemode.Self.Adventure.Enable", true);
        Config.set("Gamemode.Self.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde auf &eAbenteuer&7 gesetzt"}));
        Config.set("Gamemode.Self.Spectator.Enable", true);
        Config.set("Gamemode.Self.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde auf &eZuschauer&7 gesetzt"}));

        Config.set("Gamemode.Other.Survival.Enable", true);
        Config.set("Gamemode.Other.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde von &b%player%&7 auf &eÜberleben&7 gesetzt"}));
        Config.set("Gamemode.Other.Creative.Enable", true);
        Config.set("Gamemode.Other.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde von &b%player%&7 auf &eKreativ&7 gesetzt"}));
        Config.set("Gamemode.Other.Adventure.Enable", true);
        Config.set("Gamemode.Other.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde von &b%player%&7 auf &eAbenteuer&7 gesetzt"}));
        Config.set("Gamemode.Other.Spectator.Enable", true);
        Config.set("Gamemode.Other.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Spielmodus wurde von &b%player%&7 auf &eZuschauer&7 gesetzt"}));

        Config.set("Gamemode.Other-Sender.Survival.Enable", true);
        Config.set("Gamemode.Other-Sender.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Spielmodus von &b%player%&7 wurde auf &eÜberleben&7 gesetzt"}));
        Config.set("Gamemode.Other-Sender.Creative.Enable", true);
        Config.set("Gamemode.Other-Sender.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Spielmodus von &b%player%&7 wurde auf &eKreativ&7 gesetzt"}));
        Config.set("Gamemode.Other-Sender.Adventure.Enable", true);
        Config.set("Gamemode.Other-Sender.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Spielmodus von &b%player%&7 wurde auf &eAbenteuer&7 gesetzt"}));
        Config.set("Gamemode.Other-Sender.Spectator.Enable", true);
        Config.set("Gamemode.Other-Sender.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Spielmodus von &b%player%&7 wurde auf &eZuschauer&7 gesetzt"}));

        Config.set("Gamemode.Error.Alread-In-The-Good-GM.Enable", true);
        Config.set("Gamemode.Error.Alread-In-The-Good-GM.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu bist bereits in diesem Spielmodus"}));
        Config.set("Gamemode.Error.Alread-In-The-Good-GM-Others.Enable", true);
        Config.set("Gamemode.Error.Alread-In-The-Good-GM-Others.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDer Spieler %target% ist bereits in diesem Spielmodus"}));

        /* -------------- *
			 * GOTOP COMMANDS *
			 * -------------- */
        Config.set("Gotop.Enable", true);
        Config.set("Gotop.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest auf den höchsten Block deiner Position teleportiert"}));

        /* ------------- *
			 * FEED COMMANDS *
			 * ------------- */
        Config.set("Feed.Self.Enable", true);
        Config.set("Feed.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest gesättigt"}));

        Config.set("Feed.Other.Enable", true);
        Config.set("Feed.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest von &e%player%&7 gesättigt"}));
        Config.set("Feed.Other-Sender.Enable", true);
        Config.set("Feed.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7 wurde gesättigt"}));

        /* ------------- *
			 * HEAL COMMANDS *
			 * ------------- */
        Config.set("Heal.Self.Enable", true);
        Config.set("Heal.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest geheilt"}));

        Config.set("Heal.Other.Enable", true);
        Config.set("Heal.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest von &e%player%&7 geheilt"}));
        Config.set("Heal.Other-Sender.Enable", true);
        Config.set("Heal.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7 wurde geheilt"}));

        /* ------------------- *
			 * ENDERCHEST COMMANDS *
			 * ------------------- */

        Config.set("EnderChest.Self.Enable", true);
        Config.set("EnderChest.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast deine Endertruhe geöffnet"}));

        Config.set("EnderChest.Other-Sender.Enable", true);
        Config.set("EnderChest.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast die Endertruhe von &e%target%&7 geöffnet"}));

        /* --------------- *
			 * INVSEE COMMANDS *
			 * --------------- */

        Config.set("InvSee.Other-Sender.Enable", true);
        Config.set("InvSee.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast das Inventar von &e%target%&7 geöffnet"}));

        /* ------------------- *
			 * SCOREBOARD COMMANDS *
			 * ------------------- */
        Config.set("Scoreboard.Toggle.On.Enable", true);
        Config.set("Scoreboard.Toggle.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Das Scoreboard wurde &aaktiviert"}));
        Config.set("Scoreboard.Toggle.Off.Enable", true);
        Config.set("Scoreboard.Toggle.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Das Scoreboard wurde &cdeaktiviert"}));

        Config.set("Scoreboard.Changes.Enable", true);
        Config.set("Scoreboard.Changes.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Scoreboard ist jetzt &e%arg1%"}));
        Config.set("Scoreboard.Error-Changes.Enable", true);
        Config.set("Scoreboard.Error-Changes.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDas Scoreboard &6%arg1%&c existiert nicht"}));

        Config.set("Scoreboard.Keep-On.Enable", true);
        Config.set("Scoreboard.Keep-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du behältst jetzt dieses Scoreboard"}));
        Config.set("Scoreboard.Keep-Off.Enable", true);
        Config.set("Scoreboard.Keep-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du behältst dieses Scoreboard &cnicht mehr"}));

        Config.set("Scoreboard.Error-No-Perm-For-Any-Score.Enable", true);
        Config.set("Scoreboard.Error-No-Perm-For-Any-Score.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu hast für kein Scoreboard die Berechtigung"}));

        /* ------------- *
			 * WARP COMMANDS *
			 * ------------- */
        Config.set("Warp.Tp.Self.Enable", true);
        Config.set("Warp.Tp.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest zum Warp &e%warp%&7 teleportiert"}));
        Config.set("Warp.Tp.Self-Delay.Enable", true);
        Config.set("Warp.Tp.Self-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%second%&c Sekunde(n)&7, bevor du teleportiert wirst"}));

        Config.set("Warp.Tp.Other.Enable", true);
        Config.set("Warp.Tp.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest von &b%player%&7 zum Warp &e%warp%&7 teleportiert"}));
        Config.set("Warp.Tp.Other-Sender.Enable", true);
        Config.set("Warp.Tp.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast &b%target%&7 zum Warp &e%warp%&7 teleportiert"}));
        Config.set("Warp.Tp.Other-Sender-Delay.Enable", true);
        Config.set("Warp.Tp.Other-Sender-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%second%&c Sekunde(n)&7, bis dieser Spieler teleportiert wird"}));

        Config.set("Warp.List.Enable", true);
        Config.set("Warp.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &bWarps:&e %warplist%"}));

        Config.set("Warp.No-Warp.Enable", true);
        Config.set("Warp.No-Warp.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEs gibt keinen Warp"}));

        Config.set("Warp.Set.Warp-Set.Enable", true);
        Config.set("Warp.Set.Warp-Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Warp &e%arg%&7 wurde erstellt"}));
        Config.set("Warp.Set.Warp-Already-Exist.Enable", true);
        Config.set("Warp.Set.Warp-Already-Exist.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDieser Name existiert bereits"}));

        Config.set("Warp.Del.Warp-Doesnt-Exist.Enable", true);
        Config.set("Warp.Del.Warp-Doesnt-Exist.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDieser Warp existiert nicht"}));
        Config.set("Warp.Del.Warp-Delete.Enable", true);
        Config.set("Warp.Del.Warp-Delete.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Warp &e%warp%&7 wurde &cgelöscht"}));

        Config.set("Warp.Edit.Warp-Edited.Enable", true);
        Config.set("Warp.Edit.Warp-Edited.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Position des Warps &e%warp%&7 wurde aktualisiert"}));

        /* ---------------- *
			 * SUICIDE COMMANDS *
			 * ---------------- */

        Config.set("Suicide.Self.Enable", true);
        Config.set("Suicide.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast dich selbst getötet"}));

        Config.set("Suicide.Broadcast.Enable", true);
        Config.set("Suicide.Broadcast.Messages", java.util.Arrays.asList(new String[] {"&7%player% hat sich von der Welt verabschiedet"}));

        /* --------------- *
			 * REPAIR COMMANDS *
			 * --------------- */

        Config.set("Repair.Repaired.Enable", true);
        Config.set("Repair.Repaired.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Gegenstand &e%item% &7wurde repariert"}));

        Config.set("Repair.Can-t-Repair.Enable", true);
        Config.set("Repair.Can-t-Repair.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDieser Gegenstand kann nicht repariert werden"}));

        /* ------------ *
			 * EXP COMMANDS *
			 * ------------ */

        Config.set("Exp.Add.Sender.Enable", true);
        Config.set("Exp.Add.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%number_exp% &7Erfahrungspunkte wurden &b%target%&7 hinzugefügt"}));
        Config.set("Exp.Add.Target.Enable", true);
        Config.set("Exp.Add.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%number_exp% &7Erfahrungspunkte wurden dir hinzugefügt"}));

        Config.set("Exp.Set.Sender.Enable", true);
        Config.set("Exp.Set.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Erfahrungspunkte von &b%target%&7 wurden auf &e%number_exp%&7 gesetzt"}));
        Config.set("Exp.Set.Target.Enable", true);
        Config.set("Exp.Set.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Erfahrungspunkte wurden auf &e%number_exp%&7 gesetzt"}));

        Config.set("Exp.Take.Sender.Enable", true);
        Config.set("Exp.Take.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &b%target%&7 hat &e%number_exp%&7 Erfahrungspunkte verloren"}));
        Config.set("Exp.Take.Target.Enable", true);
        Config.set("Exp.Take.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast &e%number_exp%&7 Erfahrungspunkte verloren"}));
        Config.set("Exp.Take.Sender-Error.Enable", true);
        Config.set("Exp.Take.Sender-Error.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu kannst &e%target%&c nicht mehr als &6%target_exp_points%&c Erfahrungspunkte abziehen"}));

        Config.set("Exp.Clear.Sender.Enable", true);
        Config.set("Exp.Clear.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &b%target%&7 hat jetzt 0 Erfahrungspunkte"}));
        Config.set("Exp.Clear.Target.Enable", true);
        Config.set("Exp.Clear.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Erfahrungspunkte wurden zurückgesetzt"}));

        /* ------------------ *
			 * WORKBENCH COMMANDS *
			 * ------------------ */
        Config.set("WorkBench.Self.Enable", true);
        Config.set("WorkBench.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast deine Werkbank geöffnet"}));

        Config.set("WorkBench.Target.Enable", true);
        Config.set("WorkBench.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Werkbank wurde von &e%player%&7 geöffnet"}));
        Config.set("WorkBench.Sender.Enable", true);
        Config.set("WorkBench.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast die Werkbank für &e%target%&7 geöffnet"}));

        /* ------------- *
			 * BURN COMMANDS *
			 * ------------- */
        Config.set("Burn.Target.Enable", true);
        Config.set("Burn.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du brennst wegen &e%player%&7 für &b%duration%&7 Sekunden"}));
        Config.set("Burn.Sender.Enable", true);
        Config.set("Burn.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du lässt &e%target%&7 für &b%duration%&7 Sekunden brennen"}));

        /* -------------- *
			 * SKULL COMMANDS *
			 * -------------- */
        Config.set("Skull.Self.Enable", true);
        Config.set("Skull.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast deinen eigenen Kopf erhalten"}));

        Config.set("Skull.Sender.Enable", true);
        Config.set("Skull.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast den Kopf von &e%target%&7 erhalten"}));
        Config.set("Skull.Target.Enable", false);
        Config.set("Skull.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%player%&7 hat deinen Kopf genommen"}));

        /*
         * Hat
         */
        Config.set("Hat.Self.Set.Enable", true);
        Config.set("Hat.Self.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Dein neuer Hut wurde aufgesetzt"}));
        Config.set("Hat.Self.Removed.Enable", true);
        Config.set("Hat.Self.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Dein Hut wurde abgenommen"}));

        Config.set("Hat.Other-Target.Set.Enable", true);
        Config.set("Hat.Other-Target.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Du hast von &e%player%&7 einen neuen Hut bekommen"}));
        Config.set("Hat.Other-Target.Removed.Enable", true);
        Config.set("Hat.Other-Target.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Dein Hut wurde von &e%player%&7 abgenommen"}));

        Config.set("Hat.Other-Sender.Set.Enable", true);
        Config.set("Hat.Other-Sender.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Du hast &e%target%&7 einen neuen Hut aufgesetzt"}));
        Config.set("Hat.Other-Sender.Removed.Enable", true);
        Config.set("Hat.Other-Sender.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Du hast den Hut von &e%target%&7 abgenommen"}));

        Config.set("Hat.Error.No-Hat-Can-Be-Set.Enable", true);
        Config.set("Hat.Error.No-Hat-Can-Be-Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &cDieser Gegenstand kann nicht als Hut aufgesetzt werden"}));
        Config.set("Hat.Error.Need-Have-NoEmpty-Helmet.Enable", true);
        Config.set("Hat.Error.Need-Have-NoEmpty-Helmet.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &cDu trägst keinen Hut, den man abnehmen könnte"}));

        /*
         * GetPos
         */
        Config.set("GetPos.Enable", true);
        Config.set("GetPos.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Position des Spielers ist: &e%X% %Y% %Z%&7 in der Welt &b%world%"}));

        /*
         * Vanish stuff
         */
        Config.set("Vanish.Self.Enable", true);
        Config.set("Vanish.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish wurde &aaktiviert"}));
        Config.set("Vanish.Self-Disabled.Enable", true);
        Config.set("Vanish.Self-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish wurde &cdeaktiviert"}));
        /*Config.set("Vanish.Self-Still.Enable", true);
        Config.set("Vanish.Self-Still.Messages", java.util.Arrays.asList(new String[] {"&bVanish ist noch aktiv"}));*/
        Config.set("Vanish.Other-Target.Enable", true);
        Config.set("Vanish.Other-Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish wurde von &e%player% &aaktiviert"}));
        Config.set("Vanish.Other-Target-Disabled.Enable", true);
        Config.set("Vanish.Other-Target-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish wurde von &e%player% &cdeaktiviert"}));
        Config.set("Vanish.Other-Sender.Enable", true);
        Config.set("Vanish.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish von &b%target%&7 wurde von &e%player% &aaktiviert"}));
        Config.set("Vanish.Other-Sender-Disabled.Enable", true);
        Config.set("Vanish.Other-Sender-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vanish von &b%target%&7 wurde von &e%player% &cdeaktiviert"}));
        Config.set("Vanish.Action-Bar", java.util.Arrays.asList(new String[] {"&aDu bist unsichtbar (Vanish)"}));

        /*
         * Clear inv stuff
         */
        Config.set("ClearInv.Self.Enable", true);
        Config.set("ClearInv.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Inventar wurde geleert"}));
        Config.set("ClearInv.Other-Target.Enable", true);
        Config.set("ClearInv.Other-Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Inventar wurde von &e%player%&7 geleert"}));
        Config.set("ClearInv.Other-Sender.Enable", true);
        Config.set("ClearInv.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Das Inventar von &e%target%&7 wurde geleert"}));

        /*
         * Spawn stuff
         */
        Config.set("Spawn.Tp.Self-Delay.Enable", true);
        Config.set("Spawn.Tp.Self-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%second%&c Sekunde(n)&7, bevor du teleportiert wirst"}));
        Config.set("Spawn.Tp.Other-Sender-Delay.Enable", true);
        Config.set("Spawn.Tp.Other-Sender-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%second%&c Sekunde(n)&7, bis dieser Spieler teleportiert wird"}));

        Config.set("Spawn.List.Enable", true);
        Config.set("Spawn.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &bSpawns:&e %spawnlist%"}));

        Config.set("Spawn.No-Spawn.Enable", true);
        Config.set("Spawn.No-Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEs gibt keinen Spawn"}));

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

        Config.set("Teleport.VoidTP", java.util.Arrays.asList(new String[] {"%prefix% &7Oh nein, du bist ins Leere gefallen"}));
        Config.set("Anti-Swear.Notify-Staff", java.util.Arrays.asList(new String[] {"&8[&eAnti&7-&eFluchen&8] &b%player% &7schrieb &e%message%"}));
        Config.set("Anti-Spam.Repeat", java.util.Arrays.asList(new String[] {"%prefix% &cSende nicht zweimal dieselbe Nachricht"}));
        Config.set("Anti-Spam.Caps", java.util.Arrays.asList(new String[] {"%prefix% &cZu viele Großbuchstaben in deiner Nachricht"}));
        Config.set("Anti-Advertising.Blocked", java.util.Arrays.asList(new String[] {"%prefix% &cKeine Werbung im Chat: Adressen anderer Server sind nicht erlaubt"}));
        Config.set("Anti-Advertising.Notify-Staff", java.util.Arrays.asList(new String[] {"&8[&eAnti&7-&eWerbung&8] &b%player% &7wollte senden: &e%message%"}));

        Config.set("LaunchPad.Cant-Use-Cooldown.Enable", true);
        Config.set("LaunchPad.Cant-Use-Cooldown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du kannst die Launchpads noch nicht wieder benutzen"}));

        Config.set("Cancel-Tp.Warp.Enable", true);
        Config.set("Cancel-Tp.Warp.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Teleport &cabgebrochen"}));
        Config.set("Cancel-Tp.Spawn.Enable", true);
        Config.set("Cancel-Tp.Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Teleport &cabgebrochen"}));

        Config.set("Custom-Join-Item.Error.FunGun.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.FunGun.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%timedelayfunguncji% &c&lSekunde(n)&7!"}));
        // The grappling hook (since 1.5.5)
        Config.set("Custom-Join-Item.Error.Grappling.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.Grappling.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%timedelaygrapplingcji% &c&lSekunde(n)&7!"}));
        Config.set("Custom-Join-Item.Error.Grappling.Too-Far.Enable", true);
        Config.set("Custom-Join-Item.Error.Grappling.Too-Far.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDer Haken ist zu weit weg!"}));
        // The pearl mount (since 1.5.6)
        Config.set("Custom-Join-Item.Error.PearlMount.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.PearlMount.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%timedelaypearlmountcji% &c&lSekunde(n)&7!"}));
        Config.set("Custom-Join-Item.Error.PearlMount.Height.Enable", true);
        Config.set("Custom-Join-Item.Error.PearlMount.Height.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDas Perlenreiten funktioniert nur zwischen den Höhen &e%arg1% &cund &e%arg2%"}));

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
        		"     &l>> &e&o&lHilfe zu den Spieleroptionen",
        		"",
        		" &8>> &7/option fly - &eFliegen ein- oder ausschalten",
        		" &8>> &7/option doublejump - &eDoppelsprung ein- oder ausschalten",
        		" &8>> &7/option speed - &eGeschwindigkeit ein- oder ausschalten",
        		" &8>> &7/option flyspeed - &eFluggeschwindigkeit ein- oder ausschalten",
        		" &8>> &7/option jumpboost - &eSprungkraft ein- oder ausschalten",
        		" &8>> &7/option autobc - &eAutomatische Ankündigungen ein- oder ausblenden",
        		" &8>> &7/option pv - &eAndere Spieler ein- oder ausblenden",
        		" &8>> &7/option time - &eDie Zeit wählen, die du siehst",
        		" &8>> &7/option weather - &eDas Wetter wählen, das du siehst",
        		"",
        		"&8\\\\&7&m---------------&r&8// &3[&bPlayerOption&3] &8\\\\&7&m---------------&r&8//"}));

        Config.set("PlayerOption.DoubleJump.Enable.Enable", true);
        Config.set("PlayerOption.DoubleJump.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Doppelsprung wurde &aaktiviert"}));
        Config.set("PlayerOption.DoubleJump.Disable.Enable", true);
        Config.set("PlayerOption.DoubleJump.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Doppelsprung wurde &cdeaktiviert"}));

        Config.set("PlayerOption.Speed.Enable.Enable", true);
        Config.set("PlayerOption.Speed.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Geschwindigkeit wurde &aaktiviert"}));
        Config.set("PlayerOption.Speed.Disable.Enable", true);
        Config.set("PlayerOption.Speed.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Geschwindigkeit wurde &cdeaktiviert"}));
        Config.set("PlayerOption.Speed.Set.Enable", true);
        Config.set("PlayerOption.Speed.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Geschwindigkeit wurde auf &e%arg1%&7 gesetzt"}));

        Config.set("PlayerOption.FlySpeed.Enable.Enable", true);
        Config.set("PlayerOption.FlySpeed.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Fluggeschwindigkeit wurde &aaktiviert"}));
        Config.set("PlayerOption.FlySpeed.Disable.Enable", true);
        Config.set("PlayerOption.FlySpeed.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Fluggeschwindigkeit wurde &cdeaktiviert"}));
        Config.set("PlayerOption.FlySpeed.Set.Enable", true);
        Config.set("PlayerOption.FlySpeed.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Fluggeschwindigkeit wurde auf &e%arg1%&7 gesetzt"}));

        Config.set("PlayerOption.JumpBoost.Enable.Enable", true);
        Config.set("PlayerOption.JumpBoost.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Sprungkraft wurde &aaktiviert"}));
        Config.set("PlayerOption.JumpBoost.Disable.Enable", true);
        Config.set("PlayerOption.JumpBoost.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Sprungkraft wurde &cdeaktiviert"}));

        Config.set("PlayerOption.AutoBroadcast.Enable.Enable", true);
        Config.set("PlayerOption.AutoBroadcast.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die automatischen Ankündigungen wurden &aeingeblendet"}));
        Config.set("PlayerOption.AutoBroadcast.Disable.Enable", true);
        Config.set("PlayerOption.AutoBroadcast.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die automatischen Ankündigungen wurden &causgeblendet"}));

        Config.set("PlayerOption.PlayerVisibility.ON.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.ON.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Puff! Die Spieler sind verschwunden"}));
        Config.set("PlayerOption.PlayerVisibility.OFF.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.OFF.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Spieler sind jetzt sichtbar"}));
        // Since 1.4.9: the third state of the player hider
        Config.set("PlayerOption.PlayerVisibility.STAFF.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.STAFF.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Nur das Team und die VIPs sind jetzt sichtbar"}));
        // Since 1.5: the menus
        Config.set("Menus.Not-Found", java.util.Arrays.asList("%prefix% &cDas Menü &e%arg% &cexistiert nicht"));
        Config.set("Menus.Not-In-This-World", java.util.Arrays.asList("%prefix% &cDieses Menü kann in dieser Welt nicht geöffnet werden"));

        Config.set("PlayerOption.Error.DoubleJump-Disabled.Enable", true);
        Config.set("PlayerOption.Error.DoubleJump-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDer Doppelsprung ist in &6Cosmetics-Fun/DoubleJump.yml&c deaktiviert"}));
        Config.set("PlayerOption.Error.DoubleJump-Not-Good-World.Enable", true);
        Config.set("PlayerOption.Error.DoubleJump-Not-Good-World.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDer Doppelsprung ist in dieser Welt nicht erlaubt"}));

        // Since 1.5.7: /speed <n> and /flyspeed <n> while the option is off, with the command that turns it on
        Config.set("PlayerOption.Error.Turn-On-First.Enable", true);
        Config.set("PlayerOption.Error.Turn-On-First.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDiese Option ist aus: schalte sie zuerst mit &e%arg1% &cein"}));
        //Config.set("PlayerOption.Error.Option-Already-Set.Enable", Boolean.valueOf(true));
        //Config.set("PlayerOption.Error.Option-Already-Set.Messages", java.util.Arrays.asList(new String[] {"&cDiese Option ist bereits so eingestellt"}));
        Config.set("PlayerOption.Error.Player-Visibility.Time.Enable", true);
        Config.set("PlayerOption.Error.Player-Visibility.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Bitte warte &4&l%timedelaypvcji% &c&lSekunde(n)&7!"}));

        Config.set("PlayerOption.Error.Not-Enable-In-A-World.Enable", true);
        Config.set("PlayerOption.Error.Not-Enable-In-A-World.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDie Spieleroptionen sind in dieser Welt nicht aktiviert"}));
        /*Config.set("PlayerOption.Error.Player-Visibility.Time-Command", java.util.Arrays.asList(new String[] {"&c&lBitte warte &4%timedelaypvcommands% &c&lSekunden!"}));*/            

        /*
         * 
         * OTHER STUFF
         * 
         */

        Config.set("Error.No-Permissions.Enable", true);
        Config.set("Error.No-Permissions.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDir fehlt die Berechtigung: %noperm%"}));
        Config.set("Error.No-Spawn.Enable", true);
        Config.set("Error.No-Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDieser Spawn existiert nicht"}));
        Config.set("Error.Change-Me.Enable", true);
        Config.set("Error.Change-Me.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu musst den Spawn/Warp/usw. bei &6%arg1%&c in &e%arg2%&c ändern"}));
        Config.set("Error.No-Players.Enable", true);
        Config.set("Error.No-Players.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDer Spieler ist nicht online oder existiert nicht"}));
        Config.set("Error.No-Page-Found.Enable", true);
        Config.set("Error.No-Page-Found.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDie Seite wurde nicht gefunden"}));
        Config.set("Error.No-Category.Enable", true);
        Config.set("Error.No-Category.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDiese Kategorie existiert nicht"}));
        Config.set("Error.Use-Number.Enable", true);
        Config.set("Error.Use-Number.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cBitte gib eine Zahl an"}));
        Config.set("Error.Command-Disable.Enable", true);
        Config.set("Error.Command-Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDieser Befehl ist deaktiviert"}));
        // Since 1.4.5: an error in a command (written in the console), instead of "An internal error occurred"
        Config.set("Error.Command-Failed.Enable", true);
        Config.set("Error.Command-Failed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDieser Befehl ist fehlgeschlagen: der Fehler steht in der Konsole, sag einem Admin Bescheid"}));
        Config.set("Error.Command-Wrong-Arguments.Enable", true);
        Config.set("Error.Command-Wrong-Arguments.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cFalsche Argumente. Verwendung: &e%usage%"}));
        Config.set("Error.Argument-Missing.Enable", true);
        Config.set("Error.Argument-Missing.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEs fehlen ein oder mehrere Argumente"}));
        Config.set("Error.Not-A-Player.Enable", true);
        Config.set("Error.Not-A-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu bist kein Spieler"}));
        Config.set("Protection.Anti-Place", java.util.Arrays.asList(new String[] {"%prefix% &cDu kannst hier keine Blöcke platzieren!"}));
        // The language menu (since 1.6)
        Config.set("Language.Changed.Enable", true);
        Config.set("Language.Changed.Messages", java.util.Arrays.asList("%prefix% &7Deine Sprache ist jetzt &e%arg1%"));
        Config.set("Language.Client.Enable", true);
        Config.set("Language.Client.Messages", java.util.Arrays.asList("%prefix% &7Du bekommst die Nachrichten jetzt in der Sprache deines Spiels &8(&e%arg1%&8)"));
        Config.set("Protection.Anti-Break", java.util.Arrays.asList(new String[] {"%prefix% &cDu kannst hier keine Blöcke abbauen!"}));

        // Since 1.6.2: /lag, /maxplayers, /setmotd, /colors, /itemframe, /editsign
        Config.set("Lag.Show.Enable", true);
        Config.set("Lag.Show.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7TPS (1, 5, 15 Min.): %tps_1m%&7, %tps_5m%&7, %tps_15m%", "%prefix% &7Speicher: &e%ram_used% &7/ &e%ram_max% &7MB"}));
        Config.set("MaxPlayers.Show.Enable", true);
        Config.set("MaxPlayers.Show.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Server hat &e%number% &7Plätze"}));
        Config.set("MaxPlayers.Set.Enable", true);
        Config.set("MaxPlayers.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Server hat jetzt &e%number% &7Plätze, gespeichert in ServerList.yml"}));
        Config.set("MaxPlayers.Not-Supported.Enable", true);
        Config.set("MaxPlayers.Not-Supported.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDieser Server kann seine Plätze nicht im laufenden Betrieb ändern (1.17+): setze max-players in server.properties"}));
        Config.set("SetMotd.Set.Enable", true);
        Config.set("SetMotd.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Zeile %line% des MOTD: &r%motd%"}));
        Config.set("SetMotd.Random-Off.Enable", true);
        Config.set("SetMotd.Random-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die zufälligen MOTDs sind aus, damit dieses angezeigt wird"}));
        Config.set("Colors.Header.Enable", true);
        Config.set("Colors.Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Farben und Formate mit ihrem Code:"}));
        Config.set("ItemFrame.Invisible.Enable", true);
        Config.set("ItemFrame.Invisible.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Rahmen ist unsichtbar: nur sein Gegenstand ist zu sehen"}));
        Config.set("ItemFrame.Visible.Enable", true);
        Config.set("ItemFrame.Visible.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Rahmen ist wieder sichtbar"}));
        Config.set("ItemFrame.Fixed.Enable", true);
        Config.set("ItemFrame.Fixed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Rahmen ist fixiert: sein Gegenstand kann weder genommen noch gedreht werden"}));
        Config.set("ItemFrame.Unfixed.Enable", true);
        Config.set("ItemFrame.Unfixed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Rahmen ist nicht mehr fixiert"}));
        Config.set("ItemFrame.No-Frame.Enable", true);
        Config.set("ItemFrame.No-Frame.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cSchau auf einen Rahmen (höchstens 5 Blöcke)"}));
        Config.set("EditSign.Done.Enable", true);
        Config.set("EditSign.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Zeile %line% des Schildes: &r%text%"}));
        Config.set("EditSign.No-Sign.Enable", true);
        Config.set("EditSign.No-Sign.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cSchau auf ein Schild (höchstens 5 Blöcke)"}));
        Config.set("EditSign.Wrong-Line.Enable", true);
        Config.set("EditSign.Wrong-Line.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEin Schild hat 4 Zeilen: 1, 2, 3 oder 4"}));

        // Since 1.7: the parkours
        Config.set("Parkour.Start.Enable", true);
        Config.set("Parkour.Start.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du startest &e%parkour%&7: &e%checkpoints% &7Checkpoint(s), los!"}));
        Config.set("Parkour.Checkpoint.Enable", true);
        Config.set("Parkour.Checkpoint.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Checkpoint &e%checkpoint%&7/&e%checkpoints% &7in &a%time%"}));
        Config.set("Parkour.Missing-Checkpoints.Enable", true);
        Config.set("Parkour.Missing-Checkpoints.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu hast Checkpoint &e%checkpoint% &cverpasst"}));
        Config.set("Parkour.Finish.Enable", true);
        Config.set("Parkour.Finish.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast &e%parkour% &7in &a%time% &7geschafft"}));
        Config.set("Parkour.Record.Enable", true);
        Config.set("Parkour.Record.Messages", java.util.Arrays.asList(new String[] {"%prefix% &6Neuer Rekord auf &e%parkour%&6: &a%time% &7(vorher: %old%)"}));
        Config.set("Parkour.Left.Enable", true);
        Config.set("Parkour.Left.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast den Parkour &e%parkour% &7verlassen"}));
        Config.set("Parkour.Flight.Enable", true);
        Config.set("Parkour.Flight.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cFliegen beendet den Parkour &e%parkour%"}));
        Config.set("Parkour.Quit.Enable", true);
        Config.set("Parkour.Quit.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du gibst den Parkour &e%parkour% &7auf"}));
        Config.set("Parkour.No-Fly.Enable", true);
        Config.set("Parkour.No-Fly.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cUm &e%parkour% &czu starten, hör auf zu fliegen und verlasse den Kreativ- oder Zuschauermodus"}));
        Config.set("Parkour.Timer.Enable", true);
        Config.set("Parkour.Timer.Messages", java.util.Arrays.asList(new String[] {"&e%parkour% &8| &a%time% &8| &7Checkpoint &e%checkpoint%&7/&e%checkpoints%"}));
        Config.set("Parkour.Item-Checkpoint.Enable", true);
        Config.set("Parkour.Item-Checkpoint.Messages", java.util.Arrays.asList(new String[] {"&aZurück zum Checkpoint &7(Rechtsklick)", "&7Zurück zu deinem letzten Checkpoint"}));
        Config.set("Parkour.Item-Quit.Enable", true);
        Config.set("Parkour.Item-Quit.Messages", java.util.Arrays.asList(new String[] {"&cParkour verlassen &7(Rechtsklick)", "&7Beendet deinen Lauf"}));

        // Since 1.7.1: /launch, /counter, /sit and /glow
        Config.set("Launch.Other.Enable", true);
        Config.set("Launch.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7wurde katapultiert"}));
        Config.set("Counter.Tick.Enable", true);
        Config.set("Counter.Tick.Messages", java.util.Arrays.asList(new String[] {"[title[0,25,5]]: &e%seconds%", "[sound]: BLOCK_NOTE_BLOCK_HAT 1 1"}));
        Config.set("Counter.Go.Enable", true);
        Config.set("Counter.Go.Messages", java.util.Arrays.asList(new String[] {"[title[0,30,10]]: &aLos!", "[sound]: ENTITY_PLAYER_LEVELUP 1 1"}));
        Config.set("Counter.Started.Enable", true);
        Config.set("Counter.Started.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Ein Countdown von &e%seconds% s &7läuft für &e%players% &7Spieler"}));
        Config.set("Counter.Stopped.Enable", true);
        Config.set("Counter.Stopped.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Der Countdown wurde für &e%players% &7Spieler gestoppt"}));
        Config.set("Sit.Sitting.Enable", true);
        Config.set("Sit.Sitting.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7Schleichen zum Aufstehen"}));
        Config.set("Sit.Cannot.Enable", true);
        Config.set("Sit.Cannot.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu kannst dich hier nicht hinsetzen: steh auf dem Boden, ohne zu fliegen"}));
        Config.set("Glow.On.Enable", true);
        Config.set("Glow.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du leuchtest"}));
        Config.set("Glow.On-Colour.Enable", true);
        Config.set("Glow.On-Colour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du leuchtest in %colour%"}));
        Config.set("Glow.Off.Enable", true);
        Config.set("Glow.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du leuchtest nicht mehr"}));
        Config.set("Glow.Colour-Not-Shown.Enable", true);
        Config.set("Glow.Colour-Not-Shown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du leuchtest, in der Farbe deines Teams in &e%plugin%"}));
        Config.set("Glow.Bad-Colour.Enable", true);
        Config.set("Glow.Bad-Colour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cUnbekannte Farbe &e%colour%&c. Die Farben: %colours%"}));
        Config.set("Glow.Other-On.Enable", true);
        Config.set("Glow.Other-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7leuchtet"}));
        Config.set("Glow.Other-Off.Enable", true);
        Config.set("Glow.Other-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7leuchtet nicht mehr"}));

        // Since 1.7.2: /bossbarannouncer and /toast
        Config.set("Announcements.Sent.Enable", true);
        Config.set("Announcements.Sent.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Ankündigung an &e%players% &7Spieler gesendet"}));
        Config.set("Announcements.Stopped.Enable", true);
        Config.set("Announcements.Stopped.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Ankündigung wurde vom Bildschirm von &e%players% &7Spieler(n) entfernt"}));
        Config.set("Announcements.Bad-Option.Enable", true);
        Config.set("Announcements.Bad-Option.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cUnbekannte Option &e%option%"}));

        // Since 1.8.0: the moderation, the PvP mode and the cosmetics
        Config.set("Staff-Tools.Tp.Done.Enable", true);
        Config.set("Staff-Tools.Tp.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Zu &e%target% &7teleportiert"}));
        Config.set("Staff-Tools.Tp.Other.Enable", true);
        Config.set("Staff-Tools.Tp.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7wurde zu &e%target% &7teleportiert"}));
        Config.set("Staff-Tools.Tp.Told.Enable", true);
        Config.set("Staff-Tools.Tp.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7hat dich teleportiert"}));
        Config.set("Staff-Tools.Tp.Here.Enable", true);
        Config.set("Staff-Tools.Tp.Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7wurde zu dir teleportiert"}));
        Config.set("Staff-Tools.Tp.All.Enable", true);
        Config.set("Staff-Tools.Tp.All.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%count% &7Spieler zu dir teleportiert"}));
        Config.set("Staff-Tools.Tp.Pos.Enable", true);
        Config.set("Staff-Tools.Tp.Pos.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Teleportiert nach &e%x% %y% %z% &8(&7%world%&8)"}));
        Config.set("Staff-Tools.Tp.Pos-Other.Enable", true);
        Config.set("Staff-Tools.Tp.Pos-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7wurde teleportiert nach &e%x% %y% %z% &8(&7%world%&8)"}));
        Config.set("Staff-Tools.Tp.No-World-Or-Player.Enable", true);
        Config.set("Staff-Tools.Tp.No-World-Or-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7ist weder eine Welt noch ein verbundener Spieler"}));
        Config.set("Staff-Tools.Tp.Refused.Enable", true);
        Config.set("Staff-Tools.Tp.Refused.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDie Teleportation von &e%who% &cwurde vom Server abgelehnt"}));
        Config.set("Staff-Tools.Back.Done.Enable", true);
        Config.set("Staff-Tools.Back.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Zurück, wo du warst"}));
        Config.set("Staff-Tools.Back.None.Enable", true);
        Config.set("Staff-Tools.Back.None.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Es gibt keinen Ort, zu dem du zurückkehren kannst"}));
        Config.set("Staff-Tools.Nobody.Enable", true);
        Config.set("Staff-Tools.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Es ist niemand anderes hier"}));
        Config.set("Staff-Tools.SendAll.Done.Enable", true);
        Config.set("Staff-Tools.SendAll.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Sende &e%count% &7Spieler nach &e%server%"}));
        Config.set("Staff-Tools.SendAll.Told.Enable", true);
        Config.set("Staff-Tools.SendAll.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wirst nach &e%server% &7gesendet"}));
        Config.set("Staff-Tools.SendAll.Unknown.Enable", true);
        Config.set("Staff-Tools.SendAll.Unknown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%server% &7ist kein Server des Proxys: &f%servers%"}));
        Config.set("Staff-Tools.StaffChat.Format.Enable", true);
        Config.set("Staff-Tools.StaffChat.Format.Messages", java.util.Arrays.asList(new String[] {"&8[&cTeam&8] &e%name%%at%&7: &f%message%"}));
        Config.set("Staff-Tools.StaffChat.On.Enable", true);
        Config.set("Staff-Tools.StaffChat.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du schreibst jetzt im &cTeam-Chat&7. &f/staffchat &7zum Beenden"}));
        Config.set("Staff-Tools.StaffChat.Off.Enable", true);
        Config.set("Staff-Tools.StaffChat.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du schreibst wieder im normalen Chat"}));
        Config.set("Staff-Tools.HelpOp.Format.Enable", true);
        Config.set("Staff-Tools.HelpOp.Format.Messages", java.util.Arrays.asList(new String[] {"&8[&6Hilfe&8] &e%name%%at%&7: &f%message%"}));
        Config.set("Staff-Tools.HelpOp.Sent.Enable", true);
        Config.set("Staff-Tools.HelpOp.Sent.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Nachricht wurde an das Team gesendet"}));
        Config.set("Staff-Tools.HelpOp.Nobody.Enable", true);
        Config.set("Staff-Tools.HelpOp.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Kein Teammitglied ist verbunden"}));
        Config.set("Staff-Tools.HelpOp.Wait.Enable", true);
        Config.set("Staff-Tools.HelpOp.Wait.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Warte &e%seconds% &7Sekunde(n) bis zur nächsten Nachricht"}));
        Config.set("Moderation.Exempt.Enable", true);
        Config.set("Moderation.Exempt.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7kann nicht bestraft werden"}));
        Config.set("Moderation.Unknown-Player.Enable", true);
        Config.set("Moderation.Unknown-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7war noch nie auf diesem Server"}));
        Config.set("Moderation.Bad-Duration.Enable", true);
        Config.set("Moderation.Bad-Duration.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%duration% &7ist keine Dauer: 30s, 10m, 1h30m, 7d, 2w, 1mo, 1y oder permanent"}));
        Config.set("Moderation.Mute.Done.Enable", true);
        Config.set("Moderation.Mute.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ist stummgeschaltet &8(&e%duration%&8)&7: &f%reason%"}));
        Config.set("Moderation.Mute.Notify.Enable", true);
        Config.set("Moderation.Mute.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7hat &e%target% &7stummgeschaltet &8(&e%duration%&8)&7: &f%reason%"}));
        Config.set("Moderation.Mute.Broadcast.Enable", true);
        Config.set("Moderation.Mute.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7wurde stummgeschaltet &8(&e%duration%&8)&7: &f%reason%"}));
        Config.set("Moderation.Mute.Told.Enable", true);
        Config.set("Moderation.Mute.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu kannst nicht mehr schreiben &8(&e%duration%&8)&c: &f%reason%"}));
        Config.set("Moderation.Mute.Blocked.Enable", true);
        Config.set("Moderation.Mute.Blocked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu bist stummgeschaltet &8(&e%left%&8)&c: &f%reason%"}));
        Config.set("Moderation.Unmute.Done.Enable", true);
        Config.set("Moderation.Unmute.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7kann wieder schreiben"}));
        Config.set("Moderation.Unmute.Notify.Enable", true);
        Config.set("Moderation.Unmute.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%ended_by% &7lässt &e%target% &7wieder schreiben"}));
        Config.set("Moderation.Unmute.Told.Enable", true);
        Config.set("Moderation.Unmute.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &aDu kannst wieder schreiben"}));
        Config.set("Moderation.Unmute.Not-Muted.Enable", true);
        Config.set("Moderation.Unmute.Not-Muted.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ist nicht stummgeschaltet"}));
        Config.set("Moderation.Kick.Done.Enable", true);
        Config.set("Moderation.Kick.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7wurde gekickt: &f%reason%"}));
        Config.set("Moderation.Kick.Notify.Enable", true);
        Config.set("Moderation.Kick.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7hat &e%target% &7gekickt: &f%reason%"}));
        Config.set("Moderation.Kick.Broadcast.Enable", true);
        Config.set("Moderation.Kick.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7wurde gekickt: &f%reason%"}));
        Config.set("Moderation.Warn.Done.Enable", true);
        Config.set("Moderation.Warn.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7wurde verwarnt &8(&e%warnings%&8)&7: &f%reason%"}));
        Config.set("Moderation.Warn.Notify.Enable", true);
        Config.set("Moderation.Warn.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7hat &e%target% &7verwarnt &8(&e%warnings%&8)&7: &f%reason%"}));
        Config.set("Moderation.Warn.Broadcast.Enable", true);
        Config.set("Moderation.Warn.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7wurde verwarnt: &f%reason%"}));
        Config.set("Moderation.Warn.Told.Enable", true);
        Config.set("Moderation.Warn.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu wurdest von &e%staff% &cverwarnt: &f%reason% &8(&7Verwarnungen: &e%warnings%&8)"}));
        Config.set("Moderation.Warnings.Header.Enable", true);
        Config.set("Moderation.Warnings.Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Verwarnungen von &e%target%&7: &e%count% &8(%page%/%pages%)"}));
        Config.set("Moderation.Warnings.Line.Enable", true);
        Config.set("Moderation.Warnings.Line.Messages", java.util.Arrays.asList(new String[] {" &8#%number% &7%date% &8- &e%staff%&7: &f%reason%"}));
        Config.set("Moderation.Warnings.None.Enable", true);
        Config.set("Moderation.Warnings.None.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7hat keine Verwarnung"}));
        Config.set("Moderation.Warnings.Bad-Number.Enable", true);
        Config.set("Moderation.Warnings.Bad-Number.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7hat keine Verwarnung Nummer &e%number%"}));
        Config.set("Moderation.Warnings.Removed.Enable", true);
        Config.set("Moderation.Warnings.Removed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Verwarnung &e%number% &7von &e%target% &7wurde entfernt"}));
        Config.set("Moderation.Warnings.Cleared.Enable", true);
        Config.set("Moderation.Warnings.Cleared.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Alle Verwarnungen von &e%target% &7wurden entfernt"}));
        Config.set("Moderation.Warnings.History-Header.Enable", true);
        Config.set("Moderation.Warnings.History-Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Verlauf von &e%target%&7: &e%count% &8(%page%/%pages%)"}));
        Config.set("Moderation.Warnings.History-Line.Enable", true);
        Config.set("Moderation.Warnings.History-Line.Messages", java.util.Arrays.asList(new String[] {" &8- &7%date% &c%type%%period% &8- &e%staff%&7: &f%reason%"}));
        Config.set("Moderation.Warnings.History-Ended.Enable", true);
        Config.set("Moderation.Warnings.History-Ended.Messages", java.util.Arrays.asList(new String[] {" &8- &7%date% &8&m%type%&r%period% &8- &e%staff%&7: &f%reason% &8(beendet von %ended_by%)"}));
        Config.set("Moderation.Warnings.No-History.Enable", true);
        Config.set("Moderation.Warnings.No-History.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7hat keinen Verlauf"}));
        Config.set("PvP-Mode.Entering.Enable", true);
        Config.set("PvP-Mode.Entering.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7PvP in &c%seconds%&7..."}));
        Config.set("PvP-Mode.Leaving.Enable", true);
        Config.set("PvP-Mode.Leaving.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7PvP endet in &a%seconds%&7..."}));
        Config.set("PvP-Mode.On.Enable", true);
        Config.set("PvP-Mode.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cPvP an&7: Du kannst gegen die Spieler kämpfen, die auch das Schwert halten"}));
        Config.set("PvP-Mode.Off.Enable", true);
        Config.set("PvP-Mode.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &aPvP aus"}));
        Config.set("PvP-Mode.Kill.Enable", true);
        Config.set("PvP-Mode.Kill.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast &e%killed% &7getötet &8(&7Kills: &e%kills%&7, in Folge: &e%streak%&8)"}));
        Config.set("PvP-Mode.Killed-By.Enable", true);
        Config.set("PvP-Mode.Killed-By.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du wurdest von &e%killer% &7getötet"}));
        Config.set("PvP-Mode.Death.Enable", true);
        Config.set("PvP-Mode.Death.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du bist gestorben"}));
        Config.set("Cosmetics.On.Enable", true);
        Config.set("Cosmetics.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du trägst jetzt &r%cosmetic%"}));
        Config.set("Cosmetics.Off.Enable", true);
        Config.set("Cosmetics.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast &r%cosmetic% &7abgelegt"}));
        Config.set("Cosmetics.All-Off.Enable", true);
        Config.set("Cosmetics.All-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast alle deine Cosmetics abgelegt"}));
        Config.set("Cosmetics.Locked.Enable", true);
        Config.set("Cosmetics.Locked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu hast &r%cosmetic% &cnicht"}));
        Config.set("Cosmetics.Not-Here.Enable", true);
        Config.set("Cosmetics.Not-Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Cosmetics sind hier nicht zu sehen, sie kommen von selbst zurück"}));
        Config.set("Cosmetics.Helmet.Enable", true);
        Config.set("Cosmetics.Helmet.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Nimm deinen Helm ab, um den Hut zu sehen"}));
        // Since 1.9.0
        Config.set("Music.Now-Playing.Enable", true);
        Config.set("Music.Now-Playing.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Es läuft: &b%song% &8- &7%author%"}));
        Config.set("Music.Off.Enable", true);
        Config.set("Music.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Musik ist aus"}));
        Config.set("Music.Volume.Enable", true);
        Config.set("Music.Volume.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Lautstärke der Musik: &e%volume%%"}));
        Config.set("Music.Unknown.Enable", true);
        Config.set("Music.Unknown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEs gibt kein Lied &e%song%"}));
        Config.set("Music.Locked.Enable", true);
        Config.set("Music.Locked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDu hast das Lied &r%song% &cnicht"}));
        Config.set("Music.Empty.Enable", true);
        Config.set("Music.Empty.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cEs gibt kein Lied zum Abspielen"}));
        Config.set("Music.No-Radio.Enable", true);
        Config.set("Music.No-Radio.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cHier gibt es kein Radio"}));
        Config.set("Music.Skip-Radio.Enable", true);
        Config.set("Music.Skip-Radio.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Das Radio ist für alle gleich. &e/music shuffle &7spielt die Lieder nur für dich"}));
        Config.set("Music.Other-Play.Enable", true);
        Config.set("Music.Other-Play.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%player% &7hört &b%song%"}));
        Config.set("Music.Other-Off.Enable", true);
        Config.set("Music.Other-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Die Musik von &e%player% &7ist aus"}));
        Config.set("Moderation.Kick.Screen", java.util.Arrays.asList(new String[] {"&cDu wurdest von &e%staff% &cgekickt", "", "&f%reason%"}));
        Config.set("Moderation.Words.Permanent", "dauerhaft");
        Config.set("Moderation.Words.No-Reason", "kein Grund angegeben");
        Config.set("Moderation.Words.Mute", "Stummschaltung");
        Config.set("Moderation.Words.Kick", "Kick");
        Config.set("Moderation.Words.Warning", "Verwarnung");
        // Since 1.8.1: the tools of the players
        Config.set("Player-Tools.Afk.On.Enable", true);
        Config.set("Player-Tools.Afk.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du bist jetzt &eAFK"}));
        Config.set("Player-Tools.Afk.Off.Enable", true);
        Config.set("Player-Tools.Afk.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du bist nicht mehr &eAFK"}));
        Config.set("Player-Tools.Afk.Long.Enable", true);
        Config.set("Player-Tools.Afk.Long.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du bist schon lange AFK"}));
        Config.set("Player-Tools.Afk.Announce-On.Enable", true);
        Config.set("Player-Tools.Afk.Announce-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7ist AFK"}));
        Config.set("Player-Tools.Afk.Announce-Off.Enable", true);
        Config.set("Player-Tools.Afk.Announce-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7ist zurück"}));
        Config.set("Player-Tools.Sky.Time.Enable", true);
        Config.set("Player-Tools.Sky.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Himmel: %time% &8(nur du siehst ihn)"}));
        Config.set("Player-Tools.Sky.Time-Reset.Enable", true);
        Config.set("Player-Tools.Sky.Time-Reset.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Deine Zeit folgt wieder der Welt"}));
        Config.set("Player-Tools.Sky.Weather.Enable", true);
        Config.set("Player-Tools.Sky.Weather.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Himmel: %weather% &8(nur du siehst ihn)"}));
        Config.set("Player-Tools.Sky.Weather-Reset.Enable", true);
        Config.set("Player-Tools.Sky.Weather-Reset.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Dein Wetter folgt wieder der Welt"}));
        Config.set("Player-Tools.Playtime.Self.Enable", true);
        Config.set("Player-Tools.Playtime.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du hast &e%time% &7gespielt"}));
        Config.set("Player-Tools.Playtime.Other.Enable", true);
        Config.set("Player-Tools.Playtime.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7hat &e%time% &7gespielt"}));
        Config.set("Player-Tools.Seen.Here.Enable", true);
        Config.set("Player-Tools.Seen.Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ist seit &e%time% &7hier"}));
        Config.set("Player-Tools.Seen.Elsewhere.Enable", true);
        Config.set("Player-Tools.Seen.Elsewhere.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ist auf einem anderen Server: &e%server%"}));
        Config.set("Player-Tools.Seen.Last.Enable", true);
        Config.set("Player-Tools.Seen.Last.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7war zuletzt vor &e%time% &7hier"}));
        Config.set("Player-Tools.Seen.Last-On.Enable", true);
        Config.set("Player-Tools.Seen.Last-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7wurde zuletzt vor &e%time% &7auf &e%server% &7gesehen"}));
        Config.set("Player-Tools.Msg.To.Enable", true);
        Config.set("Player-Tools.Msg.To.Messages", java.util.Arrays.asList(new String[] {"&8[&7du &8→ &e%target%&8] &f%message%"}));
        Config.set("Player-Tools.Msg.From.Enable", true);
        Config.set("Player-Tools.Msg.From.Messages", java.util.Arrays.asList(new String[] {"&8[&e%name% &8→ &7du&8] &f%message%"}));
        Config.set("Player-Tools.Msg.Is-Afk.Enable", true);
        Config.set("Player-Tools.Msg.Is-Afk.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ist AFK und antwortet vielleicht später"}));
        Config.set("Player-Tools.Msg.Ignored.Enable", true);
        Config.set("Player-Tools.Msg.Ignored.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7empfängt deine Nachrichten nicht"}));
        Config.set("Player-Tools.Msg.Nobody.Enable", true);
        Config.set("Player-Tools.Msg.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Es gibt niemanden, dem du antworten kannst"}));
        Config.set("Player-Tools.Msg.Yourself.Enable", true);
        Config.set("Player-Tools.Msg.Yourself.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du kannst dir nicht selbst schreiben"}));
        Config.set("Player-Tools.Ignore.On.Enable", true);
        Config.set("Player-Tools.Ignore.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du siehst die Nachrichten von &e%target% &7nicht mehr"}));
        Config.set("Player-Tools.Ignore.Off.Enable", true);
        Config.set("Player-Tools.Ignore.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du siehst die Nachrichten von &e%target% &7wieder"}));
        Config.set("Player-Tools.Ignore.Refused.Enable", true);
        Config.set("Player-Tools.Ignore.Refused.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7kann nicht ignoriert werden"}));
        Config.set("Player-Tools.Ignore.Nobody.Enable", true);
        Config.set("Player-Tools.Ignore.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du ignorierst niemanden"}));
        Config.set("Player-Tools.Ignore.List.Enable", true);
        Config.set("Player-Tools.Ignore.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du ignorierst &e%count% &7Spieler: &f%players%"}));
        Config.set("Player-Tools.Ignore.Full.Enable", true);
        Config.set("Player-Tools.Ignore.Full.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Du kannst nicht mehr als &e%count% &7Spieler ignorieren"}));
        Config.set("Cosmetics.Armour.Enable", true);
        Config.set("Cosmetics.Armour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Lege deine Rüstung ab, um das Outfit zu sehen"}));
        Config.set("Player-Tools.Afk.Tag", " &8[&7AFK&8]");

        Config = ConfigDefaults.apply(file, loaded, Config);
    }

}