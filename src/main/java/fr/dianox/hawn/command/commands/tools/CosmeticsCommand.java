package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.cosmetics.Cosmetics;
import fr.dianox.hawn.utility.config.configs.CosmeticsConfig;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * /cosmetics [trails|hats|outfits|auras|arrivals|off] (since 1.8.0): the menu of the cosmetics, or everything taken off.
 */
public class CosmeticsCommand extends ToolCommand {

	public CosmeticsCommand(String name) {
		super(name, "Cosmetics.Command", "hawn.command.cosmetics", "/cosmetics [trails|hats|outfits|auras|arrivals|off]", "The cosmetics of the lobby", true, CosmeticsConfig::getConfig);
	}

	@Override
	boolean moduleOn() {
		return Cosmetics.enabled();
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.of(args, "trails", "hats", "outfits", "auras", "arrivals", "off") : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length > 1 || args.length == 1 && !Arrays.asList("trails", "hats", "outfits", "auras", "arrivals", "off").contains(args[0].toLowerCase(Locale.ROOT))) {
			usage(sender);
			return;
		}
		Cosmetics.action((Player) sender, args.length == 0 ? "" : args[0]);
	}
}
