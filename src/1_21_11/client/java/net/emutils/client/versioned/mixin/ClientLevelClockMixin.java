package net.emutils.client.versioned.mixin;

import net.emutils.client.versioned.inject.ClientLevelClock;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ClientLevel implement {@link ClientLevelClock}, which Loom injects at compile time. */
@Mixin(ClientLevel.class)
public abstract class ClientLevelClockMixin implements ClientLevelClock {
}
