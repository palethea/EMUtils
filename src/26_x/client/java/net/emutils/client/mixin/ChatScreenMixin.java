package net.emutils.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.emutils.client.emutils.chat.ChatCopyHandler;
import net.emutils.client.emutils.chat.ChatHistory;
import net.emutils.client.emutils.util.EMUtilsTexts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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
	@Unique
	private static final int SEARCH_WIDTH = 150;

	@Shadow
	protected EditBox input;

	/** Chat Search (#287): the search box above the chat input, on the right. */
	@Unique
	private @Nullable EditBox emutils$search;

	@Unique
	private int emutils$matches;

	@Unique
	private long emutils$matchesCountedAt;

	protected ChatScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void emutils$addSearchBox(CallbackInfo ci) {
		emutils$search = null;
		if (!ChatHistory.searchEnabled()) {
			ChatHistory.search(Minecraft.getInstance(), "");
			return;
		}
		int boxWidth = Math.min(SEARCH_WIDTH, width / 3);
		EditBox search = new EditBox(font, width - 4 - boxWidth, height - 29, boxWidth, 14, Component.translatable(EMUtilsTexts.CHAT_SEARCH_HINT));
		search.setHint(Component.translatable(EMUtilsTexts.CHAT_SEARCH_HINT).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
		search.setMaxLength(100);
		search.setValue(ChatHistory.typed());
		search.setResponder(text -> {
			emutils$matches = ChatHistory.search(Minecraft.getInstance(), text);
			emutils$matchesCountedAt = System.currentTimeMillis();
		});
		emutils$search = addRenderableWidget(search);
		emutils$matches = ChatHistory.search(Minecraft.getInstance(), search.getValue());
	}

	/** Closing chat shows all of it again. */
	@Inject(method = "removed", at = @At("HEAD"))
	private void emutils$clearSearch(CallbackInfo ci) {
		ChatHistory.search(Minecraft.getInstance(), "");
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void emutils$searchKeys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		EditBox search = emutils$search;
		if (search == null) {
			return;
		}
		if (event.key() == InputConstants.KEY_F && event.hasControlDownWithQuirk()) {
			setFocused(search);
			cir.setReturnValue(true);
			return;
		}
		if (getFocused() != search) {
			return;
		}
		// The search box keeps its keys: Enter and the arrows would otherwise send or recall what's in the chat input.
		if (event.key() == InputConstants.KEY_ESCAPE) {
			if (search.getValue().isEmpty()) {
				setFocused(input);
			} else {
				search.setValue("");
			}
		} else if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
			setFocused(input);
		} else {
			search.keyPressed(event);
		}
		cir.setReturnValue(true);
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

	/** How many messages the search found, left of the box; counted again each second, for new messages. */
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void emutils$drawSearchMatches(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		EditBox search = emutils$search;
		if (search == null || !ChatHistory.searching()) {
			return;
		}
		long now = System.currentTimeMillis();
		if (now - emutils$matchesCountedAt > 1000) {
			emutils$matches = ChatHistory.search(Minecraft.getInstance(), search.getValue());
			emutils$matchesCountedAt = now;
		}
		Component label = emutils$matches == 1
			? Component.translatable(EMUtilsTexts.CHAT_SEARCH_MATCH)
			: Component.translatable(EMUtilsTexts.CHAT_SEARCH_MATCHES, emutils$matches);
		int x = search.getX() - 6 - font.width(label);
		context.text(font, label, x, search.getY() + 3, emutils$matches == 0 ? 0xFFFF7777 : 0xFFAAAAAA, true);
	}
}
