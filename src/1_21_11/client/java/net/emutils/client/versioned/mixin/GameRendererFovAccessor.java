package net.emutils.client.versioned.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The game renderer's field of view, which 1.21.11 works out there rather than on the camera. */
@Mixin(GameRenderer.class)
public interface GameRendererFovAccessor {
	@Invoker("getFov")
	float emutils$getFov(Camera camera, float partialTick, boolean useFovSetting);
}
