package fr.dianox.hawn.utility.config.configs.messages.fr_fr;

import fr.dianox.hawn.utility.config.ConfigDefaults;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;

public class FRAdminAMConfig {

    private static Plugin pl;
    private static File file;
    private static YamlConfiguration Config;

    public FRAdminAMConfig() {}

    public static void loadConfig(Plugin plugin) {
        pl = plugin;

        file = new File(pl.getDataFolder(), "Messages/fr_FR/Admin.yml");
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

        /* -------------- *
			 * SPAWN COMMANDS *
			 * -------------- */
        Config.set("Error.Console.Not-A-Player", java.util.Arrays.asList("&cVous n'êtes pas un joueur"));
        Config.set("Error.Command.Hawn", java.util.Arrays.asList("&cErreur, essayez /hawn"));
        Config.set("Error.Command.Delspawn", java.util.Arrays.asList("&c/hawn delspawn <spawn>"));
        Config.set("Error.Command.Name-already-exist", java.util.Arrays.asList("&cLe nom existe déjà"));
        Config.set("Error.Argument-Missing", java.util.Arrays.asList("&cIl manque un ou plusieurs arguments"));
        Config.set("Error.No-Spawn", java.util.Arrays.asList("&cLe spawn n'existe pas"));

	        /* ------------ *
	         * HELP COMMAND *
	         * ------------ */

	        Config.set("Command.Help.Hawn-SpawnManager", "Gérer le spawn");
	        Config.set("Command.Help.Hawn-Reload", "Recharger les fichiers de configuration");
	        Config.set("Command.Help.Hawn-Version", "Voir la version du plugin");
	        Config.set("Command.Help.Hawn-Tps", "Voir le TPS du serveur");
	        Config.set("Command.Help.Hawn-Info", "Voir les infos du serveur");
	        Config.set("Command.Help.Hawn-Build", "Contourner temporairement les protections");
	        Config.set("Command.Help.Hawn-Hooks", "Voir les plugins liés (hooks) détectés");
	        Config.set("Command.Help.Hawn-Urgent", "Activer le mode d'urgence");
	        Config.set("Command.Help.Hawn-Maintenance", "Activer ou désactiver la maintenance");
	        Config.set("Command.Help.Hawn-Donors", "Voir ceux qui ont fait des dons pour le plugin");
	        Config.set("Command.Help.Hawn-About", "Quelques informations sur Hawn");
	        Config.set("Command.Help.Hawn-Parse", "Voir la valeur d'un placeholder");
	        Config.set("Command.Help.Hawn-NightVision", "Voir dans l'obscurité");
	        Config.set("Command.Help.Hawn-NoClip", "Traverser les blocs en restant en créatif");
	        Config.set("Command.Help.Hawn-SlotView", "Voir le numéro d'un slot en cliquant dessus");
	        Config.set("Command.Help.Hawn-EditPlayer", "Modifier un joueur");
	        Config.set("Command.Help.Hawn-Setup", "Lancer la configuration de départ de Hawn");
	        Config.set("Command.Help.Hawn-Debug", "Les erreurs des fichiers de configuration et les erreurs cachées");
	        Config.set("Command.Help.Hawn-Rank", "Donner, retirer ou voir le rang d'un joueur (Ranks.yml)");
	        Config.set("Command.Help.Broadcast", "Diffuser un message");
	        Config.set("Command.Help.Warning", "Diffuser un avertissement");
	        Config.set("Command.Help.Broadcast-Title", "Diffuser un titre");
	        Config.set("Command.Help.Broadcast-ActionBar", "Diffuser un message dans la barre d'action");
	        Config.set("Command.Help.AdminPanel", "Accès au panel d'administration");
	        Config.set("Command.Help.CheckAccount", "Vérifier un joueur");
	        Config.set("Command.Help.ClearInv", "Vider l'inventaire d'un joueur");
	        Config.set("Command.Help.InvSee", "Voir l'inventaire d'un joueur");
	        Config.set("Command.Help.Ip", "Voir l'IP d'un joueur");
	        Config.set("Command.Help.List", "Voir la liste des joueurs du lobby");
	        Config.set("Command.Help.Spawn", "Aller au spawn");
	        Config.set("Command.Help.Spawn-Tp", "Téléporter un joueur à un spawn");
	        Config.set("Command.Help.DelSpawn", "Enlever un spawn");
	        Config.set("Command.Help.SpawnList", "Voir la liste des spawns");
	        Config.set("Command.Help.SetSpawn", "Définir un spawn");
	        Config.set("Command.Help.SetWarp", "Créer un warp");
	        Config.set("Command.Help.Warp", "Aller au warp");
	        Config.set("Command.Help.WarpList", "Voir la liste des warps");
	        Config.set("Command.Help.DelWarp", "Supprimer un warp");
	        Config.set("Command.Help.EditWarp", "Modifier l'emplacement du warp");
	        Config.set("Command.Help.Sun", "Dégager le temps");
	        Config.set("Command.Help.Rain", "Faire pleuvoir");
	        Config.set("Command.Help.Thunder", "Si vous aimez le mauvais temps");
	        Config.set("Command.Help.Day", "Mettre le jour");
	        Config.set("Command.Help.Night", "Mettre la nuit");
	        Config.set("Command.Help.Fly", "Activer ou désactiver le vol");
	        Config.set("Command.Help.FlySpeed", "Modifier la vitesse de vol d'un joueur");
	        Config.set("Command.Help.Speed", "Modifier ou activer/désactiver la vitesse");
	        Config.set("Command.Help.Heal", "Guérir un joueur");
	        Config.set("Command.Help.Feed", "Nourrir un joueur");
	        Config.set("Command.Help.Ping", "Montrer le ping d'un joueur");
	        Config.set("Command.Help.Vanish", "Faire disparaître un joueur");
	        Config.set("Command.Help.Gamemode", "Changer le mode de jeu d'un joueur");
	        Config.set("Command.Help.Burn", "Brûler un joueur");
	        Config.set("Command.Help.Cleargrounditems", "Enlever les items au sol");
	        Config.set("Command.Help.Clearmobs", "Supprimer les mobs");
	        Config.set("Command.Help.EnderChest", "Ouvrir le coffre de l'Ender");
	        Config.set("Command.Help.Exp", "Modifier l'exp du joueur");
	        Config.set("Command.Help.Getpos", "Obtenir la localisation d'un joueur");
	        Config.set("Command.Help.Hat", "Prendre un chapeau");
	        Config.set("Command.Help.Kickall", "Virer tout le monde");
	        Config.set("Command.Help.Repair", "Réparer un item");
	        Config.set("Command.Help.Skull", "Obtenir la tête d'un joueur");
	        Config.set("Command.Help.Suicide", "Se suicider");
	        Config.set("Command.Help.Workbench", "Ouvrir l'établi du joueur");
	        Config.set("Command.Help.ClearChat", "Voir l'aide de /clearchat");
	        Config.set("Command.Help.DelayChat", "Retarder le chat");
	        Config.set("Command.Help.Gmute", "Couper le chat");
	        Config.set("Command.Help.Help", "Afficher l'aide personnalisée, si elle est activée");
	        Config.set("Command.Help.Gotop", "Aller au bloc le plus haut de votre position");
	        Config.set("Command.Help.Emoji", "Voir le menu des emojis");
	        Config.set("Command.Help.Scoreboard", "Afficher ou cacher le scoreboard");
	        Config.set("Command.Help.Scoreboard-Set", "Changer de scoreboard");
	        Config.set("Command.Help.Scoreboard-Keep", "Garder le scoreboard choisi");
	        Config.set("Command.Help.Scoreboard-List", "Voir tous les scoreboards enregistrés");
	        Config.set("Command.Help.Option", "Les options du joueur");
	        Config.set("Command.Help.Hworld", "Gérer les mondes");

        /* ----------------- *
			 * COMMANDS COMMANDS *
			 * ----------------- */
        Config.set("Command.Server-Info.General", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lInformations sur le serveur (Tous)",
		            "        &3créé par Dianox",
		            "",
		            "  &8→ &6&lServeur",
		            "&7&lTps&r&8:&r %tps%",
		            "&7&lVersion de java&r&8:&r %javaversion%",
		            "&7&lOS&r&8:&r %osversion%",
		            "&7&lVérification des mises à jour de Hawn&r&8:&r %checkupdatehawn%",
		            "&7&lVersion du serveur&r&8:&r %serverversion%",
		            "",
		            "  &8→ &6&lMémoire",
		            "&7&lMémoire max &o(java)&r&8:&r %maxmemory%&8MB",
		            "&a&lLibre&7&l/&c&lTotal&r&8:&r %freememory%&8MB&7/&7%totalmemory%&8MB",
		            "&8Bar-[%barmemory%&8]",
		            "",
		            "  &8→ &6&lCPU (Processeur)",
		            "&7&lCharge moyenne&8:&r %averagecpuload%&8%",
		            "&7&lCharge réelle&8:&r %cpuload%&8%",
		            "&8Bar-[%barcpu%&8]",
		            "",
		            "  &8→ &6&lEspace disque",
		            "&7&lDisque total&r&8:&r %totalspace%&8MB",
		            "&a&lDisque libre&7&l/&c&lDisque total&7&l utilisable&r&8:&r %freespace%&8MB&7/&7%totalspace%&8MB",
		            "&8Bar-[%bardisk%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Memory", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lInformations sur le serveur (Mémoire)",
		            "",
		            "  &8→ &6&lMémoire",
		            "&7&lMémoire max &o(java)&r&8:&r %maxmemory%&8MB",
		            "&a&lLibre&7&l/&c&lTotal&r&8:&r %freememory%&8MB&7/&7%totalmemory%&8MB",
		            "&8Bar-[%barmemory%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.CPU", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lInformations sur le serveur (CPU)",
		            "",
		            "  &8→ &6&lCPU (Processeur)",
		            "&7&lCharge moyenne&8:&r %averagecpuload%&8%",
		            "&7&lCharge réelle&8:&r %cpuload%&8%",
		            "&8Bar-[%barcpu%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Disk", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lInformations sur le serveur (Disque)",
		            "",
		            "  &8→ &6&lEspace disque",
		            "&7&lDisque total&r&8:&r %totalspace%&8MB",
		            "&a&lDisque libre&7&l/&c&lDisque total&7&l utilisable&r&8:&r %freespace%&8MB&7/&7%totalspace%&8MB",
		            "&8Bar-[%bardisk%&8]",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Server", java.util.Arrays.asList("&8//&7&m---------------&r&8\\\\ &3[&bHawn&3] &8//&7&m---------------&r&8\\\\",
		            "",
		            "     &l>> &e&o&lInformations sur le serveur (Serveur)",
		            "",
		            "  &8→ &6&lServeur",
		            "&7&lTps&r&8:&r %tps%",
		            "&7&lVersion de java&r&8:&r %javaversion%",
		            "&7&lOS&r&8:&r %osversion%",
		            "&7&lVérification des mises à jour de Hawn&r&8:&r %checkupdatehawn%",
		            "&7&lVersion du serveur&r&8:&r %serverversion%",
		            "",
		            "&8\\\\&7&m---------------&r&8// &3[&bHawn&3] &8\\\\&7&m---------------&r&8//"));

