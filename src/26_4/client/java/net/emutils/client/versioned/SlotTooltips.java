package net.emutils.client.versioned;

/** Tells the tooltip of an item in a container slot from others, such as the recipe book's, while it's made. */
public final class SlotTooltips {
	/** Set by the slot around making its tooltip, on the render thread. */
	public static boolean creating;

	private SlotTooltips() {
	}
}
