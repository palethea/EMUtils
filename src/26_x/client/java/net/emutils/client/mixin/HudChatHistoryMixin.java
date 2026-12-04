package net.emutils.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.emutils.client.emutils.chat.ChatHistory;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keep Chat Across Servers (#287): leaving a world or server clears chat and the sent message history; with the
 * setting on, they stay, and the next world or server is marked in chat. F3 + D still clears chat.
 */
@Mixin(targets = "net.minecraft.client.gui.Hud")
public abstract class HudChatHistoryMixin {
	@WrapOperation(method = "onDisconnected", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V"))
	private void emutils$keepChatOnLeave(ChatComponent chat, boolean clearHistory, Operation<Void> original) {
		if (!ChatHistory.keepOnLeave()) {
			original.call(chat, clearHistory);
		}
	}
}
