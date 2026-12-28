package net.emutils.client.emutils.tweaks;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jspecify.annotations.Nullable;

/** A shulker box's contents, name and color; the color is null for an undyed box. */
public record ShulkerTooltipData(ItemContainerContents contents, Component name, @Nullable DyeColor color) implements TooltipComponent {
}
