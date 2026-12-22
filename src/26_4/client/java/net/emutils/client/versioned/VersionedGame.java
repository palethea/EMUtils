package net.emutils.client.versioned;

import java.util.Optional;
import net.emutils.client.versioned.mixin.CommandBoxAccessor;
import net.emutils.client.versioned.mixin.MinecraftPickAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.CommonColors;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FogType;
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

	/** The key saved chunks keep how far they're generated under. */
	public static final String CHUNK_STATUS_KEY = "status";
	/** Saved chunk sections have a biome per block: 16 along each side, as a power of two. */
	public static final int BIOME_AXIS_BITS = 4;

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

	/** A sound of the interface, at its own pitch. */
	public static SimpleSoundInstance uiSound(SoundEvent sound, float volume, float pitch) {
		return SimpleSoundInstance.forUI(Holder.direct(sound), volume, pitch);
	}

	/** What the camera is submerged in. */
	public static FogType cameraFluid(Camera camera) {
		return camera.getFogType();
	}

	/** The biome at a block position in {@code chunk}. */
	public static Holder<Biome> biome(LevelChunk chunk, int x, int y, int z) {
		return chunk.getBiome(x, y, z);
	}

	/** Whether the server sent {@code name} among the commands the player may use. */
	public static boolean hasCommand(ClientPacketListener connection, String name) {
		return ((CommandBoxAccessor) connection.commandSuggestions()).emutils$getDispatcher().getRoot().getChild(name) != null;
	}

	/** The color dyed glass and beams are tinted with. */
	public static int tintColor(DyeColor color) {
		return CommonColors.TEXTURE_TINT_COLORS.pick(color);
	}
}
