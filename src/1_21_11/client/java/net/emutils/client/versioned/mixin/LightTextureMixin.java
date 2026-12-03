package net.emutils.client.versioned.mixin;

import net.emutils.client.EMUtilsClient;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fullbright on 1.21.11, where the lightmap is still worked out inside LightTexture rather than in a render
 * state. Each input the lightmap reads is blended toward full brightness by the fullbright strength, as the
 * 1.21.x build did.
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
	@Shadow
	private float blockLightRedFlicker;

	@Inject(method = "tick", at = @At("TAIL"))
	private void emutils$disableFullbrightFlicker(CallbackInfo ci) {
		float strength = emutils$fullbrightStrength();
		if (strength > 0.0F) {
			blockLightRedFlicker *= 1.0F - strength;
		}
	}

	@Redirect(
		method = "updateLightTexture",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 0)
	)
	private Object emutils$fullbrightSkyLightColor(EnvironmentAttributeProbe probe, EnvironmentAttribute<?> attribute, float tickProgress) {
		Object original = probe.getValue(attribute, tickProgress);
		float strength = emutils$fullbrightStrength();
		return strength > 0.0F && original instanceof Integer color
			? Integer.valueOf(emutils$blendColor(color, 0xFFFFFF, strength))
			: original;
	}

	@Redirect(
		method = "updateLightTexture",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;ambientLight()F")
	)
	private float emutils$fullbrightAmbientLight(DimensionType dimensionType) {
		return emutils$blend(dimensionType.ambientLight(), 1.0F, emutils$fullbrightStrength());
	}

	@Redirect(
		method = "updateLightTexture",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 1)
	)
	private Object emutils$fullbrightSkyLightFactor(EnvironmentAttributeProbe probe, EnvironmentAttribute<?> attribute, float tickProgress) {
		Object original = probe.getValue(attribute, tickProgress);
		float strength = emutils$fullbrightStrength();
		return strength > 0.0F && original instanceof Float value
			? Float.valueOf(emutils$blend(value, 0.0F, strength))
			: original;
	}

	@Redirect(
		method = "updateLightTexture",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 1)
	)
	private Object emutils$fullbrightDarknessScale(OptionInstance<?> option) {
		Object original = option.get();
		float strength = emutils$fullbrightStrength();
		return strength > 0.0F && original instanceof Double value
			? Double.valueOf(emutils$blend(value, 0.0, strength))
			: original;
	}

	@Redirect(
		method = "updateLightTexture",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 2)
	)
	private Object emutils$fullbrightGamma(OptionInstance<?> option) {
		Object original = option.get();
		float strength = emutils$fullbrightStrength();
		return strength > 0.0F && original instanceof Double value
			? Double.valueOf(emutils$blend(value, 15.0, strength))
			: original;
	}

	@Redirect(
		method = "updateLightTexture",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;getDarkenWorldAmount(F)F")
	)
	private float emutils$fullbrightSkyDarkness(GameRenderer renderer, float tickProgress) {
		return emutils$blend(renderer.getDarkenWorldAmount(tickProgress), 0.0F, emutils$fullbrightStrength());
	}

	@Unique
	private static float emutils$fullbrightStrength() {
		return EMUtilsClient.config() == null ? 0.0F : EMUtilsClient.config().tweakFullbrightStrengthFactor();
	}

	@Unique
	private static float emutils$blend(float original, float target, float strength) {
		return original + (target - original) * strength;
	}

	@Unique
	private static double emutils$blend(double original, double target, float strength) {
		return original + (target - original) * strength;
	}

	@Unique
	private static int emutils$blendColor(int original, int target, float strength) {
		int red = emutils$blendChannel(original >> 16, target >> 16, strength);
		int green = emutils$blendChannel(original >> 8, target >> 8, strength);
		int blue = emutils$blendChannel(original, target, strength);
		return red << 16 | green << 8 | blue;
	}

	@Unique
	private static int emutils$blendChannel(int original, int target, float strength) {
		return Math.max(0, Math.min(255, Math.round((original & 0xFF) + ((target & 0xFF) - (original & 0xFF)) * strength)));
	}
}
