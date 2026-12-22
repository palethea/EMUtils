package net.emutils.client.versioned;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.emutils.client.emutils.render.BlockOutlineTarget;
import net.emutils.client.emutils.render.LevelDraw;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Matrix4f;

/**
 * Fabric's level render events, as {@link LevelDraw}. Every supported version provides this class with the same
 * method signatures.
 */
public final class VersionedLevelRender {
	private VersionedLevelRender() {
	}

	/** While the frame collects what it draws, with entities and block entities. */
	public static void collectSubmits(Consumer<LevelDraw> listener) {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> listener.accept(new Draw(context)));
	}

	/**
	 * After translucent terrain such as water, so the geometry shows through it. Nothing can be submitted at that
	 * point since 26.4, so it's submitted with the rest of the frame, for vanilla's phase after translucent terrain.
	 */
	public static void afterTranslucentTerrain(Consumer<LevelDraw> listener) {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> listener.accept(new AfterTerrainDraw(context)));
	}

	/** Before vanilla submits the outline around the block looked at; returning false skips vanilla's. */
	public static void beforeBlockOutline(BiPredicate<LevelDraw, BlockOutlineTarget> listener) {
		LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> listener.test(new Draw(context), new BlockOutlineTarget(state.pos(), state.shape())));
	}

	/** The camera's view rotation, the matrix that turns camera-relative positions into view space, into {@code dest}. */
	public static Matrix4f viewRotation(CameraRenderState camera, Matrix4f dest) {
		return dest.set(camera.viewRotationMatrix);
	}

	private record Draw(LevelSubmitContext context) implements LevelDraw {
		@Override
		public PoseStack poseStack() {
			return context.poseStack();
		}

		@Override
		public LevelRenderState levelState() {
			return context.levelState();
		}

		@Override
		public GameRenderer gameRenderer() {
			return context.gameRenderer();
		}

		@Override
		public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
			context.submitNodeCollector().submitCustomGeometry(poseStack, renderType, renderer);
		}
	}

	private record AfterTerrainDraw(LevelSubmitContext context) implements LevelDraw {
		@Override
		public PoseStack poseStack() {
			return context.poseStack();
		}

		@Override
		public LevelRenderState levelState() {
			return context.levelState();
		}

		@Override
		public GameRenderer gameRenderer() {
			return context.gameRenderer();
		}

		@Override
		public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
			if (context.submitNodeCollector().order(0) instanceof SubmitNodeCollection submits) {
				submits.afterTerrain.submit(new CustomFeatureRenderer.Submit(poseStack.last().copy(), renderType, renderer));
			} else {
				context.submitNodeCollector().submitCustomGeometry(poseStack, renderType, renderer);
			}
		}
	}
}
