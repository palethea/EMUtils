package net.emutils.client.versioned.mixin;

import net.emutils.client.EMUtilsClient;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hide Clear Weather Rain: skips the rain particles and sounds, which 1.21.11 ticks in the weather renderer. */
@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherTickMixin {
	@Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true)
	private void emutils$hideWeatherParticlesAndSound(CallbackInfo ci) {
		if (EMUtilsClient.config().shouldHideClearWeatherRainEffects()) {
			ci.cancel();
		}
	}
}
