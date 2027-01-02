package fr.dianox.hawn.command.commands;

import fr.dianox.hawn.command.commands.tab.Tab;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;
import fr.dianox.hawn.utility.Task;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.command.commands.tasks.TaskOnTPWarp;
import fr.dianox.hawn.command.commands.tasks.TaskOnTpOthersWarp;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.WarpListConfig;
import fr.dianox.hawn.utility.config.configs.commands.WarpSetWarpCommandConfig;

import fr.dianox.hawn.utility.config.configs.messages.ConfigMMsg;

import java.util.ArrayList;
import java.util.List;

public class WarpCommand extends BukkitCommand {

	String GeneralPermission = "hawn.command.warp";
	String perm_bypassdelya_self = "hawn.command.warp.bypassdelay.self";
	
	String perm_tp_other = "hawn.command.warp.others";
	String perm_bypassdelya_other = "hawn.command.warp.bypassdelay.other";
	
	public WarpCommand(String name) {
		super(name);
		Tab.hideWithoutPermission(this, GeneralPermission);
		this.description = "Warp to the specified location";
		this.usageMessage = "/warp <warp> [player]";
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
		if (args.length == 1) {
			// Only the warps the player can go to (hawn.warp.<warp>)
			return Tab.keys(WarpListConfig.getConfig(), "Coordinated", args, warp -> sender.hasPermission("hawn.warp." + warp));
		} else if (args.length == 2) {
			return Tab.players(sender, args);
		}

		return Tab.none();
	}

