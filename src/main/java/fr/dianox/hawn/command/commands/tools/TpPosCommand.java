package fr.dianox.hawn.command.commands.tools;

import fr.dianox.hawn.command.commands.tab.Tab;
import fr.dianox.hawn.modules.staff.StaffTeleports;
import fr.dianox.hawn.utility.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /tppos &lt;x&gt; &lt;y&gt; &lt;z&gt; [yaw pitch] [world] [player] (since 1.8.0). ~ is where the player is.
 */
public class TpPosCommand extends StaffToolCommand {

	private static final String OTHERS = "hawn.command.tppos.others";

	public TpPosCommand(String name) {
		super(name, "TpPos", "hawn.command.tppos", "/tppos <x> <y> <z> [yaw pitch] [world] [player]", "Goes to a place", false);
	}

	@Override
	public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
		if (args.length <= 3) return Tab.of(args, "~");
		List<String> options = new ArrayList<>();
		for (World w : Bukkit.getWorlds()) options.add(w.getName());
		if (sender.hasPermission(OTHERS)) options.addAll(Tab.players(sender, args));
		return Tab.of(args, options);
	}

	@Override
	void run(CommandSender sender, String[] args) {
		if (args.length < 3 || args.length > 7 || !place(args[0]) || !place(args[1]) || !place(args[2])) {
			usage(sender);
			return;
		}
		int i = 3;
		boolean looks = args.length > 4 && decimal(args[3]) && decimal(args[4]);
		if (looks) i = 5;
		World typed = null;
		if (args.length > i) {
			typed = Bukkit.getWorld(args[i]);
			if (typed != null) i++;
		}
		Player who = sender instanceof Player ? (Player) sender : null;
		if (args.length > i) {
			who = StaffTeleports.target(sender, args[i]);
			i++;
			if (who == null) {
				say(sender, "Staff-Tools.Tp.No-World-Or-Player", "%name%", args[i - 1]);
				return;
			}
		}
		if (who == null || args.length > i) {
			usage(sender);
			return;
		}
		if (who != sender && !allowed(sender, OTHERS)) return;

		Player p = who;
		World world = typed;
		Tasks.sync(p, () -> {
			Location at = p.getLocation();
			double x = value(args[0], at.getX(), true), y = value(args[1], at.getY(), false), z = value(args[2], at.getZ(), true);
			// The limits of a world: further, the server refuses the player
			if (Math.abs(x) > 29_999_984 || Math.abs(z) > 29_999_984 || Math.abs(y) > 4096) {
				usage(sender);
				return;
			}
			Location to = new Location(world == null ? at.getWorld() : world, x, y, z,
					looks ? Float.parseFloat(args[3]) : at.getYaw(), looks ? Float.parseFloat(args[4]) : at.getPitch());
			StaffTeleports.toPlace(sender, p, to, () -> say(sender, p == sender ? "Staff-Tools.Tp.Pos" : "Staff-Tools.Tp.Pos-Other",
					"%who%", p.getName(), "%x%", text(x), "%y%", text(y), "%z%", text(z), "%world%", to.getWorld().getName()));
		});
	}

	private static boolean decimal(String text) {
		return text.matches("-?\\d{1,9}(\\.\\d{1,9})?");
	}

	private static boolean place(String text) {
		return text.equals("~") || decimal(text.startsWith("~") ? text.substring(1) : text);
	}

	// "10" is the middle of the block, like in the game; "10.0" is exact
	private static double value(String text, double now, boolean middle) {
		if (text.equals("~")) return now;
		if (text.startsWith("~")) return now + Double.parseDouble(text.substring(1));
		double v = Double.parseDouble(text);
		return middle && text.indexOf('.') < 0 ? v + 0.5 : v;
	}

	private static String text(double v) {
		return String.format(Locale.ROOT, "%.1f", v);
	}
}
