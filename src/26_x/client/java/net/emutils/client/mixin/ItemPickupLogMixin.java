package net.emutils.client.mixin;

import net.emutils.client.emutils.hud.ItemPickupLogRenderer;
import net.emutils.client.versioned.VersionedPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Item Pickup Log (#288): the server tells every client nearby when an entity picks up an item, before
 * the item entity is removed. Ours is logged here, while the item entity still says what it was.
 */
@Mixin(ClientPacketListener.class)
public abstract class ItemPickupLogMixin {
	@Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
	private void emutils$logPickup(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		// The packet arrives on the network thread first, then runs again on the client thread.
		if (!client.isSameThread() || client.level == null || client.player == null) {
			return;
		}
		if (VersionedPackets.pickupPlayerId(packet) != client.player.getId()) {
			return;
		}
		Entity entity = client.level.getEntity(VersionedPackets.pickupItemId(packet));
		if (entity instanceof ItemEntity item) {
			ItemPickupLogRenderer.onPickup(item.getItem(), VersionedPackets.pickupAmount(packet));
		}
	}
}
