package net.emutils.client.versioned;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;

/**
 * Fabric API calls whose names differ between versions. Every supported version provides this class with the same
 * method signatures.
 */
public final class VersionedFabric {
	/** The vanilla HUD element for the status effect icons in the top-right corner. */
	public static final Identifier MOB_EFFECTS_HUD = VanillaHudElements.MOB_EFFECTS;

	private VersionedFabric() {
	}

	public static KeyMapping registerKeyMapping(KeyMapping keyMapping) {
		return KeyMappingHelper.registerKeyMapping(keyMapping);
	}

	public static LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
		return ClientCommands.literal(name);
	}

	public static <T> RequiredArgumentBuilder<FabricClientCommandSource, T> argument(String name, ArgumentType<T> type) {
		return ClientCommands.argument(name, type);
	}

	/** Turns tooltip data into the component that draws it; the factory returns null for data it doesn't handle. */
	public static void registerTooltipComponents(Function<TooltipComponent, @Nullable ClientTooltipComponent> factory) {
		ClientTooltipComponentCallback.EVENT.register(factory::apply);
	}

	/** Draws over {@code screen} after it has drawn itself, until the screen is initialized again. */
	public static void afterScreenDrawn(Screen screen, BiConsumer<Screen, GuiGraphicsExtractor> drawer) {
		ScreenEvents.afterExtract(screen).register((shown, context, mouseX, mouseY, delta) -> drawer.accept(shown, context));
	}

	/** Draws a HUD element, such as the vanilla one an EMUtils replacement wraps. */
	public static void drawHudElement(HudElement element, GuiGraphicsExtractor context, DeltaTracker tickCounter) {
		element.extractRenderState(context, tickCounter);
	}

	public static <T extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		PayloadTypeRegistry.serverboundPlay().register(type, codec);
	}

	public static <T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		PayloadTypeRegistry.clientboundPlay().register(type, codec);
	}

	/** Runs when the server says which channels it takes packets on. */
	public static void onServerboundChannelsRegistered(Consumer<List<Identifier>> listener) {
		ServerboundPlayChannelEvents.REGISTER.register((handler, sender, client, channels) -> listener.accept(channels));
	}

	/** The screen's widgets, which a widget can be added to after the screen is initialized. */
	public static List<AbstractWidget> screenWidgets(Screen screen) {
		return Screens.getWidgets(screen);
	}

	/** A HUD element drawn by {@code drawer}. */
	public static HudElement hudElement(BiConsumer<GuiGraphicsExtractor, DeltaTracker> drawer) {
		return drawer::accept;
	}

	/** Suggests the values that match what's typed so far. */
	public static CompletableFuture<Suggestions> suggest(Stream<String> values, SuggestionsBuilder builder) {
		return SharedSuggestionProvider.suggest(values, builder);
	}
}
