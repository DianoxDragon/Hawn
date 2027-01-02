package fr.dianox.hawn.modules.editor;

import fr.dianox.hawn.Main;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A copy of a file before the editor changes it (since 1.9.0): StockageInfo/Backups/&lt;file&gt;/&lt;date&gt;.yml. One copy
 * for the changes of half an hour, the ten last ones are kept.
 */
final class Backups {

	private static final long EVERY = 30 * 60 * 1000L;
	private static final int KEPT = 10;
	private static final Map<String, Long> last = new ConcurrentHashMap<>();

	private Backups() {}

	/**
	 * @param name the file, from the folder of Hawn (Menus/servers.yml)
	 */
	static void before(File file, String name) throws IOException {
		Long at = last.get(name);
		if (file.exists() && (at == null || System.currentTimeMillis() - at > EVERY)) {
			copy(file, name);
			last.put(name, System.currentTimeMillis());
		}
	}

	static void copy(File file, String name) throws IOException {
		File folder = new File(Main.getInstance().getDataFolder(), "StockageInfo/Backups/" + name.replaceAll("\\.yml$", ""));
		Files.createDirectories(folder.toPath());
		String date = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
		File copy = new File(folder, date + ".yml");
		for (int i = 2; copy.exists(); i++) copy = new File(folder, date + "_" + i + ".yml");
		Files.copy(file.toPath(), copy.toPath());

		// The names are dates: the oldest first
		File[] copies = folder.listFiles((dir, n) -> n.endsWith(".yml"));
		if (copies != null) {
			Arrays.sort(copies);
			for (int i = 0; i < copies.length - KEPT; i++) Files.deleteIfExists(copies[i].toPath());
		}
	}
}
