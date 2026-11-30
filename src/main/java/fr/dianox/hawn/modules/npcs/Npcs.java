package fr.dianox.hawn.modules.npcs;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.hook.HooksManager;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.Debug;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.PlaceHolders;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The NPCs of NPCs/ (since 1.7). Every 2 ticks, on the thread of each player: the NPCs near them are sent (packets, no
 * entity on the server), the others removed, their heads turned to the player and their names updated with the
 * placeholders and the language of that player. A click on an NPC runs its actions. Needs the plugin PacketEvents.
 */
public final class Npcs {

	private Npcs() {}

	private static final long CHECK_TICKS = 2L;
	// Far from the ids of the server and of the holograms (2 000 000 000 and below)
	private static final int FIRST_ID = 1_900_000_000;

	private static volatile Map<String, Npc> npcs = Collections.emptyMap();
	// By entity id, for the clicks
	private static volatile Map<Integer, Npc> byEntity = Collections.emptyMap();
	private static final Map<String, Integer> ids = new ConcurrentHashMap<>();
	private static int nextId = FIRST_ID;

	private static final Map<UUID, Map<String, View>> views = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> lastClick = new ConcurrentHashMap<>();
	private static Task task;
	private static Object listener;
	private static boolean warned;

	private static final class View {
		List<String> texts;
		int nameEntities;
		long next;
		float yaw, pitch;
	}

	public static boolean available() {
		return Bukkit.getPluginManager().isPluginEnabled("packetevents");
	}

	public static Map<String, Npc> all() {
		return npcs;
	}

	public static synchronized void load() {
		hideAll();
		Map<String, Npc> loaded = new LinkedHashMap<>();
		File[] files = Npc.folder().listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
		if (files != null) {
			Arrays.sort(files);
			for (File f : files) {
				try {
					Npc n = Npc.load(f);
					register(n);
					loaded.put(n.name, n);
				} catch (Exception e) {
					Debug.hidden("NPCs/" + f.getName(), e);
				}
			}
		}
		npcs = loaded;
		index();

		if (!loaded.isEmpty() && !available() && !warned) {
			warned = true;
			Main.getInstance().getLogger().warning("NPCs: " + loaded.size() + " NPC(s) in NPCs/, but they need the plugin PacketEvents (https://modrinth.com/plugin/packetevents)");
		}
		if (available()) {
			start();
		}
	}

	private static void start() {
		if (task == null) {
			task = Tasks.timer(() -> Tasks.forEachPlayer(Npcs::update), 20L, CHECK_TICKS);
		}
		if (listener == null) {
			listener = NpcClicks.register();
		}
	}

	public static void stop() {
		Tasks.cancel(task);
		task = null;
		if (listener != null) {
			NpcClicks.unregister(listener);
			listener = null;
		}
		hideAll();
	}

	// The entity id and the profile name of an NPC, kept between two reloads
	private static void register(Npc n) {
		n.entityId = ids.computeIfAbsent(n.name, k -> {
			int id = nextId;
			nextId -= 8;
			return id;
		});
		n.profileName = "npc" + Integer.toString(FIRST_ID - n.entityId, 36);
	}

	private static void index() {
		Map<Integer, Npc> map = new ConcurrentHashMap<>();
		for (Npc n : npcs.values()) map.put(n.entityId, n);
		byEntity = map;
	}

	static void put(Npc n) {
		refresh(n.name);
		register(n);
		Map<String, Npc> copy = new LinkedHashMap<>(npcs);
		copy.put(n.name, n);
		npcs = copy;
		index();
		if (available()) start();
	}

	static void remove(String name) {
		refresh(name);
		Map<String, Npc> copy = new LinkedHashMap<>(npcs);
		copy.remove(name);
		npcs = copy;
		index();
	}

	/* ------------------------------------------------------------------ what a player sees */

	private static void update(Player p) {
		if (!p.isOnline()) return;
		Map<String, View> seen = views.computeIfAbsent(p.getUniqueId(), u -> new ConcurrentHashMap<>());
		long now = System.currentTimeMillis() / 50L;
		Location at = p.getLocation();

		for (Npc n : npcs.values()) {
			View v = seen.get(n.name);
			double d2 = square(at.getX() - n.x) + square(at.getY() - n.y) + square(at.getZ() - n.z);
			boolean near = n.enabled && at.getWorld() != null && at.getWorld().getName().equals(n.world)
					&& d2 <= (double) n.viewDistance * n.viewDistance
					&& (n.permission.isEmpty() || p.hasPermission(n.permission));
			try {
				if (near && v == null) {
					v = new View();
					v.texts = texts(p, n);
					NpcPackets.spawn(p, n);
					v.nameEntities = NpcPackets.spawnName(p, n, v.texts);
					v.yaw = n.yaw;
					v.pitch = n.pitch;
					v.next = now + n.refresh;
					seen.put(n.name, v);
					Tasks.later(p, () -> {
						if (p.isOnline()) NpcPackets.unlist(p, n);
					}, 40L);
				} else if (!near && v != null) {
					NpcPackets.destroy(p, n, v.nameEntities);
					seen.remove(n.name);
				} else if (near) {
					turn(p, n, v, d2);
					if (n.refresh > 0 && now >= v.next) {
						List<String> texts = texts(p, n);
						if (!texts.equals(v.texts) && texts.size() == v.texts.size()) {
							NpcPackets.updateName(p, n, texts);
							v.texts = texts;
						}
						v.next = now + n.refresh;
					}
				}
			} catch (Throwable e) {
				Debug.hidden("NPC " + n.name, e);
			}
		}
	}

