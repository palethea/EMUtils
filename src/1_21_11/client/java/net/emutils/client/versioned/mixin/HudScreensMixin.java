package net.emutils.client.versioned.mixin;

import net.emutils.client.versioned.inject.HudScreens;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Hud implement {@link HudScreens}, which Loom injects at compile time. */
@Mixin(Hud.class)
public abstract class HudScreensMixin implements HudScreens {
}
