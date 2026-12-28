package net.emutils.client.emutils.inventory;

public enum InventorySortMode {
	NAME("emutils.inventory.sort.name", "emutils.inventory.sort_mode.name"),
	CATEGORY("emutils.inventory.sort.category", "emutils.inventory.sort_mode.category"),
	QUANTITY("emutils.inventory.sort.quantity", "emutils.inventory.sort_mode.quantity");

	private final String labelKey;
	private final String nameKey;

	InventorySortMode(String labelKey, String nameKey) {
		this.labelKey = labelKey;
		this.nameKey = nameKey;
	}

	/** What the button does, such as "Sort by Name". */
	public String labelKey() {
		return labelKey;
	}

	/** Just the order, such as "Name". */
	public String nameKey() {
		return nameKey;
	}

	public InventorySortMode next() {
		return values()[(ordinal() + 1) % values().length];
	}

	public static InventorySortMode fromName(String name) {
		for (InventorySortMode mode : values()) {
			if (mode.name().equalsIgnoreCase(name)) {
				return mode;
			}
		}
		return NAME;
	}
}
