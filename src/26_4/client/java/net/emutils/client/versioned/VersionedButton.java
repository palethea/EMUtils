package net.emutils.client.versioned;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A button EMUtils draws itself. Since 26.4 the mouse and frame time come from the graphics, not as parameters. */
public abstract class VersionedButton extends Button {
	protected VersionedButton(int x, int y, int width, int height, Component message, OnPress onPress) {
		super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
	}

	protected abstract void drawButton(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta);

	@Override
	protected final void extractContents(GuiGraphicsExtractor context) {
		drawButton(context, context.mouseX(), context.mouseY(), context.partialTicks());
	}
}
