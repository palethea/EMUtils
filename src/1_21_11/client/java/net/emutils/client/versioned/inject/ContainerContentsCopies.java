package net.emutils.client.versioned.inject;

import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** 26.x's {@code ItemContainerContents.nonEmptyItemCopyStream}. Implemented by {@code ContainerContentsCopiesMixin}. */
public interface ContainerContentsCopies {
	default Stream<ItemStack> nonEmptyItemCopyStream() {
		return ((ItemContainerContents) (Object) this).nonEmptyStream().map(ItemStack::copy);
	}
}
