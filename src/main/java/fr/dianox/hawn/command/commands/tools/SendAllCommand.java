package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.StaffToolsConfig;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * /sendall &lt;server&gt; (since 1.8.0): sends every player of this lobby to another server of BungeeCord or Velocity, a few
 * at a time.
 */
public class SendAllCommand extends StaffToolCommand {

	public static final String BYPASS = "hawn.command.sendall.bypass";

	public SendAllCommand(String name) {
		super(name, "SendAll", "hawn.command.sendall", "/sendall <server>", "Sends every player to another server", false);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		return args.length == 1 ? Tab.of(args, Main.getInstance().getBungApi().servers) : Tab.none();
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length != 1) {
			usage(sender);
			return;
		}

		// The servers the proxy told; nothing known (no answer yet): tried as it is typed
		List<String> servers = Main.getInstance().getBungApi().servers;
		String server = servers.isEmpty() ? args[0] : null;
		for (String s : servers) {
			if (s.equalsIgnoreCase(args[0])) server = s;
		}
		if (server == null) {
			say(sender, "Staff-Tools.SendAll.Unknown", "%server%", args[0], "%servers%", String.join(", ", servers));
			return;
		}

		Deque<Player> waiting = new ArrayDeque<>();
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (p != sender && !p.hasPermission(BYPASS)) waiting.add(p);
		}
		// Last: a message for the proxy needs a player
		if (sender instanceof Player && !sender.hasPermission(BYPASS)) waiting.add((Player) sender);
		if (waiting.isEmpty()) {
			say(sender, "Staff-Tools.Nobody");
			return;
		}
		say(sender, "Staff-Tools.SendAll.Done", "%count%", String.valueOf(waiting.size()), "%server%", server);

		int perSecond = StaffToolsConfig.getConfig().getInt("SendAll.Per-Second", 20);
		boolean tell = StaffToolsConfig.getConfig().getBoolean("SendAll.Tell-The-Players");
		// Four times a second
		int each = perSecond <= 0 ? waiting.size() : Math.max(1, (perSecond + 3) / 4);
		String to = server;
		Task[] task = new Task[1];
		task[0] = Tasks.timer(() -> {
			for (int i = 0; i < each && !waiting.isEmpty(); i++) {
				Player p = waiting.poll();
				if (!p.isOnline()) continue;
				if (tell) MessageUtils.say(p, "Staff-Tools.SendAll.Told", "%server%", to);
				Main.getInstance().getBungApi().ConnectOthers(to, p);
			}
			if (waiting.isEmpty()) Tasks.cancel(task[0]);
		}, 1L, 5L);
	}
}
