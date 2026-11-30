package fr.dianox.hawn.modules.npcs;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.util.adventure.AdventureSerializer;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityHeadLook;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoRemove;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoUpdate;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnLivingEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnPlayer;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTeams;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The packets of the NPCs, through PacketEvents (since 1.7): the profile in the player list (never listed), the player
 * entity, its skin layers, its head, a team that hides its own name, and the lines of its name (a text display on
 * 1.19.4+, armor stands before). Loaded only when PacketEvents is there.
 */
final class NpcPackets {

	private NpcPackets() {}

	private static ServerVersion version() {
		return PacketEvents.getAPI().getServerManager().getVersion();
	}

	private static void send(Player p, PacketWrapper<?> packet) {
		PacketEvents.getAPI().getPlayerManager().sendPacket(p, packet);
	}

	/** 1.19.3 split the player list packet in an update and a remove. */
	static boolean modernInfo() {
		return version().isNewerThanOrEquals(ServerVersion.V_1_19_3);
	}

	private static UserProfile profile(Npc n) {
		List<TextureProperty> textures = new ArrayList<>();
		if (!n.skinValue.isEmpty()) {
			textures.add(new TextureProperty("textures", n.skinValue, n.skinSignature.isEmpty() ? null : n.skinSignature));
		}
		return new UserProfile(n.uuid, n.profileName, textures);
	}

	static void spawn(Player p, Npc n) {
		// A team that hides the name of the profile: the name of the NPC is in its own lines
		WrapperPlayServerTeams.ScoreBoardTeamInfo info = new WrapperPlayServerTeams.ScoreBoardTeamInfo(Component.empty(), Component.empty(),
				Component.empty(), WrapperPlayServerTeams.NameTagVisibility.NEVER, WrapperPlayServerTeams.CollisionRule.NEVER,
				net.kyori.adventure.text.format.NamedTextColor.WHITE, WrapperPlayServerTeams.OptionData.NONE);
		send(p, new WrapperPlayServerTeams(team(n), WrapperPlayServerTeams.TeamMode.CREATE, info, n.profileName));

		if (modernInfo()) {
			WrapperPlayServerPlayerInfoUpdate.PlayerInfo entry = new WrapperPlayServerPlayerInfoUpdate.PlayerInfo(profile(n), false, 0, GameMode.SURVIVAL, null, null);
			send(p, new WrapperPlayServerPlayerInfoUpdate(EnumSet.of(WrapperPlayServerPlayerInfoUpdate.Action.ADD_PLAYER,
					WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_LISTED), entry));
		} else {
			send(p, new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.ADD_PLAYER,
					new WrapperPlayServerPlayerInfo.PlayerData(null, profile(n), GameMode.SURVIVAL, 0)));
		}

		if (version().isNewerThanOrEquals(ServerVersion.V_1_20_2)) {
			send(p, new WrapperPlayServerSpawnEntity(n.entityId, Optional.of(n.uuid), EntityTypes.PLAYER, new Vector3d(n.x, n.y, n.z),
					n.pitch, n.yaw, n.yaw, 0, Optional.empty()));
		} else {
			send(p, new WrapperPlayServerSpawnPlayer(n.entityId, n.uuid, new Location(n.x, n.y, n.z, n.yaw, n.pitch), new ArrayList<>()));
		}

		// Every layer of the skin (hat, jacket, sleeves...): the index of the player data moved twice
		int index = version().isOlderThan(ServerVersion.V_1_17) ? 16 : version().isOlderThan(ServerVersion.V_1_21_9) ? 17 : 16;
		List<EntityData<?>> data = new ArrayList<>();
		data.add(new EntityData<>(index, EntityDataTypes.BYTE, (byte) 0x7F));
		send(p, new WrapperPlayServerEntityMetadata(n.entityId, data));