	// The head to the player when they are near, back to its own direction when they leave
	private static void turn(Player p, Npc n, View v, double d2) {
		float yaw = n.yaw, pitch = n.pitch;
		if (n.look && d2 <= (double) n.lookDistance * n.lookDistance) {
			Location eye = p.getEyeLocation();
			double dx = eye.getX() - n.x, dy = eye.getY() - (n.y + 1.62), dz = eye.getZ() - n.z;
			yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		}
		if (Math.abs(yaw - v.yaw) > 1.5f || Math.abs(pitch - v.pitch) > 1.5f) {
			NpcPackets.look(p, n, yaw, pitch);
			v.yaw = yaw;
			v.pitch = pitch;
		}
	}

	private static double square(double d) {
		return d * d;
	}

	private static List<String> texts(Player p, Npc n) {
		List<String> out = new ArrayList<>();
		for (String line : n.lines) {
			String s = PlaceHolders.ReplaceMainplaceholderP(line, p);
			if (HooksManager.papi()) s = PlaceholderAPI.setPlaceholders(p, s);
			out.add(MessageUtils.colourTheStuff(s));
		}
		return out;
	}

	/**
	 * After a change of an NPC: sent again to the players who see it.
	 */
	static void refresh(String name) {
		Npc n = npcs.get(name);
		for (Map.Entry<UUID, Map<String, View>> e : views.entrySet()) {
			View v = e.getValue().remove(name);
			Player p = Bukkit.getPlayer(e.getKey());
			if (v != null && p != null && n != null && available()) {
				try {
					NpcPackets.destroy(p, n, v.nameEntities);
				} catch (Throwable ignored) {}
			}
		}
	}

	private static void hideAll() {
		if (!available()) {
			views.clear();
			return;
		}
		Map<String, Npc> old = npcs;
		for (Map.Entry<UUID, Map<String, View>> e : views.entrySet()) {
			Player p = Bukkit.getPlayer(e.getKey());
			if (p == null) continue;
			for (Map.Entry<String, View> seen : e.getValue().entrySet()) {
				Npc n = old.get(seen.getKey());
				if (n != null) {
					try {
						NpcPackets.destroy(p, n, seen.getValue().nameEntities);
					} catch (Throwable ignored) {}
				}
			}
		}
		views.clear();
	}

	/* ------------------------------------------------------------------ the clicks (from the thread of PacketEvents) */

	static void click(Player p, int entityId, boolean left) {
		Npc n = byEntity.get(entityId);
		if (n == null || p == null) return;
		long now = System.currentTimeMillis();
		Long last = lastClick.get(p.getUniqueId());
		// A right click sends two packets (both hands), a click held repeats them
		if (last != null && now - last < 400) return;
		lastClick.put(p.getUniqueId(), now);
		List<String> actions = left ? n.leftActions : n.rightActions;
		if (actions.isEmpty()) return;
		Tasks.sync(p, () -> {
			if (!p.isOnline()) return;
			for (String action : actions) {
				ConfigEventUtils.ExecuteEvent(p, action, "none", "NPC", false);
			}
		});
	}

	/* ------------------------------------------------------------------ the skins */

	private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"([0-9a-fA-F]{32})\"");
	private static final Pattern VALUE = Pattern.compile("\"value\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern SIGNATURE = Pattern.compile("\"signature\"\\s*:\\s*\"([^\"]+)\"");

	/**
	 * The skin of a Minecraft account, read from the servers of Mojang outside the main thread. done gets {value,
	 * signature}, or null when the account doesn't exist or Mojang doesn't answer (on the thread of the server).
	 */
	static void fetchSkin(String player, Consumer<String[]> done) {
		Tasks.async(() -> {
			String[] skin = null;
			try {
				String profile = get("https://api.mojang.com/users/profiles/minecraft/" + player);
				Matcher id = profile == null ? null : ID.matcher(profile);
				if (id != null && id.find()) {
					String session = get("https://sessionserver.mojang.com/session/minecraft/profile/" + id.group(1) + "?unsigned=false");
					Matcher value = session == null ? null : VALUE.matcher(session);
					Matcher signature = session == null ? null : SIGNATURE.matcher(session);
					if (value != null && value.find()) {
						skin = new String[] {value.group(1), signature.find() ? signature.group(1) : ""};
					}
				}
			} catch (Exception e) {
				Debug.hidden("NPC skin of " + player, e);
			}
			String[] result = skin;
			Tasks.sync(() -> done.accept(result));
		});
	}

	private static String get(String address) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
		c.setConnectTimeout(5000);
		c.setReadTimeout(5000);
		c.setRequestProperty("User-Agent", "Hawn");
		if (c.getResponseCode() != 200) return null;
		try (InputStream in = c.getInputStream(); Scanner s = new Scanner(in, StandardCharsets.UTF_8.name())) {
			return s.useDelimiter("\\A").hasNext() ? s.next() : "";
		}
	}

	/* ------------------------------------------------------------------ events */

	/**
	 * The client forgets the entities at a respawn or a change of world, and at the join: they are sent again.
	 */
	public static final class Events implements Listener {

		@EventHandler(priority = EventPriority.MONITOR)
		public void onJoin(PlayerJoinEvent e) {
			views.remove(e.getPlayer().getUniqueId());
		}

		@EventHandler(priority = EventPriority.MONITOR)
		public void onQuit(PlayerQuitEvent e) {
			views.remove(e.getPlayer().getUniqueId());
			lastClick.remove(e.getPlayer().getUniqueId());
		}

		@EventHandler(priority = EventPriority.MONITOR)
		public void onWorld(PlayerChangedWorldEvent e) {
			views.remove(e.getPlayer().getUniqueId());
		}

		@EventHandler(priority = EventPriority.MONITOR)
		public void onRespawn(PlayerRespawnEvent e) {
			views.remove(e.getPlayer().getUniqueId());
		}
	}
}