        Config.set("Command.Server-Info.Tps", java.util.Arrays.asList("  &8→ &6&lTps&8: &r%tps%"));

        Config.set("Command.Version", java.util.Arrays.asList("  &8→ &6&lVersion de Hawn (créé par Dianox)&8: &r%gethawnversion%"));

        // Depuis 1.4.8 : /hawn debug
        Config.set("Debug.Header", java.util.Arrays.asList("&8&m-----&r &6Hawn debug &8&m-----"));
        Config.set("Debug.No-Config-Error", java.util.Arrays.asList("&aAucune erreur dans les fichiers de configuration."));
        Config.set("Debug.Config-Errors", java.util.Arrays.asList("&e%arg 1% &7erreur(s) dans les fichiers de configuration :"));
        Config.set("Debug.Auto", java.util.Arrays.asList("&e%arg 1% &7option(s) en AUTO laissée(s) à un autre plugin :"));
        Config.set("Debug.No-Hidden-Error", java.util.Arrays.asList("&aAucune erreur cachée depuis le démarrage."));
        Config.set("Debug.Hidden-Errors", java.util.Arrays.asList("&e%arg 1% &7erreur(s) contournée(s) par Hawn depuis le démarrage :"));
        Config.set("Debug.Tip", java.util.Arrays.asList("&7Plugin.Debug: true dans general.yml les écrit dans la console, avec leurs détails."));
        // Depuis 1.4.8 : /hawn rank
        Config.set("Ranks.Usage", java.util.Arrays.asList("%prefix% &7/hawn rank set <joueur> <rang> &8| &7remove <joueur> &8| &7info <joueur> &8| &7list"));
        Config.set("Ranks.Off", java.util.Arrays.asList("%prefix% &cLes rangs sont désactivés (Ranks.yml, Ranks.Enable: false)"));
        Config.set("Ranks.Unknown-Rank", java.util.Arrays.asList("%prefix% &cLe rang &e%arg 1% &cn'existe pas ou est désactivé. Rangs : &7%arg 2%"));
        Config.set("Ranks.LuckPerms-Source", java.util.Arrays.asList("%prefix% &7Les rangs viennent de LuckPerms (Ranks.Source) : changez le groupe de &e%arg 1% &7dans LuckPerms (&e/lp user %arg 1% parent set <groupe>&7)"));
        Config.set("Ranks.Set", java.util.Arrays.asList("%prefix% &e%arg 1% &7a maintenant le rang &e%arg 2%"));
        Config.set("Ranks.Removed", java.util.Arrays.asList("%prefix% &e%arg 1% &7n'a plus de rang donné à la main"));
        Config.set("Ranks.No-Rank-By-Hand", java.util.Arrays.asList("%prefix% &e%arg 1% &cn'a pas de rang donné à la main (ce sont les permissions ou LuckPerms)"));
        // 123: a Bedrock name with a dot (since 1.5.6)
        Config.set("Ranks.Name-With-Dot", java.util.Arrays.asList("%prefix% &e%arg 1% &ca un point dans son pseudo (Bedrock) : il doit être en ligne pour recevoir un rang, rangé sous son UUID"));
        Config.set("Ranks.Info", java.util.Arrays.asList("%prefix% &e%arg 1% &7: rang &e%arg 2% &7(%arg 3%) &8| &r%arg 4%"));
        Config.set("Ranks.Info-Offline", java.util.Arrays.asList("%prefix% &e%arg 1% &7est hors ligne. Rang donné à la main : &e%arg 2%"));
        Config.set("Ranks.List-Header", java.util.Arrays.asList("%prefix% &e%arg 1% &7rang(s), le premier en haut de la tab list :"));
        Config.set("Ranks.List-Line", java.util.Arrays.asList("&8- &e%arg 1% &7(priorité %arg 2%) &r%arg 3% &8| &7en ligne : &f%arg 4%"));
        Config.set("Ranks.Source.HAND", "donné à la main");
        Config.set("Ranks.Source.PERMISSION", "par permission");
        Config.set("Ranks.Source.LUCKPERMS", "de LuckPerms");
        Config.set("Ranks.Source.DEFAULT", "le rang de base");
        Config.set("Ranks.Source.NONE", "aucun");
        // Since 1.5: /hawn menu
        Config.set("Command.Help.Hawn-Menu", "Ouvrir un menu du dossier Menus pour toi ou un joueur, ou les lister");
        // The holograms (since 1.6)
        Config.set("Holograms.Usage", java.util.Arrays.asList("%prefix% &7/hawn hologram create <nom> [texte] &8| &7delete <nom> &8| &7movehere <nom> &8| &7addline <nom> <texte> &8| &7setline <nom> <ligne> <texte> &8| &7removeline <nom> <ligne> &8| &7list &8| &7enable <nom> &8| &7disable <nom>"));
        Config.set("Holograms.Created", java.util.Arrays.asList("%prefix% &7L'hologramme &e%arg 1% &7est créé à votre position"));
        Config.set("Holograms.Exists", java.util.Arrays.asList("%prefix% &cL'hologramme &e%arg 1% &cexiste déjà"));
        Config.set("Holograms.Not-Found", java.util.Arrays.asList("%prefix% &cL'hologramme &e%arg 1% &cn'existe pas"));
        Config.set("Holograms.Deleted", java.util.Arrays.asList("%prefix% &7L'hologramme &e%arg 1% &7est supprimé"));
        Config.set("Holograms.Moved", java.util.Arrays.asList("%prefix% &7L'hologramme &e%arg 1% &7est maintenant à votre position"));
        Config.set("Holograms.Changed", java.util.Arrays.asList("%prefix% &7L'hologramme &e%arg 1% &7a maintenant &e%arg 2% &7ligne(s)"));
        Config.set("Holograms.Bad-Line", java.util.Arrays.asList("%prefix% &cL'hologramme &e%arg 1% &cn'a pas de ligne &e%arg 2%"));
        Config.set("Holograms.List", java.util.Arrays.asList("%prefix% &7Hologrammes : &e%arg 1%"));
        Config.set("Holograms.None", java.util.Arrays.asList("%prefix% &7Aucun hologramme dans le dossier Holograms"));
        Config.set("Holograms.Enabled", java.util.Arrays.asList("%prefix% &7L'hologramme &e%arg 1% &7est activé : il est affiché"));
        Config.set("Holograms.Disabled", java.util.Arrays.asList("%prefix% &7L'hologramme &e%arg 1% &7est désactivé : il est caché"));
        Config.set("Holograms.Off-Tag", java.util.Arrays.asList("&8(désactivé)"));
        Config.set("Holograms.No-PacketEvents", java.util.Arrays.asList("%prefix% &cLes hologrammes ont besoin du plugin &ePacketEvents&c: modrinth.com/plugin/packetevents"));
        Config.set("Holograms.Bad-Name", java.util.Arrays.asList("%prefix% &cLe nom d'un hologramme : lettres, chiffres, _ et -"));
        Config.set("Command.Help.Hawn-Hologram", "Afficher un texte à un endroit, dans la langue de chaque joueur");
        Config.set("Menus.Usage", java.util.Arrays.asList("%prefix% &7/hawn menu open <menu> [joueur] &8| &7edit [menu] &8| &7list"));
        Config.set("Menus.Opened", java.util.Arrays.asList("%prefix% &7Le menu &e%arg 1% &7est ouvert pour &e%arg 2%"));
        Config.set("Menus.Not-Opened", java.util.Arrays.asList("%prefix% &cLe menu &e%arg 1% &cn'a pas été ouvert pour &e%arg 2% &c(permission ou monde)"));
        Config.set("Menus.List", java.util.Arrays.asList("%prefix% &7Menus : &e%arg 1%"));
        Config.set("Menus.None", java.util.Arrays.asList("%prefix% &7Aucun menu dans le dossier Menus"));
        Config.set("TPS.Check.15", java.util.Arrays.asList("&cVos TPS sont à moins de %arg 1%, faites quelque chose pour améliorer la stabilité de votre Lobby"));
        Config.set("TPS.Check.5", java.util.Arrays.asList("&cVos TPS sont à moins de %arg 1%, votre serveur peut s'arrêter, faites /stop pour éviter tout problème.", "&cETAT CRITIQUE DU SERVEUR"));


