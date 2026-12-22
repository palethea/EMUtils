package net.emutils.client.versioned;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A screen EMUtils draws itself. Since 26.4 the mouse and frame time come from the graphics, not as parameters. */
public abstract class VersionedScreen extends Screen {
	protected VersionedScreen(Component title) {
		super(title);
	}

	/** Draws the screen; by default its widgets. */
	protected void drawScreen(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractRenderState(context, mouseX, mouseY, delta);
	}

	/** Draws what's behind the screen; by default vanilla's background. */
	protected void drawBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractBackground(context, mouseX, mouseY, delta);
	}

	@Override
	public final void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		drawScreen(context, mouseX, mouseY, delta);
	}

	@Override
	public final void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		drawBackground(context, mouseX, mouseY, delta);
	}
}
