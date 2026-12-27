package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.players.Afk;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /afk (since 1.8.1): away from the keyboard, or back.
 */
public class AfkCommand extends PlayerToolCommand {

	public AfkCommand(String name) {
		super(name, "Afk", "hawn.command.afk", "/afk", "Away from your keyboard, or back", true);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		Afk.toggle((Player) sender);
	}
}
