package fr.dianox.hawn.modules.ranks;

import fr.dianox.hawn.utility.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /glow (since 1.7.1). The game draws the glow in the colour of the team of the player, which is also the colour of their
 * name: with the ranks of Hawn, their team takes the colour of the glow; without ranks, Hawn gives them a team of their own;
 * with TAB or NametagEdit, the glow has the colour of the team these plugins give.
 */
public final class Glow implements Listener {

	// The players who glow -> their colour ("" for none: the colour of their team, white without)
	private static final Map<UUID, String> colours = new ConcurrentHashMap<>();
	// The players in a team of Glow (no ranks of Hawn) -> the team
	private static final Map<UUID, String> ownTeams = new ConcurrentHashMap<>();

	/**
	 * A colour of the list typed in any case ("gold", "Dark_Red"), or null.
	 */
	public static String colour(String typed) {
		String c = typed.toUpperCase(Locale.ROOT).replace('-', '_');
		return Ranks.COLOURS.contains(c) ? c : null;
	}

	public static boolean glowing(Player p) {
		return colours.containsKey(p.getUniqueId());
	}

	/**
	 * The colour asked for, null for none.
	 */
	public static String colourOf(Player p) {
		String c = colours.get(p.getUniqueId());
		return c == null || c.isEmpty() ? null : c;
	}

	/**
	 * @return false when the colour can't be shown: TAB or NametagEdit give the teams
	 */
	public static boolean on(Player p, String colour) {
		colours.put(p.getUniqueId(), colour == null ? "" : colour);
		p.setGlowing(true);
		teams(p);
		return colour == null || Ranks.tablist() || Ranks.tabPlugin() == null;
	}

	public static void off(Player p) {
		colours.remove(p.getUniqueId());
		p.setGlowing(false);
		teams(p);
	}

	private static void teams(Player p) {
		if (Ranks.tablist()) {
			// The ranks of Hawn give the team: the one of the player now has the colour of the glow
			removeOwn(p);
			Ranks.refresh(p, false);
			return;
		}
		String colour = colourOf(p);
		if (colour == null || Ranks.tabPlugin() != null || !RankTeams.init()) {
			removeOwn(p);
			return;
		}

		UUID id = p.getUniqueId();
		String team = "hwg" + id.toString().replace("-", "").substring(0, 13);
		boolean had = ownTeams.put(id, team) != null;
		RankTeams.Look look = new RankTeams.Look("", "", colour);
		for (Player viewer : Bukkit.getOnlinePlayers()) {
			if (had) {
				RankTeams.send(viewer, team, RankTeams.UPDATE, Collections.<String>emptyList(), look);
			} else {
				RankTeams.send(viewer, team, RankTeams.CREATE, Collections.singletonList(p.getName()), look);
			}
		}
	}

	private static void removeOwn(Player p) {
		String team = ownTeams.remove(p.getUniqueId());
		if (team != null && RankTeams.init()) {
			for (Player viewer : Bukkit.getOnlinePlayers()) {
				RankTeams.send(viewer, team, RankTeams.REMOVE, Collections.<String>emptyList(), null);
			}
		}
	}

	/* ------------------------------------------------------------------ events */

	@EventHandler(priority = EventPriority.MONITOR)
	public void onJoin(PlayerJoinEvent e) {
		Player viewer = e.getPlayer();
		if (ownTeams.isEmpty() || !RankTeams.init()) {
			return;
		}
		for (Map.Entry<UUID, String> team : ownTeams.entrySet()) {
			Player p = Bukkit.getPlayer(team.getKey());
			String colour = colours.get(team.getKey());
			if (p != null && colour != null && !colour.isEmpty()) {
				RankTeams.send(viewer, team.getValue(), RankTeams.CREATE, Collections.singletonList(p.getName()),
						new RankTeams.Look("", "", colour));
			}
		}
	}

	// The game gives a new body: it glows again
	@EventHandler
	public void onRespawn(PlayerRespawnEvent e) {
		Player p = e.getPlayer();
		if (glowing(p)) {
			Tasks.next(p, () -> {
				if (p.isOnline() && glowing(p)) p.setGlowing(true);
			});
		}
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		Player p = e.getPlayer();
		if (colours.remove(p.getUniqueId()) != null) {
			p.setGlowing(false);
		}
		removeOwn(p);
	}
}
