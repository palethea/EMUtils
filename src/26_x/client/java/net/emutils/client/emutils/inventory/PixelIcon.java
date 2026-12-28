package net.emutils.client.emutils.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws a small one-color icon written out as rows of pixels, where {@code #} is a pixel. */
final class PixelIcon {
	private PixelIcon() {
	}

	static void draw(GuiGraphicsExtractor context, String[] icon, int x, int y, int color) {
		for (int row = 0; row < icon.length; row++) {
			String pixels = icon[row];
			int start = pixels.indexOf('#');
			while (start >= 0) {
				int end = start;
				while (end < pixels.length() && pixels.charAt(end) == '#') {
					end++;
				}
				context.fill(x + start, y + row, x + end, y + row + 1, color);
				start = pixels.indexOf('#', end);
			}
		}
	}
}
