package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Optional;
import net.emutils.client.emutils.inventory.ContainerSlotHooks;
import net.emutils.client.versioned.SlotTooltips;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The shulker box, bundle and food previews in the tooltips of container slots, not of other items. */
@Mixin(Tooltip.class)
public abstract class SlotTooltipMixin {
	@Unique
	private static final String CREATE = "createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;";

	@ModifyVariable(method = CREATE, at = @At("HEAD"), argsOnly = true)
	private static List<Component> emutils$tooltipLines(List<Component> lines, @Local(argsOnly = true) ItemStack stack) {
		return SlotTooltips.creating ? ContainerSlotHooks.tooltipLines(stack, lines) : lines;
	}

	@ModifyExpressionValue(method = CREATE, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getTooltipImage()Ljava/util/Optional;"))
	private static Optional<TooltipComponent> emutils$tooltipImage(Optional<TooltipComponent> image, @Local(argsOnly = true) ItemStack stack) {
		return SlotTooltips.creating ? ContainerSlotHooks.tooltipImage(stack, image) : image;
	}
}
