package net.emutils.client.versioned.mixin;

import net.emutils.client.versioned.inject.GameRendererTargets;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

/** Makes GameRenderer implement {@link GameRendererTargets}, which Loom injects at compile time. */
@Mixin(GameRenderer.class)
public abstract class GameRendererTargetsMixin implements GameRendererTargets {
}
