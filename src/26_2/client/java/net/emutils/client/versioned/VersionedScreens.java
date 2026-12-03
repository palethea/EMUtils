package net.emutils.client.versioned;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import org.jspecify.annotations.Nullable;

/**
 * Minecraft 26.2 vanilla screens whose constructors differ between versions. Every supported version
 * provides this class with the same method signatures.
 */
public final class VersionedScreens {
	private VersionedScreens() {
	}

	/** Minecraft's Options screen; 26.2 also needs to know whether it's opened from a world. */
	public static Screen options(@Nullable Screen parent, Minecraft client) {
		return new OptionsScreen(parent, client.options, client.level != null);
	}

	/** The in-game HUD: on 26.x a part of the screen manager, {@code Minecraft.gui}. */
	public static Hud hud(Minecraft client) {
		return client.gui.hud;
	}
}
