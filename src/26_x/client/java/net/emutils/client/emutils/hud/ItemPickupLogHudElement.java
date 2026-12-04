package net.emutils.client.emutils.hud;

import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.emutils.hud.layout.AbstractHudLayoutElement;
import net.emutils.client.emutils.hud.layout.HudLayoutConfig;
import net.emutils.client.emutils.hud.layout.HudLayoutManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class ItemPickupLogHudElement extends AbstractHudLayoutElement {
	public ItemPickupLogHudElement() {
		super(net.emutils.client.EMUtilsHudElements.ITEM_PICKUP_LOG);
	}

	@Override
	public void register() {
		ItemPickupLogRenderer.register();
	}

	@Override
	public HudOverlayPlacement.PanelDimensions unscaledDimensions(HudLayoutConfig config, Minecraft client) {
		EMUtilsConfig emUtilsConfig = (EMUtilsConfig) config;
		return new HudOverlayPlacement.PanelDimensions(ItemPickupLogRenderer.width(), ItemPickupLogRenderer.slotHeight(emUtilsConfig));
	}

	@Override
	public HudOverlayPlacement.Position defaultPosition(
		HudLayoutConfig config,
		int screenWidth,
		int screenHeight,
		HudOverlayPlacement.PanelDimensions dimensions
	) {
		return new HudOverlayPlacement.Position(
			ItemPickupLogRenderer.defaultX(screenWidth, dimensions.width()),
			ItemPickupLogRenderer.defaultY(screenHeight, dimensions.height())
		);
	}

	@Override
	public void renderPreview(
		GuiGraphicsExtractor context,
		int x,
		int y,
		HudLayoutConfig config,
		Minecraft client,
		int scalePercent
	) {
		int opacity = HudLayoutManager.layoutOpacity(id(), config);
		renderScaled(context, x, y, scalePercent / 100.0F, () ->
			ItemPickupLogRenderer.renderInSlot(context, client, (EMUtilsConfig) config, 0, 0, false, true, opacity)
		);
	}
}
