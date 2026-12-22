package net.emutils.client.versioned.mixin;

import net.emutils.client.emutils.inventory.ContainerSlotHooks;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The creative inventory handles slot clicks itself. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeSlotsMixin {
	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"), cancellable = true)
	private void emutils$guardClick(@Nullable SlotWidget widget, int slotId, int button, ContainerInput action, CallbackInfo ci) {
		if (ContainerSlotHooks.stopsClick(((AbstractContainerScreen<?>) (Object) this).getMenu(), widget == null ? null : widget.slot(), button, action)) {
			ci.cancel();
		}
	}
}
