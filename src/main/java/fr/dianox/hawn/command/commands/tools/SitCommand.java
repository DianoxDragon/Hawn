package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.fun.Seats;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /sit (since 1.7.1): sits where the player stands, or stands them up. Sitting on stairs and slabs with a right click is
 * in Lobby-Fun.yml, Sit.Stairs-And-Slabs.
 */
public class SitCommand extends ToolCommand {

	public SitCommand(String name) {
		super(name, "Sit", "hawn.command.sit", "/sit", "Sit down where you stand", true, LobbyFunCommandConfig::getConfig);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		Player p = (Player) sender;
		Tasks.sync(p, () -> {
			if (Seats.sitting(p)) {
				Seats.standUp(p);
			} else if (!Seats.sitHere(p)) {
				say(p, "Sit.Cannot");
			}
		});
	}
}
