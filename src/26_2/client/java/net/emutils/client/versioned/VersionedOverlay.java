package net.emutils.client.versioned;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Overlay;

/** An overlay EMUtils draws itself. Since 26.4 the mouse and frame time come from the graphics, not as parameters. */
public abstract class VersionedOverlay extends Overlay {
	protected abstract void drawOverlay(GuiGraphicsExtractor context, float delta);

	@Override
	public final void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		drawOverlay(context, delta);
	}
}
