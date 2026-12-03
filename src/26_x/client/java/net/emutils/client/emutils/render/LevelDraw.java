package net.emutils.client.emutils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/**
 * What the world renderers (beacon radius, light levels, waypoint beams) draw with during a frame. Fabric's level
 * render events differ between versions, so {@code VersionedLevelRender} hands them this instead.
 */
public interface LevelDraw {
	PoseStack poseStack();

	LevelRenderState levelState();

	GameRenderer gameRenderer();

	/** Draws custom geometry with {@code renderType} in this frame. */
	void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer);
}
