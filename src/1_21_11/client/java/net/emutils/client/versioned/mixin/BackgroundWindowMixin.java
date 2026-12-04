package net.emutils.client.versioned.mixin;

import com.mojang.blaze3d.platform.Window;
import net.emutils.client.emutils.debug.BackgroundLaunch;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Automated test launches open their window in the background, without taking focus from what the user is
 * doing. 26.3+ does this through SDL's hint in build.gradle; on GLFW the window stays hidden. On 1.21.11 the constructor creates the window.
 */
@Mixin(Window.class)
public abstract class BackgroundWindowMixin {
	@Inject(
		method = "<init>",
		at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", remap = false)
	)
	private void emutils$openWithoutFocus(CallbackInfo ci) {
		if (BackgroundLaunch.active()) {
			// Hidden: a shown window can still be brought to the front on Windows. The game draws to its
			// own render target, so the smoke checks and snapshots work the same without a visible window.
			GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
			GLFW.glfwWindowHint(GLFW.GLFW_FOCUS_ON_SHOW, GLFW.GLFW_FALSE);
			GLFW.glfwWindowHint(GLFW.GLFW_FOCUSED, GLFW.GLFW_FALSE);
		}
	}
}
