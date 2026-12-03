package net.emutils.client.versioned;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.emutils.client.emutils.render.LevelDraw;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/**
 * Fabric's 1.21.11 world render events, as {@link LevelDraw}. Every supported version provides this class with the
 * same method signatures.
 */
public final class VersionedLevelRender {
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
