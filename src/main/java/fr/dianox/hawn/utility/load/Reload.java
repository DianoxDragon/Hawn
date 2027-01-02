package fr.dianox.hawn.utility.load;

import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.hook.HooksManager;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.modules.autobroadcast.AutoBroadcastManager;
import fr.dianox.hawn.command.commands.FlyCommand;
import fr.dianox.hawn.event.FunFeatures;
import fr.dianox.hawn.event.OnCommandEvent;
import fr.dianox.hawn.modules.chat.emojis.ChatEmojisLoad;
import fr.dianox.hawn.modules.onjoin.OnJoin;
import fr.dianox.hawn.utility.config.configs.*;
import fr.dianox.hawn.utility.config.configs.commands.*;
import fr.dianox.hawn.utility.config.configs.cosmeticsfun.*;
import fr.dianox.hawn.utility.config.configs.customjoinitem.ConfigCJIGeneral;
import fr.dianox.hawn.utility.config.configs.customjoinitem.SpecialCjiFunGun;
import fr.dianox.hawn.utility.config.configs.customjoinitem.SpecialCjiGrappling;
import fr.dianox.hawn.utility.config.configs.customjoinitem.SpecialCjiPearlMount;
import fr.dianox.hawn.utility.config.configs.customjoinitem.SpecialCjiHidePlayers;
import fr.dianox.hawn.utility.config.configs.customjoinitem.SpecialCjiLobbyBow;
import fr.dianox.hawn.utility.config.configs.events.*;
import fr.dianox.hawn.utility.config.configs.messages.*;
import fr.dianox.hawn.utility.config.configs.tab.TablistConfig;
import fr.dianox.hawn.utility.world.PlayerEventsPW;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class Reload {
	
	public static void configlist() {
		ConfigSpawn.reloadConfig();
		ConfigGeneral.reloadConfig();
		ConfigMGeneral.reloadConfig();
		ConfigMMsg.reloadConfig();
		VoidTPConfig.reloadConfig();
		ConfigGProtection.reloadConfig();
		ConfigMMsg.reloadConfig();
		ProtectionPlayerConfig.reloadConfig();
		OtherFeaturesConfig.reloadConfig();
		WorldEventConfig.reloadConfig();
		ConfigMMsg.reloadConfig();
		HelpCommandConfig.reloadConfig();
		PlayerEventsConfig.reloadConfig();
		ConfigGCos.reloadConfig();
		OnJoinConfig.reloadConfig();
		CommandEventConfig.reloadConfig();
		ConfigGLP.reloadConfig();
		ClearChatCommandConfig.reloadConfig();
		ConfigMMsg.reloadConfig();
		SpawnCommandConfig.reloadConfig();
		MuteChatCommandConfig.reloadConfig();
		PingCommandConfig.reloadConfig();
		DelayChatCommandConfig.reloadConfig();
		ServerListConfig.reloadConfig();
		ConfigGJoinQuitCommand.reloadConfig();
		BroadCastCommandConfig.reloadConfig();
		WeatherTimeCommandConfig.reloadConfig();
		FlyCommandConfig.reloadConfig();
		ConfigFDoubleJump.reloadConfig();
		OnChatConfig.reloadConfig();
		HealCommandConfig.reloadConfig();
		WarpSetWarpCommandConfig.reloadConfig();
		WarpListConfig.reloadConfig();
		CustomCommandConfig.reloadConfig();
		VanishCommandConfig.reloadConfig();
		TitleAnnouncerConfig.reloadConfig();
		ClearInvCommandConfig.reloadConfig();
		AutoBroadcastConfig.reloadConfig();
		AutoBroadcastManager.restart();
		EmojiCommandConfig.reloadConfig();
		ScoreboardMainConfig.reloadConfig();
		if (Main.getInstance().getScoreManager() != null) {
			Main.getInstance().getScoreManager().reloadFiles();
		}
		PlayerOptionMainConfig.reloadConfig();
		PlayerWorldChangeConfigE.reloadConfig();
		ScoreboardCommandConfig.reloadConfig();
		GamemodeCommandConfig.reloadConfig();
		SpecialCjiHidePlayers.reloadConfig();
		ConfigMMsg.reloadConfig();
		OptionPlayerConfigCommand.reloadConfig();
		ConfigMAdmin.reloadConfig();
		ConfigMAdmin.reloadConfig();
		ConfigMMsg.reloadConfig();
		TablistConfig.reloadConfig();
		fr.dianox.hawn.utility.config.configs.RanksConfig.reloadConfig();
		CommandAliasesConfig.reloadConfig();
		WarningCommandConfig.reloadConfig();
		AdminPanelConfig.reloadConfig();
		ActionbarAnnouncerConfig.reloadConfig();
		FireworkListCUtility.reloadConfig();
		FeedCommandConfig.reloadConfig();
		GoTopCommandConfig.reloadConfig();
		ConfigCJIGeneral.reloadConfig();
		AdminPanelCommandConfig.reloadConfig();
		SuicideCommandConfig.reloadConfig();
		fr.dianox.hawn.utility.config.configs.commands.ServerToolsCommandConfig.reloadConfig();
		fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig.reloadConfig();
		fr.dianox.hawn.utility.config.configs.commands.AnnouncementsCommandConfig.reloadConfig();
		// Since 1.8.0
		fr.dianox.hawn.utility.config.configs.StaffToolsConfig.load();
		fr.dianox.hawn.utility.config.configs.PlayerToolsConfig.load();
		fr.dianox.hawn.utility.config.configs.ModerationConfig.load();
		fr.dianox.hawn.utility.config.configs.CosmeticsConfig.load();
		fr.dianox.hawn.utility.config.configs.MusicConfig.load();
		fr.dianox.hawn.utility.config.configs.WindowsConfig.load();
		fr.dianox.hawn.utility.config.configs.customjoinitem.SpecialCjiPvPMode.load();
		EnderChestCommandConfig.reloadConfig();
		InvSeeCommandConfig.reloadConfig();
		RepairCommandConfig.reloadConfig();
		HatCommandConfig.reloadConfig();
		KickAllCommandConfig.reloadConfig();
		GetPosCommandConfig.reloadConfig();
		IpCommandConfig.reloadConfig();
		ClearGroundItemsCommandConfig.reloadConfig();
		ClearMobsCommandConfig.reloadConfig();
		SpecialCjiLobbyBow.reloadConfig();
		BookListConfiguration.reloadConfig();
		CheckAccountCommandConfig.reloadConfig();
		ExpCommandConfig.reloadConfig();
		ListCommandConfig.reloadConfig();
		OneCommandConfig.reloadConfig();
		TwoCommandConfig.reloadConfig();
		CopyCommandConfig.reloadConfig();
		PasteCommandConfig.reloadConfig();
		EmojisListCUtility.reloadConfig();
		HawnCommandConfig.reloadConfig();
		WorkBenchCommandConfig.reloadConfig();
		SkullCommandConfig.reloadConfig();
		BurnCommandConfig.reloadConfig();
		FlySpeedCommandConfig.reloadConfig();
		SpeedCommandConfig.reloadConfig();
		SpecialCjiFunGun.reloadConfig();
		SpecialCjiGrappling.reloadConfig();
		SpecialCjiPearlMount.reloadConfig();
		WorldCommandConfig.reloadConfig();
		ConfigWorldGeneral.reloadConfig();
		WorldManagerPanelConfig.reloadConfig();
		SignListCUtility.reloadConfig();
	}
	
	public static void reloadconfig() {
		configlist();
		
		WorldList.clearworldlist();
		WorldList.setworldlist();
		
		ChatEmojisLoad.onLoad();
		
		Tasks.async(Main::UpdateCheckReload);
		
		HooksManager.reload();
		fr.dianox.hawn.modules.chat.ChatFormat.reload();

		Main.getInstance().getVoidTPManager().load();
		Main.getInstance().getEventManager().loaddamageEvent();
		
		Main.injumpwithjumppad.clear();
		OnJoin.player_list.clear();
		
		for (Player p: Bukkit.getServer().getOnlinePlayers()) {
			OnJoin.player_list.add(p);
			
			if (FlyCommand.player_list_flyc.contains(p)) {
				if (!FlyCommandConfig.getConfig().getBoolean("Fly.Enable")) {
					FlyCommand.player_list_flyc.remove(p);
					p.setAllowFlight(false);
					p.setFlying(false);
				}
			}
			
			if (FunFeatures.canDoubleJumpHere(p)) {
				FunFeatures.allowDoubleJumpFlight(p);
			}
		}
		
		Main.getInstance().getInteractables().load();

		Main.getInstance().getServerListManager().load();
		fr.dianox.hawn.utility.config.configs.ServerLinksConfig.reloadConfig();
		fr.dianox.hawn.modules.ServerLinks.load();
		fr.dianox.hawn.utility.config.configs.SchedulesConfig.reloadConfig();
		fr.dianox.hawn.modules.schedules.Schedules.load();

		FunFeatures.incooldownjumppads.clear();
		Main.avoidtitles.clear();
		
		Main.indj.clear();
		
		Main.getInstance().getTabManager().stop();

		 /*
	     * Custom join item
	     */

		Main.getInstance().getCjiManager().load();
		
	    OnCommandEvent.cooldowncommands.clear();
		
		Main.getInstance().getTabManager().start(Main.getInstance());

		Main.getInstance().getBlockExceptions().load();

		fr.dianox.hawn.utility.Debug.forgetWarnings();
		fr.dianox.hawn.modules.ranks.Ranks.load();
		fr.dianox.hawn.utility.Translations.load();
		fr.dianox.hawn.modules.menus.Menus.load();
		// Since 1.8.0: after the files, the join items and the translations
		fr.dianox.hawn.modules.moderation.Moderation.load();
		fr.dianox.hawn.modules.staff.StaffNetwork.load();
		fr.dianox.hawn.modules.pvp.PvPMode.load();
		fr.dianox.hawn.modules.cosmetics.Cosmetics.load();
		fr.dianox.hawn.modules.music.Music.load();
		// Since 1.8.1
		fr.dianox.hawn.modules.players.Afk.load();
		fr.dianox.hawn.modules.players.PlayTime.load();
		fr.dianox.hawn.modules.holograms.Holograms.load();
		fr.dianox.hawn.modules.portals.Portals.load();
		fr.dianox.hawn.modules.parkour.Parkours.load();
		fr.dianox.hawn.modules.npcs.Npcs.load();
		fr.dianox.hawn.hook.CustomItems.load();

		// The same warnings as at startup
		fr.dianox.hawn.utility.StartupReport.printWarnings();
	}

}