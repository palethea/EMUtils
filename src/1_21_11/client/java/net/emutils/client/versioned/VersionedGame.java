package net.emutils.client.versioned;

import net.emutils.client.versioned.mixin.GameRendererFovAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FogType;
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

	/** The key saved chunks keep how far they're generated under. */
	public static final String CHUNK_STATUS_KEY = "Status";
	/** Saved chunk sections have a biome per 4 x 4 x 4 blocks: 4 along each side, as a power of two. */
	public static final int BIOME_AXIS_BITS = 2;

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

	/** A sound of the interface, at its own pitch. */
	public static SimpleSoundInstance uiSound(SoundEvent sound, float volume, float pitch) {
		return SimpleSoundInstance.forUI(sound, volume, pitch);
	}

	/** What the camera is submerged in. */
	public static FogType cameraFluid(Camera camera) {
		return camera.getFluidInCamera();
	}

	/** The biome at a block position in {@code chunk}. */
	public static Holder<Biome> biome(LevelChunk chunk, int x, int y, int z) {
		return chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
	}

	/** Whether the server sent {@code name} among the commands the player may use. */
	public static boolean hasCommand(ClientPacketListener connection, String name) {
		return connection.getCommands().getRoot().getChild(name) != null;
	}

	/** The color dyed glass and beams are tinted with. */
	public static int tintColor(DyeColor color) {
		return color.getTextureDiffuseColor();
	}
}
