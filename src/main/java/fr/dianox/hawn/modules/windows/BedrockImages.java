package fr.dianox.hawn.modules.windows;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.utility.config.configs.WindowsConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The picture of an item on a button of a Bedrock form (since 1.9.0): the game has them already, a form only says which
 * one. The names are not the ones of Java, so the list is in bedrock-images.txt.
 */
public final class BedrockImages {

	// No picture, in Bedrock-Image too
	public static final String NONE = "";

	private static Map<String, String> images;

	private BedrockImages() {}

	/**
	 * @param material a material of Java, in any case
	 * @return textures/items/..., or NONE when Bedrock has no flat picture of it
	 */
	public static String of(String material) {
		if (!on() || material == null) return NONE;
		String image = images().get(material.toLowerCase(Locale.ROOT));
		return image == null ? NONE : "textures/" + image;
	}

	public static String yes() {
		return on() ? "textures/ui/realms_green_check" : NONE;
	}

	public static String no() {
		return on() ? "textures/ui/realms_red_x" : NONE;
	}

	private static boolean on() {
		return WindowsConfig.getConfig().getBoolean("Bedrock.Images", true);
	}

	private static synchronized Map<String, String> images() {
		if (images != null) return images;
		Map<String, String> read = new HashMap<>();
		try (InputStream in = Main.getInstance().getResource("bedrock-images.txt")) {
			if (in != null) {
				BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
				for (String line; (line = lines.readLine()) != null; ) {
					int at = line.indexOf('=');
					if (at > 0 && line.charAt(0) != '#') read.put(line.substring(0, at), line.substring(at + 1));
				}
			}
		} catch (IOException e) {
			Main.getInstance().getLogger().warning("The pictures of the Bedrock forms can't be read: " + e.getMessage());
		}
		images = read;
		return read;
	}
}
