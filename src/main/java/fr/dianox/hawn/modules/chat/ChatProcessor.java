package fr.dianox.hawn.modules.chat;

import fr.dianox.hawn.utility.Tasks;
import fr.dianox.hawn.Main;
import fr.dianox.hawn.command.commands.DelaychatCommand;
import fr.dianox.hawn.hook.HooksManager;
import fr.dianox.hawn.modules.admin.UrgentMode;
import fr.dianox.hawn.modules.chat.emojis.ChatEmojisLoad;
import fr.dianox.hawn.modules.world.GuiSystem;
import fr.dianox.hawn.utility.ActionBar;
import fr.dianox.hawn.utility.ConfigEventUtils;
import fr.dianox.hawn.utility.MessageUtils;
import fr.dianox.hawn.utility.PlaceHolders;
import fr.dianox.hawn.utility.Titles;
import fr.dianox.hawn.utility.XParse;
import fr.dianox.hawn.utility.config.configs.commands.DelayChatCommandConfig;
import fr.dianox.hawn.utility.config.configs.commands.MuteChatCommandConfig;
import fr.dianox.hawn.utility.config.configs.messages.ConfigMMsg;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The chat of Hawn, the same on Spigot (AsyncPlayerChatEvent) and on Paper (AsyncChatEvent).
 * The listeners only translate their event to and from this class.
 * The options are read through ChatSettings: those of the group of worlds of the player first.
 */
public final class ChatProcessor {

	private static final Set<String> cooling = ConcurrentHashMap.newKeySet();
	// Anti spam: the last message of each player, gone with the player
	private static final Map<Player, String> lastMessage = Collections.synchronizedMap(new WeakHashMap<>());
	private static final Map<Player, Long> lastTime = Collections.synchronizedMap(new WeakHashMap<>());

	// Chat colours: the codes and the permission that unlocks them when Per-Color-Permission is false
	private static final String LIGHT = "ceab3df7";
	private static final String DARK = "46219580";
	private static final String FORMAT = "lmnor";
	private static final String MAGIC = "k";

	private static final Pattern CODES = Pattern.compile("[&§]([0-9a-fk-orA-FK-ORxX]|#[0-9a-fA-F]{6})");
	private static final Pattern WORD = Pattern.compile("\\S+");

	private ChatProcessor() {}

	/**
	 * What Hawn does with a message.
	 */
	public static final class Result {
		public boolean cancelled = false;
		// The message, with § colours
		public String message;
		// The players who see the message
		public final Set<Player> recipients = new LinkedHashSet<>();
		// The players who see another version of the message (a mention highlighted for them)
		public final Map<Player, String> perViewer = new HashMap<>();
		// The format of the sender (Chat-Format), coloured, with %message%; null when Hawn doesn't format
		public String format;
		// 93: the words replaced (emojis, anti-swear), {what, by what}, case ignored. On Paper, they are replaced in the
		// message of the other plugins, which keeps its clicks and hover texts
		public final List<String[]> replacements = new ArrayList<>();
		// The text changed in another way (capital letters, colours typed): only a new message can show it
		public boolean rewritten = false;
		// The players mentioned, with their highlighted @name ({@name, highlighted @name})
		public final Map<Player, String[]> mentionTags = new HashMap<>();
	}

	/**
	 * First listener (LOWEST): the chat used by Hawn itself, before the other plugins.
	 * @return true when the message must be cancelled
	 */
	public static boolean intercept(Player p, String text) {
		// Since 1.8.1: who writes is not away
		fr.dianox.hawn.modules.players.Afk.active(p);
		if (UrgentMode.blockChat(p)) {
			return true;
		}
		// The new text of an option of the admin panel (since 1.5.2)
		return GuiSystem.captureChat(p, text) || fr.dianox.hawn.utility.gui.ValueEditor.captureChat(p, text)
				// Since 1.9.0: the rules not accepted yet, a text asked by the editor
				|| fr.dianox.hawn.modules.windows.Rules.captureChat(p)
				|| fr.dianox.hawn.modules.editor.Editor.captureChat(p, text)
				// Since 1.8.0: /mute
				|| fr.dianox.hawn.modules.moderation.Moderation.blockChat(p)
				// and /staffchat
				|| fr.dianox.hawn.modules.staff.StaffChat.capture(p, text);
	}

	/**
	 * Chat-Format of the player, computed on the main options (or their group).
	 */
	public static String format(Player p) {
		return ChatFormat.build(p, ChatSettings.of(p));
	}

