package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.emutils.client.emutils.gui.settings.SettingsIconButton;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The EMUtils settings icon, first in the pause menu's row of icons. */
@Mixin(PauseScreen.class)
public abstract class PauseScreenSettingsIconMixin extends Screen {
	protected PauseScreenSettingsIconMixin(Component title) {
		super(title);
	}

	@Inject(
		method = "createPauseMenu",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
			ordinal = 0
		)
	)
	private void emutils$addSettingsIcon(CallbackInfo ci, @Local LinearLayout iconButtonRow) {
		iconButtonRow.addChild(SettingsIconButton.create(this));
	}
}
