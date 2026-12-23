package fr.dianox.hawn.modules.cosmetics;

import fr.dianox.hawn.modules.cosmetics.Cosmetic.Category;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.modules.pvp.PvPMode;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.JoinItemTag;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.ParticleUtils;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.CosmeticsConfig;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The cosmetics of the lobby (since 1.8.0): a particle trail and a hat, chosen in /cosmetics. Only the Bukkit API: the
 * trail is sent to the players who see the one who wears it, so the player hider and the vanish hide it too.
 */
public final class Cosmetics implements Listener {

	private static final String TABLE = "player_cosmetics";
	private static final double RANGE = 32 * 32;

	// A hat on a head
	private static final class Worn {
		final String id;
		// The join item that was there, null without one
		final ItemStack under;
		// The skin of a head is found in the background: looked at again a few times
		int looks = 5;

		Worn(String id, ItemStack under) {
			this.id = id;
			this.under = under;
		}
	}

	private static volatile Map<Category, Map<String, Cosmetic>> all = Collections.emptyMap();
	private static final Map<UUID, Worn> worn = new ConcurrentHashMap<>();
	private static final Map<UUID, Location> lastPlace = new ConcurrentHashMap<>();
	private static Task trails;
	private static Task hats;

	/* ------------------------------------------------------------------ start and stop */

	public static boolean enabled() {
		return CosmeticsConfig.getConfig().getBoolean("Cosmetics.Enable");
	}

	/**
	 * At startup and /hawn reload.
	 */
	public static void load() {
		Tasks.cancel(trails);
		Tasks.cancel(hats);
		trails = null;
		hats = null;

		Map<Category, Map<String, Cosmetic>> loaded = new LinkedHashMap<>();
		if (enabled()) {
			loaded.put(Category.TRAIL, read(Category.TRAIL, CosmeticsConfig.getTrails()));
			loaded.put(Category.HAT, read(Category.HAT, CosmeticsConfig.getHats()));
		}
		all = loaded;

		if (!of(Category.TRAIL).isEmpty()) {
			long interval = Math.max(1, CosmeticsConfig.getTrails().getLong("Trails.Interval", 2));
			trails = Tasks.timer(Cosmetics::trails, 20L, interval);
		}
		if (!of(Category.HAT).isEmpty()) {
			// A hat lost (/clear, a death, another plugin) comes back by itself
			hats = Tasks.timer(() -> Tasks.forEachPlayer(Cosmetics::update), 40L, 40L);
		}
		// The hats removed or changed by the reload
		Tasks.forEachPlayer(p -> {
			takeOff(p);
			update(p);
		});
	}

