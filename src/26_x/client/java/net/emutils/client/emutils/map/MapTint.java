package net.emutils.client.emutils.map;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Where a block's tinted pixels get their color from: grass, foliage, water. Made by {@code VersionedBlockModels}. */
public interface MapTint {
	/** The tint at a position, with biome colors read from {@code level}. */
	int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos);

	/** The tint away from any world, used when the level can't answer. */
	int color(BlockState state);
}
