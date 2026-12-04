package net.emutils.client.versioned.mixin;

import net.emutils.client.versioned.inject.ConnectionOnlineMode;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ClientPacketListener implement {@link ConnectionOnlineMode}, which Loom injects at compile time. */
@Mixin(ClientPacketListener.class)
public abstract class ConnectionOnlineModeMixin implements ConnectionOnlineMode {
}
