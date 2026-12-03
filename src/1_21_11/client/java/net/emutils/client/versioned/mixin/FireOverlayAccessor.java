package net.emutils.client.versioned.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ScreenEffectRenderer.class)
public interface FireOverlayAccessor {
	@Invoker("renderFire")
	static void emutils$renderFire(PoseStack matrices, MultiBufferSource bufferSource, TextureAtlasSprite sprite) {
		throw new AssertionError();
	}
}
