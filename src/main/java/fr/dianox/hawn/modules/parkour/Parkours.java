package fr.dianox.hawn.modules.parkour;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.event.FunFeatures;
import fr.dianox.hawn.utility.ActionBar;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.Debug;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMMsg;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The parkours of Parkours/ (since 1.7). A player who walks on the start block of a parkour starts the clock, then
 * reaches its checkpoints in order and its end. Falling, flying, a teleport, a change of world or of gamemode, the
 * death or the quit end the run. The best time of each player is kept ({@link ParkourRecords}).
 */
public final class Parkours implements Listener {

	private static volatile Map<String, Parkour> parkours = Collections.emptyMap();
	private static final Map<UUID, Run> runs = new ConcurrentHashMap<>();
	private static NamespacedKey itemKey;

	private static final class Run {
		final Parkour parkour;
		final long start = System.currentTimeMillis();
		int checkpoint = -1;
		Location back;
		final ItemStack[] replaced = new ItemStack[2];
		Task timer;
		boolean teleporting;

		Run(Parkour parkour) {
			this.parkour = parkour;
		}

		long time() {
			return System.currentTimeMillis() - start;
		}
	}

	public static Map<String, Parkour> all() {
		return parkours;
	}

	private static NamespacedKey key() {
		if (itemKey == null) {
			itemKey = new NamespacedKey(Main.getInstance(), "parkour_item");
		}
		return itemKey;
	}

	public static synchronized void load() {
		stopAll();
		Map<String, Parkour> loaded = new LinkedHashMap<>();
		File[] files = Parkour.folder().listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
		if (files != null) {
			Arrays.sort(files);
			for (File f : files) {
				try {
					Parkour p = Parkour.load(f);
					loaded.put(p.name, p);
				} catch (Exception e) {
					Debug.hidden("Parkours/" + f.getName(), e);
				}
			}
		}
		parkours = loaded;
		ParkourRecords.load();
	}

	static void put(Parkour p) {
		Map<String, Parkour> copy = new LinkedHashMap<>(parkours);
		copy.put(p.name, p);
		parkours = copy;
	}

	static void remove(String name) {
		Map<String, Parkour> copy = new LinkedHashMap<>(parkours);
		copy.remove(name);
		parkours = copy;
		for (Map.Entry<UUID, Run> e : runs.entrySet()) {
			if (e.getValue().parkour.name.equals(name)) {
				Player p = org.bukkit.Bukkit.getPlayer(e.getKey());
				if (p != null) stop(p, null);
			}
		}
	}

	/**
	 * The player is in a parkour (the double jump is off for them).
	 */
	public static boolean running(Player p) {
		return runs.containsKey(p.getUniqueId());
	}

	/* ------------------------------------------------------------------ the run */

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onMove(PlayerMoveEvent e) {
		Location to = e.getTo();
		if (to == null || (parkours.isEmpty() && runs.isEmpty())) {
			return;
		}
		Player p = e.getPlayer();
		Run run = runs.get(p.getUniqueId());

		// Fallen: back to the last checkpoint
		if (run != null && run.back != null && to.getY() < run.back.getY() - run.parkour.fallDistance) {
			back(p, run);
			return;
		}

		Location from = e.getFrom();
		if (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ()) {
			return;
		}
		Block block = to.getBlock();
		String world = to.getWorld() == null ? "" : to.getWorld().getName();

		if (run != null) {
			Parkour pk = run.parkour;
			if (world.equals(pk.world)) {
				for (int i = run.checkpoint + 1; i < pk.checkpoints.size(); i++) {
					if (Parkour.same(pk.checkpoints.get(i), block)) {
						if (i == run.checkpoint + 1) {
							run.checkpoint = i;
							run.back = pk.location(pk.checkpoints.get(i), to);
							say(p, "Parkour.Checkpoint", run, "%checkpoint%", String.valueOf(i + 1));
						}
						return;
					}
				}
				if (Parkour.same(pk.end, block)) {
					if (run.checkpoint == pk.checkpoints.size() - 1) {
						finish(p, run);
					} else {
						say(p, "Parkour.Missing-Checkpoints", run, "%checkpoint%", String.valueOf(run.checkpoint + 2));
					}
					return;
				}
			}
		}

		for (Parkour pk : parkours.values()) {
			if (pk.ready() && world.equals(pk.world) && Parkour.same(pk.start, block)) {
				start(p, pk, to);
				return;
			}
		}
	}

