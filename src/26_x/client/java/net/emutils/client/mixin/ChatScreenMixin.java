package net.emutils.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.emutils.client.emutils.chat.ChatCopyHandler;
import net.emutils.client.emutils.chat.ChatHistory;
import net.emutils.client.emutils.chat.ChatSearchBox;
import net.emutils.client.emutils.compat.MinecraftClientCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
	@Shadow
	protected EditBox input;

	/** Chat Search (#287): the search button above the chat input, on the right, that opens into a search box. */
	@Unique
	private @Nullable ChatSearchBox emutils$search;

	protected ChatScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void emutils$addSearchBox(CallbackInfo ci) {
		boolean open = emutils$search != null && emutils$search.isOpen();
		emutils$search = null;
		if (!ChatHistory.searchEnabled()) {
			ChatHistory.search(Minecraft.getInstance(), "");
			return;
		}
		// 14 is the height of the chat input's row.
		emutils$search = addRenderableWidget(new ChatSearchBox(width - 4, height - 14 - 4 - ChatSearchBox.SIZE, width, open, this::emutils$focusSearch));
	}

	/**
	 * Moves the keyboard between the chat input and the search box. Vanilla keeps the input from losing focus, which
	 * would leave its cursor blinking while the search box is typed in, so that's lifted for as long as it is.
	 */
	@Unique
	private void emutils$focusSearch(boolean search) {
		input.setCanLoseFocus(search);
		setFocused(search ? emutils$search : input);
	}

	/** Closing chat shows all of it again. */
	@Inject(method = "removed", at = @At("HEAD"))
	private void emutils$clearSearch(CallbackInfo ci) {
		ChatHistory.search(Minecraft.getInstance(), "");
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void emutils$searchKeys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		ChatSearchBox search = emutils$search;
		if (search == null) {
			return;
		}
		if (event.key() == InputConstants.KEY_F && event.hasControlDownWithQuirk()) {
			search.open();
			cir.setReturnValue(true);
			return;
		}
		// The search box keeps its keys: Enter and the arrows would otherwise send or recall what's in the chat input.
		// Page Up and Page Down still scroll chat, to look through what was found.
		if (getFocused() == search && event.key() != InputConstants.KEY_PAGEUP && event.key() != InputConstants.KEY_PAGEDOWN) {
			cir.setReturnValue(search.keyPressed(event));
		}
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void emutils$copyChatOnCtrlMouseButtonEvent(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
		if (click.button() != InputConstants.MOUSE_BUTTON_LEFT || !click.hasControlDownWithQuirk()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		if (ChatCopyHandler.tryCopyMouseButtonEventedMessage(client, click)) {
			cir.setReturnValue(true);
			cir.cancel();
		}
	}

	/** A click anywhere but the open search box goes back to the chat input (#296). */
	@Inject(method = "mouseClicked", at = @At("RETURN"))
	private void emutils$focusAfterClick(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
		ChatSearchBox search = emutils$search;
		// The click can have closed chat, such as one on a link.
		if (search == null || MinecraftClientCompat.screen(Minecraft.getInstance()) != this) {
			return;
		}
		if (!search.isOpen()) {
			if (getFocused() == search) {
				emutils$focusSearch(false);
			}
		} else if (!search.isMouseOver(click.x(), click.y())) {
			search.leave();
		}
	}
}