	/**
	 * The chat features of Hawn (HIGH, after the mutes of the other plugins).
	 * @param text       the message, § colours of the other plugins kept, & codes typed by the player
	 * @param recipients the players who would see it
	 */
	public static Result process(Player p, String text, Collection<Player> recipients) {
		ChatSettings s = ChatSettings.of(p);
		Result r = new Result();
		r.message = text;

		// Chat per group of worlds: only the players of the same group
		for (Player viewer : recipients) {
			// Since 1.8.1: not the ones who ignore this player
			if (s.sameChat(viewer) && !fr.dianox.hawn.modules.players.PrivateMessages.hidesChat(viewer, p)) {
				r.recipients.add(viewer);
			}
		}

		// The delay is only started by a message that is sent: one blocked by the anti-spam or the anti-advertising
		// doesn't make the player wait
		if (muted(p, s) || delayed(p, s) || spam(p, s, text) || advertising(p, s, text)) {
			r.cancelled = true;
			return r;
		}

		String original = caps(p, s, text);
		if (!original.equals(text)) r.rewritten = true;
		startDelay(p, s);
		String typed = original;

		if (s.bool("Anti-Swear.Enable") && (!s.bool("Anti-Swear.Bypass") || !p.hasPermission("hawn.bypass.antiswear"))) {
			original = antiSwear(p, s, typed, original, r);
		}

		original = typed(p, s, typed, original, r);
		r.message = original;

		if (s.bool("Chat-Mention.Enable") && p.hasPermission("hawn.chat.can.mention") && original.contains("@")) {
			mentions(p, s, r);
		}

		return r;
	}

	// The colours and the emojis typed by the player
	private static String typed(Player p, ChatSettings s, String typed, String original, Result r) {
		if (s.bool("Chat-Color-Player.Enable")) {
			String before = original;
			original = colours(p, s, original);

			// Hex colours: &#RRGGBB or #<RRGGBB>
			if (p.hasPermission("hawn.use.chatcolor.chat.hex")) {
				original = MessageUtils.colourHex(original);
			}
			if (!original.equals(before)) r.rewritten = true;
		}

		if (s.bool("Chat-Emoji-Player.Enable") && p.hasPermission("hawn.chat.emoji")) {
			for (Map.Entry<String, String> emoji : ChatEmojisLoad.emojislist.entrySet()) {
				String check = emoji.getKey();

				if (ChatEmojisLoad.emojislistperm.containsKey(check) && !p.hasPermission(ChatEmojisLoad.emojislistperm.get(check))) {
					continue;
				}

				if (typed.toLowerCase().contains(check.toLowerCase())) {
					original = original.replaceAll("(?i)" + Pattern.quote(check), Matcher.quoteReplacement(emoji.getValue()));
					r.replacements.add(new String[] {check, emoji.getValue()});
				}
			}
		}

		return original;
	}

	/**
	 * A private message (since 1.8.1): the anti-advertising, the anti-swear, the colours and the emojis of the chat, not its
	 * mute nor its delay.
	 * @return the message with its colours, null when it is blocked (the player was told)
	 */
	public static String privateMessage(Player p, String text) {
		ChatSettings s = ChatSettings.of(p);
		if (advertising(p, s, text)) return null;

		String message = text;
		if (s.bool("Anti-Swear.Enable") && (!s.bool("Anti-Swear.Bypass") || !p.hasPermission("hawn.bypass.antiswear"))) {
			message = antiSwear(p, s, text, text, new Result());
		}
		return typed(p, s, text, message, new Result());
	}

	/* ------------------------------------------------------------------ mute and delay */

	private static boolean muted(Player p, ChatSettings s) {
		// /mutechat for the whole server, or Mute: true in the group of worlds
		boolean muted = MuteChatCommandConfig.getConfig().getBoolean("MuteChat.Mute.Enable") || s.inGroup("Mute") && s.bool("Mute");
		if (!muted) {
			return false;
		}
		if (MuteChatCommandConfig.getConfig().getBoolean("MuteChat.Mute.Bypass") && p.hasPermission("hawn.event.chat.bypass.mutechat")) {
			return false;
		}

		tell(p, ConfigMMsg.getConfig(p).getStringList("MuteChat.Can-t-Speak"), "");
		return true;
	}

