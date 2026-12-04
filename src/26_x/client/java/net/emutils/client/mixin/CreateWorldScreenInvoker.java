package net.emutils.client.mixin;

import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Presses Create on the create world screen, for the test launches' world. An invoker is remapped on obfuscated
 * versions, which a method looked up by name isn't (#279).
 */
@Mixin(CreateWorldScreen.class)
public interface CreateWorldScreenInvoker {
	@Invoker("onCreate")
	void emutils$onCreate();
}
