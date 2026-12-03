package net.emutils.client.versioned;

import net.emutils.client.emutils.map.MapTint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Block models, textures and tints as the map reads them (#212). Every supported version provides this class
 * with the same signatures.
 */
public final class VersionedBlockModels {
	private VersionedBlockModels() {
	}

	/** A fluid's still texture and its tint, or a null tint when the fluid isn't tinted (lava). */
	public record Fluid(TextureAtlasSprite sprite, @Nullable MapTint tint) {
	}

	/** Changes to a new object on every model reload, which happens on every resource pack change. */
	public static Object modelSet(Minecraft client) {
		return client.getModelManager().getBlockStateModelSet();
	}

	public static BlockStateModel model(Minecraft client, BlockState state) {
		return client.getModelManager().getBlockStateModelSet().get(state);
	}

	public static Fluid fluid(Minecraft client, BlockState state) {
		FluidModel fluid = client.getModelManager().getFluidStateModelSet().get(state.getFluidState());
		return new Fluid(fluid.stillMaterial().sprite(), tint(fluid.tintSource()));
	}

	public static TextureAtlasSprite particleSprite(BlockStateModel model) {
		return model.particleMaterial().sprite();
	}

	public static TextureAtlasSprite sprite(BakedQuad quad) {
		return quad.materialInfo().sprite();
	}

	public static int tintIndex(BakedQuad quad) {
		return quad.materialInfo().tintIndex();
	}

	public static @Nullable MapTint blockTint(Minecraft client, BlockState state, int tintIndex) {
		return tint(client.getBlockColors().getTintSource(state, tintIndex));
	}

	private static @Nullable MapTint tint(@Nullable BlockTintSource source) {
		if (source == null) {
			return null;
		}
		return new MapTint() {
			@Override
			public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
				return source.colorInWorld(state, level, pos);
			}

			@Override
			public int color(BlockState state) {
				return source.color(state);
			}
		};
	}

	/** A level that only answers biome tints, for {@link MapTint#colorInWorld}. */
	public abstract static class TintLevel implements BlockAndTintGetter {
		@Override
		public CardinalLighting cardinalLighting() {
			return CardinalLighting.DEFAULT;
		}
	}
}