	private static void start(Player p, Parkour pk, Location at) {
		// Since 1.8.0: not in the PvP mode
		if (fr.dianox.hawn.modules.pvp.PvPMode.in(p)) {
			return;
		}
		if (!pk.permission.isEmpty() && !p.hasPermission(pk.permission)) {
			return;
		}
		// No run in creative or spectator, nor with a real flight (the flight of the double jump is taken back)
		FunFeatures.stopDoubleJumpFlight(p);
		if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR || p.isFlying()
				|| fr.dianox.hawn.command.commands.FlyCommand.player_list_flyc.contains(p)) {
			say(p, "Parkour.No-Fly", null, "%parkour%", pk.name);
			return;
		}
		// A flight allowed but not used: the double jump given at the join (FunFeatures gives it back after the run)
		if (p.getAllowFlight()) {
			p.setAllowFlight(false);
		}

		Run old = runs.get(p.getUniqueId());
		if (old != null) {
			stop(p, null);
		}
		Run run = new Run(pk);
		run.back = pk.location(pk.start, at);
		runs.put(p.getUniqueId(), run);
		if (pk.items) giveItems(p, run);
		run.timer = Tasks.timer(p, () -> {
			if (!p.isOnline() || runs.get(p.getUniqueId()) != run) return;
			ActionBar.sendActionBar(p, MessageUtils.colourTheStuff(line(p, "Parkour.Timer", run)));
		}, 2L, 2L);
		say(p, "Parkour.Start", run);
	}

	private static void finish(Player p, Run run) {
		long time = run.time();
		stop(p, null);
		Parkour pk = run.parkour;
		fr.dianox.hawn.ApiImpl.fire(new fr.dianox.hawn.api.event.HawnParkourFinishEvent(p, pk.name, time));
		String formatted = format(time);
		say(p, "Parkour.Finish", run, "%time%", formatted);
		for (String action : pk.finishActions) {
			ConfigEventUtils.ExecuteEvent(p, action.replace("%time%", formatted).replace("%parkour%", pk.name), "none", "Parkour", false);
		}
		long old = ParkourRecords.submit(pk.name, p.getUniqueId(), p.getName(), time);
		if (old != 0) {
			say(p, "Parkour.Record", run, "%time%", formatted, "%old%", old < 0 ? "-" : format(old));
			for (String action : pk.recordActions) {
				ConfigEventUtils.ExecuteEvent(p, action.replace("%time%", formatted).replace("%parkour%", pk.name), "none", "Parkour", false);
			}
		}
	}

	/**
	 * Ends the run of the player, with a message of Messages.yml (null: none). Their items are given back.
	 */
	static void stop(Player p, String message) {
		Run run = runs.remove(p.getUniqueId());
		if (run == null) return;
		Tasks.cancel(run.timer);
		if (run.parkour.items) takeItems(p, run);
		ActionBar.sendActionBar(p, " ");
		if (message != null) say(p, message, run);
	}

	private static void back(Player p, Run run) {
		if (run.back == null) return;
		run.teleporting = true;
		p.setFallDistance(0);
		Tasks.teleportAsync(p, run.back).whenComplete((ok, error) -> run.teleporting = false);
	}

	private static void stopAll() {
		for (UUID id : new ArrayList<>(runs.keySet())) {
			Player p = org.bukkit.Bukkit.getPlayer(id);
			if (p != null) stop(p, null); else runs.remove(id);
		}
	}

	/* ------------------------------------------------------------------ what ends a run */

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onTeleport(PlayerTeleportEvent e) {
		Run run = runs.get(e.getPlayer().getUniqueId());
		if (run != null && !run.teleporting) {
			stop(e.getPlayer(), "Parkour.Left");
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onFly(PlayerToggleFlightEvent e) {
		if (e.isFlying() && runs.containsKey(e.getPlayer().getUniqueId())) {
			stop(e.getPlayer(), "Parkour.Flight");
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onGamemode(PlayerGameModeChangeEvent e) {
		if (runs.containsKey(e.getPlayer().getUniqueId())) {
			stop(e.getPlayer(), "Parkour.Left");
		}
	}

	@EventHandler
	public void onWorld(PlayerChangedWorldEvent e) {
		stop(e.getPlayer(), "Parkour.Left");
	}

	@EventHandler
	public void onDeath(PlayerDeathEvent e) {
		Run run = runs.get(e.getEntity().getUniqueId());
		if (run == null) return;
		// The items of the parkour don't fall; the items they replaced do (the inventory is emptied after this event)
		e.getDrops().removeIf(Parkours::isItem);
		if (!e.getKeepInventory() && run.parkour.items) {
			for (ItemStack old : run.replaced) {
				if (old != null && old.getType() != Material.AIR) e.getDrops().add(old);
			}
			run.replaced[0] = null;
			run.replaced[1] = null;
		}
		stop(e.getEntity(), "Parkour.Left");
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		stop(e.getPlayer(), null);
	}

	/* ------------------------------------------------------------------ the items */

	private static void giveItems(Player p, Run run) {
		Parkour pk = run.parkour;
		run.replaced[0] = p.getInventory().getItem(pk.checkpointSlot);
		run.replaced[1] = p.getInventory().getItem(pk.quitSlot);
		p.getInventory().setItem(pk.checkpointSlot, item(p, Material.HEAVY_WEIGHTED_PRESSURE_PLATE, "Parkour.Item-Checkpoint", "checkpoint"));
		p.getInventory().setItem(pk.quitSlot, item(p, Material.BARRIER, "Parkour.Item-Quit", "quit"));
	}

	private static void takeItems(Player p, Run run) {
		Parkour pk = run.parkour;
		if (isItem(p.getInventory().getItem(pk.checkpointSlot))) p.getInventory().setItem(pk.checkpointSlot, run.replaced[0]);
		if (isItem(p.getInventory().getItem(pk.quitSlot))) p.getInventory().setItem(pk.quitSlot, run.replaced[1]);
		// Elsewhere in the inventory (moved by the player)
		ItemStack[] contents = p.getInventory().getContents();
		for (int i = 0; i < contents.length; i++) {
			if (isItem(contents[i])) p.getInventory().setItem(i, null);
		}
	}

	private static ItemStack item(Player p, Material material, String key, String id) {
		ItemStack item = new ItemStack(material);
		ItemMeta meta = item.getItemMeta();
		List<String> lines = ConfigMMsg.getConfig(p).getStringList(key + ".Messages");
		if (!lines.isEmpty()) {
			meta.setDisplayName(MessageUtils.colourTheStuff(lines.get(0)));
			List<String> lore = new ArrayList<>();
			for (String l : lines.subList(1, lines.size())) lore.add(MessageUtils.colourTheStuff(l));
			meta.setLore(lore);
		}
		meta.getPersistentDataContainer().set(key(), PersistentDataType.STRING, id);
		item.setItemMeta(meta);
		return item;
	}

	static boolean isItem(ItemStack item) {
		return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(key(), PersistentDataType.STRING);
	}

	private static String itemId(ItemStack item) {
		return isItem(item) ? item.getItemMeta().getPersistentDataContainer().get(key(), PersistentDataType.STRING) : null;
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onUse(PlayerInteractEvent e) {
		if (e.getAction() == Action.PHYSICAL || e.getItem() == null) return;
		String id = itemId(e.getItem());
		if (id == null) return;
		e.setCancelled(true);
		Player p = e.getPlayer();
		Run run = runs.get(p.getUniqueId());
		if (run == null) {
			// An item left behind: removed
			p.getInventory().remove(e.getItem());
			return;
		}
		if (id.equals("checkpoint")) {
			back(p, run);
		} else {
			stop(p, "Parkour.Quit");
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onDrop(PlayerDropItemEvent e) {
		if (isItem(e.getItemDrop().getItemStack())) e.setCancelled(true);
	}

	@EventHandler(ignoreCancelled = true)
	public void onClick(InventoryClickEvent e) {
		if (isItem(e.getCurrentItem()) || isItem(e.getCursor())
				|| (e.getHotbarButton() >= 0 && isItem(e.getWhoClicked().getInventory().getItem(e.getHotbarButton())))) {
			e.setCancelled(true);
		}
	}

	/* ------------------------------------------------------------------ messages and placeholders */

	private static void say(Player p, String key, Run run, String... pairs) {
		if (!ConfigMMsg.getConfig().getBoolean(key + ".Enable", true)) return;
		for (String line : ConfigMMsg.getConfig(p).getStringList(key + ".Messages")) {
			ConfigEventUtils.ExecuteEvent(p, fill(line, run, pairs), "", "", false);
		}
	}

	private static String line(Player p, String key, Run run) {
		List<String> lines = ConfigMMsg.getConfig(p).getStringList(key + ".Messages");
		return lines.isEmpty() ? "" : fill(lines.get(0), run, new String[0]);
	}

	private static String fill(String line, Run run, String[] pairs) {
		for (int i = 0; i + 1 < pairs.length; i += 2) {
			line = line.replace(pairs[i], ConfigEventUtils.noAction(pairs[i + 1]));
		}
		if (run != null) {
			line = line.replace("%parkour%", run.parkour.name).replace("%time%", format(run.time()))
					.replace("%checkpoints%", String.valueOf(run.parkour.checkpoints.size()))
					.replace("%checkpoint%", String.valueOf(run.checkpoint + 1));
		}
		return line;
	}

	/**
	 * 0:42.35 under an hour, 1:02:03.40 above.
	 */
	public static String format(long millis) {
		long cs = millis / 10 % 100, s = millis / 1000 % 60, m = millis / 60000 % 60, h = millis / 3600000;
		return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d.%02d", h, m, s, cs) : String.format(Locale.ROOT, "%d:%02d.%02d", m, s, cs);
	}

	/**
	 * %parkour_current%, %parkour_time% (the run of the player), %parkour_best_&lt;name&gt;% (their best time),
	 * %parkour_top_&lt;name&gt;_&lt;n&gt;_name% and %parkour_top_&lt;name&gt;_&lt;n&gt;_time% (p can be null).
	 */
	public static String placeholders(String str, Player p) {
		if (!str.contains("%parkour_")) return str;
		Run run = p == null ? null : runs.get(p.getUniqueId());
		str = str.replace("%parkour_current%", run == null ? "" : run.parkour.name)
				.replace("%parkour_time%", run == null ? "" : format(run.time()));

		int start = str.indexOf("%parkour_");
		while (start >= 0) {
			int end = str.indexOf('%', start + 1);
			if (end < 0) break;
			String inside = str.substring(start + 9, end);
			String value = null;
			if (inside.startsWith("best_") && p != null) {
				ParkourRecords.Record r = ParkourRecords.get(inside.substring(5).toLowerCase(Locale.ROOT), p.getUniqueId());
				value = r == null ? "-" : format(r.millis);
			} else if (inside.startsWith("top_") && (inside.endsWith("_name") || inside.endsWith("_time"))) {
				String rest = inside.substring(4, inside.length() - 5);
				int under = rest.lastIndexOf('_');
				if (under > 0) {
					try {
						int n = Integer.parseInt(rest.substring(under + 1));
						List<ParkourRecords.Record> top = ParkourRecords.top(rest.substring(0, under).toLowerCase(Locale.ROOT));
						ParkourRecords.Record r = n >= 1 && n <= top.size() ? top.get(n - 1) : null;
						value = r == null ? "-" : inside.endsWith("_name") ? r.name : format(r.millis);
					} catch (NumberFormatException ignored) {
						// not a number
					}
				}
			}
			if (value != null) {
				str = str.substring(0, start) + value + str.substring(end + 1);
				start = str.indexOf("%parkour_", start + value.length());
			} else {
				start = str.indexOf("%parkour_", end);
			}
		}
		return str;
	}
}
