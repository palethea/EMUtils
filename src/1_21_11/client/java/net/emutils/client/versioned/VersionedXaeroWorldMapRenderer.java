package net.emutils.client.versioned;

import net.minecraft.client.renderer.MultiBufferSource;
import org.jspecify.annotations.Nullable;
import xaero.map.element.MapElementGraphics;
import xaero.map.element.render.ElementReader;
import xaero.map.element.render.ElementRenderInfo;
import xaero.map.element.render.ElementRenderProvider;
import xaero.map.element.render.ElementRenderer;
import xaero.map.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.map.mods.gui.Waypoint;
import xaero.map.mods.gui.WaypointRenderContext;
import xaero.map.mods.gui.WaypointRenderer;

/**
 * An element renderer of Xaero's World Map that draws with Xaero's own waypoint renderer. Xaero hands it a buffer class
 * of its own on 26.x and Minecraft's on 1.21.11 (#301), so each version has its own copy of this. Only loaded when
 * Xaero is installed.
 */
public abstract class VersionedXaeroWorldMapRenderer extends ElementRenderer<Waypoint, WaypointRenderContext, WaypointRenderer> {
	protected final WaypointRenderer real;

	protected VersionedXaeroWorldMapRenderer(
		WaypointRenderer real,
		ElementRenderProvider<Waypoint, WaypointRenderContext> provider,
		ElementReader<Waypoint, WaypointRenderContext, WaypointRenderer> reader
	) {
		super(real.getContext(), provider, reader);
		this.real = real;
	}

	/** Called right before Xaero asks for the elements, and with null after drawing them. */
	protected abstract void renderingWith(@Nullable ElementRenderInfo renderInfo);

	@Override
	public final void preRender(ElementRenderInfo renderInfo, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider renderTypes, boolean shadow) {
		real.preRender(renderInfo, buffers, renderTypes, shadow);
		renderingWith(renderInfo);
	}

	@Override
	public final void postRender(ElementRenderInfo renderInfo, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider renderTypes, boolean shadow) {
		real.postRender(renderInfo, buffers, renderTypes, shadow);
		renderingWith(null);
	}

	@Override
	public final void renderElementShadow(
		Waypoint element,
		boolean hovered,
		float optionalScale,
		double partialX,
		double partialY,
		ElementRenderInfo renderInfo,
		MapElementGraphics graphics,
		MultiBufferSource.BufferSource buffers,
		MultiTextureRenderTypeRendererProvider renderTypes
	) {
		real.renderElementShadow(element, hovered, optionalScale, partialX, partialY, renderInfo, graphics, buffers, renderTypes);
	}

	@Override
	public final boolean renderElement(
		Waypoint element,
		boolean hovered,
		double optionalDepth,
		float optionalScale,
		double partialX,
		double partialY,
		ElementRenderInfo renderInfo,
		MapElementGraphics graphics,
		MultiBufferSource.BufferSource buffers,
		MultiTextureRenderTypeRendererProvider renderTypes
	) {
		return real.renderElement(element, hovered, optionalDepth, optionalScale, partialX, partialY, renderInfo, graphics, buffers, renderTypes);
	}
}
