package net.emutils.client.mixin;

import net.emutils.client.emutils.tweaks.SmallTotem;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
public abstract class InGameOverlayRendererMixin {
	/** Small Totem (#193): the totem pop is scaled once, to 0.8; the setting scales that down further. The held totem is scaled in FirstPersonHeldItemMixin. */
	@WrapOperation(
		method = "renderItemActivationAnimation",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V")
	)
	private void emutils$shrinkTotem(PoseStack matrices, float x, float y, float z, Operation<Void> original) {
		float factor = SmallTotem.scale();
		original.call(matrices, x * factor, y * factor, z * factor);
	}
}
