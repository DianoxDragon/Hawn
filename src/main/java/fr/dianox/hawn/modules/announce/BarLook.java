package fr.dianox.hawn.modules.announce;

import fr.dianox.hawn.utility.config.configs.commands.AnnouncementsCommandConfig;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.Locale;

/**
 * The look of an announcement in the boss bar (since 1.7.2): the one of Announcements.yml, then what the line changes.
 */
public final class BarLook {

	// One hour: a longer announcement is the auto broadcast, or the boss bar of the join
	public static final int MAX_TICKS = 72000;

	BarColor color = BarColor.PURPLE;
	BarStyle style = BarStyle.SOLID;
	int ticks = 200;
	double progress = 1.0;
	boolean countdown = true;

	public BarLook() {
		YamlConfiguration c = AnnouncementsCommandConfig.getConfig();
		color(c.getString("BossBarAnnouncer.Bar.Color", ""));
		style(c.getString("BossBarAnnouncer.Bar.Style", ""));
		time(c.getInt("BossBarAnnouncer.Bar.Stay", 200));
		progress = Math.max(0, Math.min(1, c.getDouble("BossBarAnnouncer.Bar.Progress", 1.0)));
		countdown = c.getBoolean("BossBarAnnouncer.Bar.Countdown", true);
	}

	public boolean color(String name) {
		try {
			color = BarColor.valueOf(name.trim().toUpperCase(Locale.ROOT));
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	public boolean style(String name) {
		try {
			style = BarStyle.valueOf(name.trim().toUpperCase(Locale.ROOT));
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	/**
	 * How long the bar stays, in ticks.
	 */
	public boolean time(int value) {
		if (value < 1) {
			return false;
		}
		ticks = Math.min(MAX_TICKS, value);
		return true;
	}

	/**
	 * One option of [bossbar[...]], in any order: a colour, a style, a number of ticks, 50% (how full it is), countdown or fixed.
	 * @return false when it is none of them
	 */
	boolean option(String text) {
		String o = text.trim();
		if (o.isEmpty() || color(o) || style(o)) {
			return true;
		}
		if (o.equalsIgnoreCase("countdown") || o.equalsIgnoreCase("fixed")) {
			countdown = o.equalsIgnoreCase("countdown");
			return true;
		}
		try {
			if (o.endsWith("%")) {
				double percent = Double.parseDouble(o.substring(0, o.length() - 1).trim());
				progress = Math.max(0, Math.min(1, percent / 100));
				return !Double.isNaN(percent);
			}
			return time(Integer.parseInt(o));
		} catch (NumberFormatException e) {
			return false;
		}
	}
}
