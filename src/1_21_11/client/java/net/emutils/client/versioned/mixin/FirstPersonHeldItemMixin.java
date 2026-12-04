package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.emutils.client.emutils.tweaks.LowShield;
import net.emutils.client.emutils.tweaks.LowTotem;
import net.emutils.client.emutils.tweaks.SmallTotem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Low Shield and Low Totem (#193): moves the hand that holds a shield or a totem down; Small Totem draws a held totem smaller. Minecraft 26.2's first-person renderer. */
@Mixin(ItemInHandRenderer.class)
public abstract class FirstPersonHeldItemMixin {
	@WrapMethod(method = "renderArmWithItem")
	private void emutils$lowerShield(
		AbstractClientPlayer player,
		float frameInterp,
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
			original.call(player, frameInterp, xRot, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
			return;
		}
		poseStack.pushPose();
		try {
			poseStack.translate(0.0F, -offset, 0.0F);
			original.call(player, frameInterp, xRot, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
		} finally {
			poseStack.popPose();
		}
	}

	/** Small Totem (#193): scales the held totem around its place in the hand, after the arm's transforms. */
	@WrapOperation(
		method = "renderArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
		)
	)
	private void emutils$shrinkHeldTotem(
		ItemInHandRenderer renderer,
		LivingEntity entity,
		ItemStack stack,
		ItemDisplayContext displayContext,
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		Operation<Void> original
	) {
		float scale = SmallTotem.heldScale(stack);
		if (scale >= 1.0F) {
			original.call(renderer, entity, stack, displayContext, poseStack, submitNodeCollector, lightCoords);
			return;
		}
		poseStack.pushPose();
		try {
			poseStack.scale(scale, scale, scale);
			original.call(renderer, entity, stack, displayContext, poseStack, submitNodeCollector, lightCoords);
		} finally {
			poseStack.popPose();
		}
	}
}
