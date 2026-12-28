package net.emutils.client.emutils.tweaks;

import java.util.ArrayList;
import java.util.List;
import net.emutils.client.EMUtilsClient;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class TooltipPreviewRenderer {
	private static final String CONTAINER_ITEM_COUNT_KEY = "item.container.item_count";
	private static final String CONTAINER_MORE_ITEMS_KEY = "item.container.more_items";

	private TooltipPreviewRenderer() {
	}

	public static boolean shouldPreviewShulker(ItemStack stack) {
		if (stack == null || stack.isEmpty() || !isShulker(stack)) {
			return false;
		}

		return EMUtilsClient.config().tweakShulkerTooltipPreview() && hasShulkerContents(stack);
	}

	public static ShulkerTooltipData createShulkerTooltipData(ItemStack stack) {
		ItemContainerContents container = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		DyeColor color = stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ShulkerBoxBlock box ? box.getColor() : null;
		return new ShulkerTooltipData(container, panelName(stack), color);
	}

	/** The name as in the tooltip, but without a common item's white, so the panel picks a color that is readable on it. */
	private static Component panelName(ItemStack stack) {
		if (stack.getRarity() != Rarity.COMMON) {
			return stack.getStyledHoverName();
		}
		MutableComponent name = Component.empty().append(stack.getHoverName());
		return stack.has(DataComponents.CUSTOM_NAME) ? name.withStyle(ChatFormatting.ITALIC) : name;
	}

	public static List<Component> stripContainerLines(List<Component> tooltip) {
		List<Component> filtered = new ArrayList<>(tooltip.size());
		for (Component line : tooltip) {
			if (!isContainerLine(line)) {
				filtered.add(line);
			}
		}

		return filtered;
	}

	private static boolean isContainerLine(Component line) {
		if (line.getContents() instanceof TranslatableContents translatable) {
			String key = translatable.getKey();
			return CONTAINER_ITEM_COUNT_KEY.equals(key) || CONTAINER_MORE_ITEMS_KEY.equals(key);
		}

		return false;
	}

	private static boolean hasShulkerContents(ItemStack stack) {
		ItemContainerContents component = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		return component.nonEmptyItemCopyStream().anyMatch(content -> !content.isEmpty());
	}

	private static boolean isShulker(ItemStack stack) {
		return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
	}
}
