package net.emutils.client.versioned.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.emutils.client.emutils.debug.BackgroundLaunch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Automated test launches leave the real mouse alone (#308). SDL moves the cursor to the middle of the window whenever a
 * screen opens or closes, even when that window is hidden; GLFW, before 26.3, only does so for the focused window.
 */
@Mixin(InputConstants.class)
public abstract class BackgroundMouseMixin {
	@Inject(method = {"grabMouse", "releaseMouse"}, at = @At("HEAD"), cancellable = true, require = 2)
	private static void emutils$leaveMouseAlone(CallbackInfo ci) {
		if (BackgroundLaunch.active()) {
			ci.cancel();
		}
	}
}
