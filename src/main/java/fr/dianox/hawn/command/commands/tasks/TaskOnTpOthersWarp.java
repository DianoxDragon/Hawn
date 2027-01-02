package fr.dianox.hawn.command.commands.tasks;

import org.bukkit.entity.Player;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.config.configs.WarpListConfig;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMMsg;

// Planned through Tasks (since 1.5.6)
public class TaskOnTpOthersWarp implements Runnable {
	
	private Player p, other;
	private String tp;
	
	public TaskOnTpOthersWarp(Player p, Player other, String tp) {
        this.p = p;
        this.tp = tp;
        this.other = other;
	}

	@Override
	public void run() {
		// 50: done, refused or failed, the player teleported is no longer waiting
		try {
			teleport();
		} finally {
			Main.endTeleportDelay(other);
		}
	}

	private void teleport() {
		// The sender or the player teleported has left
		if (!p.isOnline() || !other.isOnline()) {
			return;
		}
		
		try {
			org.bukkit.World w = org.bukkit.Bukkit.getServer().getWorld(WarpListConfig.getConfig().getString("Coordinated." + tp + ".World"));
			double x = WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".X");
			double y = WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Y");
			double z = WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Z");
			float yaw = (float) WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Yaw");
			float pitch = (float) WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Pitch");

			org.bukkit.Location to = fr.dianox.hawn.ApiImpl.teleporting(other, fr.dianox.hawn.api.event.HawnTeleportEvent.Type.WARP, tp, new org.bukkit.Location(w, x, y, z, yaw, pitch));
			// Another plugin keeps the player where they are
			if (to == null) return;
			Tasks.teleportAsync(other, to);

			if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Other-Sender.Enable")) {
				for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.Tp.Other-Sender.Messages")) {
					ConfigEventUtils.ExecuteEvent(p, msg.replace("%warp%", ConfigEventUtils.noAction(tp)).replace("%target%", other.getName()), "", "", false);
				}
			}

			if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Other.Enable")) {
				for (String msg: ConfigMMsg.getConfig(other).getStringList("Warp.Tp.Other.Messages")) {
					ConfigEventUtils.ExecuteEvent(other, msg.replace("%warp%", ConfigEventUtils.noAction(tp)).replace("%player%", p.getName()), "", "", false);
				}
			}

		} catch(Exception e) {
			if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
				for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.No-Warp.Messages")) {
					ConfigEventUtils.ExecuteEvent(p, msg, "", "", false);
				}
			}
		}
		
	}


}
