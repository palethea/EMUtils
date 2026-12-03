package net.emutils.client.mixin;

import net.emutils.client.EMUtilsClient;
import net.emutils.client.versioned.VersionedMixinTargets;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	// Required, so a game version that moves these calls fails at launch instead of Freelook quietly stopping
	// (#258). The first call is for riding a minecart with the new minecart behavior, the second for the rest;
	// the later ones flip the camera around for third person and are left alone.
	@Redirect(
		method = VersionedMixinTargets.CAMERA_ALIGN,
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0)
	)
	private void emutils$freelookRotationInMinecart(Camera camera, float yaw, float pitch) {
		emutils$setFreelookOrVanillaRotation(camera, yaw, pitch);
	}

	@Redirect(
		method = VersionedMixinTargets.CAMERA_ALIGN,
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 1)
	)
	private void emutils$freelookRotation(Camera camera, float yaw, float pitch) {
		emutils$setFreelookOrVanillaRotation(camera, yaw, pitch);
	}

	private void emutils$setFreelookOrVanillaRotation(Camera camera, float yaw, float pitch) {
		if (EMUtilsClient.tweaks() != null) {
			EMUtilsClient.tweaks().freelook().updateCamera(Minecraft.getInstance());
		}

		if (EMUtilsClient.tweaks() != null && EMUtilsClient.tweaks().freelook().isActive()) {
			((CameraMixin) (Object) camera).setRotation(
				EMUtilsClient.tweaks().freelook().cameraYaw(),
				EMUtilsClient.tweaks().freelook().cameraPitch()
			);
			return;
		}

		((CameraMixin) (Object) camera).setRotation(yaw, pitch);
	}
}
