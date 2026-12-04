package net.emutils.client.emutils.compat;

import net.emutils.client.versioned.VersionedScreens;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import org.jspecify.annotations.Nullable;

/**
 * The client's screen, HUD, toasts and camera, wherever the version keeps them (see {@link VersionedScreens}).
 * Direct calls, never reflection by name: names looked up at runtime aren't remapped, so on an obfuscated
 * version (1.21.11) such a lookup finds nothing in the real game (#279).
 */
public final class MinecraftClientCompat {
	private MinecraftClientCompat() {
	}

	public static @Nullable Screen screen(Minecraft client) {
		return VersionedScreens.screen(client);
	}

	public static ChatComponent chat(Minecraft client) {
		return VersionedScreens.hud(client).getChat();
	}

	public static int guiTicks(Minecraft client) {
		return VersionedScreens.hud(client).getGuiTicks();
	}

	public static boolean isHudHidden(Minecraft client) {
		return VersionedScreens.hudHidden(client);
	}

	public static ToastManager toastManager(Minecraft client) {
		return VersionedScreens.toastManager(client);
	}

	public static void setOverlay(Minecraft client, @Nullable Overlay overlay) {
		VersionedScreens.setOverlay(client, overlay);
	}

	public static Camera mainCamera(Minecraft client) {
		return client.gameRenderer.mainCamera();
	}

	public static Camera mainCamera(GameRenderer gameRenderer) {
		return gameRenderer.mainCamera();
	}
}
