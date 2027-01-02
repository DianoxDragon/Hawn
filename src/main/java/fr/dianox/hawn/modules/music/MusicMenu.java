package fr.dianox.hawn.modules.music;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XSound;
import fr.dianox.hawn.modules.menus.MenuItems;
import fr.dianox.hawn.modules.menus.Menus;
import fr.dianox.hawn.modules.windows.Window;
import fr.dianox.hawn.modules.windows.Windows;
import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.utility.config.configs.MusicConfig;
import fr.dianox.hawn.utility.gui.HawnMenu;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * The menu of /music (since 1.9.0): the buttons in the first row, then the songs, 36 a page. The texts are the ones of the
 * language files (text.music-...).
 */
final class MusicMenu {

	private static final int FIRST = 9;
	private static final int PER_PAGE = 36;
	private static final int RADIO = 1;
	private static final int RANDOM = 2;
	private static final int SHUFFLE = 3;
	private static final int NOW = 4;
	private static final int SKIP = 5;
	private static final int STOP = 6;
	private static final int VOLUME = 7;
	private static final int BACK = 45;
	private static final int PREVIOUS = 48;
	private static final int NEXT = 50;
	private static final int CLOSE = 53;

	// The icons, one after the other: the discs that every version has
	private static final XMaterial[] DISCS = {XMaterial.MUSIC_DISC_13, XMaterial.MUSIC_DISC_CAT, XMaterial.MUSIC_DISC_BLOCKS, XMaterial.MUSIC_DISC_CHIRP,
			XMaterial.MUSIC_DISC_FAR, XMaterial.MUSIC_DISC_MALL, XMaterial.MUSIC_DISC_MELLOHI, XMaterial.MUSIC_DISC_STAL, XMaterial.MUSIC_DISC_STRAD,
			XMaterial.MUSIC_DISC_WARD, XMaterial.MUSIC_DISC_WAIT};

	private static final class Shown {
		// The menu of Menus/ it was opened from
		final String back;
		List<Song> songs = new ArrayList<>();

		Shown(String back) {
			this.back = back;
		}
	}

	private MusicMenu() {}

	static void open(Player p, int page) {
		open(p, page, Menus.current(p));
	}

	private static void open(Player p, int page, String back) {
		Shown shown = new Shown(back);
		boolean locked = MusicConfig.getConfig().getBoolean("Music.Menu.Show-Locked");
		for (Song song : Music.songs().values()) if (locked || Music.allowed(p, song)) shown.songs.add(song);
		if (Windows.forms(p)) {
			form(p, shown);
			return;
		}
		int pages = Math.max(1, (shown.songs.size() + PER_PAGE - 1) / PER_PAGE);
		String title = text(p, "music-title") + (pages > 1 ? " " + (page + 1) + "/" + pages : "");
		Inventory inv = HawnMenu.create(54, title, HawnMenu.Type.MUSIC, page, shown);
		fill(p, inv, shown, page);
		p.openInventory(inv);
	}

	// Bedrock: every song in one form, it scrolls
	private static void form(Player p, Shown shown) {
		Playback playback = Music.playing(p);
		Window w = new Window(text(p, "music-title"));
		w.text.add(playback == null ? text(p, "music-nothing") : text(p, "music-now") + Music.name(p, playback.song));
		String[][] buttons = {{"music-radio", "radio"}, {"music-random", "random"}, {"music-shuffle", "shuffle"}, {"music-skip", "skip"}, {"music-stop", "stop"}};
		XMaterial[] icons = {XMaterial.BEACON, XMaterial.ENDER_PEARL, XMaterial.ENDER_EYE, XMaterial.FEATHER, XMaterial.REDSTONE_BLOCK};
		int icon = 0;
		for (String[] b : buttons) {
			XMaterial look = icons[icon++];
			if (b[1].equals("radio") && !Music.radioOn()) continue;
			w.button(text(p, b[0]), text(p, b[0] + "-lore"), look, () -> Music.action(p, b[1]));
		}
		for (int step : new int[] {10, -10}) {
			w.button(text(p, "music-volume") + Music.volume(p) + "% " + (step > 0 ? "+" : "") + step, null, XMaterial.BELL, () -> {
				Music.volume(p, Music.volume(p) + step);
				open(p, 0, shown.back);
			});
		}
		int n = 0;
		for (Song song : shown.songs) {
			String name = Music.name(p, song);
			XMaterial disc = !Music.allowed(p, song) ? XMaterial.GRAY_DYE : song.disc != null ? song.disc : DISCS[n % DISCS.length];
			n++;
			w.button(Music.allowed(p, song) ? name : ChatColor.GRAY + ChatColor.stripColor(name), Music.allowed(p, song) ? ChatColor.GRAY + Music.author(p, song) : text(p, "music-locked"), disc,
					() -> Music.action(p, "play " + song.id));
			if (song.material != null && Music.allowed(p, song)) w.image(MenuItems.picture(p, song.material, "Music/Music.yml Music.Songs." + song.id));
		}
		if (shown.back != null) w.button(text(p, "cosmetics-back"), null, XMaterial.ARROW, () -> Menus.openLater(p, shown.back));
		Windows.show(p, w);
	}

