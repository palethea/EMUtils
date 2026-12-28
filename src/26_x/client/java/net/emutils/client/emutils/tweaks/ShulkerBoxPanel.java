package net.emutils.client.emutils.tweaks;

import java.util.List;
import net.emutils.client.emutils.inventory.ShulkerStylePanelRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;

/** The shulker box preview's panel (#305): in the box's color or a chest's gray, with its name in a tab on top. */
final class ShulkerBoxPanel {
	static final int WIDTH = ShulkerStylePanelRenderer.WIDTH;
	/** Where the panel's slot grid starts, below the top of its body. */
	private static final int GRID = ShulkerStylePanelRenderer.PANEL_BORDER;
	private static final int BODY_HEIGHT = 68;
	private static final int TAB_LEFT = 9;
	private static final int TAB_HEIGHT = 9;
	private static final int NAME_PADDING = 6;
	private static final int NAME_TOP = 5;
	private static final int LINE_HEIGHT = 10;
	/** Longer names wrap, so the tab never reaches the panel's rounded corner. */
	private static final int MAX_NAME_WIDTH = WIDTH - 2 * (TAB_LEFT + NAME_PADDING);

	/** The color of vanilla's container titles, which have no shadow. */
	private static final int CHEST_LABEL = 0xFF404040;

	private ShulkerBoxPanel() {
	}

	static List<FormattedCharSequence> nameLines(Font font, Component name) {
		return font.split(name, MAX_NAME_WIDTH);
	}

	static int bodyTop(int nameLines) {
		return TAB_HEIGHT + Math.max(0, nameLines - 1) * LINE_HEIGHT;
	}

	static int height(int nameLines) {
		return bodyTop(nameLines) + BODY_HEIGHT;
	}

	static void draw(GuiGraphicsExtractor context, Font font, int x, int y, List<FormattedCharSequence> name, @Nullable DyeColor color, boolean colored) {
		Palette palette = colored ? Palette.of(color) : Palette.CHEST;
		int body = y + bodyTop(name.size());
		drawBody(context, x, body, palette);
		int nameWidth = 0;
		for (FormattedCharSequence line : name) {
			nameWidth = Math.max(nameWidth, font.width(line));
		}
		drawTab(context, x + TAB_LEFT, y, x + TAB_LEFT + nameWidth + 2 * NAME_PADDING, body, palette);
		for (int row = 0; row < ShulkerStylePanelRenderer.ROWS; row++) {
			for (int column = 0; column < ShulkerStylePanelRenderer.COLUMNS; column++) {
				drawSlot(context, x + GRID + column * ShulkerStylePanelRenderer.SLOT_SIZE, body + GRID + row * ShulkerStylePanelRenderer.SLOT_SIZE, palette);
			}
		}
		for (int line = 0; line < name.size(); line++) {
			context.text(font, name.get(line), x + TAB_LEFT + NAME_PADDING, y + NAME_TOP + line * LINE_HEIGHT, colored ? 0xFFFFFFFF : CHEST_LABEL, colored);
		}
	}

	private static void drawBody(GuiGraphicsExtractor context, int x, int y, Palette palette) {
		int right = x + WIDTH;
		int bottom = y + BODY_HEIGHT;
		// The outline, one step in per row at the corners.
		context.fill(x + 3, y, right - 3, bottom, palette.outline);
		context.fill(x + 2, y + 1, right - 2, bottom - 1, palette.outline);
		context.fill(x + 1, y + 2, right - 1, bottom - 2, palette.outline);
		context.fill(x, y + 3, right, bottom - 3, palette.outline);

		// The shaded right and bottom edges, then the face, then the lit left and top edges.
		context.fill(x + 3, y + 3, right - 1, bottom - 3, palette.shade);
		context.fill(x + 3, bottom - 3, right - 2, bottom - 2, palette.shade);
		context.fill(x + 3, bottom - 2, right - 3, bottom - 1, palette.shade);
		context.fill(x + 3, y + 3, right - 3, bottom - 4, palette.face);
		context.fill(x + 3, bottom - 4, right - 4, bottom - 3, palette.face);
		context.fill(x + 2, bottom - 3, x + 3, bottom - 2, palette.face);
		context.fill(right - 3, y + 2, right - 2, y + 3, palette.face);
		context.fill(x + 3, y + 1, right - 3, y + 2, palette.light);
		context.fill(x + 2, y + 2, right - 3, y + 3, palette.light);
		context.fill(x + 1, y + 3, x + 4, y + 4, palette.light);
		context.fill(x + 1, y + 4, x + 3, bottom - 3, palette.light);
	}

	/** The tab, open at the bottom, where it runs into the body. */
	private static void drawTab(GuiGraphicsExtractor context, int left, int top, int right, int body, Palette palette) {
		context.fill(left + 2, top, right - 2, top + 1, palette.outline);
		context.fill(left + 1, top + 1, right - 1, top + 2, palette.outline);
		context.fill(left, top + 2, right, body + 1, palette.outline);

		context.fill(left + 2, top + 1, right - 2, top + 2, palette.light);
		context.fill(left + 1, top + 2, right - 1, body + 2, palette.light);
		context.fill(left + 4, top + 3, right - 4, top + 4, palette.face);
		context.fill(left + 3, top + 4, right - 3, body + 2, palette.face);
		context.fill(left + 2, body + 2, right - 2, body + 3, palette.face);
	}

