package net.emutils.client.versioned.mixin;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import java.nio.ByteBuffer;
import net.emutils.client.EMUtilsClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No Fog on 1.21.11, as the 1.21.x build did it: setupFog works the fog out and writes it to the fog buffer
 * itself, returning only the fog color, so the distances are pushed out where they are written.
 */
@Mixin(value = FogRenderer.class, priority = 1100)
public abstract class FogRendererMixin {
	private static final float REMOVED_FOG_DISTANCE = 3.4028235E38F;

	@Shadow
	private GpuBuffer emptyBuffer;

	@Shadow
	private void updateBuffer(ByteBuffer buffer, int position, Vector4f fogColor, float environmentalStart, float environmentalEnd,
		float renderDistanceStart, float renderDistanceEnd, float skyEnd, float cloudEnd) {
	}

	@Inject(method = "setupFog", at = @At("HEAD"))
	private void emutils$updateFogState(Camera camera, int viewDistance, DeltaTracker deltaTracker, float partialTick,
		ClientLevel level, CallbackInfoReturnable<Vector4f> cir) {
		if (EMUtilsClient.tweaks() != null) {
			EMUtilsClient.tweaks().updateFogState(camera, level);
		}
	}

	@Redirect(
		method = "setupFog",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V")
	)
	private void emutils$writeRemovedFog(FogRenderer renderer, ByteBuffer buffer, int position, Vector4f fogColor, float environmentalStart,
		float environmentalEnd, float renderDistanceStart, float renderDistanceEnd, float skyEnd, float cloudEnd) {
		if (EMUtilsClient.tweaks() != null && EMUtilsClient.tweaks().removeWorldFog()) {
			environmentalStart = REMOVED_FOG_DISTANCE;
			environmentalEnd = REMOVED_FOG_DISTANCE;
			renderDistanceStart = REMOVED_FOG_DISTANCE;
			renderDistanceEnd = REMOVED_FOG_DISTANCE;
			skyEnd = REMOVED_FOG_DISTANCE;
			cloudEnd = REMOVED_FOG_DISTANCE;
		}
		updateBuffer(buffer, position, fogColor, environmentalStart, environmentalEnd, renderDistanceStart, renderDistanceEnd, skyEnd, cloudEnd);
	}

	@Inject(method = "getBuffer", at = @At("HEAD"), cancellable = true)
	private void emutils$useEmptyWorldFog(FogRenderer.FogMode fogType, CallbackInfoReturnable<GpuBufferSlice> cir) {
		if (EMUtilsClient.tweaks() != null
			&& EMUtilsClient.tweaks().removeWorldFog()
			&& fogType == FogRenderer.FogMode.WORLD) {
			cir.setReturnValue(emptyBuffer.slice(0L, FogRenderer.FOG_UBO_SIZE));
		}
	}
}
