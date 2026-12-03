package net.emutils.client.versioned.mixin;

import net.emutils.client.EMUtilsClient;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Free Camera: turns off smart culling while the free camera is inside a solid block, like vanilla does for
 * spectators, so the caves around it stay visible (#146). 1.21.11 has no smart-cull flag on the camera render
 * state yet; terrain culling turns it off itself when told the camera is a spectator's inside a solid block,
 * so the free camera is passed on as one.
 */
@Mixin(LevelRenderer.class)
public abstract class FreeCameraCullingMixin {
	@ModifyVariable(method = "cullTerrain", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private boolean emutils$cullLikeSpectatorForFreeCamera(boolean spectator) {
		return spectator || EMUtilsClient.tweaks() != null && EMUtilsClient.tweaks().freeCamera().isActive();
	}
}
