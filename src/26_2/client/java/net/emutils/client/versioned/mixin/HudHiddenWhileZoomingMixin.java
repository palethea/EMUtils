package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.emutils.client.EMUtilsClient;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Zoom's Hide HUD reuses the checks that hide the HUD with F1. The first marks the render state, the others gate the HUD parts. */
@Mixin(Hud.class)
public abstract class HudHiddenWhileZoomingMixin {
	@ModifyExpressionValue(
		method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Hud;isHidden:Z", ordinal = 0)
	)
	private boolean emutils$hideHudWhileZoomingRenderState(boolean hidden) {
		return EMUtilsClient.zoom() == null
			? hidden
			: EMUtilsClient.zoom().shouldHideHudWhileZooming(hidden);
	}

	@ModifyExpressionValue(
		method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Hud;isHidden:Z", ordinal = 1)
	)
	private boolean emutils$hideHudWhileZoomingFirstGate(boolean hidden) {
		return EMUtilsClient.zoom() == null
			? hidden
			: EMUtilsClient.zoom().shouldHideHudWhileZooming(hidden);
	}

	@ModifyExpressionValue(
		method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Hud;isHidden:Z", ordinal = 2)
	)
	private boolean emutils$hideHudWhileZoomingSecondGate(boolean hidden) {
		return EMUtilsClient.zoom() == null
			? hidden
			: EMUtilsClient.zoom().shouldHideHudWhileZooming(hidden);
	}
}
