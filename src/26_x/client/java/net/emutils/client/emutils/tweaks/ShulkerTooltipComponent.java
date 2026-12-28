package net.emutils.client.emutils.tweaks;

import java.util.List;
import net.emutils.client.EMUtilsClient;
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
 * A shulker box's contents in its tooltip (#305): a panel that shows the box's name itself and stands outside the
 * tooltip's frame, which only goes around the lines below it. Each version's {@code ShulkerPanelTooltipMixin} arranges that.
 */
public final class ShulkerTooltipComponent implements ClientTooltipComponent {
	/** Between the panel and the frame around the tooltip's other lines, whose border reaches out of its box. */
	private static final int GAP_BELOW_PANEL = 5;
	/** How far a tooltip's frame reaches out left of its text; the panel lines up with it. */
	private static final int FRAME_OUTSET = 4;
	/** What vanilla adds below a tooltip's first line. */
	private static final int EXTRA_SPACE = 2;

	private final ShulkerTooltipData data;
	private final NonNullList<ItemStack> contents;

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
			if (lines.get(index) instanceof ShulkerTooltipComponent) {
				return lines.subList(index, lines.size());
			}
		}
		return null;
	}

	/** Draws the frame of a tooltip whose text starts at ({@code x}, {@code y}); below a shulker box panel, if it has one. */
	public static void drawFrame(Font font, List<ClientTooltipComponent> lines, int x, int y, int width, int height, Frame frame) {
		if (!(lines.getFirst() instanceof ShulkerTooltipComponent panel)) {
			frame.draw(x, y, width, height);
			return;
		}
		if (lines.size() == 1) {
			return;
		}
		int linesWidth = 0;
		for (ClientTooltipComponent line : lines.subList(1, lines.size())) {
			linesWidth = Math.max(linesWidth, line.getWidth(font));
		}
		int linesTop = panel.getHeight(font) + EXTRA_SPACE;
		frame.draw(x, y + linesTop, linesWidth, height - linesTop);
	}

	public interface Frame {
		void draw(int x, int y, int width, int height);
	}

	@Override
	public int getWidth(Font textRenderer) {
		return ShulkerStylePanelRenderer.WIDTH;
	}

	@Override
	public int getHeight(Font textRenderer) {
		return ShulkerBoxPanel.height(ShulkerBoxPanel.nameLines(textRenderer, data.name()).size()) + GAP_BELOW_PANEL;
	}

	@Override
	public void extractImage(Font textRenderer, int x, int y, int width, int height, GuiGraphicsExtractor context) {
		List<FormattedCharSequence> name = ShulkerBoxPanel.nameLines(textRenderer, data.name());
		int gridX = x - FRAME_OUTSET;
		int gridY = y + ShulkerBoxPanel.bodyTop(name.size());
		ShulkerBoxPanel.draw(context, textRenderer, gridX, y, name, data.color(), EMUtilsClient.config().shulkerPreviewColored());
		ShulkerStylePanelRenderer.drawContents(context, textRenderer, gridX, gridY, contents, 1.0F);
		// With Inventory Search (#46) on, the preview shows which items in the box match.
		for (int index = 0; index < contents.size(); index++) {
			int slotX = gridX + ShulkerStylePanelRenderer.SLOT_ORIGIN + index % ShulkerStylePanelRenderer.COLUMNS * ShulkerStylePanelRenderer.SLOT_SIZE;
			int slotY = gridY + ShulkerStylePanelRenderer.SLOT_ORIGIN + index / ShulkerStylePanelRenderer.COLUMNS * ShulkerStylePanelRenderer.SLOT_SIZE;
			InventorySearch.drawMark(context, contents.get(index), slotX, slotY);
		}
	}
}
