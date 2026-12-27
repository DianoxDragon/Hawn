package fr.dianox.hawn.modules.cosmetics;

import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.modules.cosmetics.Cosmetic.Category;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.modules.pvp.PvPMode;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.ParticleUtils;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import fr.dianox.hawn.utility.Task;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.CosmeticsConfig;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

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
 * The cosmetics of the lobby (since 1.8.0): a particle trail and a hat, and since 1.8.1 an outfit, an aura and an arrival,
 * chosen in /cosmetics. Only the Bukkit API: the particles are sent to the players who see the one who has them, so the
 * player hider and the vanish hide them too. What is worn is in {@link Worn}.
 */
public final class Cosmetics implements Listener {

	private static final String TABLE = "player_cosmetics";
	private static final double RANGE = 32 * 32;

	private static volatile Map<Category, Map<String, Cosmetic>> all = Collections.emptyMap();
	private static final Map<UUID, Location> lastPlace = new ConcurrentHashMap<>();
	private static Task trails;
	private static Task armour;
	private static Task rainbow;
	private static Task auras;
	private static volatile int step;
	// The last arrival of each player, for Arrivals.Cooldown-Seconds
	private static final Map<UUID, Long> arrived = new ConcurrentHashMap<>();

	/* ------------------------------------------------------------------ start and stop */

	public static boolean enabled() {
		return CosmeticsConfig.getConfig().getBoolean("Cosmetics.Enable");
	}

	/**
	 * At startup and /hawn reload.
	 */
	public static void load() {
		cancel();

		Map<Category, Map<String, Cosmetic>> loaded = new LinkedHashMap<>();
		if (enabled()) {
			for (Category category : Category.values()) loaded.put(category, read(category, CosmeticsConfig.get(category.plural)));
		}
		all = loaded;

		if (!of(Category.TRAIL).isEmpty()) {
			trails = Tasks.timer(Cosmetics::trails, 20L, ticks("Trails", "Trails.Interval", 2));
		}
		if (!of(Category.AURA).isEmpty()) {
			auras = Tasks.timer(Cosmetics::auras, 20L, ticks("Auras", "Auras.Interval", 3));
		}
		if (!of(Category.HAT).isEmpty() || !of(Category.OUTFIT).isEmpty()) {
			// A piece lost (/clear, a death, another plugin) comes back by itself
			armour = Tasks.timer(() -> Tasks.forEachPlayer(Cosmetics::update), 40L, 40L);
		}
		for (Cosmetic c : of(Category.OUTFIT).values()) {
			if (!c.rainbow() || rainbow != null) continue;
			rainbow = Tasks.timer(() -> Tasks.forEachPlayer(Worn::rainbow), 40L, ticks("Outfits", "Outfits.Rainbow-Interval", 4));
		}
		// The pieces removed or changed by the reload
		Tasks.forEachPlayer(p -> {
			Worn.takeOff(p);
			update(p);
		});
	}

	private static long ticks(String file, String path, int normal) {
		return Math.max(1, CosmeticsConfig.get(file).getLong(path, normal));
	}

	private static void cancel() {
		for (Task task : new Task[] {trails, armour, rainbow, auras}) Tasks.cancel(task);
		trails = armour = rainbow = auras = null;
	}

