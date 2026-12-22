package net.emutils.client.versioned;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.emutils.client.emutils.compat.IrisCompat;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.TextRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** Minecraft 26.4 render pipelines and render types used by EMUtils renderers. */
public final class VersionedRenderTypes {
	/** Draws GUI textures with their transparency. */
	public static final GuiPipeline GUI_TEXTURED = GuiPipeline.TEXTURED;
	private static final String LIGHT_LEVEL_NUMBERS = "emutils_light_level_numbers";
	private static final Map<String, RenderPipeline> UNCULLED_TEXT = new ConcurrentHashMap<>();

	private VersionedRenderTypes() {
	}

	/**
	 * Translucent, unculled, textured quads for the light level overlay's digit sprites.
	 *
	 * <p>With Improved Transparency on, Minecraft draws every blended custom geometry submit through its
	 * order-independent transparency passes, each with its own pipeline. Only some core shaders support those passes,
	 * so this uses vanilla's world text pipelines (the same as {@code RenderTypes.text}). Vertices need full-bright
	 * light so the lightmap leaves the digit colors unchanged. Iris gets told to draw it with its text program, since
	 * it skips pipelines it doesn't know when a shader pack is on.
	 */
	public static RenderType lightLevelNumbers(Identifier texture) {
		IrisCompat.shadeLikeVanilla(worldText(null), unculledText(null));
		return RenderType.create(
			LIGHT_LEVEL_NUMBERS,
			RenderSetup.builder(VersionedRenderTypes::unculledText)
				.withTexture("Sampler0", texture)
				.useLightmap()
				.createRenderSetup()
		);
	}

	private static RenderPipeline worldText(@Nullable OitStage stage) {
		return RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD, stage));
	}

	/** Vanilla's world text pipeline for a transparency pass, or for none, also drawing the back of quads. */
	private static RenderPipeline unculledText(@Nullable OitStage stage) {
		return UNCULLED_TEXT.computeIfAbsent(stage == null ? "" : "_" + stage.name().toLowerCase(java.util.Locale.ROOT), suffix -> new Unculled("pipeline/" + LIGHT_LEVEL_NUMBERS + suffix, worldText(stage)));
	}

	/**
	 * Translucent position-color quads for the custom block outline's edges and fill. Vanilla's debug quads have
	 * order-independent transparency pipelines for Improved Transparency, and Iris draws them with a shader pack on.
	 */
	public static RenderType blockOutlineQuads() {
		return RenderTypes.debugQuads();
	}

	private static final class Unculled extends RenderPipeline {
		private Unculled(String location, RenderPipeline base) {
			super(
				Identifier.withDefaultNamespace(location),
				base.getShaders(),
				base.getShaderDefines(),
				base.getBindGroupLayouts(),
				base.getColorTargetStates().toArray(ColorTargetState[]::new),
				base.getDepthStencilState(),
				base.getPolygonMode(),
				false,
				base.getVertexFormatBindings().toArray(VertexFormat[]::new),
				base.getPrimitiveTopology(),
				base.pushConstantSize()
			);
		}
	}
}
