package net.emutils.client.versioned.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.emutils.tweaks.FreeCameraManager;
import net.emutils.client.emutils.tweaks.LowFire;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** No Fire Overlay and Low Fire Overlay, and no flames over Free Camera's view. */
@Mixin(ScreenEffectRenderer.class)
public abstract class FireOverlayMixin {
	@Redirect(
		method = "renderScreenEffect",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
		)
	)
	private static void emutils$skipFireOverlay(PoseStack matrices, MultiBufferSource bufferSource, TextureAtlasSprite sprite) {
		EMUtilsConfig config = EMUtilsClient.config();
		if (FreeCameraManager.hidesPlayerOverlays() || config != null && config.tweakNoFireOverlay()) {
			return;
		}

		if (config != null && config.tweakLowFireOverlay()) {
			matrices.pushPose();
			LowFire.lower(matrices);
			FireOverlayAccessor.emutils$renderFire(matrices, bufferSource, sprite);
			matrices.popPose();
			return;
		}

		FireOverlayAccessor.emutils$renderFire(matrices, bufferSource, sprite);
	}
}
