package net.emutils.client.versioned;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import net.emutils.client.emutils.compat.IrisCompat;
import net.emutils.client.versioned.mixin.RenderPipelinesAccessor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/** Minecraft 26.2 render pipelines and render types used by EMUtils renderers. */
public final class VersionedRenderTypes {
	/** Draws GUI textures with their transparency. */
	public static final RenderPipeline GUI_TEXTURED = RenderPipelines.GUI_TEXTURED;

	private VersionedRenderTypes() {
	}

	/**
	 * Translucent, unculled, textured quads for the light level overlay's digit sprites.
	 *
	 * <p>Built from vanilla's world text setup (the same as {@code RenderTypes.text}) so Iris can
	 * draw it with its text program when a shader pack is on. Vertices need full-bright light so
	 * the lightmap leaves the digit colors unchanged.
	 */
	public static RenderType lightLevelNumbers(Identifier texture) {
		RenderPipeline pipeline = RenderPipelines.register(RenderPipeline.builder(RenderPipelinesAccessor.emutils$worldTextSnippet())
			.withLocation("pipeline/emutils_light_level_numbers")
			.withVertexShader("core/text")
			.withFragmentShader("core/text")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withCull(false)
			.build());
		IrisCompat.shadeLikeVanilla(RenderPipelines.TEXT, pipeline);
		return RenderType.create(
			"emutils_light_level_numbers",
			RenderSetup.builder(pipeline)
				.withTexture("Sampler0", texture)
				.useLightmap()
				.createRenderSetup()
		);
	}

	private static RenderType blockOutlineQuads;

	/**
	 * Translucent position-color quads for the custom block outline's edges and fill: vanilla's text background
	 * setup, which Iris draws with a shader pack on (it skips vanilla's debug quads), but without writing depth.
	 * Vanilla's text background writes depth, so the fill, just outside the block's faces, hid the breaking cracks
	 * drawn on them after it. Vertices need full-bright light so the lightmap leaves the colors unchanged, and must
	 * face the camera, as it culls back faces.
	 */
	public static RenderType blockOutlineQuads() {
		if (blockOutlineQuads == null) {
			// Built like RenderPipelines.TEXT_BACKGROUND, with depth writes off. Its depth test stays the default one: 26.2
			// uses reversed depth, so that is greater-or-equal.
			RenderPipeline pipeline = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
				.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
				.withBindGroupLayout(BindGroupLayouts.FOG)
				.withLocation("pipeline/emutils_block_outline")
				.withVertexShader("core/text_background")
				.withFragmentShader("core/text_background")
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
				.withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false))
				.withBindGroupLayout(BindGroupLayouts.SAMPLER2)
				.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_LIGHTMAP)
				.withPrimitiveTopology(PrimitiveTopology.QUADS)
				.build());
			IrisCompat.shadeLikeVanilla(RenderPipelines.TEXT_BACKGROUND, pipeline);
			blockOutlineQuads = RenderType.create(
				"emutils_block_outline",
				RenderSetup.builder(pipeline).useLightmap().sortOnUpload().createRenderSetup()
			);
		}
		return blockOutlineQuads;
	}
}