	private static boolean delayed(Player p, ChatSettings s) {
		boolean enabled = s.inGroup("Chat-Delay.Enable") ? s.bool("Chat-Delay.Enable") : DelayChatCommandConfig.getConfig().getBoolean("DelayChat.Delay.Enable");
		if (!enabled) {
			return false;
		}
		if (DelayChatCommandConfig.getConfig().getBoolean("DelayChat.Delay.Bypass") && p.hasPermission("hawn.event.chat.bypass.chatdelay")) {
			return false;
		}

		int seconds = s.inGroup("Chat-Delay.Seconds") ? s.integer("Chat-Delay.Seconds", DelaychatCommand.delay) : DelaychatCommand.delay;
		if (seconds <= 0) {
			return false;
		}

		if (cooling.contains(p.getName())) {
			// %DELAY% is the delay of /delaychat, the group can have its own
			java.util.List<String> lines = new java.util.ArrayList<>();
			for (String line : ConfigMMsg.getConfig(p).getStringList("ChatDelay.Delay")) {
				lines.add(line.replace("%DELAY%", String.valueOf(seconds)));
			}
			tell(p, lines, "");
			return true;
		}

		return false;
	}

	// A message is sent: the player waits before the next one
	private static void startDelay(Player p, ChatSettings s) {
		boolean enabled = s.inGroup("Chat-Delay.Enable") ? s.bool("Chat-Delay.Enable") : DelayChatCommandConfig.getConfig().getBoolean("DelayChat.Delay.Enable");
		if (!enabled || DelayChatCommandConfig.getConfig().getBoolean("DelayChat.Delay.Bypass") && p.hasPermission("hawn.event.chat.bypass.chatdelay")) {
			return;
		}

		int seconds = s.inGroup("Chat-Delay.Seconds") ? s.integer("Chat-Delay.Seconds", DelaychatCommand.delay) : DelaychatCommand.delay;
		String name = p.getName();
		if (seconds > 0 && cooling.add(name)) {
			Tasks.later(() -> cooling.remove(name), seconds * 20L);
		}
	}

	/* ------------------------------------------------------------------ anti advertising */

	// An IP address or a domain name not in the whitelist: blocked, the staff is told
	private static boolean advertising(Player p, ChatSettings s, String text) {
		if (!s.bool("Anti-Advertising.Enable") || s.bool("Anti-Advertising.Bypass") && p.hasPermission("hawn.bypass.antiadvertising")) {
			return false;
		}

		String found = AntiAdvertising.find(CODES.matcher(text).replaceAll(""), s.bool("Anti-Advertising.Block-IP"),
				s.bool("Anti-Advertising.Block-Domains"), s.list("Anti-Advertising.Whitelist"));
		if (found == null) {
			return false;
		}

		tell(p, ConfigMMsg.getConfig(p).getStringList("Anti-Advertising.Blocked"), "");

		if (s.bool("Anti-Advertising.Notify-Staff")) {
			for (Player staff : Bukkit.getServer().getOnlinePlayers()) {
				if (staff.hasPermission("hawn.antiadvertising.benotified")) {
					for (String msg : ConfigMMsg.getConfig(staff).getStringList("Anti-Advertising.Notify-Staff")) {
						String message = msg.replace("%player%", p.getName()).replace("%message%", ConfigEventUtils.noAction(text));
						ConfigEventUtils.ExecuteEvent(staff, message, "", "", false);
					}
				}
			}
		}
		return true;
	}

	/* ------------------------------------------------------------------ anti spam */

	// The same message again (colours, case, spaces and punctuation ignored) within Repeat.Seconds
	private static boolean spam(Player p, ChatSettings s, String text) {
		if (!s.bool("Anti-Spam.Enable") || !s.bool("Anti-Spam.Repeat.Enable") || bypassSpam(p, s)) {
			return false;
		}

		String normal = CODES.matcher(text).replaceAll("").toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
		long now = System.currentTimeMillis();
		long window = s.integer("Anti-Spam.Repeat.Seconds", 30) * 1000L;

		synchronized (lastMessage) {
			String previous = lastMessage.get(p);
			Long when = lastTime.get(p);
			if (!normal.isEmpty() && normal.equals(previous) && when != null && now - when < window) {
				tell(p, ConfigMMsg.getConfig(p).getStringList("Anti-Spam.Repeat"), "");
				return true;
			}
			lastMessage.put(p, normal);
			lastTime.put(p, now);
		}
		return false;
	}

