package net.emutils.client.versioned.inject;

import net.minecraft.world.level.ChunkPos;

/** 26.x's {@code ChunkPos} accessors; 1.21.11 has public fields instead. Implemented by {@code ChunkPosCoordinatesMixin}. */
public interface ChunkPosCoordinates {
	default int x() {
		return ((ChunkPos) (Object) this).x;
	}

	default int z() {
		return ((ChunkPos) (Object) this).z;
	}
}
