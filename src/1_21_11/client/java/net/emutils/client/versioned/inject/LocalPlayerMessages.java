package net.emutils.client.versioned.inject;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** 26.x's {@code LocalPlayer.sendSystemMessage}: a chat line only this player sees. Implemented by {@code LocalPlayerMessagesMixin}. */
public interface LocalPlayerMessages {
	default void sendSystemMessage(Component message) {
		((LocalPlayer) (Object) this).displayClientMessage(message, false);
	}
}