	// Too many capital letters: put in lower case (the mentions are kept), or blocked with Caps.Block
	private static String caps(Player p, ChatSettings s, String text) {
		if (!s.bool("Anti-Spam.Enable") || !s.bool("Anti-Spam.Caps.Enable") || bypassSpam(p, s)) {
			return text;
		}

		String letters = CODES.matcher(text).replaceAll("").replaceAll("@\\S+", "").replaceAll("[^\\p{L}]", "");
		if (letters.length() < s.integer("Anti-Spam.Caps.Min-Letters", 6)) {
			return text;
		}

		int upper = 0;
		for (char c : letters.toCharArray()) {
			if (Character.isUpperCase(c)) upper++;
		}
		if (upper * 100 <= s.integer("Anti-Spam.Caps.Max-Percent", 70) * letters.length()) {
			return text;
		}

		if (s.bool("Anti-Spam.Caps.Block")) {
			tell(p, ConfigMMsg.getConfig(p).getStringList("Anti-Spam.Caps"), "");
			throw new Blocked();
		}

		Matcher m = WORD.matcher(text);
		StringBuffer sb = new StringBuffer();
		while (m.find()) {
			String word = m.group();
			m.appendReplacement(sb, Matcher.quoteReplacement(word.startsWith("@") ? word : word.toLowerCase(Locale.ROOT)));
		}
		m.appendTail(sb);
		return sb.toString();
	}

	private static boolean bypassSpam(Player p, ChatSettings s) {
		return s.bool("Anti-Spam.Bypass") && p.hasPermission("hawn.bypass.antispam");
	}

	// A message blocked in the middle of the steps
	private static final class Blocked extends RuntimeException {
		Blocked() {
			super(null, null, false, false);
		}
	}

	/**
	 * process(), with a blocked message as a cancelled result.
	 */
	public static Result handle(Player p, String text, Collection<Player> recipients) {
		try {
			return process(p, text, recipients);
		} catch (Blocked b) {
			Result r = new Result();
			r.message = text;
			r.cancelled = true;
			return r;
		}
	}

	/* ------------------------------------------------------------------ anti swear */

	// Since 1.6.1: the colour codes typed in a word ("f&cxx") and the fullwidth letters no longer hide it from the anti-swear
	private static final Pattern COLOUR_CODES = Pattern.compile("(?i)[&§](?:#[0-9a-f]{6}|[0-9a-fk-orx])");

	private static String plain(String text) {
		return java.text.Normalizer.normalize(COLOUR_CODES.matcher(text).replaceAll(""), java.text.Normalizer.Form.NFKC).toLowerCase(java.util.Locale.ROOT);
	}

	private static String antiSwear(Player p, ChatSettings s, String typed, String original, Result r) {
		String plainTyped = plain(typed);
		for (String word : s.list("Anti-Swear.List")) {
			String lower = word.toLowerCase(java.util.Locale.ROOT);
			if (lower.isEmpty() || !plainTyped.contains(plain(word))) {
				continue;
			}

			if (s.bool("Anti-Swear.Notify-Staff")) {
				for (Player staff : Bukkit.getServer().getOnlinePlayers()) {
					if (staff.hasPermission("hawn.antiswear.benotified")) {
						for (String msg : ConfigMMsg.getConfig(staff).getStringList("Anti-Swear.Notify-Staff")) {
							String message = msg.replace("%player%", p.getName()).replace("%message%", ConfigEventUtils.noAction(typed));
							ConfigEventUtils.ExecuteEvent(staff, message, "", "", false);
						}
					}
				}
			}

			if (s.bool("Anti-Swear.Replace-Message.Enable")) {
				String replacement = s.string("Anti-Swear.Replace-Message.Message", "*****").replace("[", "").replace("]", "");
				if (!original.toLowerCase(java.util.Locale.ROOT).contains(lower)) {
					// Hidden behind colour codes or fullwidth letters: the message loses them to replace the word
					original = java.text.Normalizer.normalize(COLOUR_CODES.matcher(original).replaceAll(""), java.text.Normalizer.Form.NFKC);
					r.rewritten = true;
				}
				original = original.replaceAll("(?i)" + Pattern.quote(word), Matcher.quoteReplacement(replacement));
				r.replacements.add(new String[] {word, replacement});
			}
		}

		return original;
	}

	/* ------------------------------------------------------------------ colours */

	private static String colours(Player p, ChatSettings s, String message) {
		boolean perColour = s.bool("Chat-Color-Player.Per-Color-Permission");

		for (char code : (LIGHT + DARK + FORMAT + MAGIC).toCharArray()) {
			String typed = "&" + code;
			if (!message.contains(typed)) {
				continue;
			}

			String permission;
			if (perColour) {
				permission = "hawn.use.chatcolor.chat.code." + code;
			} else if (LIGHT.indexOf(code) >= 0) {
				permission = "hawn.use.chatcolor.chat.basic.light";
			} else if (DARK.indexOf(code) >= 0) {
				permission = "hawn.use.chatcolor.chat.basic.dark";
			} else if (FORMAT.indexOf(code) >= 0) {
				permission = "hawn.use.chatcolor.chat.special.format";
			} else {
				permission = "hawn.use.chatcolor.chat.special.magic";
			}

			if (p.hasPermission(permission)) {
				message = message.replace(typed, "§" + code);
			}
		}

		return message;
	}

