package net.emutils.client.versioned.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface HoveredSlotAccessor {
	@Accessor("hoveredSlot")
	@Nullable Slot emutils$getHoveredSlot();
}
