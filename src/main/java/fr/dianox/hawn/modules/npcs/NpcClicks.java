package fr.dianox.hawn.modules.npcs;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import org.bukkit.entity.Player;

/**
 * The clicks on the NPCs (since 1.7), read in the packets of the players: the server doesn't know these entities.
 * A left click comes in the attack packet (26.x) or in the interact packet with ATTACK; a right click is INTERACT or
 * INTERACT_AT with the main hand.
 */
final class NpcClicks extends PacketListenerAbstract {

	private NpcClicks() {
		super(PacketListenerPriority.NORMAL);
	}

	static Object register() {
		return PacketEvents.getAPI().getEventManager().registerListener(new NpcClicks());
	}

	static void unregister(Object listener) {
		try {
			PacketEvents.getAPI().getEventManager().unregisterListener((PacketListenerCommon) listener);
		} catch (Throwable ignored) {
			// PacketEvents already stopped
		}
	}

	@Override
	public void onPacketReceive(PacketReceiveEvent event) {
		try {
			if (event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
				WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);
				WrapperPlayClientInteractEntity.InteractAction action = packet.getAction();
				if (action == WrapperPlayClientInteractEntity.InteractAction.ATTACK) {
					Npcs.click((Player) event.getPlayer(), packet.getEntityId(), true);
				} else if (packet.getHand() == InteractionHand.MAIN_HAND) {
					// INTERACT, or INTERACT_AT: from 26.1 a right click is only one packet, read as INTERACT_AT (before, the
					// client sends both: the 400 ms of Npcs.click keep one)
					Npcs.click((Player) event.getPlayer(), packet.getEntityId(), false);
				}
			} else if (event.getPacketType() == PacketType.Play.Client.ATTACK) {
				Npcs.click((Player) event.getPlayer(), new WrapperPlayClientAttack(event).getEntityId(), true);
			}
		} catch (Throwable ignored) {
			// A packet of another plugin or an unknown version: nothing to do with the NPCs
		}
	}
}
