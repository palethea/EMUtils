package net.emutils.client.emutils.util;

/**
 * Clamps like Minecraft's {@code Mth.clamp}, which 26.4 no longer has: unlike {@link Math#clamp}, a maximum below the
 * minimum gives the maximum instead of an exception, as for a scroll range that's empty.
 */
public final class Clamp {
	private Clamp() {
	}

	public static int clamp(int value, int min, int max) {
		return Math.min(Math.max(value, min), max);
	}

	public static float clamp(float value, float min, float max) {
		return Math.min(Math.max(value, min), max);
	}

	public static double clamp(double value, double min, double max) {
		return Math.min(Math.max(value, min), max);
	}
}
