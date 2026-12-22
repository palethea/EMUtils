package net.emutils.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.emutils.client.emutils.EMHelpers;
import net.emutils.client.emutils.capes.CapeAnimations;
import net.emutils.client.emutils.capes.CustomCapeManager;
import net.emutils.client.emutils.command.EMUtilsCommand;
import net.emutils.client.emutils.commandshortcuts.CommandShortcutsManager;
import net.emutils.client.emutils.compat.MinescriptCompat;
import net.emutils.client.emutils.compat.XaeroMapIntegration;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.emutils.debug.BackgroundLaunch;
import net.emutils.client.emutils.debug.DebugGuiDumpTrigger;
import net.emutils.client.emutils.debug.DebugGuiDumper;
import net.emutils.client.emutils.debug.SmokeLaunchVerifier;
import net.emutils.client.emutils.debug.UiSnapshotter;
import net.emutils.client.emutils.food.FoodHudRenderer;
import net.emutils.client.emutils.food.FoodTooltipComponent;
import net.emutils.client.emutils.food.FoodTooltipData;
import net.emutils.client.emutils.gui.settings.SettingsScreen;
import net.emutils.client.emutils.gui.settings.SettingsWarmup;
import net.emutils.client.emutils.gui.ui.UiClosingScreens;
import net.emutils.client.emutils.gui.ui.UiFontRenderer;
import net.emutils.client.emutils.hud.ArmorStatusHudElement;
import net.emutils.client.emutils.hud.ArmorStatusRenderer;
import net.emutils.client.emutils.hud.HudOverlayRenderer;
import net.emutils.client.emutils.hud.InfoOverlayHudElement;
import net.emutils.client.emutils.hud.KeystrokesHudElement;
import net.emutils.client.emutils.hud.LookAtInfoHudElement;
import net.emutils.client.emutils.hud.LookAtInfoRenderer;
import net.emutils.client.emutils.hud.ScoreboardHudElement;
import net.emutils.client.emutils.hud.TabListHudElement;
import net.emutils.client.emutils.hud.editor.HudLayoutEditorOverlay;
import net.emutils.client.emutils.hud.layout.HudLayoutManager;
import net.emutils.client.emutils.hud.layout.HudLayoutMigration;
import net.emutils.client.emutils.hud.layout.HudLayoutRegistry;
import net.emutils.client.emutils.inventory.InventoryPreviewHudElement;
import net.emutils.client.emutils.inventory.InventorySearch;
import net.emutils.client.emutils.inventory.InventoryToolsManager;
import net.emutils.client.emutils.inventory.MassDropManager;
import net.emutils.client.emutils.map.MapManager;
import net.emutils.client.emutils.map.MinimapHudElement;
import net.emutils.client.emutils.map.MinimapRenderer;
import net.emutils.client.emutils.map.WorldMapScreen;
import net.emutils.client.emutils.minescript.MinescriptKeybindManager;
import net.emutils.client.emutils.minescript.gui.ScriptsScreen;
import net.emutils.client.emutils.profile.Profile;
import net.emutils.client.emutils.profile.ProfileManager;
import net.emutils.client.emutils.reconnect.AutoReconnectManager;
import net.emutils.client.emutils.render.BeaconRadiusRenderer;
import net.emutils.client.emutils.render.LightLevelOverlayRenderer;
import net.emutils.client.emutils.screenshot.gui.GalleryScreen;
import net.emutils.client.emutils.screenshot.gui.GalleryThumbnails;
import net.emutils.client.emutils.spotify.SpotifyHudElement;
import net.emutils.client.emutils.spotify.SpotifyPlaybackService;
import net.emutils.client.emutils.text.EmUtilsChatPrefix;
import net.emutils.client.emutils.tweaks.ShulkerTooltipComponent;
import net.emutils.client.emutils.tweaks.ShulkerTooltipData;
import net.emutils.client.emutils.tweaks.TweaksManager;
import net.emutils.client.emutils.util.DataFiles;
import net.emutils.client.emutils.util.EMUtilsTexts;
import net.emutils.client.emutils.waypoint.ExplorerMaps;
import net.emutils.client.emutils.waypoint.SharedWaypoint;
import net.emutils.client.emutils.waypoint.WaypointChatShare;
import net.emutils.client.emutils.waypoint.WaypointManager;
import net.emutils.client.emutils.waypoint.WaypointRenderer;
import net.emutils.client.emutils.waypoint.WaypointTarget;
import net.emutils.client.emutils.waypoint.gui.WaypointsScreen;
import net.emutils.client.emutils.zoom.ZoomManager;
import net.emutils.client.versioned.VersionedFabric;
import net.emutils.client.versioned.VersionedInput;
import net.emutils.client.versioned.VersionedScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EMUtilsClient implements ClientModInitializer {
	public static final String MOD_ID = "emutils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static EMUtilsConfig config;
	private static ProfileManager profileManager;
	private static AutoReconnectManager autoReconnectManager;
	private static WaypointManager waypointManager;
	private static ZoomManager zoomManager;
	private static TweaksManager tweaksManager;
	private static SpotifyPlaybackService spotifyPlaybackService;
	private static InventoryToolsManager inventoryToolsManager;
	private static MassDropManager massDropManager;
	private static CommandShortcutsManager commandShortcutsManager;
	private static MinescriptKeybindManager minescriptKeybindManager;
	private static KeyMapping openGalleryKeyMapping;
	private static KeyMapping openScriptManagerKeyMapping;
	private static KeyMapping openSettingsHubKeyMapping;
	private static KeyMapping openHudLayoutEditorKeyMapping;
	private static KeyMapping openWaypointsKeyMapping;
	private static KeyMapping addWaypointKeyMapping;
	private static KeyMapping addWaypointAtCrosshairKeyMapping;
	private static KeyMapping copyCoordinatesKeyMapping;
	private static KeyMapping massDropKeyMapping;
	private static KeyMapping worldMapKeyMapping;
	private static KeyMapping mapCavesKeyMapping;
	private static KeyMapping debugDumpGuiKeyMapping;
	private static KeyMapping nextProfileKeyMapping;

	@Override
	public void onInitializeClient() {
		EMHelpers.registerTranslationPrefix(MOD_ID);
		profileManager = ProfileManager.load();
		config = profileManager.loadActive();
		EMHelpers.configure(MOD_ID, EMUtilsClient::config, () -> zoomManager != null && zoomManager.shouldHideHud());
		HudLayoutMigration.migrateIfNeeded(config);
		autoReconnectManager = new AutoReconnectManager();
		waypointManager = new WaypointManager();
		zoomManager = new ZoomManager();
		tweaksManager = new TweaksManager();
		spotifyPlaybackService = new SpotifyPlaybackService();
		inventoryToolsManager = new InventoryToolsManager();
		massDropManager = new MassDropManager();
		commandShortcutsManager = new CommandShortcutsManager();
		minescriptKeybindManager = new MinescriptKeybindManager();
		registerKeyMappings();
		registerTooltipComponents();
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> ExplorerMaps.appendTooltip(stack, lines));
		EMUtilsCommand.register();
		SmokeLaunchVerifier.registerIfEnabled();

		ClientTickEvents.START_CLIENT_TICK.register(client -> tweaksManager.tickAutoTool(client));
		ClientTickEvents.END_CLIENT_TICK.register(EMUtilsClient::tickClient);
		WaypointRenderer.register();
		WaypointChatShare.register();
		BeaconRadiusRenderer.register();
		LightLevelOverlayRenderer.register();
		net.emutils.client.emutils.render.BlockOutlineRenderer.register();
		MapManager.register();
		net.emutils.client.emutils.map.MapServerWorlds.register();
		net.emutils.client.emutils.map.MapServerRules.register();
		registerHudLayoutElements();
		UiClosingScreens.register();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			autoReconnectManager.captureCurrentServer(client);
			CustomCapeManager.clear();
			if (client.player != null) {
				CustomCapeManager.onLoadTexture(client.player.getGameProfile());
			}
			inventoryToolsManager.onWorldJoin(client);
			profileManager.onJoin(client);
			net.emutils.client.emutils.chat.ChatHistory.onJoin(client);
			net.emutils.client.emutils.hud.ItemPickupLogRenderer.clear();
			// Data files that couldn't be read and were kept as a copy (#250).
			DataFiles.reportBroken(client);
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			inventoryToolsManager.onWorldLeave(client);
			// A temporary waypoint (#226) lasts until you leave; disconnects arrive on the network thread.
			client.execute(() -> waypoint().dropTemporary());
			tweaksManager.resetSession();
			autoReconnectManager.onDisconnected();
			GalleryThumbnails.freeShared();
			// Disconnects arrive on the network thread; write on the render thread, which changes the config.
			client.execute(EMUtilsClient::flushConfig);
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> flushConfig());

		String version = FabricLoader.getInstance()
			.getModContainer(MOD_ID)
			.map(container -> container.getMetadata().getVersion().getFriendlyString())
			.orElse("unknown");

		LOGGER.info("EMUtils {} loaded.", version);
	}

	private static void tickClient(Minecraft client) {
		SettingsWarmup.tick(client);
		EMUtilsCommand.tick(client);
		MinescriptCompat.tickJobs();
		minescriptKeybindManager.tick(client);
		commandShortcutsManager.tick(client);
		handleKeyMappings(client);
		autoReconnectManager.tick(client);
		waypointManager.tick(client);
		ExplorerMaps.tick(client);
		zoomManager.tick(client);
		tweaksManager.tick(client);
		inventoryToolsManager.tick(client);
		InventorySearch.clearCache();
		FoodHudRenderer.tick(client);
		HudOverlayRenderer.tick(client);
		LookAtInfoRenderer.tick(client);
		ArmorStatusRenderer.tick(client);
		MinimapRenderer.tick();
		MapManager.tick(client);
		tickSpotify(client);
		BackgroundLaunch.tick(client);
		UiFontRenderer.freeReleased();
		CapeAnimations.tick();
		if (config != null) {
			config.flushIfDue();
		}
		SmokeLaunchVerifier.tick(client);
		UiSnapshotter.tick(client);
	}

	private static void tickSpotify(Minecraft client) {
		EMUtilsConfig config = config();
		if (config == null) {
			return;
		}

		if (!config.spotifyEnabled()) {
			return;
		}
		boolean pauseMenu = net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client) instanceof PauseScreen && config.spotifyPlayerEnabled();
		boolean hud = config.spotifyHudOverlay() && client.player != null && client.level != null;
		if (pauseMenu || hud) {
			spotifyPlaybackService.tick(true);
		}
	}

	private static void registerTooltipComponents() {
		VersionedFabric.registerTooltipComponents(data -> {
			if (data instanceof ShulkerTooltipData shulkerData) {
				return new ShulkerTooltipComponent(shulkerData);
			}
			if (data instanceof FoodTooltipData foodData) {
				return new FoodTooltipComponent(foodData);
			}

			return null;
		});
	}

	private static void registerHudLayoutElements() {
		HudLayoutRegistry.register(MOD_ID, new InfoOverlayHudElement());
		HudLayoutRegistry.register(MOD_ID, new SpotifyHudElement());
		HudLayoutRegistry.register(MOD_ID, new InventoryPreviewHudElement());
		HudLayoutRegistry.register(MOD_ID, new LookAtInfoHudElement());
		HudLayoutRegistry.register(MOD_ID, new KeystrokesHudElement());
		HudLayoutRegistry.register(MOD_ID, new ArmorStatusHudElement());
		HudLayoutRegistry.register(MOD_ID, new net.emutils.client.emutils.hud.ItemPickupLogHudElement());
		// Minimap (#212).
		HudLayoutRegistry.register(MOD_ID, new MinimapHudElement());
		// Custom Scoreboard (#169): replaces the vanilla sidebar element while turned on.
		HudLayoutRegistry.register(MOD_ID, new ScoreboardHudElement());
		// Custom Tab List (#170): replaces the vanilla player list element while turned on.
		HudLayoutRegistry.register(MOD_ID, new TabListHudElement());
		// Hide Effects (#176): the vanilla effect icons in the top-right corner are skipped while hidden.
		HudElementRegistry.replaceElement(VersionedFabric.MOB_EFFECTS_HUD, effects -> VersionedFabric.hudElement((context, tickCounter) -> {
			EMUtilsConfig config = config();
			if (config == null || !config.hideHudEffects()) {
				VersionedFabric.drawHudElement(effects, context, tickCounter);
			}
		}));
	}

	private static void registerKeyMappings() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "general"));
		zoomManager.setKeyMapping(VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.zoom",
			VersionedInput.keyboardType(),
			InputConstants.KEY_C,
			category
		)));
		KeyMapping freelookKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.freelook",
			VersionedInput.keyboardType(),
			InputConstants.KEY_LALT,
			category
		));
		openSettingsHubKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.open_settings_hub",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		openWaypointsKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.open_waypoints",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		addWaypointKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.add_waypoint",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		addWaypointAtCrosshairKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.add_waypoint_at_crosshair",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		copyCoordinatesKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.copy_coordinates",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		openGalleryKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.open_gallery",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		openScriptManagerKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.open_script_manager",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		openHudLayoutEditorKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.open_hud_layout_editor",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping slotLockKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.slot_lock",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping slotBindKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.slot_bind",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping quickStackKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.quick_stack",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping placeBelowKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.place_below",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping lockedYPlacementKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.locked_y_placement",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping freeCameraKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.free_camera",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping beaconRadiusKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.beacon_radius_outline",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping lightLevelOverlayKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.light_level_overlay",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		KeyMapping minimapZoomInKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.minimap_zoom_in",
			VersionedInput.keyboardType(),
			InputConstants.KEY_EQUALS,
			category
		));
		KeyMapping minimapZoomOutKey = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.minimap_zoom_out",
			VersionedInput.keyboardType(),
			InputConstants.KEY_MINUS,
			category
		));
		// M, like most map mods; left unbound beside Xaero's World Map, which uses M too.
		worldMapKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.world_map",
			VersionedInput.keyboardType(),
			XaeroMapIntegration.worldMapLoaded() ? InputConstants.UNKNOWN.getValue() : InputConstants.KEY_M,
			category
		));
		mapCavesKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.map_caves",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));
		massDropKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.mass_drop",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));

		nextProfileKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.next_profile",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			category
		));

		KeyMapping.Category debugCategory = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "debug"));
		debugDumpGuiKeyMapping = VersionedFabric.registerKeyMapping(new KeyMapping(
			"key.emutils.debug_dump_gui",
			VersionedInput.keyboardType(),
			InputConstants.UNKNOWN.getValue(),
			debugCategory
		));

		tweaksManager.setKeyMappings(freelookKey, placeBelowKey, lockedYPlacementKey, freeCameraKey);
		BeaconRadiusRenderer.setKeyMapping(beaconRadiusKey);
		LightLevelOverlayRenderer.setKeyMapping(lightLevelOverlayKey);
		MinimapRenderer.setKeyMappings(minimapZoomInKey, minimapZoomOutKey);
		inventoryToolsManager.setKeyMappings(slotLockKey, slotBindKey, quickStackKey);
	}

	private static void handleKeyMappings(Minecraft client) {
		while (nextProfileKeyMapping != null && nextProfileKeyMapping.consumeClick()) {
			if (profileManager.profiles().size() < 2) {
				continue;
			}
			Profile next = profileManager.pickNext();
			if (next == null) {
				ProfileManager.reportSwitchFailed(client);
			} else if (client.player != null) {
				client.player.sendSystemMessage(EmUtilsChatPrefix.chat(Component.translatable(EMUtilsTexts.PROFILE_SWITCHED, next.name())));
			}
		}
		while (openGalleryKeyMapping != null && openGalleryKeyMapping.consumeClick()) {
			Screen current = net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client);
			if (!(current instanceof GalleryScreen)) {
				client.gui.setScreen(new GalleryScreen(current));
			}
		}
		while (openScriptManagerKeyMapping != null && openScriptManagerKeyMapping.consumeClick()) {
			Screen current = net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client);
			if (MinescriptCompat.isLoaded() && !(current instanceof ScriptsScreen)) {
				client.gui.setScreen(new ScriptsScreen(current));
			}
		}
		while (openSettingsHubKeyMapping != null && openSettingsHubKeyMapping.consumeClick()) {
			if (!(net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client) instanceof SettingsScreen)) {
				client.gui.setScreen(new SettingsScreen(net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client)));
			}
		}
		while (openWaypointsKeyMapping != null && openWaypointsKeyMapping.consumeClick()) {
			Screen current = net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client);
			if (!(current instanceof WaypointsScreen)) {
				client.gui.setScreen(new WaypointsScreen(current));
			}
		}
		while (worldMapKeyMapping != null && worldMapKeyMapping.consumeClick()) {
			// Pressed again while the map is open, the map closes itself.
			if (config.worldMap() && net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client) == null) {
				WorldMapScreen.open(client, worldMapKeyMapping);
			}
		}
		while (mapCavesKeyMapping != null && mapCavesKeyMapping.consumeClick()) {
			// Like Xaero's manual cave mode: the cave view on wherever you are, or back to switching by itself.
			if (!net.emutils.client.emutils.map.MapManager.cavesAllowed()) {
				if (net.emutils.client.emutils.map.MapManager.cavesOffByServer()) {
					VersionedScreens.hud(client).setOverlayMessage(Component.translatable(EMUtilsTexts.UI_SERVER_OFF_MESSAGE, Component.translatable(EMUtilsTexts.OPTION_MAP_CAVES)), false);
				} else {
					net.emutils.client.emutils.util.UnfairFeatures.tellOff(client, Component.translatable(EMUtilsTexts.OPTION_MAP_CAVES));
				}
				continue;
			}
			boolean forced = net.emutils.client.emutils.map.MapManager.toggleManualCaves();
			VersionedScreens.hud(client).setOverlayMessage(Component.translatable(forced ? EMUtilsTexts.MAP_CAVES_FORCED : EMUtilsTexts.MAP_CAVES_AUTO), false);
		}
		while (addWaypointKeyMapping != null && addWaypointKeyMapping.consumeClick()) {
			Screen current = net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client);
			// Holding an explorer map (#241): its destination, filled in.
			if (current == null && ExplorerMaps.addFromHeld(client)) {
				continue;
			}
			if (!(current instanceof WaypointsScreen)) {
				client.gui.setScreen(WaypointsScreen.addWaypoint(current));
			}
		}
		while (addWaypointAtCrosshairKeyMapping != null && addWaypointAtCrosshairKeyMapping.consumeClick()) {
			Screen current = net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client);
			if (current instanceof WaypointsScreen || client.player == null || !waypointManager.enabled()) {
				continue;
			}
			SharedWaypoint target = WaypointTarget.lookedAt(client);
			if (target == null) {
				net.emutils.client.emutils.compat.MinecraftClientCompat.chat(client).addClientSystemMessage(
					net.emutils.client.emutils.text.EmUtilsChatPrefix.chat(net.emutils.client.emutils.waypoint.WaypointMessage.noTarget())
				);
			} else {
				client.gui.setScreen(WaypointsScreen.addShared(current, target));
			}
		}
		while (copyCoordinatesKeyMapping != null && copyCoordinatesKeyMapping.consumeClick()) {
			waypointManager.copyCurrentCoordinates(client);
		}
		while (openHudLayoutEditorKeyMapping != null && openHudLayoutEditorKeyMapping.consumeClick()) {
			openHudLayoutEditor(client);
		}
		while (massDropKeyMapping != null && massDropKeyMapping.consumeClick()) {
			massDropManager.dropSelected(client);
		}
		BeaconRadiusRenderer.tick();
		LightLevelOverlayRenderer.tick();
		DebugGuiDumpTrigger.tryFromBinding(debugDumpGuiKeyMapping);
	}

	public static boolean tryDebugGuiDump(KeyEvent input) {
		return DebugGuiDumpTrigger.tryFromInput(debugDumpGuiKeyMapping, input);
	}

	public static boolean tryOpenHudLayoutEditor(KeyEvent input) {
		if (openHudLayoutEditorKeyMapping == null || !openHudLayoutEditorKeyMapping.matches(input)) {
			return false;
		}

		openHudLayoutEditor(Minecraft.getInstance());
		return true;
	}

	private static void openHudLayoutEditor(Minecraft client) {
		if (client != null && net.emutils.client.emutils.compat.MinecraftClientCompat.screen(client) instanceof AbstractContainerScreen<?>) {
			HudLayoutEditorOverlay.open(MOD_ID, client);
			return;
		}

		HudLayoutManager.openEditor(MOD_ID, client);
	}

	/** Writes pending config changes now instead of waiting for the save delay. */
	private static void flushConfig() {
		if (config != null) {
			config.flush();
		}
	}

	public static void replaceConfig(EMUtilsConfig next) {
		config = next;
		next.applyRuntimeState();
	}

	public static EMUtilsConfig config() {
		return config;
	}

	public static ProfileManager profiles() {
		return profileManager;
	}

	public static AutoReconnectManager autoReconnect() {
		return autoReconnectManager;
	}

	public static WaypointManager waypoint() {
		return waypointManager;
	}

	public static ZoomManager zoom() {
		return zoomManager;
	}

	public static TweaksManager tweaks() {
		return tweaksManager;
	}

	public static SpotifyPlaybackService spotify() {
		return spotifyPlaybackService;
	}

	public static InventoryToolsManager inventoryTools() {
		return inventoryToolsManager;
	}

	public static MassDropManager massDrop() {
		return massDropManager;
	}

	public static CommandShortcutsManager commandShortcuts() {
		return commandShortcutsManager;
	}

	public static MinescriptKeybindManager minescriptKeybinds() {
		return minescriptKeybindManager;
	}
}