	@Override
	public boolean execute(CommandSender sender, String label, String[] args) {

		// >>> Executed by the console
		if (! (sender instanceof Player)) {
			if (args.length == 2) {

				Player target = Bukkit.getServer().getPlayer(args[1]);

				if (target == null) {
					if (ConfigMMsg.getConfig().getBoolean("Error.No-Players.Enable")) {
						for (String msg: ConfigMMsg.getConfig().getStringList("Error.No-Players.Messages")) {
							MessageUtils.ConsoleMessages(msg);
						}
					}
					return true;
				}
				
				try {
					World w = Bukkit.getServer().getWorld(WarpListConfig.getConfig().getString("Coordinated." + args[0] + ".World"));
					double x = WarpListConfig.getConfig().getDouble("Coordinated." + args[0] + ".X");
					double y = WarpListConfig.getConfig().getDouble("Coordinated." + args[0] + ".Y");
					double z = WarpListConfig.getConfig().getDouble("Coordinated." + args[0] + ".Z");
					float yaw = (float) WarpListConfig.getConfig().getDouble("Coordinated." + args[0] + ".Yaw");
					float pitch = (float) WarpListConfig.getConfig().getDouble("Coordinated." + args[0] + ".Pitch");

					org.bukkit.Location to = fr.dianox.hawn.ApiImpl.teleporting(target, fr.dianox.hawn.api.event.HawnTeleportEvent.Type.WARP, args[0], new org.bukkit.Location(w, x, y, z, yaw, pitch));
					// Another plugin keeps the player where they are
					if (to == null) return true;
					Tasks.teleportAsync(target, to);

					if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Other-Sender.Enable")) {
						for (String msg: ConfigMMsg.getConfig().getStringList("Warp.Tp.Other-Sender.Messages")) {
							MessageUtils.ConsoleMessages(msg.replace("%warp%", args[0]).replace("%target%", target.getName()));
						}
					}

					if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Other.Enable")) {
						for (String msg: ConfigMMsg.getConfig(target).getStringList("Warp.Tp.Other.Messages")) {
							ConfigEventUtils.ExecuteEvent(target, msg.replace("%warp%", ConfigEventUtils.noAction(args[0])).replace("%player%", "console"), "", "", false);
						}
					}

				} catch(Exception e) {
					if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
						for (String msg: ConfigMMsg.getConfig().getStringList("Warp.No-Warp.Messages")) {
							MessageUtils.ConsoleMessages(msg);
						}
					}
				}

			} else {
				sender.sendMessage("§c/warp <warp> <player>");
			}
			return true;
		}

		// >>> Executed by the player
		Player p = (Player) sender;

		if (!WarpSetWarpCommandConfig.getConfig().getBoolean("Warp.Enable")) {
			if (WarpSetWarpCommandConfig.getConfig().getBoolean("Warp.Disable-Message")) {
				if (ConfigMMsg.getConfig().getBoolean("Error.Command-Disable.Enable")) {
        			for (String msg: ConfigMMsg.getConfig(p).getStringList("Error.Command-Disable.Messages")) {
                		ConfigEventUtils.ExecuteEvent(p, msg, "", "", false);
                	}
    			}
			}

			return true;
		}

		if (!p.hasPermission(GeneralPermission)) {
			MessageUtils.MessageNoPermission(p, GeneralPermission);
			return true;
		}

		// The command
		if (args.length == 0) {
			// If no argument has been put in the command
			if (p.hasPermission(WarpListCommand.GeneralPermission)) {
				p.performCommand("hawn:warplist");
			} else {
				if (ConfigMMsg.getConfig().getBoolean("Error.Argument-Missing.Enable")) {
					for (String msg: ConfigMMsg.getConfig(p).getStringList("Error.Argument-Missing.Messages")) {
						ConfigEventUtils.ExecuteEvent(p, msg, "", "", false);
					}
				}
			}
		} else if (args.length == 1) {
			if (p.hasPermission("hawn.warp." + args[0])) {
				if (WarpSetWarpCommandConfig.getConfig().getBoolean("Warp.Delay.Self.Enable")) {
					if (WarpSetWarpCommandConfig.getConfig().getBoolean("Warp.Delay.Self.Bypass-Delay")) {
						if (p.hasPermission(perm_bypassdelya_self)) {
							onTp(p, args[0]);
						} else {
							if (!WarpListConfig.getConfig().isSet("Coordinated." + args[0] + ".World")) {
								if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
									for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.No-Warp.Messages")) {
										ConfigEventUtils.ExecuteEvent(p, msg, "", "", false);
									}
								}

								return true;
							}

							if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Self-Delay.Enable")) {
								for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.Tp.Self-Delay.Messages")) {
									ConfigEventUtils.ExecuteEvent(p, msg.replace("%warp%", ConfigEventUtils.noAction(args[0])).replace("%second%", String.valueOf(WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Self.Delay-Seconds"))), "", "", false);
								}
							}
							
							if (Main.player_spawnwarpdelay.containsKey(p.getUniqueId())) {
								Tasks.cancel(Main.player_spawnwarpdelay.get(p.getUniqueId()));
								Main.player_spawnwarpdelay.remove(p.getUniqueId());
							}
							
							Main.inspawnd.remove(p);
							Main.inwarpd.remove(p);
							
							Task task = Tasks.later(p, new TaskOnTPWarp(p, args[0]), WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Self.Delay-Seconds") * 20);
							
							Main.player_spawnwarpdelay.put(p.getUniqueId(), task.getTaskId());
							Main.inwarpd.add(p);
							
						}
					} else {
						if (!WarpListConfig.getConfig().isSet("Coordinated." + args[0] + ".World")) {
							if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
								for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.No-Warp.Messages")) {
									ConfigEventUtils.ExecuteEvent(p, msg, "", "", false);
								}
							}

							return true;
						}

						if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Self-Delay.Enable")) {
							for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.Tp.Self-Delay.Messages")) {
								ConfigEventUtils.ExecuteEvent(p, msg.replace("%warp%", ConfigEventUtils.noAction(args[0])).replace("%second%", String.valueOf(WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Self.Delay-Seconds"))), "", "", false);
							}
						}
						
						if (Main.player_spawnwarpdelay.containsKey(p.getUniqueId())) {
							Tasks.cancel(Main.player_spawnwarpdelay.get(p.getUniqueId()));
							Main.player_spawnwarpdelay.remove(p.getUniqueId());
						}
						
						Main.inspawnd.remove(p);
						Main.inwarpd.remove(p);
						
						Task task = Tasks.later(p, new TaskOnTPWarp(p, args[0]), WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Self.Delay-Seconds") * 20);
						
						Main.player_spawnwarpdelay.put(p.getUniqueId(), task.getTaskId());
						Main.inwarpd.add(p);
					}
				} else {
					onTp(p, args[0]);
				}
			} else {
				String Permission = String.valueOf("hawn.warp." + args[0]);
				MessageUtils.MessageNoPermission(p, Permission);
			}
		} else if (args.length == 2) {

			Player target = Bukkit.getServer().getPlayer(args[1]);

			if (target == null) {
				MessageUtils.PlayerDoesntExist(p);
				return true;
			}

			if (p.hasPermission(perm_tp_other)) {
				if (p.hasPermission("hawn.warp." + args[0])) {

					if (WarpSetWarpCommandConfig.getConfig().getBoolean("Warp.Delay.Other.Enable")) {
						if (WarpSetWarpCommandConfig.getConfig().getBoolean("Warp.Delay.Other.Bypass-Delay")) {
							if (p.hasPermission(perm_bypassdelya_other)) {
								onTpOthers(p, target, args[0]);
							} else {
								if (!WarpListConfig.getConfig().isSet("Coordinated." + args[0] + ".World")) {
									if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
										for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.No-Warp.Messages")) {
											ConfigEventUtils.ExecuteEvent(p, msg, "", "", false);
										}
									}

									return true;
								}

								if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Other-Sender-Delay.Enable")) {
									for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.Tp.Other-Sender-Delay.Messages")) {
										ConfigEventUtils.ExecuteEvent(p, msg.replace("%warp%", ConfigEventUtils.noAction(args[0])).replace("%target%", target.getName()).replace("%second%", String.valueOf(WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Other.Delay-Seconds"))), "", "", false);
									}
								}

								if (Main.player_spawnwarpdelay.containsKey(target.getUniqueId())) {
									Tasks.cancel(Main.player_spawnwarpdelay.get(target.getUniqueId()));
									Main.player_spawnwarpdelay.remove(target.getUniqueId());
								}
								
								Main.inspawnd.remove(target);
								Main.inwarpd.remove(target);
								
								Task task = Tasks.later(target, new TaskOnTpOthersWarp(p, target, args[0]), WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Other.Delay-Seconds") * 20);
								
								Main.player_spawnwarpdelay.put(target.getUniqueId(), task.getTaskId());
								Main.inwarpd.add(target);
							}
						} else {
							if (!WarpListConfig.getConfig().isSet("Coordinated." + args[0] + ".World")) {
								if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
									for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.No-Warp.Messages")) {
										ConfigEventUtils.ExecuteEvent(p, msg, "", "", false);
									}
								}

								return true;
							}

							if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Other-Sender-Delay.Enable")) {
								for (String msg: ConfigMMsg.getConfig(p).getStringList("Warp.Tp.Other-Sender-Delay.Messages")) {
									ConfigEventUtils.ExecuteEvent(p, msg.replace("%warp%", ConfigEventUtils.noAction(args[0])).replace("%target%", target.getName()).replace("%second%", String.valueOf(WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Other.Delay-Seconds"))), "", "", false);
								}
							}

							if (Main.player_spawnwarpdelay.containsKey(target.getUniqueId())) {
								Tasks.cancel(Main.player_spawnwarpdelay.get(target.getUniqueId()));
								Main.player_spawnwarpdelay.remove(target.getUniqueId());
							}
							
							Main.inspawnd.remove(target);
							Main.inwarpd.remove(target);
							
							Task task = Tasks.later(target, new TaskOnTpOthersWarp(p, target, args[0]), WarpSetWarpCommandConfig.getConfig().getInt("Warp.Delay.Other.Delay-Seconds") * 20);
							
							Main.player_spawnwarpdelay.put(target.getUniqueId(), task.getTaskId());
							Main.inwarpd.add(target);
						}
					} else {
						onTpOthers(p, target, args[0]);
					}

				} else {
					String Permission = String.valueOf("hawn.warp." + args[0]);
					MessageUtils.MessageNoPermission(p, Permission);
				}
			} else {
				MessageUtils.MessageNoPermission(p, perm_tp_other);
			}

		} else {
			p.sendMessage("§c/warp <warp>");
		}

		return false;
	}

	public static void onTp(Player sender, String tp) {
		try {
			World w = Bukkit.getServer().getWorld(WarpListConfig.getConfig().getString("Coordinated." + tp + ".World"));
			double x = WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".X");
			double y = WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Y");
			double z = WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Z");
			float yaw = (float) WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Yaw");
			float pitch = (float) WarpListConfig.getConfig().getDouble("Coordinated." + tp + ".Pitch");

			org.bukkit.Location to = fr.dianox.hawn.ApiImpl.teleporting(sender, fr.dianox.hawn.api.event.HawnTeleportEvent.Type.WARP, tp, new org.bukkit.Location(w, x, y, z, yaw, pitch));
			// Another plugin keeps the player where they are
			if (to == null) return;
			Tasks.teleportAsync(sender, to);

			if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Self.Enable")) {
				for (String msg: ConfigMMsg.getConfig(sender).getStringList("Warp.Tp.Self.Messages")) {
					ConfigEventUtils.ExecuteEvent(sender, msg.replace("%warp%", tp), "", "", false);
				}
			}

		} catch(Exception e) {
			if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
				for (String msg: ConfigMMsg.getConfig(sender).getStringList("Warp.No-Warp.Messages")) {
					ConfigEventUtils.ExecuteEvent(sender, msg.replace("%warp%", tp), "", "", false);
				}
			}
		}
	}

	private void onTpOthers(Player sender, Player other, String tp) {
		try {
			World w = Bukkit.getServer().getWorld(WarpListConfig.getConfig().getString("Coordinated." + tp + ".World"));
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
				for (String msg: ConfigMMsg.getConfig(sender).getStringList("Warp.Tp.Other-Sender.Messages")) {
					ConfigEventUtils.ExecuteEvent(sender, msg.replace("%warp%", tp).replace("%target%", other.getName()), "", "", false);
				}
			}

			if (ConfigMMsg.getConfig().getBoolean("Warp.Tp.Other.Enable")) {
				for (String msg: ConfigMMsg.getConfig(other).getStringList("Warp.Tp.Other.Messages")) {
					ConfigEventUtils.ExecuteEvent(other, msg.replace("%warp%", tp).replace("%target%", other.getName()), "", "", false);
				}
			}

		} catch(Exception e) {
			if (ConfigMMsg.getConfig().getBoolean("Warp.No-Warp.Enable")) {
				for (String msg: ConfigMMsg.getConfig(sender).getStringList("Warp.No-Warp.Messages")) {
					ConfigEventUtils.ExecuteEvent(sender, msg, "", "", false);
				}
			}
		}
	}

}