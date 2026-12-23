package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.moderation.Moderation;
import fr.dianox.hawn.utility.MessageUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

/**
 * /warnings [player] [page] (since 1.8.0): the warnings of the player, or their own. /warnings &lt;player&gt; history shows
 * the mutes and the kicks too, remove &lt;number&gt; and clear take warnings back.
 */
public class WarningsCommand extends ModerationCommand {

	private static final String OTHER = "hawn.command.warnings.other";
	private static final String REMOVE = "hawn.command.warnings.remove";

	public WarningsCommand(String name) {
		super(name, "Warnings", "hawn.command.warnings", "/warnings [player] [page | history [page] | remove <number> | clear]", "The warnings of a player");
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (!sender.hasPermission(OTHER)) return Tab.none();
		if (args.length == 1) return Tab.players(sender, args);
		if (args.length == 2) {
			return sender.hasPermission(REMOVE) ? Tab.of(args, "history", "remove", "clear") : Tab.of(args, "history");
		}
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length == 0 && !(sender instanceof Player)) {
			usage(sender);
			return;
		}

		String name = args.length == 0 ? sender.getName() : args[0];
		if (!allowed(sender, name.equalsIgnoreCase(sender.getName()) ? null : OTHER)) return;

		String what = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "1";
		switch (what) {
			case "history": {
				Integer page = args.length > 2 ? number(args[2]) : Integer.valueOf(1);
				if (page == null) {
					usage(sender);
				} else if (allowed(sender, OTHER)) {
					Moderation.find(sender, name, false, t -> Moderation.show(sender, t, true, page));
				}
				return;
			}
			case "remove": {
				Integer n = args.length > 2 ? number(args[2]) : null;
				if (n == null || n < 1) {
					usage(sender);
				} else if (allowed(sender, REMOVE)) {
					Moderation.find(sender, name, false, t -> Moderation.remove(sender, t, n));
				}
				return;
			}
			case "clear":
				if (allowed(sender, REMOVE)) {
					Moderation.find(sender, name, false, t -> Moderation.remove(sender, t, 0));
				}
				return;
			default: {
				Integer page = number(what);
				if (page == null) {
					usage(sender);
				} else {
					Moderation.find(sender, name, false, t -> Moderation.show(sender, t, false, page));
				}
			}
		}
	}

	private static boolean allowed(CommandSender sender, String permission) {
		if (permission == null || !(sender instanceof Player) || sender.hasPermission(permission)) {
			return true;
		}
		MessageUtils.MessageNoPermission((Player) sender, permission);
		return false;
	}
}
