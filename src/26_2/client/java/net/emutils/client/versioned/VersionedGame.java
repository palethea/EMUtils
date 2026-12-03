package net.emutils.client.versioned;

import java.util.Optional;
import net.emutils.client.versioned.mixin.MinecraftPickAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.TeamColor;
import org.jspecify.annotations.Nullable;

/**
 * Small game-logic differences between versions. Every supported version provides this class with the same
 * signatures.
 */
public final class VersionedGame {
	public static final EntityType<?> PLAYER = EntityTypes.PLAYER;
	public static final EntityType<?> ENDER_DRAGON = EntityTypes.ENDER_DRAGON;
	public static final EntityType<?> WITHER = EntityTypes.WITHER;
	public static final EntityType<?> ZOMBIE = EntityTypes.ZOMBIE;
	/** Packed light coordinates for full brightness. */
	public static final int FULL_BRIGHT = LightCoordsUtil.FULL_BRIGHT;

	private VersionedGame() {
	}

	/** Upgrades a saved chunk to the running game's data version. */
	public static CompoundTag upgradeChunkTag(ChunkMap chunks, CompoundTag tag, CompoundTag context) {
		return chunks.upgradeChunkTag(tag, -1, context, SharedConstants.getCurrentVersion().dataVersion().version());
	}

	/** The sidebar slot for {@code team}'s color, which takes the place of the plain sidebar for its players. */
	public static @Nullable DisplaySlot teamSidebar(PlayerTeam team) {
		Optional<TeamColor> color = team.getColor();
		return color.map(TeamColor::displaySlot).orElse(null);
	}

	/** The field of view the camera renders with this frame, in degrees. */
	public static float cameraFov(Minecraft client) {
		return client.gameRenderer.mainCamera().getFov();
	}

	/** Reruns the crosshair pick, as Free Camera does from the player. */
	public static void pick(Minecraft client, float partialTick) {
		((MinecraftPickAccessor) client).emutils$pick(partialTick);
	}
}
