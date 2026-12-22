package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.emutils.client.emutils.inventory.ContainerSlotHooks;
import net.emutils.client.versioned.SlotTooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hooks {@link ContainerSlotHooks} into container slots, which are widgets since 26.4. */
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
	@Shadow
	@Final
	private Slot slot;

	@Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
	private void emutils$drawSlot(GuiGraphicsExtractor context, CallbackInfo ci) {
		if (!slot.isActive() || !(Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> screen)) {
			return;
		}
		SlotWidget self = (SlotWidget) (Object) this;
		context.pose().pushMatrix();
		// The widget is the slot with a pixel around it; the hooks draw from the container's corner.
		context.pose().translate(self.getX() + 1 - slot.x, self.getY() + 1 - slot.y);
		ContainerSlotHooks.drawSlot(screen, context, screen.getMenu(), slot);
		context.pose().popMatrix();
	}

	@WrapMethod(method = "updateTooltip")
	private void emutils$markSlotTooltip(Operation<Void> original) {
		SlotTooltips.creating = true;
		try {
			original.call();
		} finally {
			SlotTooltips.creating = false;
		}
	}
}
