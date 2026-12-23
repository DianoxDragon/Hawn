package fr.dianox.hawn.modules.moderation;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The durations typed by the staff (since 1.8.0): 30s, 10m, 1h30m, 7d, 2w, 1mo, 1y.
 */
public final class Durations {

	private static final Pattern WHOLE = Pattern.compile("(?:\\d{1,9}(?:mo|[smhdwy]))+");
	private static final Pattern PART = Pattern.compile("(\\d{1,9})(mo|[smhdwy])");
	private static final long MAX = 100L * 365 * 24 * 3600 * 1000;

	private Durations() {}

	/**
	 * The milliseconds of "1h30m", -1 when the text is not a duration (or is worth nothing).
	 */
	public static long parse(String text) {
		String t = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
		if (!WHOLE.matcher(t).matches()) {
			return -1;
		}
		long total = 0;
		Matcher m = PART.matcher(t);
		while (m.find()) {
			total += Long.parseLong(m.group(1)) * seconds(m.group(2)) * 1000L;
			// Not more than a century, whatever is typed
			if (total > MAX) total = MAX;
		}
		return total <= 0 ? -1 : total;
	}

	/**
	 * perm, permanent, forever: without an end.
	 */
	public static boolean permanent(String text) {
		String t = text.toLowerCase(Locale.ROOT);
		return t.equals("perm") || t.equals("permanent") || t.equals("forever");
	}

	private static long seconds(String unit) {
		switch (unit) {
			case "s": return 1;
			case "m": return 60;
			case "h": return 3600;
			case "d": return 86400;
			case "w": return 7 * 86400L;
			case "mo": return 30 * 86400L;
			default: return 365 * 86400L;
		}
	}

	/**
	 * "2d 5h", "1h 30m", "45s": the two largest units, the same in every language.
	 */
	public static String text(long millis) {
		// Rounded up: a mute of 10 minutes shows 10m, not 9m 59s
		long s = Math.max(1, (millis + 999) / 1000);
		long[] sizes = {365 * 86400L, 86400, 3600, 60, 1};
		String[] units = {"y", "d", "h", "m", "s"};
		StringBuilder out = new StringBuilder();
		int parts = 0;
		for (int i = 0; i < sizes.length && parts < 2; i++) {
			long n = s / sizes[i];
			if (n > 0) {
				if (parts > 0) out.append(' ');
				out.append(n).append(units[i]);
				s -= n * sizes[i];
				parts++;
			} else if (parts > 0) {
				break;
			}
		}
		return out.toString();
	}
}
