package fr.dianox.hawn.modules.npcs;

import fr.dianox.hawn.Main;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * An NPC of NPCs/&lt;name&gt;.yml (since 1.7): a player with a skin, sent in packets to each player near it (no
 * entity on the server), its name above it, looking at the players, running actions on a left or a right click.
 */
final class Npc {

	final String name;
	final File file;

	boolean enabled = true;
	String world;
	double x, y, z;
	float yaw, pitch;
	List<String> lines = new ArrayList<>();
	String skinPlayer = "";
	String skinValue = "";
	String skinSignature = "";
	boolean look = true;
	int lookDistance = 8;
	int viewDistance = 48;
	int refresh = 20;
	String permission = "";
	List<String> leftActions = new ArrayList<>();
	List<String> rightActions = new ArrayList<>();

	// The entity of the player and its profile: the same for every viewer
	int entityId;
	UUID uuid;
	String profileName;

	Npc(String name, File file) {
		this.name = name;
		this.file = file;
		this.uuid = UUID.nameUUIDFromBytes(("HawnNPC:" + name).getBytes(StandardCharsets.UTF_8));
	}

	static File folder() {
		return new File(Main.getInstance().getDataFolder(), "NPCs");
	}

	static Npc load(File file) throws Exception {
		YamlConfiguration c = new YamlConfiguration();
		c.load(file);
		Npc n = new Npc(file.getName().substring(0, file.getName().length() - 4).toLowerCase(Locale.ROOT), file);
		n.enabled = c.getBoolean("Enable", true);
		n.world = c.getString("Location.World", "world");
		n.x = c.getDouble("Location.X");
		n.y = c.getDouble("Location.Y");
		n.z = c.getDouble("Location.Z");
		n.yaw = (float) c.getDouble("Location.Yaw");
		n.pitch = (float) c.getDouble("Location.Pitch");
		n.lines = new ArrayList<>(c.getStringList("Name"));
		n.skinPlayer = c.getString("Skin.Player", "");
		n.skinValue = c.getString("Skin.Value", "");
		n.skinSignature = c.getString("Skin.Signature", "");
		n.look = c.getBoolean("Look-At-Players", true);
		n.lookDistance = Math.max(1, c.getInt("Look-Distance", 8));
		n.viewDistance = Math.max(8, c.getInt("View-Distance", 48));
		n.refresh = Math.max(0, c.getInt("Refresh", 20));
		n.permission = c.getString("Permission", "");
		n.leftActions = new ArrayList<>(c.getStringList("Actions.Left-Click"));
		n.rightActions = new ArrayList<>(c.getStringList("Actions.Right-Click"));
		return n;
	}

	void save() throws IOException {
		YamlConfiguration c = file.exists() ? YamlConfiguration.loadConfiguration(file) : new YamlConfiguration();
		if (!file.exists()) {
			c.options().header("An NPC of Hawn (since 1.7): /hawn npc, or edit this file then /hawn reload. Needs the plugin PacketEvents.\n"
					+ "Name: the lines above the NPC (placeholders, {lang_<key>}, colours). Skin.Player: the player whose skin it wears\n"
					+ "(/hawn npc skin; Value and Signature are filled by Hawn). Look-At-Players: it looks at each player near it.\n"
					+ "Actions: run on a left or a right click (see the wiki page Actions). Permission: only the players with it see it.\n"
					+ "Documentation: https://hawn.gitbook.io/hawn/features/npcs");
			c.set("Enable", enabled);
			c.set("Look-At-Players", look);
			c.set("Look-Distance", lookDistance);
			c.set("View-Distance", viewDistance);
			c.set("Refresh", refresh);
			c.set("Permission", permission);
		}
		c.set("Location.World", world);
		c.set("Location.X", x);
		c.set("Location.Y", y);
		c.set("Location.Z", z);
		c.set("Location.Yaw", yaw);
		c.set("Location.Pitch", pitch);
		c.set("Name", lines);
		c.set("Skin.Player", skinPlayer);
		c.set("Skin.Value", skinValue);
		c.set("Skin.Signature", skinSignature);
		c.set("Actions.Left-Click", leftActions);
		c.set("Actions.Right-Click", rightActions);
		c.save(file);
	}
}
