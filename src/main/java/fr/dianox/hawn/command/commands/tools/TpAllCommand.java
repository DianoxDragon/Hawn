package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.staff.StaffTeleports;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * /tpall (since 1.8.0): brings every player of the server.
 */
public class TpAllCommand extends StaffToolCommand {

	public TpAllCommand(String name) {
		super(name, "TpAll", "hawn.command.tpall", "/tpall", "Brings every player to you", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length != 0) {
			usage(sender);
			return;
		}
		List<Player> all = new ArrayList<>(Bukkit.getOnlinePlayers());
		all.remove(sender);
		if (all.isEmpty()) {
			say(sender, "Staff-Tools.Nobody");
			return;
		}
		for (Player p : all) StaffTeleports.toPlayer(sender, p, (Player) sender, null);
		say(sender, "Staff-Tools.Tp.All", "%count%", String.valueOf(all.size()));
	}
}
