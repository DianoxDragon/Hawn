package fr.dianox.hawn.modules.windows;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.util.FormImage;
import org.geysermc.floodgate.api.FloodgateApi;

/**
 * The forms of the Bedrock players (since 1.9.0). Loaded only with Floodgate.
 */
final class Forms {

	private Forms() {}

	static boolean bedrock(Player p) {
		return FloodgateApi.getInstance().isFloodgatePlayer(p.getUniqueId());
	}

	static void show(Player p, Window w) {
		SimpleForm.Builder form = SimpleForm.builder().title(ChatColor.stripColor(w.title));
		if (!w.text.isEmpty()) form.content(String.join("\n" + ChatColor.RESET, w.text));
		for (Window.Button b : w.buttons) {
			// No mouse to show the tooltip: its first line is under the name
			String label = b.label + (b.tooltip == null ? "" : "\n" + b.tooltip.split("\n")[0]);
			String image = b.image == null ? BedrockImages.of(b.icon.name()) : b.image;
			if (image.isEmpty()) form.button(label);
			else form.button(label, image.startsWith("http") ? FormImage.Type.URL : FormImage.Type.PATH, image);
		}
		form.validResultHandler(response -> {
			int id = response.clickedButtonId();
			if (id >= 0 && id < w.buttons.size()) Windows.click(p, w.buttons.get(id));
		});
		form.closedOrInvalidResultHandler(() -> Windows.closed(p, w));
		FloodgateApi.getInstance().sendForm(p.getUniqueId(), form.build());
	}
}