	/* ------------------------------------------------------------------ mentions */

	private static void mentions(Player p, ChatSettings s, Result r) {
		boolean highlight = s.bool("Chat-Mention.Mentionned.Chat-Highlight.Enable");
		boolean self = s.bool("Chat-Mention.Mentionned.Self-Mention.Enable");
		String highlighting = MessageUtils.colourTheStuff(s.string("Chat-Mention.Mentionned.Chat-Highlight.Highlighting", "&6&l"));

		for (Player target : r.recipients) {
			String tag = "@" + target.getName();
			// The whole name: @Bot is not a mention of BotAdmin
			Pattern whole = Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(tag) + "(?![A-Za-z0-9_])");
			if (!whole.matcher(r.message).find()) {
				continue;
			}
			if (target.equals(p) && !self) {
				continue;
			}

			Tasks.sync(target, () -> mentioned(target, p, s));

			if (highlight) {
				r.perViewer.put(target, whole.matcher(r.message).replaceAll(Matcher.quoteReplacement(highlighting + tag + "§r")));
				r.mentionTags.put(target, new String[] {tag, highlighting + tag + "§r"});
			}
		}
	}

	private static void mentioned(Player p, Player sender, ChatSettings s) {
		Tasks.later(p, () -> {
			if (s.bool("Chat-Mention.Mentionned.Send-Message.Enable")) {
				for (String msg : s.list("Chat-Mention.Mentionned.Send-Message.Messages")) {
					ConfigEventUtils.ExecuteEvent(p, msg.replace("%sender%", sender.getName()).replace("%player%", p.getName()), "", "", false);
				}
			}

			if (s.bool("Chat-Mention.Mentionned.Send-ActionBar.Enable")) {
				String actionbar = text(p, sender, s, "Chat-Mention.Mentionned.Send-ActionBar.Options.Message");
				ActionBar.sendActionBar(Main.getInstance(), p, actionbar, s.integer("Chat-Mention.Mentionned.Send-ActionBar.Options.Time-Stay", 150));
			}

			if (s.bool("Chat-Mention.Mentionned.Send-Title.Enable") && s.bool("Chat-Mention.Mentionned.Send-Title.Options.Enable")) {
				Titles.sendTitle(p, s.integer("Chat-Mention.Mentionned.Send-Title.Options.FadeIn", 20),
						s.integer("Chat-Mention.Mentionned.Send-Title.Options.Stay", 150),
						s.integer("Chat-Mention.Mentionned.Send-Title.Options.FadeOut", 20),
						text(p, sender, s, "Chat-Mention.Mentionned.Send-Title.Options.Title"),
						text(p, sender, s, "Chat-Mention.Mentionned.Send-Title.Options.SubTitle"));
			}

			if (s.bool("Chat-Mention.Mentionned.Sound.Enable")) {
				String sound = s.string("Chat-Mention.Mentionned.Sound.Sound", "BLOCK_NOTE_HARP");
				float volume = (float) s.decimal("Chat-Mention.Mentionned.Sound.Volume", 1);
				float pitch = (float) s.decimal("Chat-Mention.Mentionned.Sound.Pitch", 1);
				p.playSound(p.getLocation(), XParse.sound(sound, "Chat-Mention.Mentionned.Sound.Sound"), volume, pitch);
			}
		}, 10);
	}

	private static String text(Player p, Player sender, ChatSettings s, String path) {
		String text = s.string(path, "");
		if (HooksManager.papi()) {
			text = PlaceholderAPI.setPlaceholders(p, text);
		}
		text = MessageUtils.colourTheStuff(text);
		text = text.replace("%sender%", sender.getName()).replace("%player%", p.getName());
		return PlaceHolders.ReplaceMainplaceholderP(text, p);
	}

	private static void tell(Player p, Iterable<String> lines, String arg) {
		for (String msg : lines) {
			ConfigEventUtils.ExecuteEvent(p, msg, arg, "", false);
		}
	}

	// The chat runs outside the main thread: the actions (commands, sounds, titles...) go back to it
	public static void runSync(Runnable task) {
		if (Bukkit.isPrimaryThread()) {
			task.run();
		} else {
			Tasks.next(task);
		}
	}
}
