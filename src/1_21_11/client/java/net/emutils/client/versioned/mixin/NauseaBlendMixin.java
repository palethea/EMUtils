package net.emutils.client.versioned.mixin;

import net.emutils.client.EMUtilsClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No Nausea with a shader pack on (#304): Iris turns the view itself on 1.21.11, by how strong the effect looks. Newer
 * versions of it use vanilla's turn, which GameRendererMixin stops.
 */
@Mixin(LivingEntity.class)
public abstract class NauseaBlendMixin {
	@Inject(method = "getEffectBlendFactor", at = @At("HEAD"), cancellable = true)
	private void emutils$noNauseaSpin(Holder<MobEffect> effect, float partialTick, CallbackInfoReturnable<Float> cir) {
		if ((Object) this instanceof LocalPlayer && effect == MobEffects.NAUSEA && EMUtilsClient.config() != null && EMUtilsClient.config().tweakNoNausea()) {
			cir.setReturnValue(0.0F);
		}
	}
}
