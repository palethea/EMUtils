package net.emutils.client.versioned.inject;

import net.minecraft.client.multiplayer.ClientPacketListener;

/**
 * 26.x's {@code ClientPacketListener.onlineMode}: whether the server authenticates players, which decides whether the
 * tab list shows player heads. 1.21.11's tab list asks whether the connection is encrypted, which only online-mode
 * servers do. Implemented by {@code ConnectionOnlineModeMixin}.
 */
public interface ConnectionOnlineMode {
	default boolean onlineMode() {
		return ((ClientPacketListener) (Object) this).getConnection().isEncrypted();
	}
}
