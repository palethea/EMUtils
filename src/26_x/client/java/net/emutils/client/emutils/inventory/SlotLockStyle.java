package net.emutils.client.emutils.inventory;

/** How a locked slot looks (#309), in the Lock Color. */
public enum SlotLockStyle {
	/** The slot is colored behind its item, which covers nothing. */
	TINT("emutils.inventory.lock_style.tint"),
	SMALL_LOCK("emutils.inventory.lock_style.small_lock"),
	CORNER("emutils.inventory.lock_style.corner");

	private final String labelKey;

	SlotLockStyle(String labelKey) {
		this.labelKey = labelKey;
	}

	public String labelKey() {
		return labelKey;
	}

	public static SlotLockStyle fromName(String name) {
		for (SlotLockStyle style : values()) {
			if (style.name().equalsIgnoreCase(name)) {
				return style;
			}
		}
		return TINT;
	}
}
