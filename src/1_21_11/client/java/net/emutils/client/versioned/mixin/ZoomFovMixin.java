package net.emutils.client.versioned.mixin;

import net.emutils.client.EMUtilsClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Zoom and Free Camera's field of view. On 1.21.11 the game renderer works out the field of view; it is
 * asked without the FOV setting for the hand, which stays as it is.
 */
@Mixin(GameRenderer.class)
public abstract class ZoomFovMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void emutils$applyZoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
		if (!useFovSetting) {
			return;
		}
		float fov = cir.getReturnValue();
		// Free Camera's own FOV replaces the base FOV, and zooming still works on top of it.
		if (EMUtilsClient.tweaks() != null) {
			fov = EMUtilsClient.tweaks().freeCamera().fov(fov);
		}
		if (EMUtilsClient.zoom() != null && EMUtilsClient.zoom().isZoomEffectActive()) {
			fov /= EMUtilsClient.zoom().zoomDivisor();
		}
		cir.setReturnValue(fov);
	}
}
