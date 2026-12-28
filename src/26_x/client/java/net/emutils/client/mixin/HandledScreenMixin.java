package net.emutils.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.hud.editor.HudLayoutEditorOverlay;
import net.emutils.client.emutils.inventory.InventorySearch;
import net.emutils.client.versioned.VersionedScreens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin<T extends AbstractContainerMenu> {
	@Shadow
	protected T menu;

	@Shadow
	protected int leftPos;

	@Shadow
	protected int topPos;

	@Shadow
	protected int imageWidth;

	@Shadow
	protected int titleLabelX;

	@Inject(method = "extractContents", at = @At("TAIL"))
	private void emutils$drawInventoryToolDragLine(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor context) {
		int mouseX = VersionedScreens.mouseX(context);
		int mouseY = VersionedScreens.mouseY(context);
		Slot hoveredSlot = VersionedScreens.hoveredSlot((AbstractContainerScreen<?>) (Object) this);
		InventorySearch.follow((Screen) (Object) this, leftPos, topPos);
		Inventory inventory = emutils$playerInventory();
		Minecraft client = Minecraft.getInstance();
		if (inventory != null && client != null) {
			EMUtilsClient.inventoryTools().finishDragIfBindKeyReleased(client, menu, hoveredSlot, inventory);
		}
		EMUtilsClient.inventoryTools().drawDragLine(context, hoveredSlot, leftPos, topPos, mouseX, mouseY);
		if (inventory != null && client != null) {
			EMUtilsClient.inventoryTools().drawContainerButtons(client, context, (AbstractContainerScreen<?>) (Object) this, inventory, leftPos, topPos, mouseX - leftPos, mouseY - topPos);
		}
	}

	// The method is renderLabels on 1.21.11 and extractLabels since; exactly one of them exists.
	@ModifyArg(
		method = {"extractLabels", "renderLabels"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V", ordinal = 0),
		index = 1
	)
	private Component emutils$titleBesideButtons(Component title) {
		return EMUtilsClient.inventoryTools().titleBesideButtons(Minecraft.getInstance(), (AbstractContainerScreen<?>) (Object) this, title, titleLabelX);
	}

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void emutils$renderHudLayoutEditorOverlay(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor context) {
		HudLayoutEditorOverlay.render(context, VersionedScreens.mouseX(context), VersionedScreens.mouseY(context), Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks());
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void emutils$handleInventoryToolKeyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
		if (HudLayoutEditorOverlay.handleKeyPressed(input)) {
			cir.setReturnValue(true);
			return;
		}

		if (InventorySearch.handleKeyPressed((Screen) (Object) this, input)) {
			cir.setReturnValue(true);
			return;
		}

		if (EMUtilsClient.tryOpenHudLayoutEditor(input)) {
			cir.setReturnValue(true);
			return;
		}

		if (EMUtilsClient.tryDebugGuiDump(input)) {
			cir.setReturnValue(true);
			return;
		}

		Inventory inventory = emutils$playerInventory();
		if (inventory != null && EMUtilsClient.inventoryTools().handleKeyPressed(menu, VersionedScreens.hoveredSlot((AbstractContainerScreen<?>) (Object) this), input, inventory)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "removed", at = @At("HEAD"))
	private void emutils$clearInventoryToolDrag(CallbackInfo ci) {
		InventorySearch.detach();
		HudLayoutEditorOverlay.cancelActive();
		EMUtilsClient.inventoryTools().clearDrag();
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void emutils$restoreContainerCursor(CallbackInfo ci) {
		InventorySearch.attach((AbstractContainerScreen<?>) (Object) this, leftPos, topPos, imageWidth);
		Minecraft client = Minecraft.getInstance();
		if (client != null) {
			EMUtilsClient.inventoryTools().cursor().tryRestoreAfterInit(client);
		}
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void emutils$handleHudEditorMouseClicked(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
		if (HudLayoutEditorOverlay.handleMouseClicked(click)) {
			cir.setReturnValue(true);
			return;
		}
		InventorySearch.handleMouseClicked((Screen) (Object) this, click);

		Inventory inventory = emutils$playerInventory();
		Minecraft client = Minecraft.getInstance();
		if (inventory == null || client == null) {
			return;
		}

		Slot slot = emutils$slotAt(click.x(), click.y());
		if (EMUtilsClient.inventoryTools().handleContainerButtonClicked(client, (AbstractContainerScreen<?>) (Object) this, click.button(), click.x() - leftPos, click.y() - topPos, inventory)) {
			cir.setReturnValue(true);
			return;
		}
		if (EMUtilsClient.inventoryTools().handleHoverTransferMouseClicked(client, menu, slot, click.button(), click.hasShiftDown(), inventory)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
	private void emutils$finishInventoryToolBindDrag(MouseButtonEvent click, CallbackInfoReturnable<Boolean> cir) {
		if (HudLayoutEditorOverlay.handleMouseReleased(click)) {
			cir.setReturnValue(true);
			return;
		}

		Inventory inventory = emutils$playerInventory();
		if (inventory == null) {
			return;
		}

		Slot slot = emutils$slotAt(click.x(), click.y());
		if (EMUtilsClient.inventoryTools().handleMouseReleased(menu, slot, inventory)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
	private void emutils$dragHudLayoutEditorOverlay(MouseButtonEvent click, double offsetX, double offsetY, CallbackInfoReturnable<Boolean> cir) {
		if (HudLayoutEditorOverlay.handleMouseDragged(click, offsetX, offsetY)) {
			cir.setReturnValue(true);
			return;
		}

		Inventory inventory = emutils$playerInventory();
		Minecraft client = Minecraft.getInstance();
		if (inventory == null || client == null) {
			return;
		}

		Slot slot = emutils$slotAt(click.x(), click.y());
		if (EMUtilsClient.inventoryTools().handleHoverTransferMouseDragged(client, menu, slot, click.button(), click.hasShiftDown(), inventory)) {
			cir.setReturnValue(true);
		}
	}

	@Nullable
	private Inventory emutils$playerInventory() {
		Minecraft client = Minecraft.getInstance();
		return client == null || client.player == null ? null : client.player.getInventory();
	}

	@Nullable
	private Slot emutils$slotAt(double mouseX, double mouseY) {
		double pointX = mouseX - leftPos;
		double pointY = mouseY - topPos;
		for (Slot slot : menu.slots) {
			if (slot.isActive()
				&& pointX >= slot.x - 1
				&& pointX < slot.x + 17
				&& pointY >= slot.y - 1
				&& pointY < slot.y + 17) {
				return slot;
			}
		}

		return null;
	}
}
