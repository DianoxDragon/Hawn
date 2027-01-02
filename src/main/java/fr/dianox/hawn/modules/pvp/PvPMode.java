package fr.dianox.hawn.modules.pvp;

import com.cryptomorin.xseries.XEnchantment;
import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.command.commands.FlyCommand;
import fr.dianox.hawn.command.commands.VanishCommand;
import fr.dianox.hawn.event.FunFeatures;
import fr.dianox.hawn.modules.cosmetics.Cosmetics;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.modules.onjoin.cji.CustomJoinItem;
import fr.dianox.hawn.modules.parkour.Parkours;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.Debug;
import fr.dianox.hawn.utility.JoinItemTag;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.PlayerVisibility;
import fr.dianox.hawn.utility.SpawnGroups;
import fr.dianox.hawn.utility.SpawnUtils;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.XParse;
import fr.dianox.hawn.utility.config.configs.ConfigSpawn;
import fr.dianox.hawn.utility.config.configs.customjoinitem.ConfigCJIGeneral;
import fr.dianox.hawn.utility.config.configs.customjoinitem.SpecialCjiPvPMode;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The PvP mode (since 1.8.0): a sword of the hotbar (a join item, Special-Items: Special-PvPMode). Held for 3 seconds, it
 * gives an armour and lets the player fight the others who did the same, and only them. Put away for 3 seconds, out of a
 * fight, or after a death or a change of world, the player is back in the lobby with what they wore.
 */
public final class PvPMode implements Listener {

	public static final String SPECIAL = "Special-PvPMode";

	private static final String SAVED = "pvp_saved_armor";
	private static final String[] PIECES = {"Boots", "Leggings", "Chestplate", "Helmet"};

	// A player in the mode
	private static final class Fighter {
		// What the player wore, in the order of getArmorContents
		ItemStack[] armor;
		boolean flight;
		volatile long fightUntil;
		volatile UUID lastHitBy;
		// Folia has no world change event: looked at in check
		World world;
		long awaySince;
		long shown;
	}

	// A player who holds the sword, not in the mode yet
	private static final class Wait {
		final long since = System.currentTimeMillis();
		long shown = -1;
	}

	private static final Map<UUID, Fighter> fighters = new ConcurrentHashMap<>();
	private static final Map<UUID, Wait> waiting = new ConcurrentHashMap<>();
	// The worlds where Hawn turned the PvP on: it stays off there for the players out of the mode
	private static final Set<String> opened = ConcurrentHashMap.newKeySet();
	private static Task timer;

	private static YamlConfiguration cfg() {
		return SpecialCjiPvPMode.getConfig();
	}

	private static boolean option(String name) {
		return cfg().getBoolean("PvPMode.Option." + name);
	}

	/* ------------------------------------------------------------------ start and stop */

	/**
	 * At startup and /hawn reload. Without a join item that gives the sword, nothing runs.
	 */
	public static void load() {
		Tasks.cancel(timer);
		timer = null;
		if (enabled()) {
			timer = Tasks.timer(() -> Tasks.forEachPlayer(PvPMode::check), 10L, 10L);
		} else {
			stop();
		}
	}

	public static boolean enabled() {
		if (!cfg().getBoolean("PvPMode.Enable") || !ConfigCJIGeneral.getConfig().getBoolean("Custom-Join-Item.Enable")) {
			return false;
		}
		org.bukkit.configuration.ConfigurationSection items = ConfigCJIGeneral.getConfig().getConfigurationSection("Custom-Join-Item.Items.Inventory.Items");
		if (items == null) return false;
		for (String key : items.getKeys(false)) {
			if (items.getString(key + ".Special-Items", "").contains(SPECIAL)) return true;
		}
		return false;
	}

