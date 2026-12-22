package net.emutils.client.versioned;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.emutils.client.emutils.compat.IrisCompat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/** Minecraft 26.3 render pipelines and render types used by EMUtils renderers. */
public final class VersionedRenderTypes {
	/** Draws GUI textures with their transparency. */
	public static final RenderPipeline GUI_TEXTURED = RenderPipelines.GUI_TEXTURED;

	private VersionedRenderTypes() {
	}

	/**
	 * Translucent, unculled, textured quads for the light level overlay's digit sprites.
	 *
	 * <p>With Improved Transparency on, 26.3 draws every blended custom geometry submit through its
	 * order-independent transparency passes and fails for render types without OIT pipelines. Only
	 * some core shaders support those passes, so this uses vanilla's world text shaders (the same
	 * setup as {@code RenderTypes.text}) instead of {@code position_tex_color}. Vertices need
	 * full-bright light so the lightmap leaves the digit colors unchanged. Iris gets told to draw it
	 * with its text program, since it skips pipelines it doesn't know when a shader pack is on.
	 */
	public static RenderType lightLevelNumbers(Identifier texture) {
		RenderPipeline pipeline = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
			.withLocation("pipeline/emutils_light_level_numbers")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withCull(false)
			.build());
		OitPipelineSet oitPipelines = RenderPipelines.register(OitPipelineSet.builder(
			"emutils_light_level_numbers",
			RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET).withCull(false)
		).build());
		IrisCompat.shadeLikeVanilla(RenderPipelines.TEXT, pipeline);
		return RenderType.create(
			"emutils_light_level_numbers",
			RenderSetup.builder(pipeline)
				.setOitPipelines(oitPipelines)
				.withTexture("Sampler0", texture)
				.useLightmap()
				.createRenderSetup()
		);
	}

	private static boolean blockOutlineShaded;

	/**
	 * Translucent position-color quads for the custom block outline's edges and fill. Vanilla's debug quads have
	 * order-independent transparency pipelines for Improved Transparency. Iris for 26.3 has no program for them and
	 * skips them with a shader pack on, so it gets told to use lightning's, which has the same vertices (#299).
	 */
	public static RenderType blockOutlineQuads() {
		if (!blockOutlineShaded) {
			blockOutlineShaded = true;
			IrisCompat.shadeLikeVanilla(RenderPipelines.LIGHTNING, RenderPipelines.DEBUG_QUADS);
		}
		return net.minecraft.client.renderer.rendertype.RenderTypes.debugQuads();
	}
}
