package net.emutils.client.versioned;

import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;

/** Minecraft 26.2 access to packet fields whose accessors differ between versions. */
public final class VersionedPackets {
	private VersionedPackets() {
	}

	public static int chunkX(ClientboundLevelChunkWithLightPacket packet) {
		return packet.getX();
	}

	public static int chunkZ(ClientboundLevelChunkWithLightPacket packet) {
		return packet.getZ();
	}

	/** The entity that picked something up. */
	public static int pickupPlayerId(ClientboundTakeItemEntityPacket packet) {
		return packet.getPlayerId();
	}

	/** The entity that was picked up. */
	public static int pickupItemId(ClientboundTakeItemEntityPacket packet) {
		return packet.getItemId();
	}

	public static int pickupAmount(ClientboundTakeItemEntityPacket packet) {
		return packet.getAmount();
	}
}
