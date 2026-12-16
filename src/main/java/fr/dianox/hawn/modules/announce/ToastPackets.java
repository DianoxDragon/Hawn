package fr.dianox.hawn.modules.announce;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.advancements.Advancement;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementDisplay;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementHolder;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementProgress;
import com.github.retrooper.packetevents.protocol.advancements.AdvancementType;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import com.github.retrooper.packetevents.util.adventure.AdventureSerializer;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAdvancements;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The packets of a toast, through PacketEvents (since 1.7.2): an advancement already completed, that only this player
 * gets, then removed at once. The toast stays its 5 seconds, nothing is left in the advancements of the player or on the
 * server. Loaded only when the plugin PacketEvents is there.
 */
final class ToastPackets {

	private static final String CRITERION = "shown";

	// A name of its own for each toast: two in a row don't replace each other
	private static final AtomicInteger NEXT = new AtomicInteger();

	private ToastPackets() {}

	static void send(Player p, String title, ItemStack icon, ToastLook.Frame frame) {
		ResourceLocation id = new ResourceLocation("hawn", "toast_" + NEXT.incrementAndGet());

		AdvancementDisplay display = new AdvancementDisplay(AdventureSerializer.fromLegacyFormat(title), Component.empty(),
				SpigotConversionUtil.fromBukkitItemStack(icon), AdvancementType.valueOf(frame.name()), null, true, true);
		List<String> criteria = Collections.singletonList(CRITERION);
		Advancement advancement = new Advancement(null, display, criteria, Collections.singletonList(criteria), false);
		AdvancementProgress done = new AdvancementProgress(Collections.singletonMap(CRITERION,
				new AdvancementProgress.CriterionProgress(System.currentTimeMillis())));

		PacketEvents.getAPI().getPlayerManager().sendPacket(p, new WrapperPlayServerUpdateAdvancements(false,
				Collections.singletonList(new AdvancementHolder(id, advancement)), Collections.emptySet(), Collections.singletonMap(id, done), true));
		PacketEvents.getAPI().getPlayerManager().sendPacket(p, new WrapperPlayServerUpdateAdvancements(false,
				Collections.emptyList(), Collections.singleton(id), Collections.emptyMap(), true));
	}
}
