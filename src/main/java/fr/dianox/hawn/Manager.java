package fr.dianox.hawn;

import fr.dianox.hawn.event.PlatformEvents;
import fr.dianox.hawn.modules.VoidTP.VoidTPEvent;
import fr.dianox.hawn.utility.gui.HawnMenu;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

import fr.dianox.hawn.event.BasicFeatures;
import fr.dianox.hawn.event.CancelTPWarpSpawn;
import fr.dianox.hawn.event.FunFeatures;
import fr.dianox.hawn.event.MountListener;
import fr.dianox.hawn.event.OnCommandEvent;
import fr.dianox.hawn.event.OnGuiInteract;
import fr.dianox.hawn.event.OnInventoryInteract;
import fr.dianox.hawn.modules.onjoin.OnJoin;
import fr.dianox.hawn.event.OnQuit;
import fr.dianox.hawn.event.OnScoreboard;
import fr.dianox.hawn.event.PlayerChangeWorld;
import fr.dianox.hawn.event.PlayerEvents;
import fr.dianox.hawn.event.ProtectionsEventWorld;
import fr.dianox.hawn.event.WorldEvent;
import fr.dianox.hawn.modules.DisableOffHand;
import fr.dianox.hawn.modules.serverlist.ServerPingEvent;
import fr.dianox.hawn.modules.SignSystem;
import fr.dianox.hawn.modules.admin.EditPlayerGui;
import fr.dianox.hawn.modules.admin.ListGui;
import fr.dianox.hawn.modules.onjoin.cji.SpecialIteFunGun;
import fr.dianox.hawn.modules.onjoin.cji.SpecialIteGrappling;
import fr.dianox.hawn.modules.onjoin.cji.SpecialItePearlMount;
import fr.dianox.hawn.modules.onjoin.cji.SpecialIteLobbyBow;
import fr.dianox.hawn.modules.onjoin.cji.SpecialItemPlayerVisibility;
import fr.dianox.hawn.modules.world.GuiSystem;

public class Manager {
	
	public Main pl;
	
	public Manager(Main h) {
		this.pl = h;
	}
	
	public void registerEvents() {
		PluginManager pm = Bukkit.getPluginManager();
		pm.registerEvents(new HawnMenu.Protection(), pl);
		pm.registerEvents(new OnJoin(), pl);
		pm.registerEvents(new OnQuit(), pl);
		// The language of each player (since 1.6)
		pm.registerEvents(new fr.dianox.hawn.utility.Lang.Events(), pl);
		// The holograms are sent again after a respawn or a change of world (since 1.6)
		pm.registerEvents(new fr.dianox.hawn.modules.holograms.Holograms.Events(), pl);
		// Since 1.7
		pm.registerEvents(new fr.dianox.hawn.modules.portals.Portals(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.portals.PortalBlocks(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.parkour.Parkours(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.npcs.Npcs.Events(), pl);
		// Since 1.7.1: /launch, /counter, /sit and /glow
		pm.registerEvents(new fr.dianox.hawn.modules.fun.Launch(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.fun.Countdown(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.fun.Seats(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.ranks.Glow(), pl);
		pm.registerEvents(new BasicFeatures(), pl);
		pm.registerEvents(new ProtectionsEventWorld(), pl);
		pm.registerEvents(new fr.dianox.hawn.event.ProtectionsExtra(), pl);
		pm.registerEvents(new FunFeatures(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.ranks.Ranks(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.menus.Menus(), pl);
		// Since 1.9.0
		pm.registerEvents(new fr.dianox.hawn.modules.editor.Editor.Events(), pl);
		pm.registerEvents(new WorldEvent(), pl);
		pm.registerEvents(new PlayerEvents(), pl);
		pm.registerEvents(new OnCommandEvent(), pl);
		pm.registerEvents(new ServerPingEvent(), pl);
		// Chat and join: the new Paper events when the server has them
		PlatformEvents.register(pl);
		pm.registerEvents(new fr.dianox.hawn.modules.admin.UrgentMode(), pl);
		pm.registerEvents(new fr.dianox.hawn.utility.SpawnGroups(), pl);
		pm.registerEvents(new OnGuiInteract(), pl);
		pm.registerEvents(new OnScoreboard(), pl);
		pm.registerEvents(new PlayerChangeWorld(), pl);
		pm.registerEvents(new CancelTPWarpSpawn(), pl);
		pm.registerEvents(new SpecialItemPlayerVisibility(), pl);
		pm.registerEvents(new OnInventoryInteract(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.onjoin.cji.JoinItemGuard(), pl);
		pm.registerEvents(new SpecialIteLobbyBow(), pl);
		pm.registerEvents(new SpecialIteFunGun(), pl);
		pm.registerEvents(new SpecialIteGrappling(), pl);
		pm.registerEvents(new SpecialItePearlMount(), pl);
		pm.registerEvents(new GuiSystem(), pl);
		pm.registerEvents(new ListGui(), pl);
		pm.registerEvents(new EditPlayerGui(), pl);
		pm.registerEvents(new SignSystem(), pl);
		pm.registerEvents(new VoidTPEvent(), pl);
		pm.registerEvents(new DisableOffHand(), pl);
		// Since 1.8.0
		pm.registerEvents(new fr.dianox.hawn.modules.moderation.Moderation(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.staff.StaffTeleports(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.staff.StaffChat(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.pvp.PvPMode(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.cosmetics.Cosmetics(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.cosmetics.Worn(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.music.Music(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.windows.Windows(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.windows.Rules(), pl);
		// Since 1.8.1
		pm.registerEvents(new fr.dianox.hawn.modules.players.Afk(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.players.PlayerSky(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.players.PlayTime(), pl);
		pm.registerEvents(new fr.dianox.hawn.modules.players.PrivateMessages(), pl);
		MountListener.register(pl);
	}

}