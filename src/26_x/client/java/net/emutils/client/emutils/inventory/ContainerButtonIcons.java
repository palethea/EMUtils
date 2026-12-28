package net.emutils.client.emutils.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The sort and quick stack buttons (#307): flat pixel icons in the color of the container's title, which light up like a slot. */
final class ContainerButtonIcons {
	/** The clickable size; the icon sits in its middle. */
	static final int SIZE = 11;
	static final int ICON_SIZE = 7;
	static final int PADDING = (SIZE - ICON_SIZE) / 2;

	static final String[] SORT = {
		"#######",
		".......",
		".......",
		"#####..",
		".......",
		".......",
		"###...."
	};
	/** An arrow into a box. */
	static final String[] QUICK_STACK = {
		"...#...",
		"...#...",
		"#..#..#",
		"#.###.#",
		"#..#..#",
		"#.....#",
		"#######"
	};

	/** Vanilla's container title color. */
	private static final int COLOR = 0xFF404040;
	private static final int COLOR_DISABLED = 0xFF9A9A9A;
	private static final int COLOR_HOVERED = 0xFFFFFFFF;
	/** Vanilla's slot color. */
	private static final int FILL_HOVERED = 0xFF8B8B8B;

	private ContainerButtonIcons() {
	}

	static void draw(GuiGraphicsExtractor context, String[] icon, int x, int y, boolean enabled, boolean hovered) {
		boolean lit = enabled && hovered;
		if (lit) {
			context.fill(x, y, x + SIZE, y + SIZE, FILL_HOVERED);
		}
		int color = lit ? COLOR_HOVERED : enabled ? COLOR : COLOR_DISABLED;
		for (int row = 0; row < icon.length; row++) {
			String pixels = icon[row];
			int start = pixels.indexOf('#');
			while (start >= 0) {
				int end = start;
				while (end < pixels.length() && pixels.charAt(end) == '#') {
					end++;
				}
				context.fill(x + PADDING + start, y + PADDING + row, x + PADDING + end, y + PADDING + row + 1, color);
				start = pixels.indexOf('#', end);
			}
		}
	}
}
