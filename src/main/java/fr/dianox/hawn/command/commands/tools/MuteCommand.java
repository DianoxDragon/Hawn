package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.moderation.Durations;
import fr.dianox.hawn.modules.moderation.Moderation;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /mute &lt;player&gt; [duration] [reason] (since 1.8.0): the player no longer talks in the chat, until the end of the
 * duration or /unmute.
 */
public class MuteCommand extends ModerationCommand {

	public MuteCommand(String name) {
		super(name, "Mute", "hawn.command.mute", "/mute <player> [duration] [reason]", "Mute a player");
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (args.length == 1) return Tab.players(sender, args);
		if (args.length == 2) return Tab.of(args, "10m", "30m", "1h", "1d", "7d", "permanent");
		return Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length == 0) {
			usage(sender);
			return;
		}

		long millis = 0;
		int reason = 1;
		if (args.length > 1) {
			long typed = Durations.parse(args[1]);
			if (typed > 0) {
				millis = typed;
				reason = 2;
			} else if (Durations.permanent(args[1])) {
				reason = 2;
			} else if (Character.isDigit(args[1].charAt(0))) {
				// "10min": not a reason, and not a mute without an end
				say(sender, "Moderation.Bad-Duration", "%duration%", args[1]);
				return;
			}
		}
		long time = millis;
		String why = text(args, reason);
		Moderation.find(sender, args[0], true, t -> Moderation.mute(sender, t, time, why));
	}
}
