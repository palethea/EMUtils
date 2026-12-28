package net.emutils.client.versioned.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.emutils.client.emutils.tweaks.ShulkerTooltipComponent;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shows a shulker box's preview as a panel of its own, with the tooltip's frame only around the lines below it (#305). */
@Mixin(GuiGraphicsExtractor.class)
public abstract class ShulkerPanelTooltipMixin {
	@WrapMethod(method = "renderTooltip")
	private void emutils$shulkerPanel(Font font, List<ClientTooltipComponent> lines, int x, int y, ClientTooltipPositioner positioner, @Nullable Identifier style, Operation<Void> original) {
		List<ClientTooltipComponent> panel = ShulkerTooltipComponent.asPanel(lines);
		if (panel == null) {
			original.call(font, lines, x, y, positioner, style);
		} else {
			original.call(font, panel, x, y, positioner, style);
		}
	}

	@WrapOperation(method = "renderTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/tooltip/TooltipRenderUtil;renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIILnet/minecraft/resources/Identifier;)V"))
	private void emutils$frameBelowShulkerPanel(GuiGraphicsExtractor context, int x, int y, int width, int height, @Nullable Identifier style, Operation<Void> original, @Local(argsOnly = true) Font font, @Local(argsOnly = true) List<ClientTooltipComponent> lines) {
		ShulkerTooltipComponent.drawFrame(font, lines, x, y, width, height, (frameX, frameY, frameWidth, frameHeight) -> original.call(context, frameX, frameY, frameWidth, frameHeight, style));
	}
}
