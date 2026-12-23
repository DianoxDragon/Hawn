package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.modules.moderation.Moderation;
import fr.dianox.hawn.utility.config.configs.ModerationConfig;

/**
 * The commands of Moderation/Moderation.yml (since 1.8.0): off together with Moderation.Enable.
 */
abstract class ModerationCommand extends ToolCommand {

	ModerationCommand(String name, String section, String permission, String usage, String description) {
		super(name, section, permission, usage, description, false, ModerationConfig::getConfig);
	}

	@Override
	final boolean moduleOn() {
		return Moderation.enabled();
	}

	// The words from this one: the reason
	static String text(String[] args, int from) {
		StringBuilder out = new StringBuilder();
		for (int i = from; i < args.length; i++) {
			if (out.length() > 0) out.append(' ');
			out.append(args[i]);
		}
		return out.toString().trim();
	}
}
