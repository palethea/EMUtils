package net.emutils.client.emutils.debug;

import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

/**
 * Mouse input for the UI snapshots, sent to a screen the way the game sends it: through Fabric API's screen mouse
 * events, as its {@code MouseHandler} mixin does, then the screen. Mods like Mouse Tweaks handle container screens
 * through those events, so the tests see what they do (#285).
 */
final class ScreenMouse {
	private ScreenMouse() {
	}

	static boolean click(Screen screen, MouseButtonEvent event) {
		useMouse();
		if (!ScreenMouseEvents.allowMouseClick(screen).invoker().allowMouseClick(screen, event)) {
			return true;
		}
		ScreenMouseEvents.beforeMouseClick(screen).invoker().beforeMouseClick(screen, event);
		boolean result = screen.mouseClicked(event, false);
		return result | ScreenMouseEvents.afterMouseClick(screen).invoker().afterMouseClick(screen, event, result);
	}

	static boolean drag(Screen screen, MouseButtonEvent event, double dx, double dy) {
		useMouse();
		if (!ScreenMouseEvents.allowMouseDrag(screen).invoker().allowMouseDrag(screen, event, dx, dy)) {
			return true;
		}
		ScreenMouseEvents.beforeMouseDrag(screen).invoker().beforeMouseDrag(screen, event, dx, dy);
		boolean result = screen.mouseDragged(event, dx, dy);
		return result | ScreenMouseEvents.afterMouseDrag(screen).invoker().afterMouseDrag(screen, event, dx, dy, result);
	}

	static boolean release(Screen screen, MouseButtonEvent event) {
		useMouse();
		if (!ScreenMouseEvents.allowMouseRelease(screen).invoker().allowMouseRelease(screen, event)) {
			return true;
		}
		ScreenMouseEvents.beforeMouseRelease(screen).invoker().beforeMouseRelease(screen, event);
		boolean result = screen.mouseReleased(event);
		return result | ScreenMouseEvents.afterMouseRelease(screen).invoker().afterMouseRelease(screen, event, result);
	}

	/** The game notes that the mouse is in use; since 26.4 widgets ignore it otherwise. */
	private static void useMouse() {
		Minecraft.getInstance().setLastInputType(InputType.MOUSE);
	}
}
