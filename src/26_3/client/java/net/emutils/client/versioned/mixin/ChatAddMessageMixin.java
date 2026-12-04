package net.emutils.client.versioned.mixin;

import net.emutils.client.emutils.chat.ChatAddMessageHooks;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hands every chat line to the chat features (ChatHudMixin); player and client lines both go through here. */
@Mixin(ChatComponent.class)
public abstract class ChatAddMessageMixin {
	@Inject(
		method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void emutils$beforeAddMessage(
		Component message,
		@Nullable MessageSignature signature,
		@Nullable GuiMessageSource source,
		@Nullable GuiMessageTag tag,
		CallbackInfo ci
	) {
		((ChatAddMessageHooks) this).emutils$beforeAddMessage(message, signature, tag, ci);
	}

	@Inject(
		method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
		at = @At("TAIL")
	)
	private void emutils$afterAddMessage(
		Component message,
		@Nullable MessageSignature signature,
		@Nullable GuiMessageSource source,
		@Nullable GuiMessageTag tag,
		CallbackInfo ci
	) {
		((ChatAddMessageHooks) this).emutils$afterAddMessage(message, signature, tag, ci);
	}
}
