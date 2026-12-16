package fr.dianox.hawn.modules.autobroadcast.autobc;

import fr.dianox.hawn.hook.HooksManager;
import fr.dianox.hawn.utility.XParse;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.*;
import fr.dianox.hawn.utility.config.configs.AutoBroadcastConfig;
import fr.dianox.hawn.utility.world.BasicEventsPW;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Random;

// Planned through Tasks (since 1.5.2)
public class AutoBroadcast_BossBar implements Runnable {
	
	@SuppressWarnings("unused")
	private final JavaPlugin pl;
	  
	public AutoBroadcast_BossBar(JavaPlugin pl) { this.pl = pl; }

	String msg = "";
	
	public void run() {
		if (AutoBroadcastConfig.getConfig().getBoolean("Config.BossBar.Random")) {
			Random rand = new Random();
			
			int value = rand.nextInt(Main.autobroadcast_total_bb+1);
			
			msg = String.valueOf(Main.autobroadcast_bb.get(value));
			
			SendBossBar(msg);
		} else {
			// After the last message, the first one again: no turn without a message
			if (Main.curMsg_bb > Main.autobroadcast_total_bb) {
				Main.curMsg_bb = 0;
			}

			msg = String.valueOf(Main.autobroadcast_bb.get(Main.curMsg_bb));
			
			SendBossBar(msg);

			Main.curMsg_bb++;
		}
	}
	
	private void SendBossBar(String msg) {
		String text = AutoBroadcastConfig.getConfig().getString("Config.BossBar.messages."+msg+".Message");
		
		for (Player p : Bukkit.getServer().getOnlinePlayers()) {
			// Permission
			if (AutoBroadcastConfig.getConfig().getBoolean("Config.BossBar.Use-Permission-To-Get-Messages")) {
				if (!p.hasPermission("hawn.get.autobroadcastbb")) {
					continue;
				}
			}
			
			// Check want
			String valuepo = PlayerOptionSQLClass.GetSQLPOautobc(p);
			        	
			if (!valuepo.equalsIgnoreCase("TRUE")) {
				continue;
			}
			
			// Check world
			if (!AutoBroadcastConfig.getConfig().getBoolean("Config.BossBar.World.All_World")
					&& !BasicEventsPW.getAutoBroadcast_bb().contains(p.getWorld().getName())) {
				continue;
			}
			
			// Event
			// >> Format
			// From the text of the file for each player (since 1.7.2): everybody got the placeholders of the first one
			String message = PlaceHolders.ReplaceMainplaceholderP(text, p);
			
			if (HooksManager.papi()) {
				message = PlaceholderAPI.setPlaceholders(p, message);
			}
			
			
			message = MessageUtils.colourTheStuff(message);
			
			// >> Send broadcast
			if (BossBarApi.BBBlock.contains(p)) {
        		continue;
        	}
			
			String color = AutoBroadcastConfig.getConfig().getString("Config.BossBar.Options-Default.Color");
        	String style = AutoBroadcastConfig.getConfig().getString("Config.BossBar.Options-Default.Style");
        	double progress = AutoBroadcastConfig.getConfig().getDouble("Config.BossBar.Options-Default.Progress");

        	if (AutoBroadcastConfig.getConfig().isSet("Config.BossBar.messages."+msg+".Color")) {
        		color = AutoBroadcastConfig.getConfig().getString("Config.BossBar.messages."+msg+".Color");
        	}
        	
        	if (AutoBroadcastConfig.getConfig().isSet("Config.BossBar.messages."+msg+".Style")) {
        		style = AutoBroadcastConfig.getConfig().getString("Config.BossBar.messages."+msg+".Style");
        	}
        	
        	if (AutoBroadcastConfig.getConfig().isSet("Config.BossBar.messages."+msg+".Progress")) {
        		progress = AutoBroadcastConfig.getConfig().getDouble("Config.BossBar.messages."+msg+".Progress");
        	}
        	
			BossBarApi.deletebar(p);
        	BossBarApi.createnewbar(p, color, message, style, (float) progress);
        	
        	if (AutoBroadcastConfig.getConfig().isSet("Config.BossBar.messages."+msg+".Sound")) {
				p.playSound(p.getLocation(), XParse.sound(AutoBroadcastConfig.getConfig().getString("Config.BossBar.messages."+msg+".Sound"), "Config.BossBar.messages."+msg+".Sound"), 1, 1);
			}
		}
	}

}