	/**
	 * Server stop: the pieces don't stay in the inventories (nor in the ones saved by another plugin).
	 */
	public static void stop() {
		cancel();
		all = Collections.emptyMap();
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (Tasks.owns(p)) Worn.takeOff(p);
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
			if (category == Category.TRAIL || category == Category.AURA || category == Category.ARRIVAL && c.isSet("Particle")) {
				effect = ParticleUtils.effect(c, "Cosmetics/" + category.plural + ".yml " + category.plural + ".List." + key);
				// A particle this version doesn't have: not in the menu
				if (effect == null) continue;
			}
			Cosmetic cosmetic = new Cosmetic(category, id, c, effect);
			ConfigurationSection second = c.getConfigurationSection("Second");
			if (category == Category.AURA && second != null) {
				ParticleUtils.Effect e = ParticleUtils.effect(second, "Cosmetics/Auras.yml Auras.List." + key + ".Second");
				if (e != null) cosmetic.second = new Cosmetic(category, id, second, e);
			}
			found.put(id, cosmetic);
		}
		return found;
	}

	static Map<String, Cosmetic> of(Category category) {
		return all.getOrDefault(category, Collections.emptyMap());
	}

	public static int count() {
		int count = 0;
		for (Map<String, Cosmetic> list : all.values()) count += list.size();
		return count;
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
		} else if (c.category == Category.HAT && !Worn.wears(p, c)) {
			MessageUtils.say(p, "Cosmetics.Helmet");
		} else if (c.category == Category.OUTFIT && !Worn.wears(p, c)) {
			MessageUtils.say(p, "Cosmetics.Armour");
		} else if (c.category == Category.ARRIVAL) {
			// Seen once now: the next time will be at the next join
			arrive(p, c, Collections.singletonList(p));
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
	 * The cosmetics are off in Disabled-Worlds, in the PvP mode and for the spectators.
	 */
	private static boolean here(Player p) {
		return enabled() && p.getGameMode() != GameMode.SPECTATOR && !PvPMode.in(p)
				&& !CosmeticsConfig.getConfig().getStringList("Cosmetics.Disabled-Worlds").contains(p.getWorld().getName());
	}

	/* ------------------------------------------------------------------ /cosmetics and [cosmetics] */

	public static void action(Player p, String what) {
		if (!enabled()) return;
		String word = what.trim();
		if (word.equalsIgnoreCase("off")) {
			allOff(p);
			return;
		}
		Category category = Category.of(word);
		if (category == null || of(category).isEmpty()) {
			category = Category.TRAIL;
			// The first category that has something
			for (Category c : Category.values()) {
				if (!of(c).isEmpty()) {
					category = c;
					break;
				}
			}
		}
		CosmeticMenu.open(p, category, 0);
	}

	/* ------------------------------------------------------------------ the trails */

	private static void trails() {
		boolean moving = CosmeticsConfig.get("Trails").getBoolean("Trails.Only-When-Moving");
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
				if (sees(viewer, p, at)) trail.effect.show(viewer, feet, data);
			}
		});
	}

	private static boolean sees(Player viewer, Player p, Location at) {
		return viewer == p || viewer.getWorld() == at.getWorld() && viewer.canSee(p) && viewer.getLocation().distanceSquared(at) <= RANGE;
	}

	/* ------------------------------------------------------------------ the auras (since 1.8.1) */

	private static void auras() {
		int now = ++step;
		boolean self = CosmeticsConfig.get("Auras").getBoolean("Auras.Show-To-Self");
		Collection<? extends Player> online = Bukkit.getOnlinePlayers();
		Tasks.forEachPlayer(p -> {
			Cosmetic aura = current(p, Category.AURA);
			if (aura == null || p.isDead() || !here(p)) return;
			Location at = p.getLocation();
			List<Player> viewers = new ArrayList<>();
			for (Player viewer : online) {
				if ((viewer != p || self) && sees(viewer, p, at)) viewers.add(viewer);
			}
			draw(aura, at, now, viewers);
			if (aura.second != null) draw(aura.second, at, now, viewers);
		});
	}

	private static void draw(Cosmetic c, Location at, int step, Collection<Player> viewers) {
		if (viewers.isEmpty()) return;
		Object data = c.effect.data();
		c.shape.at(step, c.radius, point -> {
			Location where = at.clone().add(point[0], point[1], point[2]);
			for (Player viewer : viewers) c.effect.show(viewer, where, data);
		});
	}

	/* ------------------------------------------------------------------ the arrivals (since 1.8.1) */

	private static void arrive(Player p) {
		Cosmetic c = current(p, Category.ARRIVAL);
		if (c == null || !here(p)) return;
		long now = System.currentTimeMillis();
		long wait = CosmeticsConfig.get("Arrivals").getLong("Arrivals.Cooldown-Seconds", 30) * 1000L;
		arrived.values().removeIf(at -> now - at > wait);
		// Leaving and coming back again and again is not a firework show
		if (arrived.putIfAbsent(p.getUniqueId(), now) != null) return;

		List<Player> viewers = new ArrayList<>();
		for (Player viewer : Bukkit.getOnlinePlayers()) {
			if (sees(viewer, p, p.getLocation())) viewers.add(viewer);
		}
		arrive(p, c, viewers);
	}

	private static void arrive(Player p, Cosmetic c, List<Player> around) {
		List<Player> viewers = new ArrayList<>(around);
		Location at = p.getLocation();
		if (!c.sound.isEmpty()) XSound.of(c.sound).map(XSound::parseSound).ifPresent(sound -> {
			for (Player viewer : viewers) viewer.playSound(at, sound, c.volume, 1F);
		});
		if (c.effect == null) return;
		draw(c, at, 0, viewers);
		// A shape that goes on for a while, around the player
		for (int tick = 1; tick < c.duration; tick++) {
			int s = tick;
			Tasks.later(p, () -> {
				if (!p.isOnline()) return;
				viewers.removeIf(v -> !v.isOnline() || v.getWorld() != p.getWorld());
				draw(c, p.getLocation(), s, viewers);
			}, tick);
		}
	}

	/* ------------------------------------------------------------------ the hats and the outfits */

	/**
	 * What the player wears put on, changed or taken off. On the thread of the player.
	 */
	public static void update(Player p) {
		boolean here = here(p);
		Worn.update(p, here ? current(p, Category.HAT) : null, here ? current(p, Category.OUTFIT) : null);
	}

	// A piece kept in the inventory by a crash of the server
	@EventHandler(priority = EventPriority.LOWEST)
	public void onJoin(PlayerJoinEvent e) {
		Player p = e.getPlayer();
		Worn.takeOff(p);
		// After the join items and the options of the player
		Tasks.later(p, () -> {
			if (p.isOnline()) update(p);
		}, 10L);
		// Once the player is where they arrive, and the others see them
		Tasks.later(p, () -> {
			if (p.isOnline()) arrive(p);
		}, Math.max(1, CosmeticsConfig.get("Arrivals").getLong("Arrivals.Delay", 20)));
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onQuit(PlayerQuitEvent e) {
		Worn.takeOff(e.getPlayer());
		lastPlace.remove(e.getPlayer().getUniqueId());
	}

	// The menu
	@EventHandler
	public void onMenu(InventoryClickEvent e) {
		CosmeticMenu.click(e);
	}

	/* ------------------------------------------------------------------ placeholders */

	/**
	 * %cosmetic_trail%, %cosmetic_hat%, %cosmetic_outfit%, %cosmetic_aura% and %cosmetic_arrival%: the name of the cosmetic, empty without one.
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
