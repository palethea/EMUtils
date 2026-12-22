package net.emutils.client.versioned.mixin;

import net.emutils.client.emutils.tweaks.FreeCameraManager;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Free Camera: keeps the view clear of blocks. Vanilla covers the screen with the block the player is stuck in,
 * which is not where the free camera is (#303).
 */
@Mixin(ScreenEffectRenderer.class)
public abstract class FreeCameraBlockOverlayMixin {
	@Inject(method = "getViewBlockingState", at = @At("HEAD"), cancellable = true)
	private static void emutils$keepFreeCameraViewClear(CallbackInfoReturnable<BlockState> cir) {
		if (FreeCameraManager.hidesPlayerOverlays()) {
			cir.setReturnValue(null);
		}
	}
}
