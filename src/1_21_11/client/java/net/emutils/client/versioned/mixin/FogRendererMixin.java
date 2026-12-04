package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.emutils.client.EMUtilsClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No Fog on 1.21.11: setupFog works the fog out into a local FogData and writes it to the fog buffer itself,
 * returning only the fog color. The FogData is pushed out before the buffer is written, as 26.x does with the
 * FogData it returns: Sodium copies the FogData for its terrain at the buffer write, so changing only what's
 * written cleared the sky's fog but left the terrain's.
 */
@Mixin(value = FogRenderer.class, priority = 1100)
public abstract class FogRendererMixin {
	private static final float REMOVED_FOG_DISTANCE = 3.4028235E38F;

	@Shadow
	@Final
	private GpuBuffer emptyBuffer;

	// Before the buffer is mapped and written, so the change is in place for vanilla's write and Sodium's copy
	// alike, whatever order the mixins are applied in.
	@Inject(
		method = "setupFog",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getDevice()Lcom/mojang/blaze3d/systems/GpuDevice;")
	)
	private void emutils$removeFog(Camera camera, int viewDistance, DeltaTracker deltaTracker, float partialTick,
		ClientLevel level, CallbackInfoReturnable<Vector4f> cir, @Local FogData fogData) {
		if (EMUtilsClient.tweaks() == null) {
			return;
		}
		EMUtilsClient.tweaks().updateFogState(camera, level);
		if (EMUtilsClient.tweaks().removeWorldFog()) {
			fogData.environmentalStart = REMOVED_FOG_DISTANCE;
			fogData.environmentalEnd = REMOVED_FOG_DISTANCE;
			fogData.renderDistanceStart = REMOVED_FOG_DISTANCE;
			fogData.renderDistanceEnd = REMOVED_FOG_DISTANCE;
			fogData.skyEnd = REMOVED_FOG_DISTANCE;
			fogData.cloudEnd = REMOVED_FOG_DISTANCE;
		}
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
