package net.emutils.client.versioned.mixin;

import net.emutils.client.versioned.inject.ChunkPosCoordinates;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ChunkPos implement {@link ChunkPosCoordinates}, which Loom injects at compile time. */
@Mixin(ChunkPos.class)
public abstract class ChunkPosCoordinatesMixin implements ChunkPosCoordinates {
}
