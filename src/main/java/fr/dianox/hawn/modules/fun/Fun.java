package fr.dianox.hawn.modules.fun;

import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMMsg;
import org.bukkit.entity.Player;

/**
 * The messages of Messages.yml for the lobby fun of 1.7.1, in the language of the player.
 */
final class Fun {

	private Fun() {}

	/**
	 * key.Enable and key.Messages, with "%name%", "value" pairs; each line can be an action ([title[...]]:, [sound]:...).
	 */
	static void say(Player p, String key, String... replacements) {
		if (!ConfigMMsg.getConfig().getBoolean(key + ".Enable", true)) {
			return;
		}
		for (String line : ConfigMMsg.getConfig(p).getStringList(key + ".Messages")) {
			for (int i = 0; i + 1 < replacements.length; i += 2) {
				line = line.replace(replacements[i], replacements[i + 1]);
			}
			ConfigEventUtils.ExecuteEvent(p, line, "", "", false);
		}
	}
}
