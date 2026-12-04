package net.emutils.client.emutils.render;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The block the crosshair is on, as vanilla is about to outline it: where it is, and its outline shape. */
public record BlockOutlineTarget(BlockPos pos, VoxelShape shape) {
}
