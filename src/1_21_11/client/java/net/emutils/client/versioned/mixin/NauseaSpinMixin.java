package net.emutils.client.versioned.mixin;

import net.emutils.client.EMUtilsClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * No Nausea in a nether portal with a shader pack on (#304). Iris turns the view itself on 1.21.11, from the same portal
 * strength as vanilla, so that is zero while the world is drawn. {@link NauseaBlendMixin} does the same for the effect.
 */
@Mixin(GameRenderer.class)
public abstract class NauseaSpinMixin {
	@Unique
	private boolean emutils$portalHeld;
	@Unique
	private float emutils$oldPortal;
	@Unique
	private float emutils$portal;

	@Inject(method = "renderLevel", at = @At("HEAD"))
	private void emutils$holdPortalSpin(DeltaTracker deltaTracker, CallbackInfo ci) {
		LocalPlayer player = Minecraft.getInstance().player;
		emutils$portalHeld = player != null && EMUtilsClient.config() != null && EMUtilsClient.config().tweakNoNausea();
		if (emutils$portalHeld) {
			emutils$oldPortal = player.oPortalEffectIntensity;
			emutils$portal = player.portalEffectIntensity;
			player.oPortalEffectIntensity = 0.0F;
			player.portalEffectIntensity = 0.0F;
		}
	}

	@Inject(method = "renderLevel", at = @At("RETURN"))
	private void emutils$releasePortalSpin(DeltaTracker deltaTracker, CallbackInfo ci) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (emutils$portalHeld && player != null) {
			player.oPortalEffectIntensity = emutils$oldPortal;
			player.portalEffectIntensity = emutils$portal;
		}
		emutils$portalHeld = false;
	}
}