	/**
	 * The song changed: the open menu says which one is played now.
	 */
	static void refresh(Player p) {
		if (!p.isOnline()) return;
		Inventory inv = p.getOpenInventory().getTopInventory();
		if (HawnMenu.typeOf(inv) == HawnMenu.Type.MUSIC) fill(p, inv, (Shown) HawnMenu.dataOf(inv), HawnMenu.pageOf(inv));
	}

	private static void fill(Player p, Inventory inv, Shown shown, int page) {
		Playback playback = Music.playing(p);
		Song now = playback == null ? null : playback.song;
		Music.Mode mode = Music.mode(p);

		for (int slot = 0; slot < inv.getSize(); slot++) {
			if (slot < FIRST || slot >= FIRST + PER_PAGE) inv.setItem(slot, pane());
		}
		if (Music.radioOn()) inv.setItem(RADIO, button(p, XMaterial.BEACON, "music-radio", mode == Music.Mode.RADIO));
		inv.setItem(RANDOM, button(p, XMaterial.ENDER_PEARL, "music-random", false));
		inv.setItem(SHUFFLE, button(p, XMaterial.ENDER_EYE, "music-shuffle", mode == Music.Mode.SHUFFLE));
		inv.setItem(NOW, now(p, now));
		inv.setItem(SKIP, button(p, XMaterial.FEATHER, "music-skip", false));
		inv.setItem(STOP, button(p, XMaterial.REDSTONE_BLOCK, "music-stop", false));

		ItemStack volume = button(p, XMaterial.BELL, "music-volume", false);
		ItemMeta meta = volume.getItemMeta();
		meta.setDisplayName(meta.getDisplayName() + Music.volume(p) + "%");
		volume.setItemMeta(meta);
		inv.setItem(VOLUME, volume);

		for (int i = 0; i < PER_PAGE; i++) {
			int n = page * PER_PAGE + i;
			inv.setItem(FIRST + i, n < shown.songs.size() ? song(p, shown.songs.get(n), n, now) : null);
		}
		if (shown.back != null) inv.setItem(BACK, button(p, XMaterial.ARROW, "cosmetics-back", false));
		if (page > 0) inv.setItem(PREVIOUS, button(p, XMaterial.SPECTRAL_ARROW, "cosmetics-previous", false));
		if ((page + 1) * PER_PAGE < shown.songs.size()) inv.setItem(NEXT, button(p, XMaterial.SPECTRAL_ARROW, "cosmetics-next", false));
		inv.setItem(CLOSE, button(p, XMaterial.BARRIER, "cosmetics-close", false));
	}

	private static ItemStack song(Player p, Song song, int n, Song now) {
		boolean has = Music.allowed(p, song);
		boolean on = now != null && now.id.equals(song.id);
		ItemStack item = !has ? XMaterial.GRAY_DYE.parseItem()
				: song.material != null ? MenuItems.base(p, song.material, 1, "Music/Music.yml Music.Songs." + song.id + ".Material")
				: song.disc != null && song.disc.isSupported() ? song.disc.parseItem() : DISCS[n % DISCS.length].parseItem();
		ItemMeta meta = item.getItemMeta();
		if (meta == null) return item;
		String name = Music.name(p, song);
		if (ChatColor.stripColor(name).equals(name)) name = ChatColor.AQUA + name;
		meta.setDisplayName(on ? ChatColor.GREEN + "\u266a " + name : has ? name : ChatColor.GRAY + ChatColor.stripColor(name));
		List<String> lore = new ArrayList<>();
		if (!song.author.isEmpty()) lore.add(ChatColor.GRAY + Music.author(p, song));
		lore.add(ChatColor.DARK_GRAY + time(song.seconds));
		lore.add(text(p, on ? "music-on" : has ? "music-play" : "music-locked"));
		meta.setLore(lore);
		MenuItems.looks(meta, null, null, on, "/music");
		hide(meta);
		item.setItemMeta(meta);
		return item;
	}

