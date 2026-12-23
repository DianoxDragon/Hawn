package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.staff.StaffTeleports;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /tphere &lt;player&gt; (since 1.8.0): brings a player.
 */
public class TpHereCommand extends StaffToolCommand {

	public TpHereCommand(String name) {
		super(name, "TpHere", "hawn.command.tphere", "/tphere <player>", "Brings a player to you", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.players(sender, args) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length != 1) {
			usage(sender);
			return;
		}
		Player who = StaffTeleports.target(sender, args[0]);
		if (who == null || who == sender) {
			say(sender, "Error.No-Players");
			return;
		}
		StaffTeleports.toPlayer(sender, who, (Player) sender, () -> say(sender, "Staff-Tools.Tp.Here", "%who%", who.getName()));
	}
}
