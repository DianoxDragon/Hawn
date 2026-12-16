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
public class AutoBroadcast_AB implements Runnable {
	
	@SuppressWarnings("unused")
	private final JavaPlugin pl;
	  
	public AutoBroadcast_AB(JavaPlugin pl) { this.pl = pl; }

	String msg = "";
	
	public void run() {
		if (AutoBroadcastConfig.getConfig().getBoolean("Config.Action-Bar.Random")) {
			Random rand = new Random();
			
			int value = rand.nextInt(Main.autobroadcast_total_ab+1);
			
			msg = String.valueOf(Main.autobroadcast_ab.get(value));
			
			SendActionBar(msg);
		} else {
			// After the last message, the first one again: no turn without a message
			if (Main.curMsg_ab > Main.autobroadcast_total_ab) {
				Main.curMsg_ab = 0;
			}

			msg = String.valueOf(Main.autobroadcast_ab.get(Main.curMsg_ab));
			
			SendActionBar(msg);

			Main.curMsg_ab++;
		}
	}
	
	private void SendActionBar(String msg) {
		String text = AutoBroadcastConfig.getConfig().getString("Config.Action-Bar.messages."+msg+".Message");
		
		for (Player p : Bukkit.getServer().getOnlinePlayers()) {
			// Permission
			if (AutoBroadcastConfig.getConfig().getBoolean("Config.Action-Bar.Use-Permission-To-Get-Messages")) {
				if (!p.hasPermission("hawn.get.autobroadcast_ab")) {
					continue;
				}
			}
			
			// Check want
			String valuepo = PlayerOptionSQLClass.GetSQLPOautobc(p);
			        	
			if (!valuepo.equalsIgnoreCase("TRUE")) {
				continue;
			}
			
			// Check world
			if (!AutoBroadcastConfig.getConfig().getBoolean("Config.Action-Bar.World.All_World")
					&& !BasicEventsPW.getAutoBroadcast_ab().contains(p.getWorld().getName())) {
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
			if (AutoBroadcastConfig.getConfig().isSet("Config.Action-Bar.messages."+msg+".Time-Stay")) {
				ActionBar.sendActionBar(Main.getInstance(), p, message, AutoBroadcastConfig.getConfig().getInt("Config.Action-Bar.messages."+msg+".Time-Stay"));
			} else {
				ActionBar.sendActionBar(Main.getInstance(), p, message, AutoBroadcastConfig.getConfig().getInt("Config.Action-Bar.Options-Default.Time-Stay"));
			}
			
			if (AutoBroadcastConfig.getConfig().isSet("Config.Action-Bar.messages."+msg+".Sound")) {
				p.playSound(p.getLocation(), XParse.sound(AutoBroadcastConfig.getConfig().getString("Config.Action-Bar.messages."+msg+".Sound"), "Config.Action-Bar.messages."+msg+".Sound"), 1, 1);
			}
		}
	}

}
