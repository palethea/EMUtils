package net.emutils.client.emutils.hud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.EMUtilsHudElements;
import net.emutils.client.emutils.compat.MinecraftClientCompat;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.emutils.gui.ui.UiRasterScale;
import net.emutils.client.emutils.gui.ui.UiText;
import net.emutils.client.emutils.gui.ui.UiTheme;
import net.emutils.client.emutils.hud.layout.HudLayoutManager;
import net.emutils.client.versioned.VersionedFabric;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * Item Pickup Log (#288): a card in the HUD Overlay's look listing the items you just picked up, newest
 * on top, with how many and, optionally, how many you now carry. Picking up more of the same item within
 * the display time adds to its row and moves it back to the top. Rows fade out at the end.
 * <p>
 * Like Armor Status, its place in the HUD layout is sized for the most rows it can show, and the card
 * sticks to the top of that slot, or to the bottom in the lower half of the screen.
 */
public final class ItemPickupLogRenderer {
	private static final Identifier ID = Identifier.fromNamespaceAndPath(EMUtilsClient.MOD_ID, "item_pickup_log");
	private static final int ITEM_SIZE = 16;
	private static final int ITEM_GAP = 5;
	private static final int ROW_GAP = 2;
	private static final int PADDING_X = 6;
	private static final int PADDING_Y = 5;
	private static final int TEXT_WIDTH = 118;
	private static final int TOTAL_GAP = 6;
	private static final int RIGHT_MARGIN = 8;
	/** How long a row takes to fade out at the end of its display time. */
	private static final long FADE_MS = 500L;
	private static final UiText.Size TEXT_SIZE = UiText.Size.LABEL;
	/** Newest first. */
	private static final List<Entry> ENTRIES = new ArrayList<>();
	private static int pickups;

	private ItemPickupLogRenderer() {
	}

	/** One row: an item and how many were picked up since the row appeared. */
	private static final class Entry {
		private final ItemStack icon;
		private int count;
		private long lastMillis;

		private Entry(ItemStack icon, int count, long lastMillis) {
			this.icon = icon;
			this.count = count;
			this.lastMillis = lastMillis;
		}
	}

	private record Row(ItemStack icon, int count, int total, float alpha) {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, ID, VersionedFabric.hudElement((context, tickCounter) -> render(context)));
	}

	/** Called when the server says the player picked up {@code amount} of {@code stack}. */
	public static void onPickup(ItemStack stack, int amount) {
		EMUtilsConfig config = EMUtilsClient.config();
		if (config == null || !config.itemPickupLog() || stack.isEmpty() || amount <= 0) {
			return;
		}
		pickups++;
		long now = Util.getMillis();
		prune(config, now);
		for (Iterator<Entry> it = ENTRIES.iterator(); it.hasNext(); ) {
			Entry entry = it.next();
			if (ItemStack.isSameItemSameComponents(entry.icon, stack)) {
				it.remove();
				entry.count += amount;
				entry.lastMillis = now;
				ENTRIES.addFirst(entry);
				return;
			}
		}
		ENTRIES.addFirst(new Entry(stack.copyWithCount(1), amount, now));
		while (ENTRIES.size() > EMUtilsConfig.ITEM_PICKUP_LOG_LINES_MAX) {
			ENTRIES.removeLast();
		}
	}

	/** Forgets every row, when joining a world or server. */
	public static void clear() {
		ENTRIES.clear();
	}

	/** How many pickups were logged, for UI snapshot checks. */
	public static int pickupsForSnapshot() {
		return pickups;
	}

	/** The rows shown now, as "count item" strings, newest first, for UI snapshot checks. */
	public static List<String> rowsForSnapshot() {
		List<String> rows = new ArrayList<>();
		for (Entry entry : ENTRIES) {
			rows.add(entry.count + " " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(entry.icon.getItem()).getPath());
		}
		return rows;
	}

	private static void prune(EMUtilsConfig config, long now) {
		long duration = config.itemPickupLogDuration() * 1000L;
		ENTRIES.removeIf(entry -> now - entry.lastMillis >= duration);
	}

	public static int width() {
		return PADDING_X * 2 + ITEM_SIZE + ITEM_GAP + TEXT_WIDTH;
	}

	public static int slotHeight(EMUtilsConfig config) {
		return cardHeight(config.itemPickupLogLines());
	}

	private static int cardHeight(int rows) {
		return PADDING_Y * 2 + rows * ITEM_SIZE + Math.max(0, rows - 1) * ROW_GAP;
	}

	static int defaultX(int screenWidth, int width) {
		return screenWidth - width - RIGHT_MARGIN;
	}

	static int defaultY(int screenHeight, int height) {
		return screenHeight - height - 64;
	}

	private static List<Row> rows(@Nullable Player player, EMUtilsConfig config, boolean preview) {
		List<Row> rows = new ArrayList<>();
		int lines = config.itemPickupLogLines();
		if (preview && ENTRIES.isEmpty()) {
			ItemStack[] samples = {new ItemStack(Items.COBBLESTONE), new ItemStack(Items.OAK_LOG), new ItemStack(Items.DIAMOND), new ItemStack(Items.WHEAT_SEEDS), new ItemStack(Items.BONE)};
			int[] counts = {12, 4, 1, 3, 2};
			int[] totals = {140, 36, 9, 21, 5};
			for (int i = 0; i < samples.length && rows.size() < lines; i++) {
				rows.add(new Row(samples[i], counts[i], totals[i], 1.0F));
			}
			return rows;
		}
		long now = Util.getMillis();
		long duration = config.itemPickupLogDuration() * 1000L;
		for (Entry entry : ENTRIES) {
			if (rows.size() >= lines) {
				break;
			}
			long left = duration - (now - entry.lastMillis);
			if (left <= 0 && !preview) {
				continue;
			}
			float alpha = preview ? 1.0F : Math.clamp(left / (float) FADE_MS, 0.0F, 1.0F);
			int total = player == null ? 0 : count(player.getInventory(), entry.icon);
			rows.add(new Row(entry.icon, entry.count, total, alpha));
		}
		return rows;
	}

	/** How many of the item the inventory holds, the hands and armor included. */
	private static int count(Inventory inventory, ItemStack item) {
		int count = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (ItemStack.isSameItemSameComponents(stack, item)) {
				count += stack.getCount();
			}
		}
		return count;
	}

	static void renderInSlot(GuiGraphicsExtractor context, Minecraft client, EMUtilsConfig config, int x, int y, boolean bottom, boolean preview, int opacityPercent) {
		List<Row> rows = rows(client.player, config, preview);
		if (rows.isEmpty()) {
			return;
		}
		int width = width();
		int height = cardHeight(rows.size());
		int top = bottom ? y + slotHeight(config) - height : y;
		UiTheme theme = UiTheme.current();
		HudOverlayRenderer.drawCard(context, theme, x, top, width, height, opacityPercent);
		Font font = client.font;
		boolean shadow = opacityPercent < HudOverlayRenderer.TEXT_SHADOW_BELOW_OPACITY;
		int itemX = x + PADDING_X;
		int textX = itemX + ITEM_SIZE + ITEM_GAP;
		int textRight = x + width - PADDING_X;
		int lineHeight = UiText.lineHeight(font, TEXT_SIZE);
		// Bottom-anchored cards list the newest row last, nearest the edge they grow from.
		List<Row> ordered = bottom ? rows.reversed() : rows;
		int rowY = top + PADDING_Y;
		for (Row row : ordered) {
			if (row.alpha() > 0.15F) {
				context.item(row.icon(), itemX, rowY);
			}
			int textTop = rowY + (ITEM_SIZE - lineHeight) / 2;
			int nameRight = textRight;
			if (config.itemPickupLogShowTotal()) {
				String total = Integer.toString(row.total());
				int totalWidth = UiText.glyphsWidth(font, total, TEXT_SIZE);
				nameRight -= totalWidth + TOTAL_GAP;
				drawText(context, font, total, textRight - totalWidth, textTop, UiTheme.fade(theme.muted(), row.alpha()), shadow, row.alpha());
			}
			String text = fit(font, "+" + row.count() + " " + row.icon().getHoverName().getString(), nameRight - textX);
			drawText(context, font, text, textX, textTop, UiTheme.fade(theme.text(), row.alpha()), shadow, row.alpha());
			rowY += ITEM_SIZE + ROW_GAP;
		}
	}

	private static void drawText(GuiGraphicsExtractor context, Font font, String text, float x, float top, int color, boolean shadow, float alpha) {
		if (shadow) {
			float offset = HudOverlayRenderer.shadowOffset();
			UiText.drawGlyphs(context, font, text, TEXT_SIZE, x + offset, top + offset, UiTheme.fade(HudOverlayRenderer.shadowColor(), alpha));
		}
		UiText.drawGlyphs(context, font, text, TEXT_SIZE, x, top, color);
	}

	/** Shortens {@code text} with an ellipsis so it fits in {@code maxWidth}. */
	private static String fit(Font font, String text, int maxWidth) {
		if (UiText.glyphsWidth(font, text, TEXT_SIZE) <= maxWidth) {
			return text;
		}
		int end = text.length();
		while (end > 0 && UiText.glyphsWidth(font, text.substring(0, end).stripTrailing() + "...", TEXT_SIZE) > maxWidth) {
			end--;
		}
		return text.substring(0, end).stripTrailing() + "...";
	}

	private static void render(GuiGraphicsExtractor context) {
		EMUtilsConfig config = EMUtilsClient.config();
		Minecraft client = Minecraft.getInstance();
		if (config == null || client == null || client.player == null || client.level == null) {
			return;
		}
		// The layout editor draws its own preview.
		if (!config.itemPickupLog() || HudLayoutManager.isEditing() || ENTRIES.isEmpty()) {
			return;
		}
		if (MinecraftClientCompat.isHudHidden(client) || client.player.isSpectator()) {
			return;
		}
		if (EMUtilsClient.zoom() != null && EMUtilsClient.zoom().shouldHideHud()) {
			return;
		}
		prune(config, Util.getMillis());
		HudLayoutManager.ResolvedLayout layout = HudLayoutManager.resolveLayout(
			EMUtilsHudElements.ITEM_PICKUP_LOG,
			config,
			context.guiWidth(),
			context.guiHeight(),
			client
		);
		boolean bottom = layout.position().y() + layout.dimensions().height() / 2 > context.guiHeight() / 2;
		context.pose().pushMatrix();
		UiRasterScale.set(layout.scaleFactor());
		try {
			context.pose().translate(layout.position().x(), layout.position().y());
			context.pose().scale(layout.scaleFactor(), layout.scaleFactor());
			renderInSlot(context, client, config, 0, 0, bottom, false, layout.opacityPercent());
		} finally {
			UiRasterScale.reset();
			context.pose().popMatrix();
		}
	}
}
