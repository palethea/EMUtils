package net.emutils.client.versioned;

import net.emutils.client.versioned.mixin.HoveredSlotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/**
 * Minecraft 1.21.11 vanilla screens whose constructors differ between versions. Every supported version
 * provides this class with the same method signatures.
 */
public final class VersionedScreens {
	private VersionedScreens() {
	}

	/** Minecraft's Options screen. */
	public static Screen options(@Nullable Screen parent, Minecraft client) {
		return new OptionsScreen(parent, client.options);
	}

	/** The in-game HUD: on 1.21.11 that's {@code Minecraft.gui} itself (named {@code Hud} here, as in 26.x). */
	public static Hud hud(Minecraft client) {
		return client.gui;
	}

	/** The screen open, or null in game. */
	public static @Nullable Screen screen(Minecraft client) {
		return client.screen;
	}

	public static ToastManager toastManager(Minecraft client) {
		return client.getToastManager();
	}

	public static void setOverlay(Minecraft client, @Nullable Overlay overlay) {
		client.setOverlay(overlay);
	}

	/** Whether the HUD is hidden with F1; on 1.21.11 that's an option, not part of the HUD. */
	public static boolean hudHidden(Minecraft client) {
		return client.options.hideGui;
	}

	/** Draws {@code screen} with its background, as if the mouse were nowhere near it. */
	public static void drawWithoutMouse(Screen screen, GuiGraphicsExtractor context, float delta) {
		screen.extractRenderStateWithTooltipAndSubtitles(context, Integer.MIN_VALUE / 2, Integer.MIN_VALUE / 2, delta);
	}

	/** Draws a vanilla widget that isn't part of a screen. */
	public static void drawWidget(AbstractWidget widget, GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		widget.extractRenderState(context, mouseX, mouseY, delta);
	}

	/** The mouse position screens are drawn with. */
	public static int mouseX(GuiGraphicsExtractor context) {
		Minecraft client = Minecraft.getInstance();
		return (int) client.mouseHandler.getScaledXPos(client.getWindow());
	}

	public static int mouseY(GuiGraphicsExtractor context) {
		Minecraft client = Minecraft.getInstance();
		return (int) client.mouseHandler.getScaledYPos(client.getWindow());
	}

	public static boolean isVisible(AbstractWidget widget) {
		return widget.visible;
	}

	public static void setVisible(AbstractWidget widget, boolean visible) {
		widget.visible = visible;
	}

	/** The slot under the mouse, or null. */
	public static @Nullable Slot hoveredSlot(AbstractContainerScreen<?> screen) {
		return ((HoveredSlotAccessor) screen).emutils$getHoveredSlot();
	}
}
