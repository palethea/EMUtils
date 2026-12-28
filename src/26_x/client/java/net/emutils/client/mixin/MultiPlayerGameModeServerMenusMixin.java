package net.emutils.client.mixin;

import net.emutils.client.emutils.inventory.ServerMenus;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Notes used blocks and container clicks, which show whether a screen is storage or a server's menu (#307). */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeServerMenusMixin {
	@Inject(method = "useItemOn", at = @At("HEAD"))
	private void emutils$noteUsedBlock(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		ServerMenus.onBlockUsed(hit.getBlockPos());
	}

	@Inject(method = "handleContainerInput", at = @At("HEAD"))
	private void emutils$beforeContainerClick(int containerId, int slotId, int button, ContainerInput input, Player player, CallbackInfo ci) {
		ServerMenus.beforeClick(slotId, input, player);
	}

	@Inject(method = "handleContainerInput", at = @At("TAIL"))
	private void emutils$afterContainerClick(int containerId, int slotId, int button, ContainerInput input, Player player, CallbackInfo ci) {
		ServerMenus.afterClick(slotId, player);
	}
}
