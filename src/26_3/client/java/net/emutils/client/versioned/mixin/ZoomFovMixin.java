package net.emutils.client.versioned.mixin;

import net.emutils.client.EMUtilsClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zoom and Free Camera's field of view, applied where the camera works out its field of view. */
@Mixin(Camera.class)
public abstract class ZoomFovMixin {
	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void emutils$applyZoom(float partialTicks, CallbackInfoReturnable<Float> cir) {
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