        /* -------------- *
			 * SPAWN COMMANDS *
			 * -------------- */
        Config.set("Command.Spawn.Spawn-Set.Default", java.util.Arrays.asList("&cVous n'avez pas mis de nom pour ce spawn, un nom automatique a été choisi.",
		            "§eLe spawn a été placé sous le nom de %spawnName%"));

        Config.set("Command.Spawn.Spawn-Set.Other", java.util.Arrays.asList("§eLe spawn a été placé sous le nom de %spawnName%"));

        Config.set("Command.Del.Spawn-Delete", java.util.Arrays.asList("&bLe spawn &e%spawn%&b a été supprimé"));

        /* --------------- *
         * RELOAD COMMANDS *
         * --------------- */
        Config.set("Command.Reload", java.util.Arrays.asList("&aConfiguration rechargée"));

        Config.set("Command.Build-Bypass.On", java.util.Arrays.asList("&bVous pouvez maintenant contourner toutes les restrictions de construction"));
        Config.set("Command.Build-Bypass.Off", java.util.Arrays.asList("&cVous ne contournez plus les restrictions de construction"));

        /*
         * Vanish
         */
        Config.set("Vanish.Vanish-On.Enable", true);
        Config.set("Vanish.Vanish-On.Messages", java.util.Arrays.asList("&7[ %player% est maintenant vanish ]"));
        Config.set("Vanish.Vanish-Off.Enable", true);
        Config.set("Vanish.Vanish-Off.Messages", java.util.Arrays.asList("&7[ %player% n'est plus vanish ]"));

