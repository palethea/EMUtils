package net.emutils.client.versioned;

import net.minecraft.client.renderer.MultiBufferSource;
import org.jspecify.annotations.Nullable;
import xaero.common.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.hud.minimap.element.render.MinimapElementGraphics;
import xaero.hud.minimap.element.render.MinimapElementReader;
import xaero.hud.minimap.element.render.MinimapElementRenderInfo;
import xaero.hud.minimap.element.render.MinimapElementRenderProvider;
import xaero.hud.minimap.element.render.MinimapElementRenderer;

/**
 * An element renderer of Xaero's Minimap. Xaero hands it a buffer class of its own on 26.x and Minecraft's on 1.21.11
 * (#301), which EMUtils doesn't use, so each version has its own copy of this. Only loaded when Xaero is installed.
 */
public abstract class VersionedXaeroMinimapRenderer<E, C> extends MinimapElementRenderer<E, C> {
	protected VersionedXaeroMinimapRenderer(MinimapElementReader<E, C> reader, MinimapElementRenderProvider<E, C> provider, C context) {
		super(reader, provider, context);
	}

	/** Draws an element at the origin; returns whether it drew anything. */
	protected abstract boolean draw(E element, boolean outOfBounds, double depth, float optionalScale, MinimapElementRenderInfo renderInfo, MinimapElementGraphics graphics);

	/** Called right before Xaero asks for the elements, and with null after drawing them. */
	protected abstract void renderingWith(@Nullable MinimapElementRenderInfo renderInfo);

	@Override
	public final boolean renderElement(
		E element,
		boolean highlighted,
		boolean outOfBounds,
		double depth,
		float optionalScale,
		double partialX,
		double partialZ,
		MinimapElementRenderInfo renderInfo,
		MinimapElementGraphics graphics,
		MultiBufferSource.BufferSource buffers
	) {
		return draw(element, outOfBounds, depth, optionalScale, renderInfo, graphics);
	}

	@Override
	public final void preRender(MinimapElementRenderInfo renderInfo, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider renderTypes) {
		renderingWith(renderInfo);
	}

	@Override
	public final void postRender(MinimapElementRenderInfo renderInfo, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider renderTypes) {
		renderingWith(null);
	}
}
