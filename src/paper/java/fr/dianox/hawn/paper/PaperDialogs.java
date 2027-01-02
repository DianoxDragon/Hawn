package fr.dianox.hawn.paper;

import fr.dianox.hawn.modules.windows.Window;
import fr.dianox.hawn.modules.windows.Windows;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * The dialogs of the game (since 1.9.0) with the API of Paper 1.21.7+.
 */
public class PaperDialogs implements Windows.Dialogs {

	private static final LegacyComponentSerializer TEXT = LegacyComponentSerializer.builder().character('\u00a7').hexColors().useUnusualXRepeatedCharacterHexFormat().build();

	private static Component text(String s) {
		return TEXT.deserialize(s);
	}

	@Override
	public void show(Player p, Window w) {
		List<DialogBody> body = new ArrayList<>();
		if (!w.text.isEmpty()) body.add(DialogBody.plainMessage(text(String.join("\n\u00a7r", w.text)), 300));
		List<ActionButton> buttons = new ArrayList<>();
		// A click can come long after: the rules take time to read
		ClickCallback.Options options = ClickCallback.Options.builder().uses(1).lifetime(Duration.ofHours(1)).build();
		for (Window.Button b : w.buttons) {
			buttons.add(ActionButton.create(text(b.label), b.tooltip == null ? null : text(b.tooltip), 150,
					DialogAction.customClick((view, audience) -> Windows.click(p, b), options)));
		}
		DialogBase base = DialogBase.builder(text(w.title)).body(body).canCloseWithEscape(w.closable).build();
		p.showDialog(Dialog.create(factory -> factory.empty().base(base)
				.type(buttons.isEmpty() ? DialogType.notice() : DialogType.multiAction(buttons, null, w.columns))));
	}
}
