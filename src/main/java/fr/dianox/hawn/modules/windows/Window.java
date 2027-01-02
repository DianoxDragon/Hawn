package fr.dianox.hawn.modules.windows;

import com.cryptomorin.xseries.XMaterial;

import java.util.ArrayList;
import java.util.List;

/**
 * A window with a text and buttons (since 1.9.0), the same for everybody: a form on Bedrock, a dialog of the game on Java
 * 1.21.6 and newer, a chest for the others. Its texts are ready to be shown, with their colours.
 */
public final class Window {

	public static final class Button {
		public final String label;
		// The lines under the name of the item in a chest, shown by the mouse in a dialog
		public final String tooltip;
		public final Runnable click;
		// Bedrock: textures/items/compass, or the address of an image. Empty: none. null: the one of the icon
		public String image;
		public XMaterial icon = XMaterial.PAPER;

		public Button(String label, String tooltip, Runnable click) {
			this.label = label;
			this.tooltip = tooltip == null || tooltip.trim().isEmpty() ? null : tooltip;
			this.click = click;
		}
	}

	public final String title;
	public final List<String> text = new ArrayList<>();
	public final List<Button> buttons = new ArrayList<>();
	public int columns = 2;
	// false: the player has to choose a button
	public boolean closable = true;
	// A form or a chest closed without a choice. The game says nothing for a dialog
	public Runnable closed;

	public Window(String title) {
		this.title = title;
	}

	public Window button(String label, String tooltip, XMaterial icon, Runnable click) {
		Button b = new Button(label, tooltip, click);
		b.icon = icon;
		buttons.add(b);
		return this;
	}

	/**
	 * The picture of the last button on Bedrock, when it is not the one of its icon.
	 */
	public Window image(String image) {
		buttons.get(buttons.size() - 1).image = image;
		return this;
	}
}
