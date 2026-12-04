package net.emutils.client.versioned.inject;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/**
 * The screen methods of 26.x's {@code Gui}, on 1.21.11's {@code Gui} (named {@code Hud} here, as in 26.x). 26.x moved
 * the current screen and overlay from {@code Minecraft} into {@code Gui}; on 1.21.11 they still live in
 * {@code Minecraft}, so these hand over to it. Injected by Loom and implemented by {@code HudScreensMixin}.
 */
public interface HudScreens {
	default @Nullable Screen screen() {
		return Minecraft.getInstance().screen;
	}

	default void setScreen(@Nullable Screen screen) {
		Minecraft.getInstance().setScreen(screen);
	}

	default @Nullable Overlay overlay() {
		return Minecraft.getInstance().getOverlay();
	}

	default void setOverlay(@Nullable Overlay overlay) {
		Minecraft.getInstance().setOverlay(overlay);
	}
}