        Config.set("Vanish.Vanish-On-Others", java.util.Arrays.asList("&7[ %target% a été vanish par %player% ]"));
        Config.set("Vanish.Vanish-Off-Others", java.util.Arrays.asList("&7[ %target% n'est plus vanish (par %player%) ]"));

        Config.set("Maintenance.On", java.util.Arrays.asList("%prefix% &7Vous avez &aactivé&7 la maintenance"));
        Config.set("Maintenance.Off", java.util.Arrays.asList("%prefix% &7Vous avez &cdésactivé&7 la maintenance"));
        Config.set("Maintenance.Broadcast.On", java.util.Arrays.asList(" &4* &cLa maintenance est &eactive&4 *"));
        Config.set("Maintenance.Broadcast.Off", java.util.Arrays.asList(" &4* &cLa maintenance est &einactive&4 *"));

        Config.set("Urgent-mode.On", java.util.Arrays.asList("%prefix% &7Vous avez &aactivé&7 le mode d'urgence"));
        Config.set("Urgent-mode.Off", java.util.Arrays.asList("%prefix% &7Vous avez &cdésactivé&7 le mode d'urgence"));
        Config.set("Urgent-mode.Broadcast.On", java.util.Arrays.asList(" &4* &cLe mode d'urgence est &eactif&4 *"));
        Config.set("Urgent-mode.Broadcast.Off", java.util.Arrays.asList(" &4* &cLe mode d'urgence est &einactif&4 *"));
        Config.set("Urgent-mode.Zip", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cUne sauvegarde de Hawn a été faite"));
        Config.set("Urgent-mode.Error-Disable", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cErreur, vous devez être sur la console pour désactiver le mode urgent"));
        Config.set("Urgent-mode.Error-cant-use-the-command", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cDésolé, mais vous ne pouvez pas utiliser la commande"));
        Config.set("Urgent-mode.Hawn-Watch-Panel-Admin", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cUne modification a été détectée par %player% sur le panneau d'administration",
		            "%arg1% dans le fichier %arg2%"));
        Config.set("Urgent-mode.Disabled-Plugin-function", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cTous les plugins ont été désactivés"));
        Config.set("Urgent-mode.Ops-Removed", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &c%arg1% opérateur(s) retiré(s) jusqu'à la fin du mode d'urgence"));
        Config.set("Urgent-mode.Ops-Restored", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &7%arg1% opérateur(s) rendu(s)"));
        Config.set("Urgent-mode.Lockdown-Command", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cLe serveur est en mode d'urgence : les commandes sont désactivées"));
        Config.set("Urgent-mode.Lockdown-Chat", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cLe serveur est en mode d'urgence : le chat est désactivé"));
        Config.set("Urgent-mode.Zip-Failed", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cLa sauvegarde a échoué, voir la console"));
        Config.set("Urgent-mode.Console-Only", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &cLe mode d'urgence ne peut être lancé que depuis la console"));
        Config.set("Urgent-mode.Back-To-Normal-For-All-Plugins", java.util.Arrays.asList("&8[&eHawn-Urgent&8] &7Tous les plugins ont été &aactivés",
		            "&eUn redémarrage est conseillé pour éviter tout problème"));

        Config.set("Command-Blocker.Notify-Staff", java.util.Arrays.asList("%prefix% &e%player%&7 a essayé d'utiliser la commande : &b%arg1%"));

        Config.set("Command.SlotView.On", java.util.Arrays.asList("%prefix% &7Vous voyez maintenant le numéro des slots sur lesquels vous cliquez"));
        Config.set("Command.SlotView.Off", java.util.Arrays.asList("%prefix% &7Le SlotView est &cdésactivé"));

        Config.set("Command.IP", java.util.Arrays.asList("%prefix% &7L'IP du joueur est : &e%getplayerip%"));

        Config.set("Command.Kickall", java.util.Arrays.asList("%prefix% &7Tous les joueurs ont été expulsés du serveur"));

        Config.set("Command.ClearGroundItems", java.util.Arrays.asList("%prefix% &7Tous les objets ont été effacés"));

        Config.set("Command.ClearMobs", java.util.Arrays.asList("%prefix% &7Tous les monstres ont été éliminés"));

        Config.set("Command.CheckAccount", java.util.Arrays.asList("",
		            "  &8→ &r&lInfos joueur pour&8:&r &b%target%",
		            "&7&lDate de connexion&r&8:&e %hawn_player_join_date%",
		            "&7&lDate de première connexion&r&8:&e %hawn_player_first_join_date%",
		            "&7&lIp&r&8:&e %player_ip%",
		            "",
		            "  &8→ &r&lOptions&8:&r &8(&aVert &8=&7 vrai / &cRouge&8 = &7faux&8)",
		            "&7&lVisibilité des joueurs: %pv_point%",
		            "&7&lVitesse: %ps_point% &7(&e%ps_number%&7)",
		            "&7&lVol: %pof_point%",
		            "&7&lDouble saut: %dj_point%",
		            "&7&lAuto broadcast: %ab_point%",
		            "&7&lVanish: %v_point%",
		            "&7&lConserver le scoreboard: %ksb_point% &8(&e%scorename%&8)",
		            "&7&lJump Boost: %jb_point%",
		            "",
		            "&7&lGamemode: &e%gm_number%",
		            ""));

        Config.set("Command.List.Part-One", java.util.Arrays.asList("§8//§7§m---------------§r§8\\\\ §3[§bList§3] §8//§7§m---------------§r§8\\\\",
		            " ",
		            "  &8→ &6&lPage %number%",
		            " "));

        Config.set("Command.List.Part-Two", java.util.Arrays.asList("§8\\\\§7§m---------------§r§8// §3[§bList§3] §8\\\\§7§m---------------§r§8//"));

        Config.set("Command.List.Gui.Other.Page.Next", "&bSuivant");
        Config.set("Command.List.Gui.Other.Page.Back", "&bPrécédent");
        Config.set("Command.List.Gui.Other.Back.PanelAdmin", "&c&lRetour au panel admin");
        Config.set("Command.List.Gui.Player.Survival", "&cSURVIE");
        Config.set("Command.List.Gui.Player.Spectator", "&eSPECTATEUR");
        Config.set("Command.List.Gui.Player.Creative", "&6CRÉATIF");
        Config.set("Command.List.Gui.Player.Adventure", "&aAVENTURE");
        Config.set("Command.List.Gui.Player.Gamemode", "&7Gamemode: ");
        Config.set("Command.List.Gui.Player.World", "&7Monde: &e");
        Config.set("Command.List.Gui.Player.LeftClick", "&eClic gauche&7 pour gérer le joueur");

        // EDIT PLAYER

        Config.set("Command.EditPlayer.Gui.Gamemode.LeftClick", "&eClic gauche&7 pour changer le gamemode du joueur");
        Config.set("Command.EditPlayer.Gui.Gamemode.Survival", "&cSURVIE");
        Config.set("Command.EditPlayer.Gui.Gamemode.Spectator", "&eSPECTATEUR");
        Config.set("Command.EditPlayer.Gui.Gamemode.Creative", "&6CRÉATIF");
        Config.set("Command.EditPlayer.Gui.Gamemode.Adventure", "&aAVENTURE");

        Config.set("Command.EditPlayer.Gui.ClearInv.LeftClick", "&eClic gauche&7 pour vider l'inventaire/armure du joueur");
        Config.set("Command.EditPlayer.Gui.ClearInv.Item-Name", "&6Vider l'inventaire");

        Config.set("Command.EditPlayer.Gui.Teleport.LeftClick", "&eClic gauche&7 pour être téléporté au joueur");
        Config.set("Command.EditPlayer.Gui.Teleport.Item-Name", "&6Se téléporter à ce joueur");

        Config.set("Command.EditPlayer.Gui.MoreSoon.Item-Name", "Bientôt plus...");

        Config.set("Command.EditPlayer.Gui.BackToPlayerList.Item-Name", "&cRetour à la liste des joueurs");

        // Since 1.5.3: the new items of Edit Player
        Config.set("Command.EditPlayer.Gui.Gamemode.Lore", java.util.Arrays.asList("", "&7Clic gauche : le gamemode suivant", "&7Clic droit : le précédent"));
        Config.set("Command.EditPlayer.Gui.Head.Lore", java.util.Arrays.asList("&7Monde : &f%world%", "&7Gamemode : &f%gamemode%", "&7Rang : &f%rank%"));
        Config.set("Command.EditPlayer.Gui.On", "&aactivé");
        Config.set("Command.EditPlayer.Gui.Off", "&cdésactivé");
        Config.set("Command.EditPlayer.Gui.Toggle.Lore", java.util.Arrays.asList("", "&7Cliquez pour changer"));
        Config.set("Command.EditPlayer.Gui.Fly.Item-Name", "&eVol : %value%");
        Config.set("Command.EditPlayer.Gui.Vanish.Item-Name", "&eVanish : %value%");
        Config.set("Command.EditPlayer.Gui.Walk-Speed.Item-Name", "&eVitesse de marche : &f%value%/10");
        Config.set("Command.EditPlayer.Gui.Fly-Speed.Item-Name", "&eVitesse de vol : &f%value%/10");
        Config.set("Command.EditPlayer.Gui.Speed.Lore", java.util.Arrays.asList("", "&7Clic gauche : &a+1&7, clic droit : &c-1", "&7Maj + clic : vitesse normale"));
        Config.set("Command.EditPlayer.Gui.Heal.Item-Name", "&eSoigner et nourrir");
        Config.set("Command.EditPlayer.Gui.Heal.Lore", java.util.Arrays.asList("", "&7Clic gauche : soigner", "&7Clic droit : nourrir"));
        Config.set("Command.EditPlayer.Gui.Teleport-Here.Item-Name", "&6Amener ce joueur à vous");
        Config.set("Command.EditPlayer.Gui.Teleport-Here.LeftClick", "&eClic gauche&7 pour téléporter le joueur à vous");
        Config.set("Command.EditPlayer.Gui.Rank.Item-Name", "&eRang donné à la main : &f%value%");
        Config.set("Command.EditPlayer.Gui.Rank.Lore", java.util.Arrays.asList("", "&7Clic gauche : le rang suivant", "&7Clic droit : le précédent", "&7(- : aucun rang à la main)"));
        Config.set("Command.EditPlayer.Gui.Rank.LuckPerms", java.util.Arrays.asList("", "&7Les rangs viennent de LuckPerms :", "&7changez le groupe du joueur là-bas"));
        Config.set("Command.EditPlayer.Gui.Hider.Item-Name", "&eQui le joueur voit : %value%");
        Config.set("Command.EditPlayer.Gui.Hider.Everyone", "&atout le monde");
        Config.set("Command.EditPlayer.Gui.Hider.Staff", "&estaff et VIP");
        Config.set("Command.EditPlayer.Gui.Hider.Nobody", "&cpersonne");
        Config.set("Command.EditPlayer.Gui.Hider.Lore", java.util.Arrays.asList("", "&7Clic : l'état suivant"));
        Config.set("Command.EditPlayer.Changed", java.util.Arrays.asList("%prefix% &e%arg2% &8» %arg1%"));

        //

        Config.set("Command.No-Clip.Enable", java.util.Arrays.asList("%prefix% &7Le No clip est &aactivé"));

        Config.set("Command.No-Clip.Disable", java.util.Arrays.asList("%prefix% &7Le No clip est &cdésactivé"));

        Config.set("Command.NightVision", java.util.Arrays.asList("%prefix% &7Vous pouvez voir dans le noir"));
        Config.set("Command.NightVision-Off", java.util.Arrays.asList("%prefix% &7Vous ne voyez plus dans le noir"));

        YamlConfiguration defaults = Config;
        // Since 1.7: portals, parkours, NPCs
        Config.set("Portals.Usage", java.util.Arrays.asList("%prefix% &7/hawn portal pos1 &8| &7pos2 &8| &7create <nom> [action] &8| &7delete <nom> &8| &7list &8| &7info <nom> &8| &7addaction <nom> <action> &8| &7removeaction <nom> <numéro> &8| &7fill <nom> &8| &7clear <nom> &8| &7enable <nom> &8| &7disable <nom>"));
        Config.set("Portals.None", java.util.Arrays.asList("%prefix% &7Aucun portail dans le dossier Portals"));
        Config.set("Portals.List", java.util.Arrays.asList("%prefix% &7Portails : &e%arg 1%"));
        Config.set("Portals.Pos-Set", java.util.Arrays.asList("%prefix% &7Coin &e%arg 1% &7du portail : &e%arg 2%"));
        Config.set("Portals.Bad-Name", java.util.Arrays.asList("%prefix% &cLe nom d'un portail : des lettres, des chiffres, _ et -"));
        Config.set("Portals.Exists", java.util.Arrays.asList("%prefix% &cLe portail &e%arg 1% &cexiste déjà"));
        Config.set("Portals.No-Selection", java.util.Arrays.asList("%prefix% &cSélectionnez d'abord la zone : la baguette de WorldEdit, ou /hawn portal pos1 et pos2"));
        Config.set("Portals.Different-Worlds", java.util.Arrays.asList("%prefix% &cLes deux coins sont dans deux mondes différents"));
        Config.set("Portals.Created", java.util.Arrays.asList("%prefix% &7Le portail &e%arg 1% &7est créé (&e%arg 2% &7blocs). Ajoutez ses actions avec /hawn portal addaction"));
        Config.set("Portals.Not-Found", java.util.Arrays.asList("%prefix% &cLe portail &e%arg 1% &cn'existe pas"));
        Config.set("Portals.Deleted", java.util.Arrays.asList("%prefix% &7Le portail &e%arg 1% &7est supprimé"));
        Config.set("Portals.Info", java.util.Arrays.asList("%prefix% &e%arg 1%&7 : &e%arg 2% &7blocs dans &e%arg 3% &7(%arg 4%), &e%arg 5% &7action(s)"));
        Config.set("Portals.Info-Action", java.util.Arrays.asList("&8 %arg 1%. &7%arg 2%"));
        Config.set("Portals.Enabled", java.util.Arrays.asList("%prefix% &7Le portail &e%arg 1% &7est activé"));
        Config.set("Portals.Disabled", java.util.Arrays.asList("%prefix% &7Le portail &e%arg 1% &7est désactivé"));
        Config.set("Portals.Bad-Action", java.util.Arrays.asList("%prefix% &cLe portail &e%arg 1% &cn'a pas d'action &e%arg 2%"));
        Config.set("Portals.Changed", java.util.Arrays.asList("%prefix% &7Le portail &e%arg 1% &7a maintenant &e%arg 2% &7action(s)"));
        Config.set("Portals.Filled", java.util.Arrays.asList("%prefix% &7Le portail &e%arg 1% &7est rempli de &e%arg 2% &7blocs de portail : ils ne se cassent pas et ne mènent pas au Nether"));
        Config.set("Portals.Cleared", java.util.Arrays.asList("%prefix% &e%arg 2% &7blocs de portail retirés de &e%arg 1%"));
        Config.set("Portals.Fill-Too-Big", java.util.Arrays.asList("%prefix% &cLe portail &e%arg 1% &ca &e%arg 2% &cblocs : &e%arg 3% &cau plus peuvent être remplis"));
        Config.set("Parkours.Usage", java.util.Arrays.asList("%prefix% &7/hawn parkour create <nom> &8| &7setstart <nom> &8| &7setend <nom> &8| &7addcheckpoint <nom> &8| &7removecheckpoint <nom> <numéro> &8| &7delete <nom> &8| &7list &8| &7info <nom> &8| &7top <nom> &8| &7reset <nom> [joueur] &8| &7enable <nom> &8| &7disable <nom>"));
        Config.set("Parkours.None", java.util.Arrays.asList("%prefix% &7Aucun parcours dans le dossier Parkours"));
        Config.set("Parkours.List", java.util.Arrays.asList("%prefix% &7Parcours : &e%arg 1%"));
        Config.set("Parkours.Bad-Name", java.util.Arrays.asList("%prefix% &cLe nom d'un parcours : des lettres, des chiffres, _ et -"));
        Config.set("Parkours.Exists", java.util.Arrays.asList("%prefix% &cLe parcours &e%arg 1% &cexiste déjà"));
        Config.set("Parkours.Created", java.util.Arrays.asList("%prefix% &7Le parcours &e%arg 1% &7commence sur le bloc où vous êtes (&e%arg 2%&7). Ajoutez ses checkpoints, puis sa fin avec /hawn parkour setend"));
        Config.set("Parkours.Not-Found", java.util.Arrays.asList("%prefix% &cLe parcours &e%arg 1% &cn'existe pas"));
        Config.set("Parkours.Other-World", java.util.Arrays.asList("%prefix% &cLe parcours &e%arg 1% &cest dans le monde &e%arg 2%"));
        Config.set("Parkours.Start-Set", java.util.Arrays.asList("%prefix% &7Le départ de &e%arg 1% &7est ici : &e%arg 2%"));
        Config.set("Parkours.End-Set", java.util.Arrays.asList("%prefix% &7L'arrivée de &e%arg 1% &7est ici : &e%arg 2%"));
        Config.set("Parkours.Checkpoint-Added", java.util.Arrays.asList("%prefix% &7Checkpoint &e%arg 2% &7de &e%arg 1% &7ajouté ici : &e%arg 3%"));
        Config.set("Parkours.Bad-Checkpoint", java.util.Arrays.asList("%prefix% &cLe parcours &e%arg 1% &cn'a pas de checkpoint &e%arg 2%"));
        Config.set("Parkours.Checkpoint-Removed", java.util.Arrays.asList("%prefix% &7Checkpoint &e%arg 2% &7de &e%arg 1% &7supprimé, il en reste &e%arg 3%"));
        Config.set("Parkours.Deleted", java.util.Arrays.asList("%prefix% &7Le parcours &e%arg 1% &7et ses records sont supprimés"));
        Config.set("Parkours.Info", java.util.Arrays.asList("%prefix% &e%arg 1% &7dans &e%arg 2%&7 : départ &e%arg 3%&7, &e%arg 4% &7checkpoint(s), arrivée &e%arg 5%&7, &e%arg 6% &7record(s)"));
        Config.set("Parkours.Not-Ready", java.util.Arrays.asList("%prefix% &cLe parcours &e%arg 1% &cn'a pas encore d'arrivée : /hawn parkour setend %arg 1%"));
        Config.set("Parkours.Top-Empty", java.util.Arrays.asList("%prefix% &7Personne n'a encore fini &e%arg 1%"));
        Config.set("Parkours.Top-Header", java.util.Arrays.asList("%prefix% &7Les meilleurs temps sur &e%arg 1%&7 :"));
        Config.set("Parkours.Top-Line", java.util.Arrays.asList("&8 %arg 1%. &e%arg 2% &7- &a%arg 3%"));
        Config.set("Parkours.Reset", java.util.Arrays.asList("%prefix% &7Les records de &e%arg 1% &7sont supprimés"));
        Config.set("Parkours.Reset-Player", java.util.Arrays.asList("%prefix% &7Le record de &e%arg 2% &7sur &e%arg 1% &7est supprimé"));
        Config.set("Parkours.Enabled", java.util.Arrays.asList("%prefix% &7Le parcours &e%arg 1% &7est activé"));
        Config.set("Parkours.Disabled", java.util.Arrays.asList("%prefix% &7Le parcours &e%arg 1% &7est désactivé"));
        Config.set("Npcs.No-PacketEvents", java.util.Arrays.asList("%prefix% &cLes PNJ ont besoin du plugin &ePacketEvents&c : modrinth.com/plugin/packetevents"));
        Config.set("Npcs.Usage", java.util.Arrays.asList("%prefix% &7/hawn npc create <nom> [nom affiché] &8| &7delete <nom> &8| &7list &8| &7info <nom> &8| &7movehere <nom> &8| &7rename <nom> <texte> &8| &7skin <nom> <joueur> &8| &7addaction <nom> <left|right> <action> &8| &7removeaction <nom> <left|right> <numéro> &8| &7enable <nom> &8| &7disable <nom>"));
        Config.set("Npcs.None", java.util.Arrays.asList("%prefix% &7Aucun PNJ dans le dossier NPCs"));
        Config.set("Npcs.List", java.util.Arrays.asList("%prefix% &7PNJ : &e%arg 1%"));
        Config.set("Npcs.Bad-Name", java.util.Arrays.asList("%prefix% &cLe nom d'un PNJ : des lettres, des chiffres, _ et -"));
        Config.set("Npcs.Exists", java.util.Arrays.asList("%prefix% &cLe PNJ &e%arg 1% &cexiste déjà"));
        Config.set("Npcs.Created", java.util.Arrays.asList("%prefix% &7Le PNJ &e%arg 1% &7est créé là où vous êtes, avec votre skin"));
        Config.set("Npcs.Not-Found", java.util.Arrays.asList("%prefix% &cLe PNJ &e%arg 1% &cn'existe pas"));
        Config.set("Npcs.Deleted", java.util.Arrays.asList("%prefix% &7Le PNJ &e%arg 1% &7est supprimé"));
        Config.set("Npcs.Info", java.util.Arrays.asList("%prefix% &e%arg 1% &7dans &e%arg 2% &7(%arg 3%), skin de &e%arg 4%&7, &e%arg 5% &7action(s) au clic gauche, &e%arg 6% &7action(s) au clic droit"));
        Config.set("Npcs.Info-Action", java.util.Arrays.asList("&8 %arg 1% %arg 2%. &7%arg 3%"));
        Config.set("Npcs.Enabled", java.util.Arrays.asList("%prefix% &7Le PNJ &e%arg 1% &7est activé"));
        Config.set("Npcs.Disabled", java.util.Arrays.asList("%prefix% &7Le PNJ &e%arg 1% &7est désactivé"));
        Config.set("Npcs.Moved", java.util.Arrays.asList("%prefix% &7Le PNJ &e%arg 1% &7est maintenant là où vous êtes"));
        Config.set("Npcs.Renamed", java.util.Arrays.asList("%prefix% &7Le nom de &e%arg 1% &7est changé"));
        Config.set("Npcs.Bad-Side", java.util.Arrays.asList("%prefix% &cÉcrivez left (clic gauche) ou right (clic droit)"));
        Config.set("Npcs.Bad-Action", java.util.Arrays.asList("%prefix% &cLe PNJ &e%arg 1% &cn'a pas d'action &e%arg 3% &cau clic %arg 2%"));
        Config.set("Npcs.Actions-Changed", java.util.Arrays.asList("%prefix% &7Le PNJ &e%arg 1% &7a maintenant &e%arg 3% &7action(s) au clic %arg 2%"));
        Config.set("Npcs.Skin-Loading", java.util.Arrays.asList("%prefix% &7Recherche du skin de &e%arg 1%&7..."));
        Config.set("Npcs.Skin-Not-Found", java.util.Arrays.asList("%prefix% &cAucun skin trouvé pour &e%arg 1% &c(le compte n'existe pas, ou Mojang ne répond pas)"));
        Config.set("Npcs.Skin-Set", java.util.Arrays.asList("%prefix% &7Le PNJ &e%arg 1% &7porte le skin de &e%arg 2%"));
        Config.set("Command.Help.Hawn-Portal", "Des zones qui lancent des actions quand un joueur y entre");
        Config.set("Command.Help.Hawn-Parkour", "Des parcours avec un chrono, des checkpoints et des records");
        Config.set("Command.Help.Hawn-Npc", "Des PNJ avec un skin qui lancent des actions au clic");

        // Since 1.7.2: /hawn schedule
        Config.set("Schedules.List", java.util.Arrays.asList("%prefix% &7Actions programmées, il est &e%arg 1% &7(%arg 2%) :"));
        Config.set("Schedules.Next", java.util.Arrays.asList(" &8- &e%arg 1%&7, prochaine : &e%arg 2%"));
        Config.set("Schedules.Never", java.util.Arrays.asList(" &8- &e%arg 1%&7, jamais"));
        Config.set("Schedules.None", java.util.Arrays.asList("%prefix% &7Aucune action programmée dans Schedules.yml"));
        Config.set("Schedules.Off", java.util.Arrays.asList("%prefix% &cSchedules.Enable est à false dans Schedules.yml : rien ne se lance tout seul"));
        Config.set("Schedules.Run", java.util.Arrays.asList("%prefix% &7L'action programmée &e%arg 1% &7vient d'être lancée"));
        Config.set("Schedules.Unknown", java.util.Arrays.asList("%prefix% &cAucune action programmée ne s'appelle &e%arg 1%"));
        Config.set("Schedules.Usage", java.util.Arrays.asList("%prefix% &7/hawn schedule list &8| &7run <nom>"));
        Config.set("Command.Help.Hawn-Schedule", "Des actions à heure fixe");

        Config = ConfigDefaults.apply(file, loaded, Config);
        // The French corrected in 1.4, in the files that still have the old texts
        ConfigDefaults.replaceOldDefaults(file, Config, defaults, FrenchFixes.ADMINAMCONFIG);
    }
}