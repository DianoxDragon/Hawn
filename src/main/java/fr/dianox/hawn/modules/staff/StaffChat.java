package fr.dianox.hawn.modules.staff;

import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.config.configs.StaffToolsConfig;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /staffchat, the chat of the staff, and /helpop, a message of a player to the staff (since 1.8.0). With MySQL, both reach
 * the staff of the other lobbies ({@link StaffNetwork}).
 */
public final class StaffChat implements Listener {

	public static final String PERMISSION = "hawn.command.staffchat";
	public static final String RECEIVE = "hawn.helpop.receive";

	// Everything they write goes to the staff chat
	private static final Set<UUID> talking = ConcurrentHashMap.newKeySet();
	private static final Map<UUID, Long> lastHelp = new ConcurrentHashMap<>();

	private static YamlConfiguration cfg() {
		return StaffToolsConfig.getConfig();
	}

	private static boolean on(String section) {
		return cfg().getBoolean(section + ".Enable") && !cfg().getBoolean(section + ".DISABLE_THE_COMMAND_COMPLETELY");
	}

	private static String name(CommandSender sender) {
		return sender instanceof Player ? sender.getName() : "Console";
	}

	/**
	 * /staffchat without a message.
	 */
	public static void toggle(Player p) {
		boolean now = talking.add(p.getUniqueId());
		if (!now) talking.remove(p.getUniqueId());
		MessageUtils.say(p, now ? "Staff-Tools.StaffChat.On" : "Staff-Tools.StaffChat.Off");
	}

	/**
	 * What a player writes in the chat, on its thread.
	 * @return true when it went to the staff chat
	 */
	public static boolean capture(Player p, String text) {
		if (!talking.contains(p.getUniqueId())) return false;
		if (!on("StaffChat") || !p.hasPermission(PERMISSION)) {
			talking.remove(p.getUniqueId());
			return false;
		}
		talk(p, text);
		return true;
	}

	public static void talk(CommandSender from, String text) {
		show("StaffChat", name(from), "", text);
		StaffNetwork.send("StaffChat", name(from), text);
	}

	/**
	 * @return the seconds to wait before the next /helpop, 0 when the message is sent
	 */
	public static long help(Player p, String text) {
		long now = System.currentTimeMillis();
		Long last = lastHelp.get(p.getUniqueId());
		long wait = last == null ? 0 : last + cfg().getLong("HelpOp.Delay-Seconds", 30) * 1000L - now;
		if (wait > 0) return (wait + 999) / 1000;
		lastHelp.put(p.getUniqueId(), now);

		// Not the colours nor the tricks of a player in the chat of the staff
		String plain = ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', text));
		boolean read = show("HelpOp", p.getName(), "", plain);
		StaffNetwork.send("HelpOp", p.getName(), plain);
		// With MySQL, somebody may read it on another lobby
		MessageUtils.say(p, read || StaffNetwork.on() ? "Staff-Tools.HelpOp.Sent" : "Staff-Tools.HelpOp.Nobody");
		return 0;
	}

	/**
	 * A line for the staff of this server and its console.
	 * @param server where it was written, empty for this server
	 * @return true when a player has read it
	 */
	static boolean show(String type, String from, String server, String text) {
		boolean help = type.equals("HelpOp");
		if (!on(type)) return false;
		// "%player_ip%" typed by a player stays a text: it is not read for the staff
		String message = text.indexOf('%') == text.lastIndexOf('%') ? text : text.replace("%", "%\u00A7f");
		String at = server.isEmpty() ? "" : " &8(&7" + server + "&8)";
		String[] values = {"%name%", from, "%at%", at, "%message%", message};
		boolean read = false;
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (!p.hasPermission(help ? RECEIVE : PERMISSION)) continue;
			MessageUtils.say(p, "Staff-Tools." + type + ".Format", values);
			if (help) sound(p);
			read = true;
		}
		MessageUtils.say(Bukkit.getConsoleSender(), "Staff-Tools." + type + ".Format", values);
		return read;
	}

	private static void sound(Player p) {
		String name = cfg().getString("HelpOp.Sound", "").trim();
		if (name.isEmpty()) return;
		XSound.of(name).ifPresent(s -> s.play(p, 1F, 1F));
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		talking.remove(e.getPlayer().getUniqueId());
		// The delay stays: leaving and coming back is not a way around it
		lastHelp.values().removeIf(at -> System.currentTimeMillis() - at > 3600_000L);
	}
}
