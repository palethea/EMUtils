package net.emutils.client.versioned;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.emutils.client.emutils.render.BlockOutlineTarget;
import net.emutils.client.emutils.render.LevelDraw;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Fabric's 1.21.11 world render events, as {@link LevelDraw}. Every supported version provides this class with the
 * same method signatures.
 */
public final class VersionedLevelRender {
	private static final ThreadLocal<Quaternionf> QUATERNION = ThreadLocal.withInitial(Quaternionf::new);

	private VersionedLevelRender() {
	}

	/**
	 * While the frame collects what it draws: 1.21.11's {@code BEFORE_ENTITIES} runs just before entities are
	 * submitted, so what's submitted here is drawn with them.
	 */
	public static void collectSubmits(Consumer<LevelDraw> listener) {
		WorldRenderEvents.BEFORE_ENTITIES.register(context -> listener.accept(new Queued(context)));
	}

	/**
	 * After translucent terrain such as water. 1.21.11's submissions are drawn before translucent terrain, so this
	 * draws into the buffer source at {@code END_MAIN}, which is flushed right after it.
	 */
	public static void afterTranslucentTerrain(Consumer<LevelDraw> listener) {
		WorldRenderEvents.END_MAIN.register(context -> listener.accept(new Immediate(context)));
	}

	/**
	 * Before vanilla draws the outline around the block looked at; returning false skips vanilla's. 1.21.11 draws the
	 * outline straight into the buffer source, so this does too.
	 */
	public static void beforeBlockOutline(BiPredicate<LevelDraw, BlockOutlineTarget> listener) {
		WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> listener.test(new Immediate(context), new BlockOutlineTarget(state.pos(), state.shape())));
	}

	/** The camera's view rotation, the matrix that turns camera-relative positions into view space, into {@code dest}. */
	public static Matrix4f viewRotation(CameraRenderState camera, Matrix4f dest) {
		// 26.x keeps this matrix in the camera state; 1.21.11 builds it the same way in GameRenderer.
		return dest.rotation(QUATERNION.get().set(camera.orientation).conjugate());
	}

	private record Queued(WorldRenderContext context) implements LevelDraw {
		@Override
		public PoseStack poseStack() {
			return context.matrices();
		}

		@Override
		public LevelRenderState levelState() {
			return context.worldState();
		}

		@Override
		public GameRenderer gameRenderer() {
			return context.gameRenderer();
		}

		@Override
		public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
			context.commandQueue().submitCustomGeometry(poseStack, renderType, renderer);
		}
	}

	private record Immediate(WorldRenderContext context) implements LevelDraw {
		@Override
		public PoseStack poseStack() {
			return context.matrices();
		}

		@Override
		public LevelRenderState levelState() {
			return context.worldState();
		}

		@Override
		public GameRenderer gameRenderer() {
			return context.gameRenderer();
		}

		@Override
		public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
			renderer.render(poseStack.last(), context.consumers().getBuffer(renderType));
		}
	}
}
