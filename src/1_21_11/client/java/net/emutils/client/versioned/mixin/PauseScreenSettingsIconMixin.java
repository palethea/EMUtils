package net.emutils.client.versioned.mixin;

import net.emutils.client.emutils.gui.settings.SettingsIconButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The EMUtils settings icon in the pause menu. 1.21.11's pause menu has no row of icons yet, so the icon goes
 * left of the Options button, as on the title screen.
 */
@Mixin(PauseScreen.class)
public abstract class PauseScreenSettingsIconMixin extends Screen {
	@Unique
	private static final int EMUTILS$GAP = 4;

	protected PauseScreenSettingsIconMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void emutils$addSettingsIcon(CallbackInfo ci) {
		AbstractWidget options = emutils$optionsButton();
		if (options == null) {
			return;
		}
		SpriteIconButton icon = addRenderableWidget(SettingsIconButton.create(this));
		icon.setPosition(options.getX() - icon.getWidth() - EMUTILS$GAP, options.getY());
	}

	@Unique
	private @Nullable AbstractWidget emutils$optionsButton() {
		for (GuiEventListener child : children()) {
			if (child instanceof AbstractWidget widget
				&& widget.getMessage().getContents() instanceof TranslatableContents contents
				&& contents.getKey().equals("menu.options")) {
				return widget;
			}
		}
		return null;
	}
}