	private static void drawSlot(GuiGraphicsExtractor context, int x, int y, Palette palette) {
		context.fill(x, y, x + 18, y + 18, palette.slot);
		context.fill(x, y, x + 17, y + 1, palette.slotShade);
		context.fill(x, y + 1, x + 1, y + 17, palette.slotShade);
		context.fill(x + 17, y + 1, x + 18, y + 17, palette.slotLight);
		context.fill(x + 1, y + 17, x + 18, y + 18, palette.slotLight);
	}

	private record Palette(int outline, int light, int face, int shade, int slotShade, int slot, int slotLight) {
		/** The colors of vanilla's container screens. */
		private static final Palette CHEST = new Palette(0xFF000000, 0xFFFFFFFF, 0xFFC6C6C6, 0xFF555555, 0xFF373737, 0xFF8B8B8B, 0xFFFFFFFF);
		private static final Palette UNDYED = new Palette(0xFF704C70, 0xFFAB7AAB, 0xFF976797, 0xFF835A83, 0xFF775177, 0xFF8B5F8B, 0xFFA675A6);
		private static final Palette BLACK = new Palette(0xFF0B0C0E, 0xFF1F1F21, 0xFF171719, 0xFF0F0F12, 0xFF0C0D0F, 0xFF111114, 0xFF1D1D1F);
		private static final Palette GRAY = new Palette(0xFF252527, 0xFF404345, 0xFF37393B, 0xFF2B2C2E, 0xFF272829, 0xFF2F3032, 0xFF3E4041);
		private static final Palette LIGHT_GRAY = new Palette(0xFF4D4D4A, 0xFF8D8D88, 0xFF797974, 0xFF5C5C58, 0xFF52524E, 0xFF656560, 0xFF888883);
		private static final Palette WHITE = new Palette(0xFFA8ABAB, 0xFFE9EBEB, 0xFFD7DADA, 0xFFBBBEBF, 0xFFAFB2B2, 0xFFC6C9CA, 0xFFE3E5E5);
		private static final Palette BLUE = new Palette(0xFF1D1D41, 0xFF38396C, 0xFF2D2E5D, 0xFF22234A, 0xFF1E1F44, 0xFF25264F, 0xFF353668);
		private static final Palette CYAN = new Palette(0xFF264A50, 0xFF437C81, 0xFF3C6C75, 0xFF2F565E, 0xFF2A4F55, 0xFF335D65, 0xFF41787E);
		private static final Palette LIGHT_BLUE = new Palette(0xFF3E6781, 0xFF6DAABD, 0xFF5A93AE, 0xFF4C7F9E, 0xFF43708D, 0xFF5185A4, 0xFF68A4B8);
		private static final Palette LIME = new Palette(0xFF4C6535, 0xFF8AAF5D, 0xFF799F55, 0xFF5E7C42, 0xFF536E3A, 0xFF678949, 0xFF84AA5A);
		private static final Palette GREEN = new Palette(0xFF323F1B, 0xFF5E7533, 0xFF4F642A, 0xFF3F5021, 0xFF36451D, 0xFF445725, 0xFF596F30);
		private static final Palette YELLOW = new Palette(0xFFB29452, 0xFFE2C876, 0xFFD9BA6A, 0xFFCDAC60, 0xFFBD9E57, 0xFFD3B265, 0xFFDFC372);
		private static final Palette ORANGE = new Palette(0xFF794B29, 0xFFBF7F4D, 0xFFB47240, 0xFF995F34, 0xFF86532E, 0xFFA66839, 0xFFBC7B49);
		private static final Palette BROWN = new Palette(0xFF3D2E23, 0xFF624C3C, 0xFF574334, 0xFF4B3A2C, 0xFF423226, 0xFF503E30, 0xFF5E4839);
		private static final Palette RED = new Palette(0xFF441919, 0xFF6E3230, 0xFF5D2829, 0xFF4C1E1E, 0xFF471A1B, 0xFF512121, 0xFF692F2F);
		private static final Palette PURPLE = new Palette(0xFF391E50, 0xFF5C3476, 0xFF4C2A67, 0xFF3F2258, 0xFF3C2053, 0xFF42245C, 0xFF563071);
		private static final Palette MAGENTA = new Palette(0xFF653461, 0xFF8F5189, 0xFF7F427A, 0xFF6E386A, 0xFF693564, 0xFF733B6F, 0xFF8A4C84);
		private static final Palette PINK = new Palette(0xFF89596B, 0xFFCC99A8, 0xFFB98094, 0xFFA16A7F, 0xFF925F72, 0xFFAA7287, 0xFFC791A1);

		private static Palette of(@Nullable DyeColor color) {
			if (color == null) {
				return UNDYED;
			}
			return switch (color) {
				case BLACK -> BLACK;
				case GRAY -> GRAY;
				case LIGHT_GRAY -> LIGHT_GRAY;
				case WHITE -> WHITE;
				case BLUE -> BLUE;
				case CYAN -> CYAN;
				case LIGHT_BLUE -> LIGHT_BLUE;
				case LIME -> LIME;
				case GREEN -> GREEN;
				case YELLOW -> YELLOW;
				case ORANGE -> ORANGE;
				case BROWN -> BROWN;
				case RED -> RED;
				case PURPLE -> PURPLE;
				case MAGENTA -> MAGENTA;
				case PINK -> PINK;
			};
		}
	}
}
