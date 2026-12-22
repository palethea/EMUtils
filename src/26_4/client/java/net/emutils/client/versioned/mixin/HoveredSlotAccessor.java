package net.emutils.client.versioned.mixin;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface HoveredSlotAccessor {
	@Invoker("getHoveredSlot")
	@Nullable SlotWidget emutils$getHoveredSlot();
}
