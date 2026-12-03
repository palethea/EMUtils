package net.emutils.client.versioned.mixin;

import net.emutils.client.versioned.inject.ContainerContentsCopies;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ItemContainerContents implement {@link ContainerContentsCopies}, which Loom injects at compile time. */
@Mixin(ItemContainerContents.class)
public abstract class ContainerContentsCopiesMixin implements ContainerContentsCopies {
}
