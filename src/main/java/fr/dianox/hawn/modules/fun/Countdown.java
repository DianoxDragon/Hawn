package fr.dianox.hawn.modules.fun;

import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.commands.LobbyFunCommandConfig;
import org.bukkit.Bukkit;
import org.bukkit.Location;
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
 * /counter and the action [counter] (since 1.7.1): a countdown for each player, one line of Counter.Tick a second
 * (a title and a sound by default), then Counter.Go. A new countdown replaces the one a player had.
 */
public final class Countdown implements Listener {

	public static final int MAX_SECONDS = 3600;

	private static final Map<UUID, Task> running = new ConcurrentHashMap<>();

	public static int defaultRadius() {
		return Math.max(1, LobbyFunCommandConfig.getConfig().getInt("Counter.Radius", 30));
	}

	public static void start(Player p, int seconds) {
		stop(p);
		int[] left = {Math.max(1, Math.min(MAX_SECONDS, seconds))};
		UUID id = p.getUniqueId();
		Task task = Tasks.timer(p, () -> {
			if (!p.isOnline()) {
				stop(p);
				return;
			}
			if (left[0] <= 0) {
				stop(p);
				Fun.say(p, "Counter.Go");
				return;
			}
			Fun.say(p, "Counter.Tick", "%seconds%", String.valueOf(left[0]));
			left[0]--;
		}, 1L, 20L);
		running.put(id, task);
	}

	/**
	 * @return true when the player had a countdown
	 */
	public static boolean stop(Player p) {
		Task task = running.remove(p.getUniqueId());
		if (task != null) {
			Tasks.cancel(task);
			return true;
		}
		return false;
	}

	/**
	 * The players in the world of the location, at radius blocks or less.
	 */
	public static List<Player> near(Location at, int radius) {
		List<Player> list = new ArrayList<>();
		double max = (double) radius * radius;
		for (Player p : Bukkit.getOnlinePlayers()) {
			Location l = p.getLocation();
			if (l.getWorld() != null && l.getWorld().equals(at.getWorld()) && l.distanceSquared(at) <= max) {
				list.add(p);
			}
		}
		return list;
	}

	/**
	 * [counter]: &lt;seconds&gt; for the player, [counter]: &lt;seconds&gt; &lt;radius&gt; for the players around them.
	 */
	public static void action(Player p, String args) {
		String[] parts = args.trim().split("\\s+");
		int seconds = (int) Launch.number(parts[0], 5);
		if (parts.length > 1) {
			int radius = Math.max(1, (int) Launch.number(parts[1], defaultRadius()));
			for (Player near : near(p.getLocation(), radius)) {
				start(near, seconds);
			}
		} else {
			start(p, seconds);
		}
	}

	public static void stopAll() {
		for (Task task : running.values()) {
			Tasks.cancel(task);
		}
		running.clear();
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		stop(e.getPlayer());
	}
}
