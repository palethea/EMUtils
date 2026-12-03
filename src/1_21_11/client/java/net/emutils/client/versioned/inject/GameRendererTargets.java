package net.emutils.client.versioned.inject;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;

/**
 * 26.x's {@code GameRenderer.mainRenderTarget}. On 1.21.11 Minecraft still owns the main render target.
 * Implemented by {@code GameRendererTargetsMixin}.
 */
public interface GameRendererTargets {
	default RenderTarget mainRenderTarget() {
		return Minecraft.getInstance().getMainRenderTarget();
	}
}
