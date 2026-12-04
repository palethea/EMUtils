package net.emutils.client.emutils.chat;

import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The chat features' hooks around the method every chat line goes through. That method's signature differs
 * between versions, so each version folder's {@code ChatAddMessageMixin} injects into it and calls these.
 */
public interface ChatAddMessageHooks {
	/** At the start of the method; may cancel it when the chat features add the line themselves. */
	void emutils$beforeAddMessage(Component message, @Nullable MessageSignature signature, @Nullable GuiMessageTag tag, CallbackInfo ci);

	/** At the end of the method, after vanilla added the line. */
	void emutils$afterAddMessage(Component message, @Nullable MessageSignature signature, @Nullable GuiMessageTag tag, CallbackInfo ci);
}
