package net.emutils.client.versioned;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/** A widget EMUtils draws itself. Since 26.4 the mouse and frame time come from the graphics, not as parameters. */
public abstract class VersionedWidget extends AbstractWidget {
	protected VersionedWidget(int x, int y, int width, int height, Component message) {
		super(x, y, width, height, message);
	}

	protected abstract void drawWidget(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta);

	/** Whether typed keys are for this widget right now, so the screen doesn't act on them. */
	protected boolean takesTyping() {
		return false;
	}

	@Override
	public boolean capturesInput() {
		return takesTyping();
	}

	@Override
	protected final void extractWidgetRenderState(GuiGraphicsExtractor context) {
		drawWidget(context, context.mouseX(), context.mouseY(), context.partialTicks());
	}
}
