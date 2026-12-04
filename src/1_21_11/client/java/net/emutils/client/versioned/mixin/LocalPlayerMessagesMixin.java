package net.emutils.client.versioned.mixin;

import net.emutils.client.versioned.inject.LocalPlayerMessages;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;

/** Makes LocalPlayer implement {@link LocalPlayerMessages}, which Loom injects at compile time. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMessagesMixin implements LocalPlayerMessages {
}