	/**
	 * Server stop, or the mode turned off: everybody is back in the lobby.
	 */
	public static void stop() {
		Tasks.cancel(timer);
		timer = null;
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (in(p) && Tasks.owns(p)) leave(p, false);
		}
		for (String world : opened) {
			World w = Bukkit.getWorld(world);
			if (w != null && !Tasks.isFolia()) w.setPVP(false);
		}
		opened.clear();
		waiting.clear();
	}

	public static boolean in(Player p) {
		return !fighters.isEmpty() && fighters.containsKey(p.getUniqueId());
	}

	public static int count() {
		return fighters.size();
	}

	/**
	 * In the mode, without fly: no double jump either (it needs the flight).
	 */
	public static boolean grounded(Player p) {
		return in(p) && option("No-Fly");
	}

	/* ------------------------------------------------------------------ the sword */

	// The join item of the sword is for this world, with its permissions
	private static boolean allowed(Player p) {
		if (!cfg().getBoolean("PvPMode.Enable") || !p.hasPermission("hawn.use.customjoinitem")) {
			return false;
		}
		String joinItem = CustomJoinItem.special(p, SPECIAL);
		return joinItem != null && (!ConfigCJIGeneral.getConfig().getBoolean("Custom-Join-Item.General-Option.Use_Permission_Per_Item")
				|| p.hasPermission("hawn.use.cji.item." + joinItem));
	}

	/**
	 * The join item: Special-Items: Special-PvPMode.
	 */
	public static void giveSword(Player p, int slot) {
		if (allowed(p)) {
			p.getInventory().setItem(slot, item(p, "PvPMode.Item", JoinItemTag.PVPMODE));
		}
	}

	private static ItemStack item(Player p, String path, String tag) {
		ItemStack item = new ItemStack(XParse.material(cfg().getString(path + ".Material"), path + ".Material"));
		ItemMeta meta = item.getItemMeta();
		if (meta != null) {
			if (cfg().isSet(path + ".Title")) meta.setDisplayName(MenuItems.text(p, cfg().getString(path + ".Title")));
			List<String> lore = new ArrayList<>();
			for (String line : cfg().getStringList(path + ".Lore")) lore.add(MenuItems.text(p, line));
			if (!lore.isEmpty()) meta.setLore(lore);
			meta.setUnbreakable(true);
			for (String text : cfg().getStringList(path + ".Enchantments")) {
				String[] parts = text.split(":");
				Enchantment enchantment = XEnchantment.of(parts[0].trim()).map(XEnchantment::get).orElse(null);
				Integer level = parts.length < 2 ? Integer.valueOf(1) : number(parts[1]);
				if (enchantment == null || level == null) {
					if (Debug.firstTime("enchantment", path + text)) {
						Main.getInstance().getLogger().warning("CustomJoinItem/Special-PvPMode.yml: " + path + ".Enchantments: " + text
								+ " is not an enchantment:level, like SHARPNESS:2");
					}
					continue;
				}
				meta.addEnchant(enchantment, level, true);
			}
			item.setItemMeta(meta);
		}
		JoinItemTag.tag(item, tag);
		return item;
	}

	private static Integer number(String text) {
		try {
			return Integer.valueOf(text.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/* ------------------------------------------------------------------ twice a second, on the thread of the player */

	private static void check(Player p) {
		Fighter f = fighters.get(p.getUniqueId());
		boolean held = !p.isDead() && JoinItemTag.is(p.getInventory().getItemInMainHand(), JoinItemTag.PVPMODE);
		long now = System.currentTimeMillis();

		if (f == null) {
			if (!held || !canEnter(p)) {
				waiting.remove(p.getUniqueId());
				return;
			}
			Wait w = waiting.computeIfAbsent(p.getUniqueId(), id -> new Wait());
			long left = w.since + cfg().getLong("PvPMode.Option.Hold-Seconds", 3) * 1000L - now;
			if (left <= 0) {
				waiting.remove(p.getUniqueId());
				enter(p);
			} else if (seconds(left) != w.shown) {
				w.shown = seconds(left);
				MessageUtils.say(p, "PvP-Mode.Entering", "%seconds%", String.valueOf(w.shown));
			}
			return;
		}

		if (p.isDead()) return;
		if (f.world != p.getWorld() || p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR || VanishCommand.player_list_vanish.contains(p)) {
			leave(p, true);
			return;
		}
		if (held || now < f.fightUntil) {
			f.awaySince = 0;
			f.shown = -1;
			return;
		}
		if (f.awaySince == 0) f.awaySince = now;
		long left = f.awaySince + cfg().getLong("PvPMode.Option.Leave-Seconds", 3) * 1000L - now;
		if (left <= 0) {
			leave(p, true);
		} else if (seconds(left) != f.shown) {
			f.shown = seconds(left);
			MessageUtils.say(p, "PvP-Mode.Leaving", "%seconds%", String.valueOf(f.shown));
		}
	}

	private static long seconds(long millis) {
		return (millis + 999) / 1000;
	}

	private static boolean canEnter(Player p) {
		return (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)
				&& !VanishCommand.player_list_vanish.contains(p) && !Parkours.running(p) && allowed(p);
	}

	/* ------------------------------------------------------------------ in and out */

	private static void enter(Player p) {
		Fighter f = new Fighter();
		f.armor = new ItemStack[PIECES.length];
		f.world = p.getWorld();
		fighters.put(p.getUniqueId(), f);
		// The cosmetic hat goes first: it is not part of what the player wore
		Cosmetics.update(p);

		if (cfg().getBoolean("PvPMode.Armor.Enable")) {
			PlayerInventory inventory = p.getInventory();
			ItemStack[] worn = inventory.getArmorContents();
			ItemStack[] given = new ItemStack[PIECES.length];
			for (int i = 0; i < PIECES.length; i++) {
				f.armor[i] = i < worn.length ? worn[i] : null;
				String path = "PvPMode.Armor." + PIECES[i];
				String material = cfg().getString(path + ".Material", "").trim();
				given[i] = material.isEmpty() || material.equalsIgnoreCase("none") ? null : item(p, path, JoinItemTag.PVPARMOR);
			}
			keep(p, f.armor);
			inventory.setArmorContents(given);
		} else {
			f.armor = null;
		}

		if (option("No-Fly")) {
			f.flight = p.getAllowFlight();
			p.setFlying(false);
			p.setAllowFlight(false);
		}
		if (option("Full-Health.On-Enter")) heal(p);

		World w = p.getWorld();
		if (!w.getPVP() && option("Open-World-PvP")) {
			opened.add(w.getName());
			Tasks.sync(() -> w.setPVP(true));
		}

		see(p);
		MessageUtils.say(p, "PvP-Mode.On");
		fr.dianox.hawn.ApiImpl.fire(new fr.dianox.hawn.api.event.HawnPvPModeEvent(p, true));
	}

	/**
	 * Back in the lobby: the armour, the flight and the health of before.
	 */
	private static void leave(Player p, boolean tell) {
		Fighter f = fighters.remove(p.getUniqueId());
		if (f == null) return;

		if (f.armor != null) {
			p.getInventory().setArmorContents(f.armor);
			keep(p, null);
		}
		if (f.flight && option("No-Fly")) {
			if (FunFeatures.canDoubleJumpHere(p) && !FlyCommand.player_list_flyc.contains(p)) {
				FunFeatures.allowDoubleJumpFlight(p);
			} else {
				p.setAllowFlight(true);
			}
		}
		if (!p.isDead()) heal(p);
		Cosmetics.update(p);
		see(p);
		if (tell) MessageUtils.say(p, "PvP-Mode.Off");
		fr.dianox.hawn.ApiImpl.fire(new fr.dianox.hawn.api.event.HawnPvPModeEvent(p, false));
	}

	private static void heal(Player p) {
		if (p.isDead()) return;
		p.setFireTicks(0);
		p.setHealth(p.getAttribute(maxHealth()).getValue());
	}

	// GENERIC_MAX_HEALTH until 1.21.1, MAX_HEALTH since
	private static Attribute maxHealth() {
		return com.cryptomorin.xseries.XAttribute.MAX_HEALTH.get();
	}

	// The player hider: those who fight always see each other
	private static void see(Player p) {
		// The server stops
		if (!Main.getInstance().isEnabled()) return;
		PlayerVisibility.refresh(p);
		PlayerVisibility.updateTarget(p);
	}

	/**
	 * The own armour of the player also goes in their file while they fight: a crash of the server doesn't lose it.
	 */
	private static void keep(Player p, ItemStack[] armor) {
		String file = p.getUniqueId().toString();
		boolean own = false;
		for (ItemStack piece : armor == null ? new ItemStack[0] : armor) {
			if (piece != null && piece.getType() != Material.AIR && !JoinItemTag.isAny(piece)) own = true;
		}
		if (!own && !ConfigPlayerGet.getFile(file).isSet(SAVED)) return;
		ConfigPlayerGet.remove(file, SAVED);
		for (int i = 0; own && i < armor.length; i++) {
			ItemStack piece = armor[i];
			if (piece != null && piece.getType() != Material.AIR && !JoinItemTag.isAny(piece)) {
				ConfigPlayerGet.writeItem(file, SAVED + "." + PIECES[i], piece);
			}
		}
		ConfigPlayerGet.saveNow(file);
	}

	/* ------------------------------------------------------------------ who can hurt who */

	private static Player attacker(Entity damager) {
		if (damager instanceof Player) return (Player) damager;
		Object source = damager instanceof Projectile ? ((Projectile) damager).getShooter()
				: damager instanceof AreaEffectCloud ? ((AreaEffectCloud) damager).getSource() : null;
		return source instanceof Player ? (Player) source : null;
	}

	/**
	 * A hit between two players in the mode: the protections of Hawn (Anti-Damage) let it through.
	 */
	public static boolean isFight(EntityDamageEvent e) {
		if (fighters.isEmpty() || !(e instanceof EntityDamageByEntityEvent) || !(e.getEntity() instanceof Player)) return false;
		Player victim = (Player) e.getEntity();
		Player attacker = attacker(((EntityDamageByEntityEvent) e).getDamager());
		return attacker != null && attacker != victim && in(victim) && in(attacker);
	}

	// Never between a player in the mode and another one, nor between two others where Hawn turned the PvP on
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onHit(EntityDamageByEntityEvent e) {
		if (fighters.isEmpty() && opened.isEmpty() || !(e.getEntity() instanceof Player)) return;
		Player victim = (Player) e.getEntity();
		Player attacker = attacker(e.getDamager());
		if (attacker == null || attacker == victim || isFight(e)) return;
		if (in(victim) || in(attacker) || opened.contains(victim.getWorld().getName())) {
			e.setCancelled(true);
		}
	}

	/**
	 * The last blow: not a real death. No death screen, nothing dropped, and the player is back at the spawn at once.
	 */
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onLastBlow(EntityDamageEvent e) {
		if (fighters.isEmpty() || !(e.getEntity() instanceof Player)) return;
		Player p = (Player) e.getEntity();
		Fighter f = fighters.get(p.getUniqueId());
		if (f == null) return;

		boolean fight = isFight(e);
		if (e.isCancelled() && fight && option("Over-Other-Plugins")) e.setCancelled(false);
		// The void and /kill: a real death (onDeath)
		String cause = e.getCause().name();
		if (e.isCancelled() || p.getHealth() > e.getFinalDamage() || cause.equals("VOID") || cause.equals("KILL") || cause.equals("SUICIDE")) return;
		if (p.getInventory().getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING
				|| p.getInventory().getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING) return;

		e.setCancelled(true);
		if (fight) {
			f.lastHitBy = attacker(((EntityDamageByEntityEvent) e).getDamager()).getUniqueId();
			f.fightUntil = System.currentTimeMillis() + 1000L;
		}
		XSound.ENTITY_PLAYER_DEATH.play(p.getLocation());
		lost(p, f);
		leave(p, false);
		if (option("Back-To-Spawn")) {
			// Not in the event itself
			Tasks.next(p, () -> {
				if (!p.isOnline()) return;
				p.setFallDistance(0);
				Location spawn = spawn(p);
				Tasks.teleportAsync(p, spawn == null ? p.getWorld().getSpawnLocation() : spawn);
			});
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onFight(EntityDamageByEntityEvent e) {
		if (!isFight(e)) return;
		Player victim = (Player) e.getEntity();
		Player attacker = attacker(e.getDamager());
		long until = System.currentTimeMillis() + cfg().getLong("PvPMode.Option.Combat-Seconds", 10) * 1000L;
		Fighter v = fighters.get(victim.getUniqueId());
		Fighter a = fighters.get(attacker.getUniqueId());
		if (v != null) {
			v.fightUntil = until;
			v.lastHitBy = attacker.getUniqueId();
		}
		if (a != null) a.fightUntil = until;
	}

	// Who gets the kill: the last one who hit the player in this fight
	private static Player killer(Fighter f) {
		Player killer = f.lastHitBy == null || System.currentTimeMillis() > f.fightUntil ? null : Bukkit.getPlayer(f.lastHitBy);
		return killer != null && in(killer) ? killer : null;
	}

	/* ------------------------------------------------------------------ the end of a fight */

	// The void or /kill: the player keeps their items and their levels, it is only a game of the lobby
	@EventHandler(priority = EventPriority.LOW)
	public void onDeath(PlayerDeathEvent e) {
		Player p = e.getEntity();
		Fighter f = fighters.get(p.getUniqueId());
		if (f == null) return;

		e.setKeepInventory(true);
		e.getDrops().clear();
		e.setKeepLevel(true);
		e.setDroppedExp(0);
		e.setDeathMessage(null);
		lost(p, f);
		leave(p, false);
	}

	private static void lost(Player p, Fighter f) {
		Player killer = killer(f);
		PvPStats.death(p);
		if (killer == null) {
			MessageUtils.say(p, "PvP-Mode.Death");
			return;
		}
		MessageUtils.say(p, "PvP-Mode.Killed-By", "%killer%", killer.getName());
		Tasks.sync(killer, () -> {
			PvPStats.kill(killer);
			if (option("Full-Health.On-Kill") && in(killer)) heal(killer);
			MessageUtils.say(killer, "PvP-Mode.Kill", "%killed%", p.getName(), "%kills%", String.valueOf(PvPStats.kills(killer)),
					"%streak%", String.valueOf(PvPStats.streak(killer)));
		});
	}

	// The spawn of Hawn, null when there is none
	private static Location spawn(Player p) {
		String spawn = SpawnGroups.defaultSpawn(p);
		return spawn == null || !ConfigSpawn.getConfig().isSet("Coordinated." + spawn) ? null : SpawnUtils.spawnLocation(p, spawn, false);
	}

	// Before the join items of the new world
	@EventHandler(priority = EventPriority.LOWEST)
	public void onWorld(PlayerChangedWorldEvent e) {
		waiting.remove(e.getPlayer().getUniqueId());
		leave(e.getPlayer(), true);
	}

	// Before the other listeners: the inventory is saved with what the player wore
	@EventHandler(priority = EventPriority.LOWEST)
	public void onQuit(PlayerQuitEvent e) {
		Player p = e.getPlayer();
		Fighter f = fighters.get(p.getUniqueId());
		if (f != null) {
			if (System.currentTimeMillis() < f.fightUntil && option("Quit-In-Combat-Is-A-Death")) lost(p, f);
			leave(p, false);
		}
		waiting.remove(p.getUniqueId());
		PvPStats.forget(p);
	}

	// After a crash of the server in the middle of a fight
	@EventHandler(priority = EventPriority.LOWEST)
	public void onJoin(PlayerJoinEvent e) {
		Player p = e.getPlayer();
		ItemStack[] worn = p.getInventory().getArmorContents();
		boolean changed = false;
		for (int i = 0; i < worn.length; i++) {
			if (JoinItemTag.is(worn[i], JoinItemTag.PVPARMOR)) {
				worn[i] = null;
				changed = true;
			}
		}
		String file = p.getUniqueId().toString();
		boolean saved = ConfigPlayerGet.getFile(file).isSet(SAVED);
		for (int i = 0; saved && i < worn.length && i < PIECES.length; i++) {
			ItemStack piece = ConfigPlayerGet.getFile(file).getItemStack(SAVED + "." + PIECES[i]);
			if (piece == null) continue;
			if (worn[i] == null || worn[i].getType() == Material.AIR) {
				worn[i] = piece;
				changed = true;
			}
		}
		if (changed) p.getInventory().setArmorContents(worn);
		if (saved) {
			ConfigPlayerGet.remove(file, SAVED);
			ConfigPlayerGet.saveNow(file);
		}
	}

	/* ------------------------------------------------------------------ the sword and the armour stay in their place */

	private static boolean ours(ItemStack item) {
		String id = JoinItemTag.id(item);
		return JoinItemTag.PVPMODE.equals(id) || JoinItemTag.PVPARMOR.equals(id);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onClick(InventoryClickEvent e) {
		boolean moved = ours(e.getCurrentItem()) || ours(e.getCursor());
		if (!moved && e.getClick() == ClickType.NUMBER_KEY && e.getHotbarButton() >= 0) {
			moved = ours(e.getWhoClicked().getInventory().getItem(e.getHotbarButton()));
		}
		if (!moved && e.getClick().name().equals("SWAP_OFFHAND")) {
			moved = ours(e.getWhoClicked().getInventory().getItemInOffHand());
		}
		if (moved) e.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onDrag(InventoryDragEvent e) {
		if (ours(e.getOldCursor())) e.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onDrop(PlayerDropItemEvent e) {
		if (ours(e.getItemDrop().getItemStack())) e.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onSwap(PlayerSwapHandItemsEvent e) {
		if (ours(e.getMainHandItem()) || ours(e.getOffHandItem())) e.setCancelled(true);
	}

	// An armour put on with a right click (1.19.4+: it takes the place of the one worn, which goes in the hand)
	@EventHandler(priority = EventPriority.LOWEST)
	public void onEquip(org.bukkit.event.player.PlayerInteractEvent e) {
		if (e.getItem() == null || !in(e.getPlayer()) || fighters.get(e.getPlayer().getUniqueId()).armor == null) return;
		String type = e.getItem().getType().name();
		if (type.endsWith("_HELMET") || type.endsWith("_CHESTPLATE") || type.endsWith("_LEGGINGS") || type.endsWith("_BOOTS") || type.equals("ELYTRA")) {
			e.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onWear(PlayerItemDamageEvent e) {
		if (ours(e.getItem())) e.setCancelled(true);
	}

	/* ------------------------------------------------------------------ placeholders */

	/**
	 * %pvp_kills%, %pvp_deaths%, %pvp_ratio%, %pvp_streak%, %pvp_mode_state% (on or off) and, without a player too,
	 * %pvp_players%.
	 */
	public static String placeholders(String str, Player p) {
		if (!str.contains("%pvp_")) return str;
		str = str.replace("%pvp_players%", String.valueOf(count()));
		if (p == null) return str;
		if (str.contains("%pvp_kills%")) str = str.replace("%pvp_kills%", String.valueOf(PvPStats.kills(p)));
		if (str.contains("%pvp_deaths%")) str = str.replace("%pvp_deaths%", String.valueOf(PvPStats.deaths(p)));
		if (str.contains("%pvp_ratio%")) str = str.replace("%pvp_ratio%", PvPStats.ratio(p));
		return str.replace("%pvp_streak%", String.valueOf(PvPStats.streak(p))).replace("%pvp_mode_state%", in(p) ? "on" : "off");
	}
}
