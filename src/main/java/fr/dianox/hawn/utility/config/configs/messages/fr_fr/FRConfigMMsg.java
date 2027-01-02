package fr.dianox.hawn.utility.config.configs.messages.fr_fr;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;

public class FRConfigMMsg {
	
	private static Plugin pl;
	private static File file;
	private static YamlConfiguration Config;
	
	public FRConfigMMsg() {}
	
	public static void loadConfig(Plugin plugin) {
		pl = plugin;
		
		file = new File(pl.getDataFolder(), "Messages/fr_FR/Messages.yml");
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
        Config.set("ClearChat.No-Reason", "aucune");
        Config.set("ClearChat.Anonymously", java.util.Arrays.asList(new String[] {" &4&l* &cLe chat a été effacé &7(raison : %reason%&7) &4&l*"}));
        Config.set("ClearChat.Normal", java.util.Arrays.asList(new String[] {" &4&l* &cLe chat a été effacé par &6%player% &7(raison : %reason%&7) &4&l*"}));
        Config.set("ClearChat.Own", java.util.Arrays.asList(new String[] {"%prefix% &e%player%&7, votre chat a été effacé"}));
        Config.set("ClearChat.Other.Target", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7, votre chat a été effacé"}));
        Config.set("ClearChat.Other.Sender", java.util.Arrays.asList(new String[] {"%prefix% &7Le chat de &e%player%&7 a été effacé"}));

        Config.set("MuteChat.Can-t-Speak", java.util.Arrays.asList(new String[] {"%prefix% &cVous ne pouvez pas parler : le chat est verrouillé"}));
        Config.set("MuteChat.Admin.On", java.util.Arrays.asList(new String[] {" &4&m&l-<-=->-&r &cLe chat a été verrouillé par &6%player% &4&m&l-<-=->-"}));
        Config.set("MuteChat.Admin.On-Time", java.util.Arrays.asList(new String[] {" &4&m&l-<-=->-&r &cLe chat a été verrouillé par &6%player%&c pour &6%minutes% minutes &4&m&l-<-=->-"}));
        Config.set("MuteChat.Admin.Off", java.util.Arrays.asList(new String[] {" &3&m&l->-=-<-&r &bLe chat a été &adéverrouillé&b par &e%player% &3&m&l->-=-<-"}));

        Config.set("Ping.Self", java.util.Arrays.asList(new String[] {"%prefix% &7Votre ping est de &e%ping%&7 ms"}));
        Config.set("Ping.Other", java.util.Arrays.asList(new String[] {"%prefix% &7Le ping de &b%target%&7 est de &e%ping%&7 ms"}));

        Config.set("ChatDelay.Delay", java.util.Arrays.asList(new String[] {"%prefix% &cVous ne pouvez pas encore parler : attendez &6%DELAY%&c seconde(s) entre deux messages"}));
        Config.set("ChatDelay.Admin.Set", java.util.Arrays.asList(new String[] {"%prefix% &7Le délai du chat a été fixé à &e%DELAY%&7 seconde(s)", 
        		"          &7&oN'oubliez pas de modifier cette valeur dans la configuration", 
        		"          &7&oSinon, elle est perdue au prochain redémarrage"}));
        Config.set("ChatDelay.Admin.Removed", java.util.Arrays.asList(new String[] {"%prefix% &7Le délai du chat a été &cdésactivé"}));

        Config.set("Broadcast", java.util.Arrays.asList(new String[] {"&8[&eBroadcast&8]&r %broadcast%"}));

        /*
         * Weather and Time
         */
        Config.set("Weather.Set.Sun.Enable", true);
        Config.set("Weather.Set.Sun.Message", java.util.Arrays.asList(new String[] {"%prefix% &7La pluie et l'orage ont été enlevés, &evive le soleil &7!"}));
        Config.set("Weather.Set.Rain.Enable", true);
        Config.set("Weather.Set.Rain.Message", java.util.Arrays.asList(new String[] {"%prefix% &7La &bpluie&7 tombe sur ce monde, &battention à ne pas vous mouiller &7!"}));
        Config.set("Weather.Set.Thunder.Enable", true);
        Config.set("Weather.Set.Thunder.Message", java.util.Arrays.asList(new String[] {"%prefix% &6&k!!!!&7 &eL'orage gronde&7... &eAttention à ne pas être foudroyé &6&k!!!!"}));

        Config.set("Time.Set.Day.Enable", true);
        Config.set("Time.Set.Day.Message", java.util.Arrays.asList(new String[] {"%prefix% &7C'est le &ematin&7, l'heure d'aller à l'école"}));
        Config.set("Time.Set.Night.Enable", true);
        Config.set("Time.Set.Night.Message", java.util.Arrays.asList(new String[] {"%prefix% &f&lLa nuit tombe. Attention, la nuit est sombre et pleine de terreurs !"}));

        /*
         * FLY COMMANDS
         */
        Config.set("Fly.Enable.Enable", true);
        Config.set("Fly.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de vol a été &aactivé"}));
        Config.set("Fly.Enable-Other.Enable", true);
        Config.set("Fly.Enable-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de vol a été &aactivé&7 par &e%player%"}));
        Config.set("Fly.Enable-Other-Executor.Enable", true);
        Config.set("Fly.Enable-Other-Executor.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le mode de vol de &e%target%&7 a été &7&aactivé"}));

        Config.set("Fly.Disable.Enable", true);
        Config.set("Fly.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de vol a été &cdésactivé"}));
        Config.set("Fly.Disable-Other.Enable", true);
        Config.set("Fly.Disable-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de vol a été &cdésactivé&7 par &e%player%"}));
        Config.set("Fly.Disable-Other-Executor.Enable", true);
        Config.set("Fly.Disable-Other-Executor.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le mode de vol de &e%target%&7 a été &cdésactivé"}));

        /* ----------------- *
			 * GAMEMODE COMMANDS *
			 * ----------------- */
        Config.set("Gamemode.Self.Survival.Enable", true);
        Config.set("Gamemode.Self.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &esurvie"}));
        Config.set("Gamemode.Self.Creative.Enable", true);
        Config.set("Gamemode.Self.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &ecréatif"}));
        Config.set("Gamemode.Self.Adventure.Enable", true);
        Config.set("Gamemode.Self.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &eaventure"}));
        Config.set("Gamemode.Self.Spectator.Enable", true);
        Config.set("Gamemode.Self.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &espectateur"}));

        Config.set("Gamemode.Other.Survival.Enable", true);
        Config.set("Gamemode.Other.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &esurvie&7 par &b%player%"}));
        Config.set("Gamemode.Other.Creative.Enable", true);
        Config.set("Gamemode.Other.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &ecréatif&7 par &b%player%"}));
        Config.set("Gamemode.Other.Adventure.Enable", true);
        Config.set("Gamemode.Other.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &eaventure&7 par &b%player%"}));
        Config.set("Gamemode.Other.Spectator.Enable", true);
        Config.set("Gamemode.Other.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre mode de jeu a été défini sur le mode &espectateur&7 par &b%player%"}));

        Config.set("Gamemode.Other-Sender.Survival.Enable", true);
        Config.set("Gamemode.Other-Sender.Survival.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le mode de jeu du joueur &b%player%&7 a été défini sur le mode &esurvie"}));
        Config.set("Gamemode.Other-Sender.Creative.Enable", true);
        Config.set("Gamemode.Other-Sender.Creative.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le mode de jeu du joueur &b%player%&7 a été défini sur le mode &ecréatif"}));
        Config.set("Gamemode.Other-Sender.Adventure.Enable", true);
        Config.set("Gamemode.Other-Sender.Adventure.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le mode de jeu du joueur &b%player%&7 a été défini sur le mode &eaventure"}));
        Config.set("Gamemode.Other-Sender.Spectator.Enable", true);
        Config.set("Gamemode.Other-Sender.Spectator.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le mode de jeu du joueur &b%player%&7 a été défini sur le mode &espectateur"}));

        Config.set("Gamemode.Error.Alread-In-The-Good-GM.Enable", true);
        Config.set("Gamemode.Error.Alread-In-The-Good-GM.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous êtes déjà dans le bon mode de jeu"}));
        Config.set("Gamemode.Error.Alread-In-The-Good-GM-Others.Enable", true);
        Config.set("Gamemode.Error.Alread-In-The-Good-GM-Others.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe joueur %target% est déjà dans le bon mode de jeu"}));

        /* -------------- *
			 * GOTOP COMMANDS *
			 * -------------- */
        Config.set("Gotop.Enable", true);
        Config.set("Gotop.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été téléporté au bloc le plus élevé de votre position"}));

        /* ------------- *
			 * FEED COMMANDS *
			 * ------------- */
        Config.set("Feed.Self.Enable", true);
        Config.set("Feed.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été nourri"}));

        Config.set("Feed.Other.Enable", true);
        Config.set("Feed.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été nourri par &e%player%"}));
        Config.set("Feed.Other-Sender.Enable", true);
        Config.set("Feed.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7 a été nourri"}));

        /* ------------- *
			 * HEAL COMMANDS *
			 * ------------- */
        Config.set("Heal.Self.Enable", true);
        Config.set("Heal.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été guéri"}));

        Config.set("Heal.Other.Enable", true);
        Config.set("Heal.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été guéri par &e%player%"}));
        Config.set("Heal.Other-Sender.Enable", true);
        Config.set("Heal.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target%&7 a été guéri"}));

        /* ------------------- *
			 * ENDERCHEST COMMANDS *
			 * ------------------- */

        Config.set("EnderChest.Self.Enable", true);
        Config.set("EnderChest.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez ouvert votre coffre de l'Ender"}));

        Config.set("EnderChest.Other-Sender.Enable", true);
        Config.set("EnderChest.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez ouvert le coffre de l'Ender de &e%target%"}));

        /* --------------- *
			 * INVSEE COMMANDS *
			 * --------------- */

        Config.set("InvSee.Other-Sender.Enable", true);
        Config.set("InvSee.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez ouvert l'inventaire de &e%target%"}));

        /* ------------------- *
			 * SCOREBOARD COMMANDS *
			 * ------------------- */
        Config.set("Scoreboard.Toggle.On.Enable", true);
        Config.set("Scoreboard.Toggle.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le scoreboard a été &aactivé"}));
        Config.set("Scoreboard.Toggle.Off.Enable", true);
        Config.set("Scoreboard.Toggle.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le scoreboard a été &cdésactivé"}));

        Config.set("Scoreboard.Changes.Enable", true);
        Config.set("Scoreboard.Changes.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre scoreboard actuel a été défini sur &e%arg1%"}));
        Config.set("Scoreboard.Error-Changes.Enable", true);
        Config.set("Scoreboard.Error-Changes.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe scoreboard &6%arg1%&c n'existe pas"}));

        Config.set("Scoreboard.Keep-On.Enable", true);
        Config.set("Scoreboard.Keep-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous allez maintenant conserver ce scoreboard"}));
        Config.set("Scoreboard.Keep-Off.Enable", true);
        Config.set("Scoreboard.Keep-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous ne &cconserverez&7 plus ce scoreboard"}));

        Config.set("Scoreboard.Error-No-Perm-For-Any-Score.Enable", true);
        Config.set("Scoreboard.Error-No-Perm-For-Any-Score.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous n'avez la permission d'aucun scoreboard"}));

        /* ------------- *
			 * WARP COMMANDS *
			 * ------------- */
        Config.set("Warp.Tp.Self.Enable", true);
        Config.set("Warp.Tp.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été téléporté au warp &e%warp%"}));
        Config.set("Warp.Tp.Self-Delay.Enable", true);
        Config.set("Warp.Tp.Self-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%second%&c seconde(s)&7 avant d'être téléporté"}));

        Config.set("Warp.Tp.Other.Enable", true);
        Config.set("Warp.Tp.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été téléporté au warp &e%warp%&7 par &b%player%"}));
        Config.set("Warp.Tp.Other-Sender.Enable", true);
        Config.set("Warp.Tp.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez téléporté &b%target%&7 au warp &e%warp%"}));
        Config.set("Warp.Tp.Other-Sender-Delay.Enable", true);
        Config.set("Warp.Tp.Other-Sender-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%second%&c seconde(s)&7 avant que ce joueur soit téléporté"}));

        Config.set("Warp.List.Enable", true);
        Config.set("Warp.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &bListe des warps :&e %warplist%"}));

        Config.set("Warp.No-Warp.Enable", true);
        Config.set("Warp.No-Warp.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cIl n'y a aucun warp"}));

        Config.set("Warp.Set.Warp-Set.Enable", true);
        Config.set("Warp.Set.Warp-Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le warp &e%arg%&7 a été créé"}));
        Config.set("Warp.Set.Warp-Already-Exist.Enable", true);
        Config.set("Warp.Set.Warp-Already-Exist.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe nom existe déjà"}));

        Config.set("Warp.Del.Warp-Doesnt-Exist.Enable", true);
        Config.set("Warp.Del.Warp-Doesnt-Exist.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe warp n'existe pas"}));
        Config.set("Warp.Del.Warp-Delete.Enable", true);
        Config.set("Warp.Del.Warp-Delete.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le warp &e%warp%&7 a été &csupprimé"}));

        Config.set("Warp.Edit.Warp-Edited.Enable", true);
        Config.set("Warp.Edit.Warp-Edited.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7La position du warp &e%warp%&7 a été mise à jour"}));

        /* ---------------- *
			 * SUICIDE COMMANDS *
			 * ---------------- */

        Config.set("Suicide.Self.Enable", true);
        Config.set("Suicide.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous vous êtes suicidé"}));

        Config.set("Suicide.Broadcast.Enable", true);
        Config.set("Suicide.Broadcast.Messages", java.util.Arrays.asList(new String[] {"&7%player% a dit au revoir au monde entier"}));

        /* --------------- *
			 * REPAIR COMMANDS *
			 * --------------- */

        Config.set("Repair.Repaired.Enable", true);
        Config.set("Repair.Repaired.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7L'objet &e%item% &7a été réparé"}));

        Config.set("Repair.Can-t-Repair.Enable", true);
        Config.set("Repair.Can-t-Repair.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDésolé, mais vous ne pouvez pas réparer cet objet"}));

        /* ------------ *
			 * EXP COMMANDS *
			 * ------------ */

        Config.set("Exp.Add.Sender.Enable", true);
        Config.set("Exp.Add.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%number_exp% &7points d'expérience ont été ajoutés à &b%target%"}));
        Config.set("Exp.Add.Target.Enable", true);
        Config.set("Exp.Add.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%number_exp% &7points d'expérience vous ont été ajoutés"}));

        Config.set("Exp.Set.Sender.Enable", true);
        Config.set("Exp.Set.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Les points d'expérience de &b%target%&7 ont été définis à &e%number_exp%"}));
        Config.set("Exp.Set.Target.Enable", true);
        Config.set("Exp.Set.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vos points d'expérience ont été définis à &e%number_exp%"}));

        Config.set("Exp.Take.Sender.Enable", true);
        Config.set("Exp.Take.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &b%target%&7 a perdu &e%number_exp%&7 points d'expérience"}));
        Config.set("Exp.Take.Target.Enable", true);
        Config.set("Exp.Take.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez perdu &e%number_exp%&7 points d'expérience"}));
        Config.set("Exp.Take.Sender-Error.Enable", true);
        Config.set("Exp.Take.Sender-Error.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous ne pouvez pas prendre plus de &6%target_exp_points%&c points d'expérience au joueur &e%target%"}));

        Config.set("Exp.Clear.Sender.Enable", true);
        Config.set("Exp.Clear.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &b%target%&7 a maintenant 0 point d'expérience"}));
        Config.set("Exp.Clear.Target.Enable", true);
        Config.set("Exp.Clear.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vos points d'expérience ont été effacés"}));

        /* ------------------ *
			 * WORKBENCH COMMANDS *
			 * ------------------ */
        Config.set("WorkBench.Self.Enable", true);
        Config.set("WorkBench.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez ouvert votre établi"}));

        Config.set("WorkBench.Target.Enable", true);
        Config.set("WorkBench.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre établi a été ouvert par &e%player%"}));
        Config.set("WorkBench.Sender.Enable", true);
        Config.set("WorkBench.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez ouvert l'établi de &e%target%&7"}));

        /* ------------- *
			 * BURN COMMANDS *
			 * ------------- */
        Config.set("Burn.Target.Enable", true);
        Config.set("Burn.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous brûlez à cause de &e%player%&7 pendant &b%duration%&7 secondes"}));
        Config.set("Burn.Sender.Enable", true);
        Config.set("Burn.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous faites brûler &e%target%&7 pendant &b%duration%&7 secondes"}));

        /* -------------- *
			 * SKULL COMMANDS *
			 * -------------- */
        Config.set("Skull.Self.Enable", true);
        Config.set("Skull.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez obtenu votre propre tête"}));

        Config.set("Skull.Sender.Enable", true);
        Config.set("Skull.Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez obtenu la tête de &e%target%"}));
        Config.set("Skull.Target.Enable", false);
        Config.set("Skull.Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%player%&7 a pris votre tête"}));

        /*
         * Hat
         */
        Config.set("Hat.Self.Set.Enable", true);
        Config.set("Hat.Self.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Votre nouveau chapeau a été mis"}));
        Config.set("Hat.Self.Removed.Enable", true);
        Config.set("Hat.Self.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Votre chapeau a été retiré"}));

        Config.set("Hat.Other-Target.Set.Enable", true);
        Config.set("Hat.Other-Target.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Vous avez reçu un nouveau chapeau de &e%player%"}));
        Config.set("Hat.Other-Target.Removed.Enable", true);
        Config.set("Hat.Other-Target.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Votre chapeau vous a été retiré par &e%player%"}));

        Config.set("Hat.Other-Sender.Set.Enable", true);
        Config.set("Hat.Other-Sender.Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Vous avez mis un nouveau chapeau pour &e%target%"}));
        Config.set("Hat.Other-Sender.Removed.Enable", true);
        Config.set("Hat.Other-Sender.Removed.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &7Vous avez retiré le chapeau de &e%target%"}));

        Config.set("Hat.Error.No-Hat-Can-Be-Set.Enable", true);
        Config.set("Hat.Error.No-Hat-Can-Be-Set.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &cDésolé, mais vous ne pouvez pas mettre ce chapeau"}));
        Config.set("Hat.Error.Need-Have-NoEmpty-Helmet.Enable", true);
        Config.set("Hat.Error.Need-Have-NoEmpty-Helmet.Messages", java.util.Arrays.asList(new String[] {"&7%prefix% &cDésolé, mais vous n'avez pas de chapeau à retirer"}));

        /*
         * GetPos
         */
        Config.set("GetPos.Enable", true);
        Config.set("GetPos.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7La position du joueur est : &e%X% %Y% %Z%&7 dans le monde &b%world%"}));

        /*
         * Vanish stuff
         */
        Config.set("Vanish.Self.Enable", true);
        Config.set("Vanish.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le vanish a été &aactivé"}));
        Config.set("Vanish.Self-Disabled.Enable", true);
        Config.set("Vanish.Self-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le vanish a été &cdésactivé"}));
        /*Config.set("Vanish.Self-Still.Enable", true);
        Config.set("Vanish.Self-Still.Messages", java.util.Arrays.asList(new String[] {"&bVanish is still enabled"}));*/
        Config.set("Vanish.Other-Target.Enable", true);
        Config.set("Vanish.Other-Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le vanish a été &aactivé&7 par &e%player%"}));
        Config.set("Vanish.Other-Target-Disabled.Enable", true);
        Config.set("Vanish.Other-Target-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le vanish a été &cdésactivé&7 par &e%player%"}));
        Config.set("Vanish.Other-Sender.Enable", true);
        Config.set("Vanish.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le vanish du joueur &b%target%&7 a été &aactivé&7 par &e%player%"}));
        Config.set("Vanish.Other-Sender-Disabled.Enable", true);
        Config.set("Vanish.Other-Sender-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le vanish du joueur &b%target%&7 a été &cdésactivé&7 par &e%player%"}));
        Config.set("Vanish.Action-Bar", java.util.Arrays.asList(new String[] {"&aVous êtes en vanish"}));

        /*
         * Clear inv stuff
         */
        Config.set("ClearInv.Self.Enable", true);
        Config.set("ClearInv.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre inventaire a été vidé"}));
        Config.set("ClearInv.Other-Target.Enable", true);
        Config.set("ClearInv.Other-Target.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre inventaire a été vidé par &e%player%"}));
        Config.set("ClearInv.Other-Sender.Enable", true);
        Config.set("ClearInv.Other-Sender.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7L'inventaire du joueur &e%target%&7 a été vidé"}));

        /*
         * Spawn stuff
         */
        Config.set("Spawn.Tp.Self-Delay.Enable", true);
        Config.set("Spawn.Tp.Self-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%second%&c seconde(s)&7 avant d'être téléporté"}));
        Config.set("Spawn.Tp.Other-Sender-Delay.Enable", true);
        Config.set("Spawn.Tp.Other-Sender-Delay.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%second%&c seconde(s)&7 avant que ce joueur soit téléporté"}));

        Config.set("Spawn.List.Enable", true);
        Config.set("Spawn.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &bListe des spawns :&e %spawnlist%"}));

        Config.set("Spawn.No-Spawn.Enable", true);
        Config.set("Spawn.No-Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cIl n'y a aucun spawn"}));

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
         * EVENTS
         */

        Config.set("Teleport.VoidTP", java.util.Arrays.asList(new String[] {"%prefix% &7Oh non, vous êtes tombé dans le vide"}));
        Config.set("Anti-Swear.Notify-Staff", java.util.Arrays.asList(new String[] {"&8[&eAnti&7-&eSwear&8] &b%player% &7a dit &e%message%"}));
        Config.set("Anti-Spam.Repeat", java.util.Arrays.asList(new String[] {"%prefix% &cN'envoyez pas deux fois le même message"}));
        Config.set("Anti-Spam.Caps", java.util.Arrays.asList(new String[] {"%prefix% &cTrop de majuscules dans votre message"}));
        Config.set("Anti-Advertising.Blocked", java.util.Arrays.asList(new String[] {"%prefix% &cPas de publicité dans le chat : les adresses d'autres serveurs ne sont pas autorisées"}));
        Config.set("Anti-Advertising.Notify-Staff", java.util.Arrays.asList(new String[] {"&8[&eAnti&7-&ePub&8] &b%player% &7a voulu envoyer &e%message%"}));

        Config.set("LaunchPad.Cant-Use-Cooldown.Enable", true);
        Config.set("LaunchPad.Cant-Use-Cooldown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous ne pouvez pas encore réutiliser les launchpads"}));

        Config.set("Cancel-Tp.Warp.Enable", true);
        Config.set("Cancel-Tp.Warp.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Téléportation &cannulée"}));
        Config.set("Cancel-Tp.Spawn.Enable", true);
        Config.set("Cancel-Tp.Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Téléportation &cannulée"}));

        Config.set("Custom-Join-Item.Error.FunGun.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.FunGun.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%timedelayfunguncji% &c&lseconde(s) &7!"}));
        // The grappling hook (since 1.5.5)
        Config.set("Custom-Join-Item.Error.Grappling.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.Grappling.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%timedelaygrapplingcji% &c&lseconde(s) &7!"}));
        Config.set("Custom-Join-Item.Error.Grappling.Too-Far.Enable", true);
        Config.set("Custom-Join-Item.Error.Grappling.Too-Far.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe grappin est trop loin !"}));
        // The pearl mount (since 1.5.6)
        Config.set("Custom-Join-Item.Error.PearlMount.Time.Enable", true);
        Config.set("Custom-Join-Item.Error.PearlMount.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%timedelaypearlmountcji% &c&lseconde(s) &7!"}));
        Config.set("Custom-Join-Item.Error.PearlMount.Height.Enable", true);
        Config.set("Custom-Join-Item.Error.PearlMount.Height.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLa monture perle ne marche qu'entre les hauteurs &e%arg1% &cet &e%arg2%"}));

        /*
         * PO
         */

        Config.set("PlayerOption.Help.Enable", true);
        Config.set("PlayerOption.Help.Messages", java.util.Arrays.asList(new String[] {
        		"&8//&7&m---------------&r&8\\\\ &3[&bPlayerOption&3] &8//&7&m---------------&r&8\\\\",
        		"",
        		"     &l>> &e&o&lAide des options des joueurs",
        		"",
        		" &8>> &7/option fly - &eActiver ou désactiver le vol",
        		" &8>> &7/option doublejump - &eActiver ou désactiver le double saut",
        		" &8>> &7/option speed - &eActiver ou désactiver la modification de vitesse",
        		" &8>> &7/option jumpboost - &eActiver ou désactiver le jumpboost",
        		" &8>> &7/option autobc - &eActiver ou désactiver la visibilité de l'autobroadcast",
        		" &8>> &7/option pv - &eActiver ou désactiver la visibilité des joueurs",
        		" &8>> &7/option time - &eChoisir l'heure que vous voyez",
        		" &8>> &7/option weather - &eChoisir la météo que vous voyez",
        		"",
        		"&8\\\\&7&m---------------&r&8// &3[&bPlayerOption&3] &8\\\\&7&m---------------&r&8//"}));

        Config.set("PlayerOption.DoubleJump.Enable.Enable", true);
        Config.set("PlayerOption.DoubleJump.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre double saut a été &aactivé"}));
        Config.set("PlayerOption.DoubleJump.Disable.Enable", true);
        Config.set("PlayerOption.DoubleJump.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre double saut a été &cdésactivé"}));

        Config.set("PlayerOption.Speed.Enable.Enable", true);
        Config.set("PlayerOption.Speed.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre modification de vitesse a été &aactivée"}));
        Config.set("PlayerOption.Speed.Disable.Enable", true);
        Config.set("PlayerOption.Speed.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre modification de vitesse a été &cdésactivée"}));
        Config.set("PlayerOption.Speed.Set.Enable", true);
        Config.set("PlayerOption.Speed.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre vitesse a été réglée sur &e%arg1%"}));

        Config.set("PlayerOption.FlySpeed.Enable.Enable", true);
        Config.set("PlayerOption.FlySpeed.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre vitesse de vol a été &aactivée"}));
        Config.set("PlayerOption.FlySpeed.Disable.Enable", true);
        Config.set("PlayerOption.FlySpeed.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre vitesse de vol a été &cdésactivée"}));
        Config.set("PlayerOption.FlySpeed.Set.Enable", true);
        Config.set("PlayerOption.FlySpeed.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre vitesse de vol a été réglée sur &e%arg1%"}));

        Config.set("PlayerOption.JumpBoost.Enable.Enable", true);
        Config.set("PlayerOption.JumpBoost.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre jumpboost a été &aactivé"}));
        Config.set("PlayerOption.JumpBoost.Disable.Enable", true);
        Config.set("PlayerOption.JumpBoost.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre jumpboost a été &cdésactivé"}));

        Config.set("PlayerOption.AutoBroadcast.Enable.Enable", true);
        Config.set("PlayerOption.AutoBroadcast.Enable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7La visibilité de l'autobroadcast a été &aactivée"}));
        Config.set("PlayerOption.AutoBroadcast.Disable.Enable", true);
        Config.set("PlayerOption.AutoBroadcast.Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7La visibilité de l'autobroadcast a été &cdésactivée"}));

        Config.set("PlayerOption.PlayerVisibility.ON.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.ON.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Pouf ! Les joueurs sont partis"}));
        Config.set("PlayerOption.PlayerVisibility.OFF.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.OFF.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Les joueurs sont maintenant visibles"}));
        // Since 1.4.9: the third state of the player hider
        Config.set("PlayerOption.PlayerVisibility.STAFF.Enable", true);
        Config.set("PlayerOption.PlayerVisibility.STAFF.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Seuls le staff et les VIP sont visibles maintenant"}));
        // Since 1.5: the menus
        Config.set("Menus.Not-Found", java.util.Arrays.asList("%prefix% &cLe menu &e%arg% &cn'existe pas"));
        Config.set("Menus.Not-In-This-World", java.util.Arrays.asList("%prefix% &cCe menu ne peut pas être ouvert dans ce monde"));

        Config.set("PlayerOption.Error.DoubleJump-Disabled.Enable", true);
        Config.set("PlayerOption.Error.DoubleJump-Disabled.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe double saut est désactivé dans &6Cosmetics-Fun/DoubleJump.yml"}));
        Config.set("PlayerOption.Error.DoubleJump-Not-Good-World.Enable", true);
        Config.set("PlayerOption.Error.DoubleJump-Not-Good-World.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe double saut n'est pas autorisé dans ce monde"}));

        // Since 1.5.7: /speed <n> and /flyspeed <n> while the option is off, with the command that turns it on
        Config.set("PlayerOption.Error.Turn-On-First.Enable", true);
        Config.set("PlayerOption.Error.Turn-On-First.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cCette option est désactivée : activez-la d'abord avec &e%arg1%"}));
        //Config.set("PlayerOption.Error.Option-Already-Set.Enable", Boolean.valueOf(true));
        //Config.set("PlayerOption.Error.Option-Already-Set.Messages", java.util.Arrays.asList(new String[] {"&cCette option est déjà définie ou est la même"}));
        Config.set("PlayerOption.Error.Player-Visibility.Time.Enable", true);
        Config.set("PlayerOption.Error.Player-Visibility.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Veuillez patienter &4&l%timedelaypvcji% &c&lseconde(s) &7!"}));

        Config.set("PlayerOption.Error.Not-Enable-In-A-World.Enable", true);
        Config.set("PlayerOption.Error.Not-Enable-In-A-World.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLes options des joueurs ne sont pas activées dans ce monde"}));
        /*Config.set("PlayerOption.Error.Player-Visibility.Time-Command", java.util.Arrays.asList(new String[] {"&c&lPlease wait &4%timedelaypvcommands% &c&lseconds!"}));*/            

        /*
         * Stuff
         */

        Config.set("Error.No-Permissions.Enable", true);
        Config.set("Error.No-Permissions.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDésolé, mais vous n'avez pas la permission : %noperm%"}));
        Config.set("Error.No-Spawn.Enable", true);
        Config.set("Error.No-Spawn.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe spawn n'existe pas"}));
        Config.set("Error.Change-Me.Enable", true);
        Config.set("Error.Change-Me.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous devez changer le spawn/warp/etc. sur &6%arg1%&c dans &e%arg2%"}));
        Config.set("Error.No-Players.Enable", true);
        Config.set("Error.No-Players.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLe joueur n'est pas en ligne ou n'existe pas"}));
        Config.set("Error.No-Page-Found.Enable", true);
        Config.set("Error.No-Page-Found.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLa page ne peut pas être trouvée"}));
        Config.set("Error.No-Category.Enable", true);
        Config.set("Error.No-Category.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLa catégorie n'existe pas"}));
        Config.set("Error.Use-Number.Enable", true);
        Config.set("Error.Use-Number.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVeuillez préciser un nombre"}));
        Config.set("Error.Command-Disable.Enable", true);
        Config.set("Error.Command-Disable.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cDésolé, cette commande est désactivée"}));
        // Depuis 1.4.5 : une erreur dans une commande (écrite dans la console), au lieu de « An internal error occurred »
        Config.set("Error.Command-Failed.Enable", true);
        Config.set("Error.Command-Failed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cCette commande a échoué : l'erreur est écrite dans la console, prévenez un admin"}));
        Config.set("Error.Command-Wrong-Arguments.Enable", true);
        Config.set("Error.Command-Wrong-Arguments.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cArguments incorrects. Utilisation : &e%usage%"}));
        Config.set("Error.Argument-Missing.Enable", true);
        Config.set("Error.Argument-Missing.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cIl manque un ou plusieurs arguments"}));
        Config.set("Error.Not-A-Player.Enable", true);
        Config.set("Error.Not-A-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous n'êtes pas un joueur"}));

        /*
         * Protect
         */

        Config.set("Protection.Anti-Place", java.util.Arrays.asList(new String[] {"%prefix% &cDésolé, vous ne pouvez pas placer de bloc ici !"}));
        // The language menu (since 1.6)
        Config.set("Language.Changed.Enable", true);
        Config.set("Language.Changed.Messages", java.util.Arrays.asList("%prefix% &7Votre langue est maintenant &e%arg1%"));
        Config.set("Language.Client.Enable", true);
        Config.set("Language.Client.Messages", java.util.Arrays.asList("%prefix% &7Vous recevez maintenant les messages dans la langue de votre jeu &8(&e%arg1%&8)"));
        Config.set("Protection.Anti-Break", java.util.Arrays.asList(new String[] {"%prefix% &cDésolé, vous ne pouvez pas casser de bloc ici !"}));

        YamlConfiguration defaults = Config;
        // Since 1.6.2: /lag, /maxplayers, /setmotd, /colors, /itemframe, /editsign
        Config.set("Lag.Show.Enable", true);
        Config.set("Lag.Show.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7TPS (1, 5, 15 min) : %tps_1m%&7, %tps_5m%&7, %tps_15m%", "%prefix% &7Mémoire : &e%ram_used% &7/ &e%ram_max% &7Mo"}));
        Config.set("MaxPlayers.Show.Enable", true);
        Config.set("MaxPlayers.Show.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le serveur a &e%number% &7places"}));
        Config.set("MaxPlayers.Set.Enable", true);
        Config.set("MaxPlayers.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le serveur a maintenant &e%number% &7places, gardées dans ServerList.yml"}));
        Config.set("MaxPlayers.Not-Supported.Enable", true);
        Config.set("MaxPlayers.Not-Supported.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cCe serveur ne peut pas changer ses places pendant qu'il tourne (1.17+) : changez max-players dans server.properties"}));
        Config.set("SetMotd.Set.Enable", true);
        Config.set("SetMotd.Set.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Ligne %line% du MOTD : &r%motd%"}));
        Config.set("SetMotd.Random-Off.Enable", true);
        Config.set("SetMotd.Random-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Les MOTD aléatoires sont coupés, pour que celui-ci s'affiche"}));
        Config.set("Colors.Header.Enable", true);
        Config.set("Colors.Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Les couleurs et les formats, avec leur code :"}));
        Config.set("ItemFrame.Invisible.Enable", true);
        Config.set("ItemFrame.Invisible.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le cadre est invisible : seul son objet se voit"}));
        Config.set("ItemFrame.Visible.Enable", true);
        Config.set("ItemFrame.Visible.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le cadre est de nouveau visible"}));
        Config.set("ItemFrame.Fixed.Enable", true);
        Config.set("ItemFrame.Fixed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le cadre est fixé : son objet ne peut être ni pris ni tourné"}));
        Config.set("ItemFrame.Unfixed.Enable", true);
        Config.set("ItemFrame.Unfixed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le cadre n'est plus fixé"}));
        Config.set("ItemFrame.No-Frame.Enable", true);
        Config.set("ItemFrame.No-Frame.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cRegardez un cadre (5 blocs au plus)"}));
        Config.set("EditSign.Done.Enable", true);
        Config.set("EditSign.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Ligne %line% du panneau : &r%text%"}));
        Config.set("EditSign.No-Sign.Enable", true);
        Config.set("EditSign.No-Sign.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cRegardez un panneau (5 blocs au plus)"}));
        Config.set("EditSign.Wrong-Line.Enable", true);
        Config.set("EditSign.Wrong-Line.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cUn panneau a 4 lignes : 1, 2, 3 ou 4"}));

        // Since 1.7: the parkours
        Config.set("Parkour.Start.Enable", true);
        Config.set("Parkour.Start.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous commencez &e%parkour%&7 : &e%checkpoints% &7checkpoint(s), c'est parti !"}));
        Config.set("Parkour.Checkpoint.Enable", true);
        Config.set("Parkour.Checkpoint.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Checkpoint &e%checkpoint%&7/&e%checkpoints% &7en &a%time%"}));
        Config.set("Parkour.Missing-Checkpoints.Enable", true);
        Config.set("Parkour.Missing-Checkpoints.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous avez raté le checkpoint &e%checkpoint%"}));
        Config.set("Parkour.Finish.Enable", true);
        Config.set("Parkour.Finish.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez fini &e%parkour% &7en &a%time%"}));
        Config.set("Parkour.Record.Enable", true);
        Config.set("Parkour.Record.Messages", java.util.Arrays.asList(new String[] {"%prefix% &6Nouveau record sur &e%parkour%&6 : &a%time% &7(avant : %old%)"}));
        Config.set("Parkour.Left.Enable", true);
        Config.set("Parkour.Left.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez quitté le parcours &e%parkour%"}));
        Config.set("Parkour.Flight.Enable", true);
        Config.set("Parkour.Flight.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVoler met fin au parcours &e%parkour%"}));
        Config.set("Parkour.Quit.Enable", true);
        Config.set("Parkour.Quit.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous abandonnez le parcours &e%parkour%"}));
        Config.set("Parkour.No-Fly.Enable", true);
        Config.set("Parkour.No-Fly.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cPour commencer &e%parkour%&c, arrêtez de voler et quittez le mode créatif ou spectateur"}));
        Config.set("Parkour.Timer.Enable", true);
        Config.set("Parkour.Timer.Messages", java.util.Arrays.asList(new String[] {"&e%parkour% &8| &a%time% &8| &7checkpoint &e%checkpoint%&7/&e%checkpoints%"}));
        Config.set("Parkour.Item-Checkpoint.Enable", true);
        Config.set("Parkour.Item-Checkpoint.Messages", java.util.Arrays.asList(new String[] {"&aRetour au checkpoint &7(clic droit)", "&7Retour à votre dernier checkpoint"}));
        Config.set("Parkour.Item-Quit.Enable", true);
        Config.set("Parkour.Item-Quit.Messages", java.util.Arrays.asList(new String[] {"&cQuitter le parcours &7(clic droit)", "&7Arrête votre essai"}));

        // Since 1.7.1: /launch, /counter, /sit and /glow
        Config.set("Launch.Other.Enable", true);
        Config.set("Launch.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7a été propulsé"}));
        Config.set("Counter.Tick.Enable", true);
        Config.set("Counter.Tick.Messages", java.util.Arrays.asList(new String[] {"[title[0,25,5]]: &e%seconds%", "[sound]: BLOCK_NOTE_BLOCK_HAT 1 1"}));
        Config.set("Counter.Go.Enable", true);
        Config.set("Counter.Go.Messages", java.util.Arrays.asList(new String[] {"[title[0,30,10]]: &aC'est parti !", "[sound]: ENTITY_PLAYER_LEVELUP 1 1"}));
        Config.set("Counter.Started.Enable", true);
        Config.set("Counter.Started.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Un compte à rebours de &e%seconds% s &7a commencé pour &e%players% &7joueur(s)"}));
        Config.set("Counter.Stopped.Enable", true);
        Config.set("Counter.Stopped.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Le compte à rebours est arrêté pour &e%players% &7joueur(s)"}));
        Config.set("Sit.Sitting.Enable", true);
        Config.set("Sit.Sitting.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7Accroupissez-vous pour vous lever"}));
        Config.set("Sit.Cannot.Enable", true);
        Config.set("Sit.Cannot.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous ne pouvez pas vous asseoir ici : tenez-vous sur le sol, sans voler"}));
        Config.set("Glow.On.Enable", true);
        Config.set("Glow.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous brillez"}));
        Config.set("Glow.On-Colour.Enable", true);
        Config.set("Glow.On-Colour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous brillez en %colour%"}));
        Config.set("Glow.Off.Enable", true);
        Config.set("Glow.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous ne brillez plus"}));
        Config.set("Glow.Colour-Not-Shown.Enable", true);
        Config.set("Glow.Colour-Not-Shown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous brillez, de la couleur de votre équipe dans &e%plugin%"}));
        Config.set("Glow.Bad-Colour.Enable", true);
        Config.set("Glow.Bad-Colour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cCouleur inconnue &e%colour%&c. Les couleurs : %colours%"}));
        Config.set("Glow.Other-On.Enable", true);
        Config.set("Glow.Other-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7brille"}));
        Config.set("Glow.Other-Off.Enable", true);
        Config.set("Glow.Other-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ne brille plus"}));

        // Since 1.7.2: /bossbarannouncer and /toast
        Config.set("Announcements.Sent.Enable", true);
        Config.set("Announcements.Sent.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Annonce envoyée à &e%players% &7joueur(s)"}));
        Config.set("Announcements.Stopped.Enable", true);
        Config.set("Announcements.Stopped.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7L'annonce a été retirée de l'écran de &e%players% &7joueur(s)"}));
        Config.set("Announcements.Bad-Option.Enable", true);
        Config.set("Announcements.Bad-Option.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cOption inconnue &e%option%"}));

        // Since 1.8.0: the moderation, the PvP mode and the cosmetics
        Config.set("Staff-Tools.Tp.Done.Enable", true);
        Config.set("Staff-Tools.Tp.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Téléporté(e) à &e%target%"}));
        Config.set("Staff-Tools.Tp.Other.Enable", true);
        Config.set("Staff-Tools.Tp.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7a été téléporté(e) à &e%target%"}));
        Config.set("Staff-Tools.Tp.Told.Enable", true);
        Config.set("Staff-Tools.Tp.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7vous a téléporté(e)"}));
        Config.set("Staff-Tools.Tp.Here.Enable", true);
        Config.set("Staff-Tools.Tp.Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7a été téléporté(e) à vous"}));
        Config.set("Staff-Tools.Tp.All.Enable", true);
        Config.set("Staff-Tools.Tp.All.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%count% &7joueur(s) téléporté(s) à vous"}));
        Config.set("Staff-Tools.Tp.Pos.Enable", true);
        Config.set("Staff-Tools.Tp.Pos.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Téléporté(e) en &e%x% %y% %z% &8(&7%world%&8)"}));
        Config.set("Staff-Tools.Tp.Pos-Other.Enable", true);
        Config.set("Staff-Tools.Tp.Pos-Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%who% &7a été téléporté(e) en &e%x% %y% %z% &8(&7%world%&8)"}));
        Config.set("Staff-Tools.Tp.No-World-Or-Player.Enable", true);
        Config.set("Staff-Tools.Tp.No-World-Or-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7n'est ni un monde ni un joueur connecté"}));
        Config.set("Staff-Tools.Tp.Refused.Enable", true);
        Config.set("Staff-Tools.Tp.Refused.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cLa téléportation de &e%who% &ca été refusée par le serveur"}));
        Config.set("Staff-Tools.Back.Done.Enable", true);
        Config.set("Staff-Tools.Back.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Retour là où vous étiez"}));
        Config.set("Staff-Tools.Back.None.Enable", true);
        Config.set("Staff-Tools.Back.None.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Il n'y a aucun endroit où revenir"}));
        Config.set("Staff-Tools.Nobody.Enable", true);
        Config.set("Staff-Tools.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Il n'y a personne d'autre ici"}));
        Config.set("Staff-Tools.SendAll.Done.Enable", true);
        Config.set("Staff-Tools.SendAll.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Envoi de &e%count% &7joueur(s) vers &e%server%"}));
        Config.set("Staff-Tools.SendAll.Told.Enable", true);
        Config.set("Staff-Tools.SendAll.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous êtes envoyé(e) vers &e%server%"}));
        Config.set("Staff-Tools.SendAll.Unknown.Enable", true);
        Config.set("Staff-Tools.SendAll.Unknown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%server% &7n'est pas un serveur du proxy : &f%servers%"}));
        Config.set("Staff-Tools.StaffChat.Format.Enable", true);
        Config.set("Staff-Tools.StaffChat.Format.Messages", java.util.Arrays.asList(new String[] {"&8[&cStaff&8] &e%name%%at%&7 : &f%message%"}));
        Config.set("Staff-Tools.StaffChat.On.Enable", true);
        Config.set("Staff-Tools.StaffChat.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous écrivez maintenant dans le &cchat du staff&7. &f/staffchat &7pour arrêter"}));
        Config.set("Staff-Tools.StaffChat.Off.Enable", true);
        Config.set("Staff-Tools.StaffChat.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous écrivez de nouveau dans le chat normal"}));
        Config.set("Staff-Tools.HelpOp.Format.Enable", true);
        Config.set("Staff-Tools.HelpOp.Format.Messages", java.util.Arrays.asList(new String[] {"&8[&6Aide&8] &e%name%%at%&7 : &f%message%"}));
        Config.set("Staff-Tools.HelpOp.Sent.Enable", true);
        Config.set("Staff-Tools.HelpOp.Sent.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre message a été envoyé au staff"}));
        Config.set("Staff-Tools.HelpOp.Nobody.Enable", true);
        Config.set("Staff-Tools.HelpOp.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Aucun membre du staff n'est connecté"}));
        Config.set("Staff-Tools.HelpOp.Wait.Enable", true);
        Config.set("Staff-Tools.HelpOp.Wait.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Attendez &e%seconds% &7seconde(s) avant le prochain message"}));
        Config.set("Moderation.Exempt.Enable", true);
        Config.set("Moderation.Exempt.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ne peut pas être sanctionné(e)"}));
        Config.set("Moderation.Unknown-Player.Enable", true);
        Config.set("Moderation.Unknown-Player.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7n'est jamais venu(e) sur ce serveur"}));
        Config.set("Moderation.Bad-Duration.Enable", true);
        Config.set("Moderation.Bad-Duration.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%duration% &7n'est pas une durée : 30s, 10m, 1h30m, 7d, 2w, 1mo, 1y ou permanent"}));
        Config.set("Moderation.Mute.Done.Enable", true);
        Config.set("Moderation.Mute.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ne peut plus parler &8(&e%duration%&8)&7 : &f%reason%"}));
        Config.set("Moderation.Mute.Notify.Enable", true);
        Config.set("Moderation.Mute.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7a rendu muet &e%target% &8(&e%duration%&8)&7 : &f%reason%"}));
        Config.set("Moderation.Mute.Broadcast.Enable", true);
        Config.set("Moderation.Mute.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ne peut plus parler &8(&e%duration%&8)&7 : &f%reason%"}));
        Config.set("Moderation.Mute.Told.Enable", true);
        Config.set("Moderation.Mute.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous ne pouvez plus parler &8(&e%duration%&8)&c : &f%reason%"}));
        Config.set("Moderation.Mute.Blocked.Enable", true);
        Config.set("Moderation.Mute.Blocked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous êtes muet(te) &8(&e%left%&8)&c : &f%reason%"}));
        Config.set("Moderation.Unmute.Done.Enable", true);
        Config.set("Moderation.Unmute.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7peut de nouveau parler"}));
        Config.set("Moderation.Unmute.Notify.Enable", true);
        Config.set("Moderation.Unmute.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%ended_by% &7a rendu la parole à &e%target%"}));
        Config.set("Moderation.Unmute.Told.Enable", true);
        Config.set("Moderation.Unmute.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &aVous pouvez de nouveau parler"}));
        Config.set("Moderation.Unmute.Not-Muted.Enable", true);
        Config.set("Moderation.Unmute.Not-Muted.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7n'est pas muet(te)"}));
        Config.set("Moderation.Kick.Done.Enable", true);
        Config.set("Moderation.Kick.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7a été expulsé(e) : &f%reason%"}));
        Config.set("Moderation.Kick.Notify.Enable", true);
        Config.set("Moderation.Kick.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7a expulsé &e%target%&7 : &f%reason%"}));
        Config.set("Moderation.Kick.Broadcast.Enable", true);
        Config.set("Moderation.Kick.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7a été expulsé(e) : &f%reason%"}));
        Config.set("Moderation.Warn.Done.Enable", true);
        Config.set("Moderation.Warn.Done.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7a reçu un avertissement &8(&e%warnings%&8)&7 : &f%reason%"}));
        Config.set("Moderation.Warn.Notify.Enable", true);
        Config.set("Moderation.Warn.Notify.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%staff% &7a averti &e%target% &8(&e%warnings%&8)&7 : &f%reason%"}));
        Config.set("Moderation.Warn.Broadcast.Enable", true);
        Config.set("Moderation.Warn.Broadcast.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7a reçu un avertissement : &f%reason%"}));
        Config.set("Moderation.Warn.Told.Enable", true);
        Config.set("Moderation.Warn.Told.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous avez reçu un avertissement de &e%staff%&c : &f%reason% &8(&7avertissements : &e%warnings%&8)"}));
        Config.set("Moderation.Warnings.Header.Enable", true);
        Config.set("Moderation.Warnings.Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Avertissements de &e%target%&7 : &e%count% &8(%page%/%pages%)"}));
        Config.set("Moderation.Warnings.Line.Enable", true);
        Config.set("Moderation.Warnings.Line.Messages", java.util.Arrays.asList(new String[] {" &8#%number% &7%date% &8- &e%staff%&7: &f%reason%"}));
        Config.set("Moderation.Warnings.None.Enable", true);
        Config.set("Moderation.Warnings.None.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7n'a aucun avertissement"}));
        Config.set("Moderation.Warnings.Bad-Number.Enable", true);
        Config.set("Moderation.Warnings.Bad-Number.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7n'a pas d'avertissement numéro &e%number%"}));
        Config.set("Moderation.Warnings.Removed.Enable", true);
        Config.set("Moderation.Warnings.Removed.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7L'avertissement &e%number% &7de &e%target% &7a été retiré"}));
        Config.set("Moderation.Warnings.Cleared.Enable", true);
        Config.set("Moderation.Warnings.Cleared.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Tous les avertissements de &e%target% &7ont été retirés"}));
        Config.set("Moderation.Warnings.History-Header.Enable", true);
        Config.set("Moderation.Warnings.History-Header.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Historique de &e%target%&7 : &e%count% &8(%page%/%pages%)"}));
        Config.set("Moderation.Warnings.History-Line.Enable", true);
        Config.set("Moderation.Warnings.History-Line.Messages", java.util.Arrays.asList(new String[] {" &8- &7%date% &c%type%%period% &8- &e%staff%&7: &f%reason%"}));
        Config.set("Moderation.Warnings.History-Ended.Enable", true);
        Config.set("Moderation.Warnings.History-Ended.Messages", java.util.Arrays.asList(new String[] {" &8- &7%date% &8&m%type%&r%period% &8- &e%staff%&7: &f%reason% &8(levé par %ended_by%)"}));
        Config.set("Moderation.Warnings.No-History.Enable", true);
        Config.set("Moderation.Warnings.No-History.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7n'a pas d'historique"}));
        Config.set("PvP-Mode.Entering.Enable", true);
        Config.set("PvP-Mode.Entering.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7PvP dans &c%seconds%&7..."}));
        Config.set("PvP-Mode.Leaving.Enable", true);
        Config.set("PvP-Mode.Leaving.Messages", java.util.Arrays.asList(new String[] {"[send-actionbar]: &7Fin du PvP dans &a%seconds%&7..."}));
        Config.set("PvP-Mode.On.Enable", true);
        Config.set("PvP-Mode.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cPvP activé &7: vous pouvez combattre les joueurs qui ont aussi sorti l'épée"}));
        Config.set("PvP-Mode.Off.Enable", true);
        Config.set("PvP-Mode.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &aPvP désactivé"}));
        Config.set("PvP-Mode.Kill.Enable", true);
        Config.set("PvP-Mode.Kill.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez tué &e%killed% &8(&7total : &e%kills%&7, d'affilée : &e%streak%&8)"}));
        Config.set("PvP-Mode.Killed-By.Enable", true);
        Config.set("PvP-Mode.Killed-By.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez été tué(e) par &e%killer%"}));
        Config.set("PvP-Mode.Death.Enable", true);
        Config.set("PvP-Mode.Death.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous êtes mort(e)"}));
        Config.set("Cosmetics.On.Enable", true);
        Config.set("Cosmetics.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous portez maintenant &r%cosmetic%"}));
        Config.set("Cosmetics.Off.Enable", true);
        Config.set("Cosmetics.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez retiré &r%cosmetic%"}));
        Config.set("Cosmetics.All-Off.Enable", true);
        Config.set("Cosmetics.All-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez retiré tous vos cosmétiques"}));
        Config.set("Cosmetics.Locked.Enable", true);
        Config.set("Cosmetics.Locked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous n'avez pas &r%cosmetic%"}));
        Config.set("Cosmetics.Not-Here.Enable", true);
        Config.set("Cosmetics.Not-Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vos cosmétiques ne se voient pas ici, ils reviendront d'eux-mêmes"}));
        Config.set("Cosmetics.Helmet.Enable", true);
        Config.set("Cosmetics.Helmet.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Retirez votre casque pour voir le chapeau"}));
        // Since 1.9.0
        Config.set("Music.Now-Playing.Enable", true);
        Config.set("Music.Now-Playing.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7En cours : &b%song% &8- &7%author%"}));
        Config.set("Music.Off.Enable", true);
        Config.set("Music.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7La musique est arrêtée"}));
        Config.set("Music.Volume.Enable", true);
        Config.set("Music.Volume.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Volume de la musique : &e%volume%%"}));
        Config.set("Music.Unknown.Enable", true);
        Config.set("Music.Unknown.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cIl n'y a pas de morceau &e%song%"}));
        Config.set("Music.Locked.Enable", true);
        Config.set("Music.Locked.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cVous n'avez pas le morceau &r%song%"}));
        Config.set("Music.Empty.Enable", true);
        Config.set("Music.Empty.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cIl n'y a aucun morceau à jouer"}));
        Config.set("Music.No-Radio.Enable", true);
        Config.set("Music.No-Radio.Messages", java.util.Arrays.asList(new String[] {"%prefix% &cIl n'y a pas de radio ici"}));
        Config.set("Music.Skip-Radio.Enable", true);
        Config.set("Music.Skip-Radio.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7La radio est la même pour tout le monde. &e/music shuffle &7joue les morceaux pour vous seul"}));
        Config.set("Music.Other-Play.Enable", true);
        Config.set("Music.Other-Play.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%player% &7écoute &b%song%"}));
        Config.set("Music.Other-Off.Enable", true);
        Config.set("Music.Other-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7La musique de &e%player% &7est arrêtée"}));
        Config.set("Moderation.Kick.Screen", java.util.Arrays.asList(new String[] {"&cVous avez été expulsé(e) par &e%staff%", "", "&f%reason%"}));
        Config.set("Moderation.Words.Permanent", "permanent");
        Config.set("Moderation.Words.No-Reason", "aucune raison donnée");
        Config.set("Moderation.Words.Mute", "muet");
        Config.set("Moderation.Words.Kick", "expulsion");
        Config.set("Moderation.Words.Warning", "avertissement");
        // Since 1.8.1: the tools of the players
        Config.set("Player-Tools.Afk.On.Enable", true);
        Config.set("Player-Tools.Afk.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous êtes maintenant &eAFK"}));
        Config.set("Player-Tools.Afk.Off.Enable", true);
        Config.set("Player-Tools.Afk.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous n'êtes plus &eAFK"}));
        Config.set("Player-Tools.Afk.Long.Enable", true);
        Config.set("Player-Tools.Afk.Long.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous êtes AFK depuis longtemps"}));
        Config.set("Player-Tools.Afk.Announce-On.Enable", true);
        Config.set("Player-Tools.Afk.Announce-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7est AFK"}));
        Config.set("Player-Tools.Afk.Announce-Off.Enable", true);
        Config.set("Player-Tools.Afk.Announce-Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%name% &7est de retour"}));
        Config.set("Player-Tools.Sky.Time.Enable", true);
        Config.set("Player-Tools.Sky.Time.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre ciel : %time% &8(vous seul le voyez)"}));
        Config.set("Player-Tools.Sky.Time-Reset.Enable", true);
        Config.set("Player-Tools.Sky.Time-Reset.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre heure suit de nouveau celle du monde"}));
        Config.set("Player-Tools.Sky.Weather.Enable", true);
        Config.set("Player-Tools.Sky.Weather.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre ciel : %weather% &8(vous seul le voyez)"}));
        Config.set("Player-Tools.Sky.Weather-Reset.Enable", true);
        Config.set("Player-Tools.Sky.Weather-Reset.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Votre météo suit de nouveau celle du monde"}));
        Config.set("Player-Tools.Playtime.Self.Enable", true);
        Config.set("Player-Tools.Playtime.Self.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous avez joué &e%time%"}));
        Config.set("Player-Tools.Playtime.Other.Enable", true);
        Config.set("Player-Tools.Playtime.Other.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7a joué &e%time%"}));
        Config.set("Player-Tools.Seen.Here.Enable", true);
        Config.set("Player-Tools.Seen.Here.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7est ici depuis &e%time%"}));
        Config.set("Player-Tools.Seen.Elsewhere.Enable", true);
        Config.set("Player-Tools.Seen.Elsewhere.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7est sur un autre serveur : &e%server%"}));
        Config.set("Player-Tools.Seen.Last.Enable", true);
        Config.set("Player-Tools.Seen.Last.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7est venu(e) pour la dernière fois il y a &e%time%"}));
        Config.set("Player-Tools.Seen.Last-On.Enable", true);
        Config.set("Player-Tools.Seen.Last-On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7a été vu(e) pour la dernière fois il y a &e%time%&7, sur &e%server%"}));
        Config.set("Player-Tools.Msg.To.Enable", true);
        Config.set("Player-Tools.Msg.To.Messages", java.util.Arrays.asList(new String[] {"&8[&7vous &8→ &e%target%&8] &f%message%"}));
        Config.set("Player-Tools.Msg.From.Enable", true);
        Config.set("Player-Tools.Msg.From.Messages", java.util.Arrays.asList(new String[] {"&8[&e%name% &8→ &7vous&8] &f%message%"}));
        Config.set("Player-Tools.Msg.Is-Afk.Enable", true);
        Config.set("Player-Tools.Msg.Is-Afk.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7est AFK et répondra peut-être plus tard"}));
        Config.set("Player-Tools.Msg.Ignored.Enable", true);
        Config.set("Player-Tools.Msg.Ignored.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ne reçoit pas vos messages"}));
        Config.set("Player-Tools.Msg.Nobody.Enable", true);
        Config.set("Player-Tools.Msg.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Il n'y a personne à qui répondre"}));
        Config.set("Player-Tools.Msg.Yourself.Enable", true);
        Config.set("Player-Tools.Msg.Yourself.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous ne pouvez pas vous écrire à vous-même"}));
        Config.set("Player-Tools.Ignore.On.Enable", true);
        Config.set("Player-Tools.Ignore.On.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous ne voyez plus les messages de &e%target%"}));
        Config.set("Player-Tools.Ignore.Off.Enable", true);
        Config.set("Player-Tools.Ignore.Off.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous voyez de nouveau les messages de &e%target%"}));
        Config.set("Player-Tools.Ignore.Refused.Enable", true);
        Config.set("Player-Tools.Ignore.Refused.Messages", java.util.Arrays.asList(new String[] {"%prefix% &e%target% &7ne peut pas être ignoré(e)"}));
        Config.set("Player-Tools.Ignore.Nobody.Enable", true);
        Config.set("Player-Tools.Ignore.Nobody.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous n'ignorez personne"}));
        Config.set("Player-Tools.Ignore.List.Enable", true);
        Config.set("Player-Tools.Ignore.List.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous ignorez &e%count% &7joueur(s) : &f%players%"}));
        Config.set("Player-Tools.Ignore.Full.Enable", true);
        Config.set("Player-Tools.Ignore.Full.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Vous ne pouvez pas ignorer plus de &e%count% &7joueurs"}));
        Config.set("Cosmetics.Armour.Enable", true);
        Config.set("Cosmetics.Armour.Messages", java.util.Arrays.asList(new String[] {"%prefix% &7Retirez votre armure pour voir la tenue"}));
        Config.set("Player-Tools.Afk.Tag", " &8[&7AFK&8]");

        Config = ConfigDefaults.apply(file, loaded, Config);
        // The French corrected in 1.4, in the files that still have the old texts
        ConfigDefaults.replaceOldDefaults(file, Config, defaults, FrenchFixes.CONFIGMMSG);
    }

}