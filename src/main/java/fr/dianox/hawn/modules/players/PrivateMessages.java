package fr.dianox.hawn.modules.players;

import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.modules.chat.ChatProcessor;
import fr.dianox.hawn.modules.moderation.Moderation;
import fr.dianox.hawn.modules.staff.StaffTeleports;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.OfflinePermissions;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.PlayerToolsConfig;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /msg, /reply and /ignore (since 1.8.1), between the players of this server. The messages follow the rules of the chat
 * (advertising, swear words, colours, emojis), and /mute blocks them (Mute.Blocked-Commands).
 */
public final class PrivateMessages implements Listener {

	private static final String TABLE = "player_ignore";
	private static final int MOST = 100;
	private static final UUID CONSOLE = new UUID(0, 0);

	// Who /reply answers to
	private static final Map<UUID, UUID> last = new ConcurrentHashMap<>();

	private static UUID id(CommandSender who) {
		return who instanceof Player ? ((Player) who).getUniqueId() : CONSOLE;
	}

	private static String name(CommandSender who) {
		return who instanceof Player ? who.getName() : "Console";
	}

	/* ------------------------------------------------------------------ /msg and /reply */

	public static void send(CommandSender from, String to, String text) {
		CommandSender target = to.equalsIgnoreCase("console") && Bukkit.getPlayerExact(to) == null ? Bukkit.getConsoleSender() : StaffTeleports.target(from, to);
		if (target == null) {
			MessageUtils.say(from, "Error.No-Players");
			return;
		}
		send(from, target, text);
	}

	public static void reply(CommandSender from, String text) {
		UUID to = last.get(id(from));
		// Who wrote first can be answered, even vanished: they showed themselves
		CommandSender target = to == null ? null : to.equals(CONSOLE) ? Bukkit.getConsoleSender() : Bukkit.getPlayer(to);
		if (target == null) {
			MessageUtils.say(from, "Player-Tools.Msg.Nobody");
			return;
		}
		send(from, target, text);
	}

	private static void send(CommandSender from, CommandSender to, String text) {
		if (id(from).equals(id(to))) {
			MessageUtils.say(from, "Player-Tools.Msg.Yourself");
			return;
		}
		String message = text;
		if (from instanceof Player) {
			Player p = (Player) from;
			if (to instanceof Player && ignores((Player) to, p)) {
				MessageUtils.say(from, "Player-Tools.Msg.Ignored", "%target%", name(to));
				return;
			}
			if (PlayerToolsConfig.getConfig().getBoolean("Msg.Chat-Rules")) {
				message = ChatProcessor.privateMessage(p, text);
				if (message == null) return;
			}
			// A "%player_ip%" typed by a player stays a text: it is not read for the one who receives it
			if (message.indexOf('%') != message.lastIndexOf('%')) message = message.replace("%", "%\u00A7f");
		}

		MessageUtils.say(from, "Player-Tools.Msg.To", "%target%", name(to), "%message%", message);
		MessageUtils.say(to, "Player-Tools.Msg.From", "%name%", name(from), "%message%", message);
		last.put(id(to), id(from));
		last.put(id(from), id(to));

		if (!(to instanceof Player)) return;
		Player receiver = (Player) to;
		String sound = PlayerToolsConfig.getConfig().getString("Msg.Sound", "").trim();
		if (!sound.isEmpty()) XSound.of(sound).ifPresent(s -> s.play(receiver, 0.7F, 1F));
		if (Afk.is(receiver)) MessageUtils.say(from, "Player-Tools.Msg.Is-Afk", "%target%", name(to));
	}

	/* ------------------------------------------------------------------ /ignore: "uuid:name;uuid:name" */

	private static String list(Player p) {
		return ConfigPlayerGet.getFile(p.getUniqueId().toString()).getString(TABLE + ".Players", "");
	}

	private static boolean ignores(Player who, Player from) {
		return PlayerToolsConfig.on("Ignore") && list(who).contains(from.getUniqueId().toString()) && !from.hasPermission("hawn.ignore.exempt");
	}

	/**
	 * The chat of a player, not shown to those who ignore them.
	 */
	public static boolean hidesChat(Player viewer, Player from) {
		return viewer != from && PlayerToolsConfig.getConfig().getBoolean("Ignore.Hide-Chat") && ignores(viewer, from);
	}

	public static List<String> ignored(Player p) {
		List<String> names = new ArrayList<>();
		for (String entry : list(p).split(";")) {
			int i = entry.indexOf(':');
			if (i > 0) names.add(entry.substring(i + 1));
		}
		return names;
	}

	public static void showList(Player p) {
		List<String> names = ignored(p);
		MessageUtils.say(p, names.isEmpty() ? "Player-Tools.Ignore.Nobody" : "Player-Tools.Ignore.List", "%count%", String.valueOf(names.size()), "%players%", String.join(", ", names));
	}

	/**
	 * /ignore &lt;player&gt;: ignored, or no longer.
	 */
	public static void toggle(Player p, String name) {
		// Someone of the list, by the name written there: they may have never come back
		StringBuilder rest = new StringBuilder();
		String found = null;
		for (String entry : list(p).split(";")) {
			int i = entry.indexOf(':');
			if (i <= 0) continue;
			if (found == null && entry.substring(i + 1).equalsIgnoreCase(name)) {
				found = entry.substring(i + 1);
				continue;
			}
			rest.append(rest.length() == 0 ? "" : ";").append(entry);
		}
		if (found != null) {
			save(p, rest.toString());
			MessageUtils.say(p, "Player-Tools.Ignore.Off", "%target%", found);
			return;
		}
		if (name.equalsIgnoreCase(p.getName())) {
			MessageUtils.say(p, "Player-Tools.Ignore.Refused", "%target%", p.getName());
			return;
		}
		if (ignored(p).size() >= MOST) {
			MessageUtils.say(p, "Player-Tools.Ignore.Full", "%count%", String.valueOf(MOST));
			return;
		}
		Moderation.find(p, name, false, t -> {
			Player online = Bukkit.getPlayer(t.id);
			boolean exempt = online != null ? online.hasPermission("hawn.ignore.exempt") : OfflinePermissions.load(t.id, "hawn.ignore.exempt");
			Tasks.sync(p, () -> {
				if (exempt) {
					MessageUtils.say(p, "Player-Tools.Ignore.Refused", "%target%", t.name);
					return;
				}
				// Under another name: the same player
				String now = list(p);
				if (!now.contains(t.id.toString())) save(p, (now.isEmpty() ? "" : now + ";") + t.id + ":" + t.name);
				MessageUtils.say(p, "Player-Tools.Ignore.On", "%target%", t.name);
			});
		});
	}

	private static void save(Player p, String players) {
		PlayerOptionSQLClass.saveRow(p, TABLE, "Players TEXT", "Players", players);
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		last.remove(e.getPlayer().getUniqueId());
	}
}
