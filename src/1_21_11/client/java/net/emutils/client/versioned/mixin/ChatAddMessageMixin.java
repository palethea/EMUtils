package net.emutils.client.versioned.mixin;

import net.emutils.client.emutils.chat.ChatAddMessageHooks;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hands every chat line to the chat features (ChatHudMixin); client lines (addClientSystemMessage) come through here too. */
@Mixin(ChatComponent.class)
public abstract class ChatAddMessageMixin {
	@Inject(
		method = "addPlayerMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void emutils$beforeAddMessage(
		Component message,
		@Nullable MessageSignature signature,
		@Nullable GuiMessageTag tag,
		CallbackInfo ci
	) {
		((ChatAddMessageHooks) this).emutils$beforeAddMessage(message, signature, tag, ci);
	}

	@Inject(
		method = "addPlayerMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
		at = @At("TAIL")
	)
	private void emutils$afterAddMessage(
		Component message,
		@Nullable MessageSignature signature,
		@Nullable GuiMessageTag tag,
		CallbackInfo ci
	) {
		((ChatAddMessageHooks) this).emutils$afterAddMessage(message, signature, tag, ci);
	}
}
