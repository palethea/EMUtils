package net.emutils.client.versioned.mixin;

import net.emutils.client.emutils.tweaks.FreeCameraManager;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Free Camera: keeps the view clear of blocks. Since 26.4 vanilla looks for a block to cover the screen with
 * at the camera instead of at the player, so the free camera would go dark in every block it flies through (#302).
 */
@Mixin(LevelExtractor.class)
public abstract class FreeCameraBlockOverlayMixin {
	@Inject(method = "getViewBlockingState", at = @At("HEAD"), cancellable = true)
	private static void emutils$keepFreeCameraViewClear(CallbackInfoReturnable<BlockState> cir) {
		if (FreeCameraManager.hidesPlayerOverlays()) {
			cir.setReturnValue(null);
		}
	}
}
