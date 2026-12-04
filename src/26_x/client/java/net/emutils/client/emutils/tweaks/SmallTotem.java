package net.emutils.client.emutils.tweaks;

import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Small Totem (#193): draws the totem pop, and a Totem of Undying you hold in first person, smaller. */
public final class SmallTotem {
	private SmallTotem() {
	}

	/** How much to scale the totem pop and a held totem by: 1 unless the tweak is on. */
	public static float scale() {
		EMUtilsConfig config = EMUtilsClient.config();
		return config != null && config.tweakSmallTotem() ? config.smallTotemSize() / 100.0F : 1.0F;
	}

	/** How much to scale the item {@code stack} held in first person by: 1 unless it is a Totem of Undying and the tweak is on. */
	public static float heldScale(ItemStack stack) {
		return stack.is(Items.TOTEM_OF_UNDYING) ? scale() : 1.0F;
	}
}