		look(p, n, n.yaw, n.pitch);
	}

	/**
	 * Before 1.19.3 the profile can't be unlisted: it leaves the player list a moment after the spawn (the skin stays).
	 */
	static void unlist(Player p, Npc n) {
		if (!modernInfo()) {
			send(p, new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER,
					new WrapperPlayServerPlayerInfo.PlayerData(null, profile(n), GameMode.SURVIVAL, 0)));
		}
	}

	static void look(Player p, Npc n, float yaw, float pitch) {
		send(p, new WrapperPlayServerEntityRotation(n.entityId, yaw, pitch, true));
		send(p, new WrapperPlayServerEntityHeadLook(n.entityId, yaw));
	}

	static void destroy(Player p, Npc n, int nameEntities) {
		int[] ids = new int[1 + nameEntities];
		ids[0] = n.entityId;
		for (int i = 0; i < nameEntities; i++) ids[i + 1] = n.entityId - 1 - i;
		send(p, new WrapperPlayServerDestroyEntities(ids));
		if (modernInfo()) {
			send(p, new WrapperPlayServerPlayerInfoRemove(Collections.singletonList(n.uuid)));
		} else {
			unlist(p, n);
		}
		send(p, new WrapperPlayServerTeams(team(n), WrapperPlayServerTeams.TeamMode.REMOVE, (WrapperPlayServerTeams.ScoreBoardTeamInfo) null));
	}

	private static String team(Npc n) {
		return "hwnpc" + Integer.toHexString(n.entityId & 0xFFFFFF);
	}

	/* ------------------------------------------------------------------ the lines of the name */

	static boolean textDisplay() {
		return version().isNewerThanOrEquals(ServerVersion.V_1_19_4);
	}

	/**
	 * The lines above the head; returns the number of entities used (to remove them later).
	 */
	static int spawnName(Player p, Npc n, List<String> lines) {
		if (lines.isEmpty()) return 0;
		if (textDisplay()) {
			int id = n.entityId - 1;
			send(p, new WrapperPlayServerSpawnEntity(id, Optional.of(UUID.randomUUID()), EntityTypes.TEXT_DISPLAY,
					new Vector3d(n.x, n.y + 2.05, n.z), 0f, 0f, 0f, 0, Optional.empty()));
			send(p, new WrapperPlayServerEntityMetadata(id, displayData(String.join("\n", lines), true)));
			return 1;
		}
		int count = Math.min(6, lines.size());
		for (int i = 0; i < count; i++) {
			int id = n.entityId - 1 - i;
			Vector3d at = new Vector3d(n.x, n.y + 1.85 + (count - 1 - i) * 0.28, n.z);
			if (version().isOlderThan(ServerVersion.V_1_19)) {
				send(p, new WrapperPlayServerSpawnLivingEntity(id, UUID.randomUUID(), EntityTypes.ARMOR_STAND, at, 0f, 0f, 0f,
						new Vector3d(0, 0, 0), new ArrayList<>()));
			} else {
				send(p, new WrapperPlayServerSpawnEntity(id, Optional.of(UUID.randomUUID()), EntityTypes.ARMOR_STAND, at, 0f, 0f, 0f, 0, Optional.empty()));
			}
			send(p, new WrapperPlayServerEntityMetadata(id, standData(lines.get(i), true)));
		}
		return count;
	}

	static void updateName(Player p, Npc n, List<String> lines) {
		if (textDisplay()) {
			send(p, new WrapperPlayServerEntityMetadata(n.entityId - 1, displayData(String.join("\n", lines), false)));
		} else {
			for (int i = 0; i < Math.min(6, lines.size()); i++) {
				send(p, new WrapperPlayServerEntityMetadata(n.entityId - 1 - i, standData(lines.get(i), false)));
			}
		}
	}

	// The same indexes as the holograms: 1.20.2 added one before the billboard
	private static List<EntityData<?>> displayData(String text, boolean all) {
		int o = version().isNewerThanOrEquals(ServerVersion.V_1_20_2) ? 0 : -1;
		List<EntityData<?>> data = new ArrayList<>();
		if (all) {
			data.add(new EntityData<>(15 + o, EntityDataTypes.BYTE, (byte) 3)); // CENTER
			data.add(new EntityData<>(27 + o, EntityDataTypes.BYTE, (byte) 0x01)); // shadow
		}
		data.add(new EntityData<>(23 + o, EntityDataTypes.ADV_COMPONENT, AdventureSerializer.fromLegacyFormat(text)));
		return data;
	}

	private static List<EntityData<?>> standData(String line, boolean all) {
		List<EntityData<?>> data = new ArrayList<>();
		boolean empty = line.isEmpty();
		if (all) {
			data.add(new EntityData<>(0, EntityDataTypes.BYTE, (byte) 0x20));
			data.add(new EntityData<>(5, EntityDataTypes.BOOLEAN, true));
			data.add(new EntityData<>(version().isNewerThanOrEquals(ServerVersion.V_1_17) ? 15 : 14, EntityDataTypes.BYTE, (byte) 0x10));
		}
		data.add(new EntityData<>(2, EntityDataTypes.OPTIONAL_ADV_COMPONENT,
				empty ? Optional.empty() : Optional.of(AdventureSerializer.fromLegacyFormat(line))));
		data.add(new EntityData<>(3, EntityDataTypes.BOOLEAN, !empty));
		return data;
	}
}