	private static ItemStack now(Player p, Song now) {
		ItemStack item = XMaterial.JUKEBOX.parseItem();
		ItemMeta meta = item.getItemMeta();
		List<String> lore = new ArrayList<>();
		if (now == null) {
			meta.setDisplayName(text(p, "music-nothing"));
		} else {
			meta.setDisplayName(text(p, "music-now") + Music.name(p, now));
			if (!now.author.isEmpty()) lore.add(ChatColor.GRAY + Music.author(p, now));
			lore.add(ChatColor.DARK_GRAY + time(now.seconds));
		}
		meta.setLore(lore);
		hide(meta);
		item.setItemMeta(meta);
		return item;
	}

	private static String time(int seconds) {
		return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
	}

	private static ItemStack pane() {
		ItemStack item = XMaterial.BLACK_STAINED_GLASS_PANE.parseItem();
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(" ");
		item.setItemMeta(meta);
		return item;
	}

	// Its name, and a line under it when the language files have one (music-radio-lore)
	private static ItemStack button(Player p, XMaterial material, String key, boolean on) {
		ItemStack item = material.parseItem();
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName((on ? ChatColor.GREEN + "\u2714 " : "") + text(p, key));
		if (key.startsWith("music-")) {
			List<String> lore = new ArrayList<>();
			lore.add(text(p, key + "-lore"));
			meta.setLore(lore);
		}
		MenuItems.looks(meta, null, null, on, "/music");
		hide(meta);
		item.setItemMeta(meta);
		return item;
	}

	// The name of the disc of the game would be under the one of the song. HIDE_POTION_EFFECTS became HIDE_ADDITIONAL_TOOLTIP
	private static void hide(ItemMeta meta) {
		meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
		for (String flag : new String[] {"HIDE_POTION_EFFECTS", "HIDE_ADDITIONAL_TOOLTIP"}) {
			try {
				meta.addItemFlags(ItemFlag.valueOf(flag));
			} catch (IllegalArgumentException ignored) {}
		}
	}

	private static String text(Player p, String key) {
		return MenuItems.text(p, "{lang_text." + key + "}");
	}

	// The click itself is already cancelled (HawnMenu.Protection)
	static void click(InventoryClickEvent e) {
		Inventory inv = e.getView().getTopInventory();
		if (HawnMenu.typeOf(inv) != HawnMenu.Type.MUSIC || !(e.getWhoClicked() instanceof Player)) return;
		Player p = (Player) e.getWhoClicked();
		Shown shown = (Shown) HawnMenu.dataOf(inv);
		int page = HawnMenu.pageOf(inv);
		int slot = e.getRawSlot();
		if (slot < 0 || slot >= inv.getSize() || inv.getItem(slot) == null) return;

		int n = page * PER_PAGE + slot - FIRST;
		if (slot >= FIRST && slot < FIRST + PER_PAGE) {
			if (n >= shown.songs.size()) return;
			Song song = shown.songs.get(n);
			Playback now = Music.playing(p);
			// The one that is played: stop
			if (now != null && now.song.id.equals(song.id) && Music.mode(p) != Music.Mode.RADIO) Music.action(p, "stop");
			else Music.action(p, "play " + song.id);
		} else if (slot == RADIO && Music.radioOn()) {
			Music.action(p, "radio");
		} else if (slot == RANDOM) {
			Music.action(p, "random");
		} else if (slot == SHUFFLE) {
			Music.action(p, "shuffle");
		} else if (slot == SKIP) {
			Music.action(p, "skip");
		} else if (slot == STOP) {
			Music.action(p, "stop");
		} else if (slot == VOLUME) {
			Music.volume(p, Music.volume(p) + (e.isRightClick() ? -10 : 10));
			XSound.BLOCK_NOTE_BLOCK_PLING.play(p, Music.volume(p) / 100F, 1F);
			fill(p, inv, shown, page);
			return;
		} else if (slot == PREVIOUS && page > 0 || slot == NEXT && (page + 1) * PER_PAGE < shown.songs.size()) {
			int to = slot == NEXT ? page + 1 : page - 1;
			Tasks.next(p, () -> {
				if (p.isOnline()) open(p, to, shown.back);
			});
			return;
		} else if (slot == BACK && shown.back != null) {
			Menus.openLater(p, shown.back);
			return;
		} else if (slot == CLOSE) {
			Tasks.next(p, p::closeInventory);
			return;
		} else {
			return;
		}
		fill(p, inv, shown, page);
	}
}
