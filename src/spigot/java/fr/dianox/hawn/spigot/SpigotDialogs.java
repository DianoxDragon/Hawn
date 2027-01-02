package fr.dianox.hawn.spigot;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.modules.windows.Window;
import fr.dianox.hawn.modules.windows.Windows;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.dialog.DialogBase;
import net.md_5.bungee.api.dialog.MultiActionDialog;
import net.md_5.bungee.api.dialog.NoticeDialog;
import net.md_5.bungee.api.dialog.action.ActionButton;
import net.md_5.bungee.api.dialog.action.CustomClickAction;
import net.md_5.bungee.api.dialog.body.DialogBody;
import net.md_5.bungee.api.dialog.body.PlainMessageBody;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCustomClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The dialogs of the game (since 1.9.0) with the API of Spigot 1.21.6+. A button has the key hawn:window/&lt;number of the
 * window&gt;/&lt;button&gt;: only the last window of a player answers, and once.
 */
public class SpigotDialogs implements Windows.Dialogs, Listener {

	private static final class Shown {
		final int id;
		final Window window;

		Shown(int id, Window window) {
			this.id = id;
			this.window = window;
		}
	}

	private final Map<UUID, Shown> shown = new ConcurrentHashMap<>();
	private int last;

	public SpigotDialogs() {
		Bukkit.getPluginManager().registerEvents(this, Main.getInstance());
	}

	private static BaseComponent text(String s) {
		return new TextComponent(TextComponent.fromLegacyText(s));
	}

	@Override
	public void show(Player p, Window w) {
		int id = ++last;
		DialogBase base = new DialogBase(text(w.title)).canCloseWithEscape(w.closable);
		if (!w.text.isEmpty()) {
			List<DialogBody> body = new ArrayList<>();
			body.add(new PlainMessageBody(text(String.join("\n\u00a7r", w.text)), 300));
			base.body(body);
		}
		if (w.buttons.isEmpty()) {
			p.showDialog(new NoticeDialog(base));
			return;
		}
		List<ActionButton> buttons = new ArrayList<>();
		for (Window.Button b : w.buttons) {
			buttons.add(new ActionButton(text(b.label), b.tooltip == null ? null : text(b.tooltip), 150, new CustomClickAction("hawn:window/" + id + "/" + buttons.size())));
		}
		shown.put(p.getUniqueId(), new Shown(id, w));
		p.showDialog(new MultiActionDialog(base, buttons, w.columns, null));
	}

	@EventHandler
	public void onClick(PlayerCustomClickEvent e) {
		if (!e.getId().getNamespace().equals("hawn")) return;
		Player p = e.getPlayer();
		Shown s = shown.get(p.getUniqueId());
		String[] key = e.getId().getKey().split("/");
		if (s == null || key.length != 3 || !key[1].equals(String.valueOf(s.id)) || !key[2].matches("[0-9]{1,3}")) return;
		int button = Integer.parseInt(key[2]);
		if (button >= s.window.buttons.size()) return;
		shown.remove(p.getUniqueId());
		Windows.click(p, s.window.buttons.get(button));
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		shown.remove(e.getPlayer().getUniqueId());
	}
}
