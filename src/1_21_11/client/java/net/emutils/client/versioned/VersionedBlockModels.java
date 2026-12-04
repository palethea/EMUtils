package net.emutils.client.versioned;

import net.emutils.client.emutils.map.MapTint;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

/**
 * Block models, textures and tints as the map reads them (#212). Every supported version provides this class
 * with the same signatures. 1.21.11 has no fluid models or tint sources yet: fluids come from Fabric's fluid
 * render handlers, which cover modded fluids too, and tints from the block colors by tint index.
 */
public final class VersionedBlockModels {
	/** What block colors and fluid handlers answer for "no tint". */
	private static final int NO_TINT = -1;

	private VersionedBlockModels() {
	}

	/** A fluid's still texture and its tint, or a null tint when the fluid isn't tinted (lava). */
	public record Fluid(TextureAtlasSprite sprite, @Nullable MapTint tint) {
	}

	/** Changes to a new object on every model reload, which happens on every resource pack change. */
	public static Object modelSet(Minecraft client) {
		// The shaper is kept across reloads, but every model in it is baked anew, stone's included.
		return client.getModelManager().getBlockModelShaper().getBlockModel(Blocks.STONE.defaultBlockState());
	}

	public static BlockStateModel model(Minecraft client, BlockState state) {
		return client.getModelManager().getBlockModelShaper().getBlockModel(state);
	}

	public static Fluid fluid(Minecraft client, BlockState state) {
		FluidState fluidState = state.getFluidState();
		FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(fluidState.getType());
		if (handler == null) {
			return new Fluid(client.getModelManager().getBlockModelShaper().getParticleIcon(state), null);
		}
		TextureAtlasSprite sprite = handler.getFluidSprites(null, null, fluidState)[0];
		// Water answers its default color away from a world; lava, which isn't tinted, answers no tint.
		MapTint tint = handler.getFluidColor(null, null, fluidState) == NO_TINT ? null : new MapTint() {
			@Override
			public int colorInWorld(BlockState at, BlockAndTintGetter level, BlockPos pos) {
				return handler.getFluidColor(level, pos, at.getFluidState());
			}

			@Override
			public int color(BlockState at) {
				return handler.getFluidColor(null, null, at.getFluidState());
			}
		};
		return new Fluid(sprite, tint);
	}

	public static TextureAtlasSprite particleSprite(BlockStateModel model) {
		return model.particleIcon();
	}

	public static TextureAtlasSprite sprite(BakedQuad quad) {
		return quad.sprite();
	}

	public static int tintIndex(BakedQuad quad) {
		return quad.tintIndex();
	}

	public static @Nullable MapTint blockTint(Minecraft client, BlockState state, int tintIndex) {
		BlockColors colors = client.getBlockColors();
		return new MapTint() {
			@Override
			public int colorInWorld(BlockState at, BlockAndTintGetter level, BlockPos pos) {
				return colors.getColor(at, level, pos, tintIndex);
			}

			@Override
			public int color(BlockState at) {
				return colors.getColor(at, null, null, tintIndex);
			}
		};
	}

	/** A level that only answers biome tints, for {@link MapTint#colorInWorld}. */
	public abstract static class TintLevel implements BlockAndTintGetter {
		@Override
		public float getShade(Direction direction, boolean shade) {
			return 1.0F;
		}
	}
}
