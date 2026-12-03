package net.emutils.client.versioned;

import net.emutils.client.versioned.mixin.GameRendererFovAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerTeam;
import org.jspecify.annotations.Nullable;

/**
 * Small game-logic differences between versions. Every supported version provides this class with the same
 * signatures.
 */
public final class VersionedGame {
	public static final EntityType<?> PLAYER = EntityType.PLAYER;
	public static final EntityType<?> ENDER_DRAGON = EntityType.ENDER_DRAGON;
	public static final EntityType<?> WITHER = EntityType.WITHER;
	public static final EntityType<?> ZOMBIE = EntityType.ZOMBIE;
	/** Packed light coordinates for full brightness. */
	public static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;

	private VersionedGame() {
	}

	/** Upgrades a saved chunk to the running game's data version. */
	public static CompoundTag upgradeChunkTag(ChunkMap chunks, CompoundTag tag, CompoundTag context) {
		// 1.21.11 always upgrades to the running version.
		return chunks.upgradeChunkTag(tag, -1, context);
	}

	/** The sidebar slot for {@code team}'s color, which takes the place of the plain sidebar for its players. */
	public static @Nullable DisplaySlot teamSidebar(PlayerTeam team) {
		ChatFormatting color = team.getColor();
		return DisplaySlot.teamColorToSlot(color);
	}

	/** The field of view the camera renders with this frame, in degrees. On 1.21.11 the game renderer works it out. */
	public static float cameraFov(Minecraft client) {
		return ((GameRendererFovAccessor) client.gameRenderer).emutils$getFov(client.gameRenderer.mainCamera(), client.getDeltaTracker().getGameTimeDeltaPartialTick(true), true);
	}

	/** Reruns the crosshair pick, as Free Camera does from the player. On 1.21.11 the game renderer picks. */
	public static void pick(Minecraft client, float partialTick) {
		client.gameRenderer.pick(partialTick);
	}
}
