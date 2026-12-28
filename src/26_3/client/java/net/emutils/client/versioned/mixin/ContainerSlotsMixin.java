package net.emutils.client.versioned.mixin;

import java.util.List;
import java.util.Optional;
import net.emutils.client.emutils.inventory.ContainerSlotHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hooks {@link ContainerSlotHooks} into container slots, which the container screen itself handles before 26.4. */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerSlotsMixin<T extends AbstractContainerMenu> {
	/** extractTooltip's only tooltip call, with its descriptor so it remaps on obfuscated versions. */
	@Unique
	private static final String TOOLTIP_CALL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;Z)V";

	@Shadow
	protected @Nullable Slot hoveredSlot;

	@Shadow
	protected T menu;

	@ModifyArg(method = "extractTooltip", at = @At(value = "INVOKE", target = TOOLTIP_CALL), index = 1)
	private List<Component> emutils$tooltipLines(List<Component> lines) {
		return ContainerSlotHooks.tooltipLines(emutils$hoveredItem(), lines);
	}

	@ModifyArg(method = "extractTooltip", at = @At(value = "INVOKE", target = TOOLTIP_CALL), index = 2)
	private Optional<TooltipComponent> emutils$tooltipImage(Optional<TooltipComponent> image) {
		return ContainerSlotHooks.tooltipImage(emutils$hoveredItem(), image);
	}

	@Unique
	private ItemStack emutils$hoveredItem() {
		return hoveredSlot == null ? ItemStack.EMPTY : hoveredSlot.getItem();
	}

	@Inject(method = "extractSlot", at = @At("HEAD"))
	private void emutils$drawBehindItem(GuiGraphicsExtractor context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
		ContainerSlotHooks.drawBehindItem(context, menu, slot);
	}

	@Inject(method = "extractSlot", at = @At("TAIL"))
	private void emutils$drawSlot(GuiGraphicsExtractor context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
		ContainerSlotHooks.drawSlot((Screen) (Object) this, context, menu, slot);
	}

	@Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"), cancellable = true)
	private void emutils$guardClick(@Nullable Slot slot, int slotId, int button, ContainerInput action, CallbackInfo ci) {
		if (ContainerSlotHooks.stopsContainerClick(menu, slot, button, action)) {
			ci.cancel();
		}
	}
}
