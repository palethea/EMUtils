package net.emutils.client.versioned.mixin;

import net.emutils.client.emutils.gui.settings.SettingsIconButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The EMUtils settings icon on the title screen. 1.21.11 has no row of icons under the menu yet, only the
 * language icon left of Options and the accessibility icon right of Quit, so the settings icon goes left of
 * the language icon.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
	@Unique
	private static final int EMUTILS$GAP = 4;

	protected TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void emutils$init(CallbackInfo ci) {
		AbstractWidget language = emutils$languageButton();
		if (language == null) {
			return;
		}
		SpriteIconButton icon = addRenderableWidget(SettingsIconButton.create(this));
		icon.setPosition(language.getX() - icon.getWidth() - EMUTILS$GAP, language.getY());
	}

	@Unique
	private @Nullable AbstractWidget emutils$languageButton() {
		for (GuiEventListener child : children()) {
			if (child instanceof AbstractWidget widget
				&& widget.getMessage().getContents() instanceof TranslatableContents contents
				&& contents.getKey().equals("options.language")) {
				return widget;
			}
		}
		return null;
	}
}
