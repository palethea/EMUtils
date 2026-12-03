package net.emutils.client.versioned.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.emutils.client.EMUtilsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Clear Underwater: skips the underwater screen overlay. */
@Mixin(ScreenEffectRenderer.class)
public abstract class UnderwaterOverlayMixin {
	@Shadow
	private static void renderWater(Minecraft client, PoseStack poseStack, MultiBufferSource bufferSource) {
	}

	@Redirect(
		method = "renderScreenEffect",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderWater(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"
		)
	)
	private static void emutils$skipUnderwaterOverlay(Minecraft client, PoseStack poseStack, MultiBufferSource bufferSource) {
		if (EMUtilsClient.config().tweakClearUnderwater()) {
			return;
		}

		renderWater(client, poseStack, bufferSource);
	}
}
