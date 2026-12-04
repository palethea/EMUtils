package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.emutils.client.emutils.tweaks.LowShield;
import net.emutils.client.emutils.tweaks.LowTotem;
import net.emutils.client.emutils.tweaks.SmallTotem;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Low Shield and Low Totem (#193): moves the hand that holds a shield or a totem down; Small Totem draws a held totem smaller. Minecraft 26.3's first-person renderer. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHeldItemMixin {
	@WrapMethod(method = "submitArmWithItem")
	private void emutils$lowerShield(
		PlayerRenderState playerState,
		FirstPersonHandsAndItemsRenderState state,
		float partialTicks,
		float xRot,
		InteractionHand hand,
		float attack,
		ItemStack itemStack,
		float inverseArmHeight,
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		Operation<Void> original
	) {
		float offset = LowShield.offset(hand, itemStack) + LowTotem.offset(itemStack);
		if (offset <= 0.0F) {
			original.call(playerState, state, partialTicks, xRot, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
			return;
		}
		poseStack.pushPose();
		try {
			poseStack.translate(0.0F, -offset, 0.0F);
			original.call(playerState, state, partialTicks, xRot, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
		} finally {
			poseStack.popPose();
		}
	}

	/** Small Totem (#193): scales the held totem around its place in the hand, after the arm's transforms. */
	@WrapOperation(
		method = "submitArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
		)
	)
	private void emutils$shrinkHeldTotem(
		ItemStackRenderState itemState,
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		int overlayCoords,
		int outlineColor,
		Operation<Void> original,
		@Local(argsOnly = true) ItemStack itemStack
	) {
		float scale = SmallTotem.heldScale(itemStack);
		if (scale >= 1.0F) {
			original.call(itemState, poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
			return;
		}
		poseStack.pushPose();
		try {
			poseStack.scale(scale, scale, scale);
			original.call(itemState, poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
		} finally {
			poseStack.popPose();
		}
	}
}
