package net.emutils.client.emutils.inventory;

import java.util.List;
import java.util.Optional;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.food.FoodHudHelper;
import net.emutils.client.emutils.food.FoodTooltipData;
import net.emutils.client.emutils.hud.editor.HudLayoutEditorOverlay;
import net.emutils.client.emutils.tweaks.TooltipPreviewRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.jspecify.annotations.Nullable;

/**
 * What EMUtils does with the slots of a container screen: their overlays, tooltips and clicks. Since 26.4 slots are
 * widgets of their own (#297), so each version hooks into them with its own mixins, which call this.
 */
public final class ContainerSlotHooks {
	private ContainerSlotHooks() {
	}

	/** The tooltip lines of an item in a slot, without the contents list when its preview shows them. */
	public static List<Component> tooltipLines(ItemStack stack, List<Component> lines) {
		return !stack.isEmpty() && TooltipPreviewRenderer.shouldPreviewShulker(stack) ? TooltipPreviewRenderer.stripContainerLines(lines) : lines;
	}

	/** The picture in the tooltip of an item in a slot: a shulker box or food preview, or vanilla's own. */
	public static Optional<TooltipComponent> tooltipImage(ItemStack stack, Optional<TooltipComponent> vanilla) {
		if (stack.isEmpty()) {
			return vanilla;
		}
		if (TooltipPreviewRenderer.shouldPreviewShulker(stack)) {
			return Optional.of(TooltipPreviewRenderer.createShulkerTooltipData(stack));
		}

		BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
		if (bundle != null && !bundle.isEmpty() && !EMUtilsClient.config().tweakBundleTooltipPreview()) {
			return Optional.empty();
		}

		if (vanilla.isEmpty()) {
			FoodTooltipData foodData = FoodHudHelper.tooltipData(stack, Minecraft.getInstance().player);
			if (foodData != null) {
				return Optional.of(foodData);
			}
		}
		return vanilla;
	}

	/** Draws in a slot before its item is, with the pose at the container's top left corner. */
	public static void drawBehindItem(GuiGraphicsExtractor context, AbstractContainerMenu menu, Slot slot) {
		Inventory inventory = playerInventory();
		if (inventory != null) {
			EMUtilsClient.inventoryTools().drawSlotTint(context, menu, slot, inventory);
		}
	}

	/** Draws over a slot that was just drawn, with the pose at the container's top left corner. */
	public static void drawSlot(Screen screen, GuiGraphicsExtractor context, AbstractContainerMenu menu, Slot slot) {
		InventorySearch.drawSlot(screen, context, slot);
		Inventory inventory = playerInventory();
		if (inventory != null) {
			EMUtilsClient.inventoryTools().drawSlotOverlay(context, menu, slot, inventory);
		}
	}

	/** Whether to stop a click on a slot, or outside the container when {@code slot} is null. */
	public static boolean stopsClick(AbstractContainerMenu menu, @Nullable Slot slot, int button, ContainerInput action) {
		Inventory inventory = playerInventory();
		return inventory != null && EMUtilsClient.inventoryTools().guardSlotMouseButtonEvent(Minecraft.getInstance(), menu, slot, button, action, menu.getCarried(), inventory);
	}

	/** {@link #stopsClick}, and every click while the HUD layout editor covers the screen. */
	public static boolean stopsContainerClick(AbstractContainerMenu menu, @Nullable Slot slot, int button, ContainerInput action) {
		return HudLayoutEditorOverlay.isActive() || stopsClick(menu, slot, button, action);
	}

	private static @Nullable Inventory playerInventory() {
		Minecraft client = Minecraft.getInstance();
		return client.player == null ? null : client.player.getInventory();
	}
}
