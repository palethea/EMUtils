package net.emutils.client.mixin;

import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
public abstract class InGameOverlayRendererMixin {
	/** Small Totem (#193): the totem pop is scaled once, to 0.8; the setting scales that down further. */
	@WrapOperation(
		method = "renderItemActivationAnimation",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V")
	)
	private void emutils$shrinkTotem(PoseStack matrices, float x, float y, float z, Operation<Void> original) {
		EMUtilsConfig config = EMUtilsClient.config();
		float factor = config != null && config.tweakSmallTotem() ? config.smallTotemSize() / 100.0F : 1.0F;
		original.call(matrices, x * factor, y * factor, z * factor);
	}
}
