package net.emutils.client.emutils.tweaks;

import com.mojang.blaze3d.vertex.PoseStack;

/** Low Fire Overlay: how far down the flames on screen go. About a sixth of them stays in view. */
public final class LowFire {
	private static final float OFFSET = -0.312F;
	private static final float SCALE = 0.65F;

	private LowFire() {
	}

	public static void lower(PoseStack matrices) {
		matrices.translate(0.0F, OFFSET, 0.0F);
		matrices.scale(1.0F, SCALE, 1.0F);
	}
}
