package fr.dianox.hawn.modules.players;

import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.utility.ConfigPlayerGet;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.PlayerOptionSQLClass;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.PlayerToolsConfig;
import org.bukkit.WeatherType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The time and the weather a player sees (since 1.8.1), /ptime and /pweather: only on their screen, the world doesn't
 * change. The choice is kept with the options of the player.
 */
public final class PlayerSky implements Listener {

	private static final String TABLE = "player_option_sky";

	public static final List<String> TIMES = Arrays.asList("day", "noon", "sunset", "night", "midnight", "sunrise", "reset");
	public static final List<String> WEATHERS = Arrays.asList("sun", "rain", "reset");

	/* ------------------------------------------------------------------ what is typed */

	/**
	 * The choice as it is kept: day, noon..., a number of ticks, or "" for the time of the world. Null when it is not a time.
	 */
	static String time(String typed) {
		String t = typed.trim().toLowerCase(Locale.ROOT);
		switch (t) {
			case "reset": case "server": case "off": return "";
			case "day": case "noon": case "sunset": case "night": case "midnight": case "sunrise": return t;
			default:
		}
		// 20:30, or 8h
		if (t.matches("\\d{1,2}(:\\d{2}|h\\d{0,2})")) {
			String[] parts = t.split("[:h]");
			int hours = Integer.parseInt(parts[0]);
			int minutes = parts.length > 1 && !parts[1].isEmpty() ? Integer.parseInt(parts[1]) : 0;
			// Minecraft counts its 24000 ticks from 6 in the morning
			return hours > 23 || minutes > 59 ? null : String.valueOf((hours * 1000 + minutes * 1000 / 60 + 18000) % 24000);
		}
		return t.matches("\\d{1,5}") && Integer.parseInt(t) < 24000 ? String.valueOf(Integer.parseInt(t)) : null;
	}

	static String weather(String typed) {
		switch (typed.trim().toLowerCase(Locale.ROOT)) {
			case "reset": case "server": case "off": return "";
			case "sun": case "sunny": case "clear": return "sun";
			case "rain": case "storm": case "downfall": return "rain";
			default: return null;
		}
	}

	private static long ticks(String time) {
		switch (time) {
			case "day": return 1000;
			case "noon": return 6000;
			case "sunset": return 12000;
			case "night": return 14000;
			case "midnight": return 18000;
			case "sunrise": return 23000;
			default:
				try {
					return Long.parseLong(time);
				} catch (NumberFormatException e) {
					return -1;
				}
		}
	}

	/* ------------------------------------------------------------------ the choice */

	private static String chosen(Player p, String what) {
		return ConfigPlayerGet.getFile(p.getUniqueId().toString()).getString(TABLE + "." + what, "");
	}

	/**
	 * /ptime and /option time. @return false when it is not a time
	 */
	public static boolean chooseTime(Player p, String typed) {
		String time = time(typed);
		if (time == null) return false;
		save(p, time, chosen(p, "Weather"));
		if (time.isEmpty()) p.resetPlayerTime();
		else p.setPlayerTime(ticks(time), false);
		tell(p, time.isEmpty() ? "Player-Tools.Sky.Time-Reset" : "Player-Tools.Sky.Time", "%time%", name(p, time));
		return true;
	}

	/**
	 * /pweather and /option weather. @return false when it is not a weather
	 */
	public static boolean chooseWeather(Player p, String typed) {
		String weather = weather(typed);
		if (weather == null) return false;
		save(p, chosen(p, "Sky_Time"), weather);
		if (weather.isEmpty()) p.resetPlayerWeather();
		else p.setPlayerWeather(weather.equals("rain") ? WeatherType.DOWNFALL : WeatherType.CLEAR);
		tell(p, weather.isEmpty() ? "Player-Tools.Sky.Weather-Reset" : "Player-Tools.Sky.Weather", "%weather%", name(p, weather));
		return true;
	}

	// Several clicks on the same choice in a menu: said once
	private static final long REPEAT = 10000L;
	private static final Map<UUID, String> lastSaid = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> lastAt = new ConcurrentHashMap<>();

	private static void tell(Player p, String key, String holder, String name) {
		long now = System.currentTimeMillis();
		String said = lastSaid.put(p.getUniqueId(), key + name);
		Long at = lastAt.put(p.getUniqueId(), now);
		if ((key + name).equals(said) && at != null && now - at < REPEAT) return;
		MessageUtils.say(p, key, holder, name);
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		lastSaid.remove(e.getPlayer().getUniqueId());
		lastAt.remove(e.getPlayer().getUniqueId());
	}

	/**
	 * The name of a choice in the language of the player: Day, Rain..., an hour for a number of ticks.
	 */
	private static String name(Player p, String choice) {
		if (choice.matches("\\d+")) {
			// Minecraft counts its ticks from 6 in the morning. Rounded: 20:30 is 14500 ticks, 20:31 is 14516
			long minutes = Math.round((Long.parseLong(choice) + 6000) % 24000 * 60 / 1000.0) % 1440;
			return String.format(Locale.ROOT, "&e%02d:%02d", minutes / 60, minutes % 60);
		}
		return MenuItems.text(p, "{lang_text.sky-" + (choice.isEmpty() ? "world" : choice) + "}");
	}

	private static void save(Player p, String time, String weather) {
		PlayerOptionSQLClass.saveRow(p, TABLE, "Sky_Time TEXT, Weather TEXT", "Sky_Time", time, "Weather", weather);
	}

	// The game forgets it when the player leaves
	private static void apply(Player p) {
		String time = PlayerToolsConfig.on("PTime") ? chosen(p, "Sky_Time") : "";
		if (!time.isEmpty() && ticks(time) >= 0) p.setPlayerTime(ticks(time), false);
		String weather = PlayerToolsConfig.on("PWeather") ? chosen(p, "Weather") : "";
		if (!weather.isEmpty()) p.setPlayerWeather(weather.equals("rain") ? WeatherType.DOWNFALL : WeatherType.CLEAR);
	}

	private static void later(Player p, long ticks) {
		Tasks.later(p, () -> {
			if (p.isOnline()) apply(p);
		}, ticks);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onJoin(PlayerJoinEvent e) {
		Player p = e.getPlayer();
		if (!PlayerToolsConfig.getConfig().getBoolean("Sky.Keep")) {
			if (!chosen(p, "Sky_Time").isEmpty() || !chosen(p, "Weather").isEmpty()) save(p, "", "");
			return;
		}
		later(p, 5L);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onWorld(PlayerChangedWorldEvent e) {
		later(e.getPlayer(), 2L);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onRespawn(PlayerRespawnEvent e) {
		later(e.getPlayer(), 2L);
	}

	/**
	 * %player_time_choice% and %player_weather_choice%: what was chosen, "server" without a choice.
	 * %player_time_name% and %player_weather_name%: the same, in the language of the player.
	 */
	public static String placeholders(String str, Player p) {
		if (p == null || !str.contains("%player_")) return str;
		if (str.contains("%player_time_name%")) str = str.replace("%player_time_name%", name(p, chosen(p, "Sky_Time")));
		if (str.contains("%player_weather_name%")) str = str.replace("%player_weather_name%", name(p, chosen(p, "Weather")));
		if (str.contains("%player_time_choice%")) {
			String time = chosen(p, "Sky_Time");
			str = str.replace("%player_time_choice%", time.isEmpty() ? "server" : time);
		}
		if (str.contains("%player_weather_choice%")) {
			String weather = chosen(p, "Weather");
			str = str.replace("%player_weather_choice%", weather.isEmpty() ? "server" : weather);
		}
		return str;
	}
}
