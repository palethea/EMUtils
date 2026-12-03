package net.emutils.client.versioned.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Minecraft's crosshair pick, which Free Camera reruns from the player. */
@Mixin(Minecraft.class)
public interface MinecraftPickAccessor {
	@Invoker("pick")
	void emutils$pick(float partialTick);
}
