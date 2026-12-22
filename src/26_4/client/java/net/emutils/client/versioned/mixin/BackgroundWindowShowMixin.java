package net.emutils.client.versioned.mixin;

import com.mojang.blaze3d.platform.Window;
import net.emutils.client.emutils.debug.BackgroundLaunch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Automated launches keep the window hidden: 26.4 opens it hidden and shows it once it has something to draw. */
@Mixin(Window.class)
public abstract class BackgroundWindowShowMixin {
	@Inject(method = "show", at = @At("HEAD"), cancellable = true)
	private void emutils$stayHidden(CallbackInfo ci) {
		if (BackgroundLaunch.active()) {
			ci.cancel();
		}
	}
}