	/**
	 * Server stop: the hats don't stay in the inventories (nor in the ones saved by another plugin).
	 */
	public static void stop() {
		Tasks.cancel(trails);
		Tasks.cancel(hats);
		all = Collections.emptyMap();
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (Tasks.owns(p)) takeOff(p);
		}
	}

	private static Map<String, Cosmetic> read(Category category, YamlConfiguration file) {
		Map<String, Cosmetic> found = new LinkedHashMap<>();
		ConfigurationSection list = file.getConfigurationSection(category.plural + ".List");
		if (!file.getBoolean(category.plural + ".Enable") || list == null) return found;
		for (String key : list.getKeys(false)) {
			ConfigurationSection c = list.getConfigurationSection(key);
			if (c == null || !c.getBoolean("Enable", true)) continue;
			String id = key.toLowerCase(Locale.ROOT);
			ParticleUtils.Effect effect = null;
			if (category == Category.TRAIL) {
				effect = ParticleUtils.effect(c, "Cosmetics/Trails.yml Trails.List." + key);
				// A particle this version doesn't have: not in the menu
				if (effect == null) continue;
			}
			found.put(id, new Cosmetic(category, id, c, effect));
		}
		return found;
	}

	static Map<String, Cosmetic> of(Category category) {
		return all.getOrDefault(category, Collections.emptyMap());
	}

	public static int count() {
		return of(Category.TRAIL).size() + of(Category.HAT).size();
	}

	/* ------------------------------------------------------------------ the choice: "trail=flame;hat=tnt" */

	private static String choices(Player p) {
		return ConfigPlayerGet.getFile(p.getUniqueId().toString()).getString(TABLE + ".Choices", "");
	}

	static String chosen(Player p, Category category) {
		for (String part : choices(p).split(";")) {
			if (part.startsWith(category.key + "=")) return part.substring(category.key.length() + 1);
		}
		return null;
	}

	// The other categories (the ones of a newer Hawn too, on a network) are kept as they are
	private static void write(Player p, Category category, String id) {
		StringBuilder out = new StringBuilder();
		for (String part : choices(p).split(";")) {
			if (part.isEmpty() || part.startsWith(category.key + "=")) continue;
			out.append(part).append(';');
		}
		if (id != null) out.append(category.key).append('=').append(id).append(';');
		if (out.length() > 0) out.setLength(out.length() - 1);
		PlayerOptionSQLClass.saveRow(p, TABLE, "Choices TEXT", "Choices", out.toString());
	}

	/**
	 * What the player wears or would wear: chosen, still in the file, with the permission.
	 */
	static Cosmetic current(Player p, Category category) {
		Map<String, Cosmetic> list = of(category);
		if (list.isEmpty()) return null;
		String id = chosen(p, category);
		Cosmetic c = id == null ? null : list.get(id);
		return c != null && p.hasPermission(c.permission()) ? c : null;
	}

	/**
	 * A click in the menu: put on, or taken off when it is the one the player has.
	 */
	static void toggle(Player p, Cosmetic c) {
		if (!p.hasPermission(c.permission())) {
			MessageUtils.say(p, "Cosmetics.Locked", "%cosmetic%", name(p, c));
			return;
		}
		boolean off = c.id.equals(chosen(p, c.category));
		write(p, c.category, off ? null : c.id);
		update(p);
		MessageUtils.say(p, off ? "Cosmetics.Off" : "Cosmetics.On", "%cosmetic%", name(p, c));
		if (off) return;
		if (!here(p)) {
			MessageUtils.say(p, "Cosmetics.Not-Here");
		} else if (c.category == Category.HAT && !worn.containsKey(p.getUniqueId())) {
			MessageUtils.say(p, "Cosmetics.Helmet");
		}
	}

	static void allOff(Player p) {
		for (Category category : Category.values()) write(p, category, null);
		update(p);
		MessageUtils.say(p, "Cosmetics.All-Off");
	}

	static String name(Player p, Cosmetic c) {
		return MenuItems.text(p, c.name);
	}

	/**
	 * The trails and the hats are off in Disabled-Worlds, in the PvP mode and for the spectators.
	 */
	private static boolean here(Player p) {
		return enabled() && p.getGameMode() != GameMode.SPECTATOR && !PvPMode.in(p)
				&& !CosmeticsConfig.getConfig().getStringList("Cosmetics.Disabled-Worlds").contains(p.getWorld().getName());
	}

	/* ------------------------------------------------------------------ /cosmetics and [cosmetics] */

	public static void action(Player p, String what) {
		if (!enabled()) return;
		switch (what.trim().toLowerCase(Locale.ROOT)) {
			case "hats":
				CosmeticMenu.open(p, Category.HAT, 0);
				break;
			case "off":
				allOff(p);
				break;
			default:
				CosmeticMenu.open(p, of(Category.TRAIL).isEmpty() ? Category.HAT : Category.TRAIL, 0);
		}
	}

	/* ------------------------------------------------------------------ the trails */

	private static void trails() {
		boolean moving = CosmeticsConfig.getTrails().getBoolean("Trails.Only-When-Moving");
		Collection<? extends Player> online = Bukkit.getOnlinePlayers();
		Tasks.forEachPlayer(p -> {
			Cosmetic trail = current(p, Category.TRAIL);
			if (trail == null || p.isDead() || !here(p)) {
				lastPlace.remove(p.getUniqueId());
				return;
			}
			Location at = p.getLocation();
			Location before = lastPlace.put(p.getUniqueId(), at);
			if (moving && (before == null || before.getWorld() != at.getWorld() || before.distanceSquared(at) < 0.005)) return;

			Location feet = at.clone().add(0, 0.2, 0);
			Object data = trail.effect.data();
			for (Player viewer : online) {
				if (viewer != p && (viewer.getWorld() != at.getWorld() || !viewer.canSee(p) || viewer.getLocation().distanceSquared(at) > RANGE)) continue;
				trail.effect.show(viewer, feet, data);
			}
		});
	}

	/* ------------------------------------------------------------------ the hats */

	/**
	 * The hat of the player put on, changed or taken off. On the thread of the player.
	 */
	public static void update(Player p) {
		Worn now = worn.get(p.getUniqueId());
		if (now == null && of(Category.HAT).isEmpty() || p.isDead()) return;

		Cosmetic hat = here(p) ? current(p, Category.HAT) : null;
		if (hat == null) {
			if (now != null) takeOff(p);
			return;
		}

		PlayerInventory inventory = p.getInventory();
		ItemStack helmet = inventory.getHelmet();
		boolean hatOn = JoinItemTag.is(helmet, JoinItemTag.HAT);
		if (hatOn && now != null && now.id.equals(hat.id)) {
			if (now.looks > 0 && hat.material.toLowerCase(Locale.ROOT).startsWith("head:")) {
				now.looks--;
				ItemStack again = item(p, hat);
				if (!again.isSimilar(helmet)) inventory.setHelmet(again);
			}
			return;
		}
		// A real helmet stays: only an empty head or the helmet of a join item
		if (!hatOn && helmet != null && helmet.getType() != Material.AIR && !JoinItemTag.isAny(helmet)) {
			worn.remove(p.getUniqueId());
			return;
		}
		worn.put(p.getUniqueId(), new Worn(hat.id, hatOn ? now == null ? null : now.under : helmet));
		inventory.setHelmet(item(p, hat));
	}

	private static void takeOff(Player p) {
		Worn now = worn.remove(p.getUniqueId());
		if (JoinItemTag.is(p.getInventory().getHelmet(), JoinItemTag.HAT)) {
			p.getInventory().setHelmet(now == null ? null : now.under);
		}
	}

	private static ItemStack item(Player p, Cosmetic hat) {
		ItemStack item = MenuItems.base(p, hat.material, 1, hat.path);
		ItemMeta meta = item.getItemMeta();
		if (meta != null) {
			meta.setDisplayName(name(p, hat));
			List<String> lore = new ArrayList<>();
			for (String line : hat.lore) lore.add(MenuItems.text(p, line));
			meta.setLore(lore.isEmpty() ? null : lore);
			MenuItems.looks(meta, hat.itemModel, hat.customModelData, hat.glow, hat.path);
			item.setItemMeta(meta);
		}
		JoinItemTag.tag(item, JoinItemTag.HAT);
		return item;
	}

	private static boolean isHat(ItemStack item) {
		return JoinItemTag.is(item, JoinItemTag.HAT);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onClick(InventoryClickEvent e) {
		boolean moved = isHat(e.getCurrentItem()) || isHat(e.getCursor());
		if (!moved && e.getClick() == ClickType.NUMBER_KEY && e.getHotbarButton() >= 0) {
			moved = isHat(e.getWhoClicked().getInventory().getItem(e.getHotbarButton()));
		}
		if (moved) e.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onDrag(InventoryDragEvent e) {
		if (isHat(e.getOldCursor())) e.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onDrop(PlayerDropItemEvent e) {
		if (isHat(e.getItemDrop().getItemStack())) e.setCancelled(true);
	}

	// A helmet put on with a right click (1.19.4+: it takes the place of the one worn): the hat goes first
	@EventHandler(priority = EventPriority.LOWEST)
	public void onEquip(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getItem() == null) return;
		if (worn.containsKey(e.getPlayer().getUniqueId()) && e.getItem().getType().name().endsWith("_HELMET")) {
			takeOff(e.getPlayer());
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onDeath(PlayerDeathEvent e) {
		if (!e.getKeepInventory()) {
			e.getDrops().removeIf(Cosmetics::isHat);
			worn.remove(e.getEntity().getUniqueId());
		}
	}

	// A hat kept in the inventory by a crash of the server
	@EventHandler(priority = EventPriority.LOWEST)
	public void onJoin(PlayerJoinEvent e) {
		Player p = e.getPlayer();
		if (isHat(p.getInventory().getHelmet())) p.getInventory().setHelmet(null);
		// After the join items and the options of the player
		Tasks.later(p, () -> {
			if (p.isOnline()) update(p);
		}, 10L);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onQuit(PlayerQuitEvent e) {
		takeOff(e.getPlayer());
		lastPlace.remove(e.getPlayer().getUniqueId());
	}

	// The menu
	@EventHandler
	public void onMenu(InventoryClickEvent e) {
		CosmeticMenu.click(e);
	}

	/* ------------------------------------------------------------------ placeholders */

	/**
	 * %cosmetic_trail% and %cosmetic_hat%: the name of the cosmetic, empty without one.
	 */
	public static String placeholders(String str, Player p) {
		if (!str.contains("%cosmetic_") || p == null) return str;
		for (Category category : Category.values()) {
			String holder = "%cosmetic_" + category.key + "%";
			if (!str.contains(holder)) continue;
			Cosmetic c = current(p, category);
			str = str.replace(holder, c == null ? "" : name(p, c));
		}
		return str;
	}
}
