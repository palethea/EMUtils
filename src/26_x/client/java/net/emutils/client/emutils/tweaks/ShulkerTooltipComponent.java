package net.emutils.client.emutils.tweaks;

import java.util.List;
import net.emutils.client.emutils.inventory.InventorySearch;
import net.emutils.client.emutils.inventory.ShulkerStylePanelRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * A shulker box's contents in its tooltip. Where the version's tooltip mixin calls {@link #asPanel} (26.4 so far, #305),
 * it is a panel in the box's color that shows the name itself and stands outside the tooltip's frame; elsewhere it is
 * a gray grid inside a normal tooltip.
 */
public final class ShulkerTooltipComponent implements ClientTooltipComponent {
	/** Between the panel and the frame around the tooltip's other lines, whose border reaches out of its box. */
	private static final int GAP_BELOW_PANEL = 5;
	/** How far a tooltip's frame reaches out left of its text; the panel lines up with it. */
	private static final int FRAME_OUTSET = 4;

	private final ShulkerTooltipData data;
	private final NonNullList<ItemStack> contents;
	private boolean panel;

	public ShulkerTooltipComponent(ShulkerTooltipData data) {
		this.data = data;
		this.contents = NonNullList.withSize(ShulkerStylePanelRenderer.ROWS * ShulkerStylePanelRenderer.COLUMNS, ItemStack.EMPTY);
		data.contents().copyInto(this.contents);
	}

	/**
	 * The tooltip's lines with the shulker box panel first and without the name lines above it, which its tab shows,
	 * or null when there is no shulker box preview among them.
	 */
	public static @Nullable List<ClientTooltipComponent> asPanel(List<ClientTooltipComponent> lines) {
		for (int index = 0; index < lines.size(); index++) {
			if (lines.get(index) instanceof ShulkerTooltipComponent shulker) {
				shulker.panel = true;
				return lines.subList(index, lines.size());
			}
		}
		return null;
	}

	@Override
	public int getWidth(Font textRenderer) {
		return ShulkerStylePanelRenderer.WIDTH;
	}

	@Override
	public int getHeight(Font textRenderer) {
		return panel ? ShulkerBoxPanel.height(ShulkerBoxPanel.nameLines(textRenderer, data.name()).size()) + GAP_BELOW_PANEL : ShulkerStylePanelRenderer.HEIGHT;
	}

	@Override
	public void extractImage(Font textRenderer, int x, int y, int width, int height, GuiGraphicsExtractor context) {
		int gridX = x;
		int gridY = y;
		if (panel) {
			gridX -= FRAME_OUTSET;
			List<FormattedCharSequence> name = ShulkerBoxPanel.nameLines(textRenderer, data.name());
			ShulkerBoxPanel.draw(context, textRenderer, gridX, y, name, data.color());
			gridY += ShulkerBoxPanel.bodyTop(name.size());
		} else {
			ShulkerStylePanelRenderer.drawPanel(context, x, y, 1.0F);
		}
		ShulkerStylePanelRenderer.drawContents(context, textRenderer, gridX, gridY, contents, 1.0F);
		// With Inventory Search (#46) on, the preview shows which items in the box match.
		for (int index = 0; index < contents.size(); index++) {
			int slotX = gridX + ShulkerStylePanelRenderer.SLOT_ORIGIN + index % ShulkerStylePanelRenderer.COLUMNS * ShulkerStylePanelRenderer.SLOT_SIZE;
			int slotY = gridY + ShulkerStylePanelRenderer.SLOT_ORIGIN + index / ShulkerStylePanelRenderer.COLUMNS * ShulkerStylePanelRenderer.SLOT_SIZE;
			InventorySearch.drawMark(context, contents.get(index), slotX, slotY);
		}
	}
}
