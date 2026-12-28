package net.emutils.client.emutils.debug;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.EMUtilsHudElements;
import net.emutils.client.emutils.accessor.KeyBindingAccess;
import net.emutils.client.emutils.capes.CapeAnimations;
import net.emutils.client.emutils.capes.CapeSource;
import net.emutils.client.emutils.capes.CustomCapeManager;
import net.emutils.client.emutils.chat.ChatSearchBox;
import net.emutils.client.emutils.commandshortcuts.CommandShortcut;
import net.emutils.client.emutils.commandshortcuts.gui.CommandShortcutsScreen;
import net.emutils.client.emutils.compat.MinecraftClientCompat;
import net.emutils.client.emutils.compat.MinescriptCompat;
import net.emutils.client.emutils.compat.XaeroMapIntegration;
import net.emutils.client.emutils.config.ConfigTransfer;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.emutils.gui.hub.HubFeature;
import net.emutils.client.emutils.gui.hub.HubIcons;
import net.emutils.client.emutils.gui.settings.KeybindsScreen;
import net.emutils.client.emutils.gui.settings.MapSettingsScreen;
import net.emutils.client.emutils.gui.settings.SettingsIconButton;
import net.emutils.client.emutils.gui.settings.SettingsScreen;
import net.emutils.client.emutils.gui.ui.UiAnim;
import net.emutils.client.emutils.gui.ui.UiCodeFont;
import net.emutils.client.emutils.gui.ui.UiContextMenu;
import net.emutils.client.emutils.gui.ui.UiFontFamily;
import net.emutils.client.emutils.gui.ui.UiFontRenderer;
import net.emutils.client.emutils.gui.ui.UiLoadingOverlay;
import net.emutils.client.emutils.gui.ui.UiMotion;
import net.emutils.client.emutils.gui.ui.UiText;
import net.emutils.client.emutils.gui.ui.UiTextField;
import net.emutils.client.emutils.gui.ui.UiTheme;
import net.emutils.client.emutils.hud.ArmorStatusDisplay;
import net.emutils.client.emutils.hud.ArmorStatusRenderer;
import net.emutils.client.emutils.hud.ClickCounter;
import net.emutils.client.emutils.hud.HudFont;
import net.emutils.client.emutils.hud.HudOverlayData;
import net.emutils.client.emutils.hud.HudOverlayLine;
import net.emutils.client.emutils.hud.HudOverlayRenderer;
import net.emutils.client.emutils.hud.HudStyle;
import net.emutils.client.emutils.hud.HudTextShadow;
import net.emutils.client.emutils.hud.HudTpsTracker;
import net.emutils.client.emutils.hud.KeystrokesStyle;
import net.emutils.client.emutils.hud.LookAtInfoData;
import net.emutils.client.emutils.hud.ScoreboardRenderer;
import net.emutils.client.emutils.hud.ScoreboardTitleAlignment;
import net.emutils.client.emutils.hud.TabListPing;
import net.emutils.client.emutils.hud.TabListRenderer;
import net.emutils.client.emutils.hud.TabListSort;
import net.emutils.client.emutils.hud.editor.HudEditorScreen;
import net.emutils.client.emutils.hud.layout.HudLayoutDraft;
import net.emutils.client.emutils.hud.layout.HudLayoutManager;
import net.emutils.client.emutils.inventory.InventorySearch;
import net.emutils.client.emutils.inventory.InventorySortMode;
import net.emutils.client.emutils.inventory.InventorySortSpeed;
import net.emutils.client.emutils.inventory.ServerMenus;
import net.emutils.client.emutils.inventory.SlotLockStyle;
import net.emutils.client.emutils.inventory.gui.MassDropItemsScreen;
import net.emutils.client.emutils.map.MapBlockLook;
import net.emutils.client.emutils.map.MapBlockLooks;
import net.emutils.client.emutils.map.MapDraw;
import net.emutils.client.emutils.map.MapExport;
import net.emutils.client.emutils.map.MapLoadSpeed;
import net.emutils.client.emutils.map.MapManager;
import net.emutils.client.emutils.map.MapRadar;
import net.emutils.client.emutils.map.MapServerRules;
import net.emutils.client.emutils.map.MinimapRenderer;
import net.emutils.client.emutils.map.MinimapShape;
import net.emutils.client.emutils.map.MinimapZoom;
import net.emutils.client.emutils.map.RadarGroup;
import net.emutils.client.emutils.map.WorldMapScreen;
import net.emutils.client.emutils.minescript.MinescriptKeyBinding;
import net.emutils.client.emutils.minescript.MinescriptKeybindStore;
import net.emutils.client.emutils.minescript.MinescriptPython;
import net.emutils.client.emutils.minescript.gui.ScriptsScreen;
import net.emutils.client.emutils.packs.PackType;
import net.emutils.client.emutils.packs.ResourcePackController;
import net.emutils.client.emutils.packs.gui.PacksScreen;
import net.emutils.client.emutils.packs.modrinth.ModrinthClient;
import net.emutils.client.emutils.packs.modrinth.ModrinthFile;
import net.emutils.client.emutils.profile.Profile;
import net.emutils.client.emutils.profile.ProfileColor;
import net.emutils.client.emutils.profile.ProfileIcon;
import net.emutils.client.emutils.profile.ProfileManager;
import net.emutils.client.emutils.profile.gui.ProfilesScreen;
import net.emutils.client.emutils.reconnect.AutoReconnectManager;
import net.emutils.client.emutils.render.BeaconRadiusRenderer;
import net.emutils.client.emutils.render.LightLevelOverlayRenderer;
import net.emutils.client.emutils.render.MapLineClip;
import net.emutils.client.emutils.screenshot.ScreenshotMessage;
import net.emutils.client.emutils.screenshot.gui.GalleryScreen;
import net.emutils.client.emutils.spotify.SpotifyTrackState;
import net.emutils.client.emutils.tweaks.AntiDurabilityBreak;
import net.emutils.client.emutils.tweaks.AntiDurabilityUnit;
import net.emutils.client.emutils.tweaks.AutoToolEnchantment;
import net.emutils.client.emutils.tweaks.AutoToolManager;
import net.emutils.client.emutils.tweaks.FreeCameraManager;
import net.emutils.client.emutils.tweaks.FreelookManager;
import net.emutils.client.emutils.tweaks.SkyFlashAccess;
import net.emutils.client.emutils.util.ChatActions;
import net.emutils.client.emutils.util.DataFiles;
import net.emutils.client.emutils.util.EMUtilsPaths;
import net.emutils.client.emutils.waypoint.ExplorerMaps;
import net.emutils.client.emutils.waypoint.SharedWaypoint;
import net.emutils.client.emutils.waypoint.Waypoint;
import net.emutils.client.emutils.waypoint.WaypointChatShare;
import net.emutils.client.emutils.waypoint.WaypointClickHandler;
import net.emutils.client.emutils.waypoint.WaypointCoordinateFormat;
import net.emutils.client.emutils.waypoint.WaypointCoordinates;
import net.emutils.client.emutils.waypoint.WaypointDimensions;
import net.emutils.client.emutils.waypoint.WaypointEntry;
import net.emutils.client.emutils.waypoint.WaypointManager;
import net.emutils.client.emutils.waypoint.WaypointMarkerRenderer;
import net.emutils.client.emutils.waypoint.WaypointMessage;
import net.emutils.client.emutils.waypoint.WaypointReachAction;
import net.emutils.client.emutils.waypoint.WaypointShare;
import net.emutils.client.emutils.waypoint.WaypointShareFormat;
import net.emutils.client.emutils.waypoint.WaypointSort;
import net.emutils.client.emutils.waypoint.WaypointTarget;
import net.emutils.client.emutils.waypoint.WaypointType;
import net.emutils.client.emutils.waypoint.XaeroWaypointImport;
import net.emutils.client.emutils.waypoint.gui.WaypointsScreen;
import net.emutils.client.emutils.zoom.ZoomManager;
import net.emutils.client.mixin.HandledScreenAccessor;
import net.emutils.client.mixin.MouseAccess;
import net.emutils.client.versioned.VersionedGame;
import net.emutils.client.versioned.VersionedInput;
import net.emutils.client.versioned.VersionedScreens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Development aid: with {@code -Demutils.uiSnapshot=true} (Gradle property {@code emutilsUiSnapshot}),
 * the client enters a test world, opens the new settings screen, saves screenshots of it at GUI
 * scales 3 (dark and light), 2, 1 and 4, then a few settings sheets and the color picker at each
 * scale, closes the screen, and quits. Screenshots land in the run directory's {@code screenshots}
 * folder, named after their step and label (for example {@code 151-mass-drop-list-with-items.png}),
 * so a rerun replaces the old ones.
 *
 * <p>To check only a few screens, run a range of steps with {@code emutilsUiSnapshotFrom} and
 * {@code emutilsUiSnapshotTo} (both inclusive). Include the section's setup and cleanup steps, since
 * the run stops right after the last one.
 */
public final class UiSnapshotter {
	private static final String ENABLED_PROPERTY = "emutils.uiSnapshot";
	private static final int SETTLE_TICKS = 25;
	/** Layout keycodes of keys that move focus: 26.3 and later read those from the event, not the key. */
	private static final int SDL_KEYCODE_TAB = 9;
	private static final int SDL_KEYCODE_UP = 0x40000052;
	private static final int SDL_KEYCODE_DOWN = 0x40000051;

	private static boolean enabled = Boolean.getBoolean(ENABLED_PROPERTY);
	private static int worldTicks;
	/** {@code -Demutils.uiSnapshotFrom=N} (Gradle property {@code emutilsUiSnapshotFrom}) starts at step N. */
	private static int step = Integer.getInteger("emutils.uiSnapshotFrom", 0);
	/** {@code -Demutils.uiSnapshotTo=N} (Gradle property {@code emutilsUiSnapshotTo}) stops after step N. */
	private static final int LAST_STEP = Integer.getInteger("emutils.uiSnapshotTo", Integer.MAX_VALUE);
	private static int stepTicks;
	/** Where you stood before going down into the cave of steps 399 to 401. */
	private static int @Nullable [] caveReturn;
	/** The world the map was in before step 402 started a new one. */
	private static @Nullable String firstWorld;
	/** The temporary waypoint of step 407, and where step 408 teleported from. */
	private static @Nullable Waypoint temporaryMark;
	private static int @Nullable [] teleportFrom;
	/** The second world's id and its waypoint, in steps 402 and 403. */
	private static @Nullable String secondWorldId;
	private static @Nullable Waypoint secondWorldMark;
	/** Whether step 399 saw the map left behind kept under the new one. */
	private static boolean sawBackdrop;
	/** The world map showing the Nether while the settings are open over it, in step 396. */
	private static @Nullable WorldMapScreen netherMap;
	private static @Nullable Object netherShown;
	/** The screenshots the gallery showed the first time it opened. */
	private static List<Path> galleryShown = List.of();
	private static long configModifiedBefore;
	private static boolean configCheckPending;
	private static boolean leftWorld;
	/** The step tick the player was back in a world after the outside-a-world steps, or -1 (#252). */
	private static int rejoinedAt = -1;
	/** Auto Reconnect's settings before its step changed them (#255). */
	private static int[] reconnectBefore = new int[4];
	/** The cape settings before the cape lookup step changed them (#256). */
	private static boolean[] capesBefore = new boolean[2];
	/** The step tick the cape setting was switched at, or -1 before (#256). */
	private static int capeSwitchedAt = -1;
	/** The pack download checks running off the client thread (#257), or null. */
	private static CompletableFuture<List<String>> packDownloadChecks;
	private static boolean spotifyWasPlaying;
	private static int hudTextures;
	/** Where the player stood when the quick wins section began; its test blocks are placed around it. */
	private static BlockPos quickWinsOrigin = BlockPos.ZERO;
	private static BlockPos sortChest = BlockPos.ZERO;
	private static @Nullable String manyWorldsFirst;
	private static final List<String> manyWorldsMade = new ArrayList<>();
	private static int manyWorldsBefore;
	private static int manyWorldsWait;
	private static int armorStatusSounds;
	private static int scoreboardWidth;
	private static Vec3 freeCameraStart = Vec3.ZERO;
	private static int freeCameraWallX;
	private static int freeCameraArrivedTick = -1;
	private static BlockPos searchChest = BlockPos.ZERO;
	private static int warningsBefore;
	private static int lightLevelSpotsBefore;
	private static int lightningSeenAt = -1;
	private static int beaconLinesBefore;

	private UiSnapshotter() {
	}

	public static void tick(Minecraft client) {
		// The last steps leave the world on purpose, to check screens opened from the title screen.
		if (!enabled || !leftWorld && (client.level == null || client.player == null)) {
			return;
		}

		// The snapshots stand in for a player using the game, but send no real input, so after a minute vanilla
		// would cap the frame rate as if they were away (30, then 10 FPS). Animations then get too few frames per
		// tick for their checks, and menus report the away limit (#252).
		client.getFramerateLimitTracker().onInputReceived();
		worldTicks++;
		if (worldTicks < 40) {
			return;
		}
		if (worldTicks == 40) {
			clearOldSnapshots(client);
			// The other snapshots show the HUD without the minimap (#212); its own steps turn it on.
			EMUtilsClient.config().setMinimap(false);
			EMUtilsClient.config().setWorldMap(false);
		}
		stepTicks++;
		if (step > LAST_STEP) {
			finish(client);
			return;
		}
		// The Modrinth gallery's showcase scenes (#272), only reached by starting there.
		if (step >= ShowcaseScenes.FIRST_STEP) {
			switch (ShowcaseScenes.tick(client, step - ShowcaseScenes.FIRST_STEP, stepTicks)) {
				case NEXT -> next();
				case FINISH -> finish(client);
				case WAIT -> {
				}
			}
			return;
		}
		// The visual compatibility scenes (#246), only reached by starting there.
		if (step >= CompatScenes.FIRST_STEP) {
			switch (CompatScenes.tick(client, step - CompatScenes.FIRST_STEP, stepTicks)) {
				case NEXT -> next();
				case FINISH -> finish(client);
				case WAIT -> {
				}
			}
			return;
		}
		switch (step) {
			case 0 -> setup(client, 3, true);
			case 1 -> capture(client, "gui scale 3, dark");
			case 2 -> setup(client, 3, false);
			case 3 -> capture(client, "gui scale 3, light");
			case 4 -> setup(client, 2, true);
			case 5 -> capture(client, "gui scale 2, dark");
			case 6 -> setup(client, 1, true);
			case 7 -> capture(client, "gui scale 1, dark");
			case 8 -> setup(client, 4, true);
			case 9 -> capture(client, "gui scale 4, dark");
			case 10 -> sheet(client, "zoom", 2);
			case 11 -> {
				// Zoom turns the mouse down by the zoom level, and leaves it alone when you aren't zooming (#194).
				if (stepTicks == 1) {
					check(ZoomManager.sensitivityScaleFor(4.0F) == 0.25D && ZoomManager.sensitivityScaleFor(1.0F) == 1.0D && ZoomManager.sensitivityScaleFor(0.5F) == 1.0D, "the zoom's mouse scale is 1 over the zoom level, never above 1");
					check(EMUtilsClient.zoom() != null && EMUtilsClient.zoom().sensitivityScale() == 1.0D, "the mouse isn't scaled while not zooming");
				}
				capture(client, "gui scale 2, zoom sheet");
			}
			case 12 -> sheet(client, "auto_tool", 2);
			case 13 -> capture(client, "gui scale 2, auto tool sheet");
			case 14 -> sheet(client, "chat", 2);
			case 15 -> capture(client, "gui scale 2, chat sheet");
			case 16 -> sheet(client, "inventory", 2);
			case 17 -> pickColor(client);
			case 18 -> capture(client, "gui scale 2, color picker");
			case 19 -> sheet(client, "inventory", 1);
			case 20 -> pickColor(client);
			case 21 -> capture(client, "gui scale 1, color picker");
			case 22 -> {
				EMUtilsClient.config().setSettingsUiDark(false);
				sheet(client, "inventory", 3);
			}
			case 23 -> pickColor(client);
			case 24 -> capture(client, "gui scale 3, light, color picker");
			case 25 -> {
				EMUtilsClient.config().setSettingsUiDark(true);
				sheet(client, "inventory", 4);
			}
			case 26 -> pickColor(client);
			case 27 -> capture(client, "gui scale 4, color picker");
			case 28 -> closeScreen(client);
			case 29 -> waitForClose(client);
			case 30 -> {
				client.gui.setScreen(new SettingsScreen(null));
				next();
			}
			case 31 -> captureAfter(client, 2, "opening, mid-animation");
			case 32 -> capture(client, "opened");
			case 33 -> search(client, "manager");
			case 34 -> capture(client, "gui scale 2, search manager");
			case 35 -> sheet(client, "freelook", 2);
			case 36 -> capture(client, "gui scale 2, freelook sheet with keybind");
			case 37 -> {
				if (MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					screen.listenForKeyInSheet();
				}
				next();
			}
			case 38 -> capture(client, "gui scale 2, freelook sheet waiting for a key");
			case 39 -> checkKeybindInput(client);
			case 40 -> {
				if (MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					screen.searchFor("");
					check(screen.clickMenusButton(), "a left click on the palette button opens the menu settings");
				}
				next();
			}
			case 41 -> {
				seedWaypoints(client);
				client.gui.setScreen(new WaypointsScreen(null));
				next();
			}
			case 42 -> capture(client, "gui scale 2, waypoints");
			case 43 -> {
				if (MinecraftClientCompat.screen(client) instanceof WaypointsScreen screen) {
					screen.openAddSheetForSnapshot();
				}
				next();
			}
			case 44 -> capture(client, "gui scale 2, add waypoint sheet");
			case 45 -> {
				WaypointsScreen screen = new WaypointsScreen(null);
				client.gui.setScreen(screen);
				screen.openClearDialogForSnapshot();
				next();
			}
			case 46 -> capture(client, "gui scale 2, clear waypoints dialog");
			case 47 -> {
				EMUtilsClient.config().setSettingsUiDark(false);
				client.gui.setScreen(new WaypointsScreen(null));
				next();
			}
			case 48 -> capture(client, "gui scale 2, waypoints, light");
			case 49 -> {
				EMUtilsClient.config().setSettingsUiDark(true);
				EMUtilsClient.waypoint().clearForCurrentWorld(client);
				client.gui.setScreen(new WaypointsScreen(null));
				next();
			}
			case 50 -> capture(client, "gui scale 2, waypoints, empty");
			// The gallery shows the screenshots this run took so far.
			case 51 -> {
				client.gui.setScreen(new GalleryScreen(null));
				next();
			}
			case 52 -> {
				if (MinecraftClientCompat.screen(client) instanceof GalleryScreen screen) {
					galleryShown = screen.screenshotsForSnapshot();
				}
				capture(client, "gui scale 2, gallery");
			}
			case 53 -> {
				if (MinecraftClientCompat.screen(client) instanceof GalleryScreen screen) {
					screen.openPreviewForSnapshot(1);
				}
				next();
			}
			case 54 -> capture(client, "gui scale 2, gallery preview");
			case 55 -> {
				// The screenshot taken of the open gallery shows up in it without reopening.
				if (MinecraftClientCompat.screen(client) instanceof GalleryScreen screen) {
					List<Path> listed = screen.screenshotsForSnapshot();
					// Compares files, not counts: the gallery lists at most its newest 200.
					if (listed.stream().anyMatch(file -> !galleryShown.contains(file))) {
						EMUtilsClient.LOGGER.info("EMUtils UI snapshot check passed: an open gallery lists a new screenshot ({} -> {})", galleryShown.size(), listed.size());
					} else {
						EMUtilsClient.LOGGER.error("EMUtils UI snapshot check failed: an open gallery didn't list the new screenshot ({} -> {})", galleryShown.size(), listed.size());
					}
				}
				EMUtilsClient.config().setSettingsUiDark(false);
				client.gui.setScreen(new GalleryScreen(null));
				next();
			}
			case 56 -> {
				// Reopened, the gallery shows its thumbnails from the shared cache right away (#133).
				if (stepTicks == 2 && MinecraftClientCompat.screen(client) instanceof GalleryScreen screen) {
					// Screenshots taken since the first opening load now; the ones it showed must not.
					List<Path> loading = screen.loadingThumbnailsForSnapshot().stream().filter(galleryShown::contains).toList();
					if (galleryShown.isEmpty()) {
						EMUtilsClient.LOGGER.error("EMUtils UI snapshot check failed: the gallery showed no screenshots to cache");
					} else if (loading.isEmpty()) {
						EMUtilsClient.LOGGER.info("EMUtils UI snapshot check passed: a reopened gallery shows cached thumbnails at once");
					} else {
						EMUtilsClient.LOGGER.error("EMUtils UI snapshot check failed: a reopened gallery was still loading {}", loading);
					}
				}
				capture(client, "gui scale 2, gallery, light");
			}
			case 57 -> {
				if (MinecraftClientCompat.screen(client) instanceof GalleryScreen screen) {
					checkGalleryClickAfterRefresh(client, screen);
				}
				checkTextFieldSurrogates();
				// The theme change is saved after a short delay; step 60 checks it was written.
				configModifiedBefore = configModified();
				EMUtilsClient.config().setSettingsUiDark(true);
				check(configModified() == configModifiedBefore, "a settings change isn't written to disk straight away");
				configCheckPending = true;
				next();
			}
			case 58 -> {
				client.gui.setScreen(new PacksScreen(null));
				next();
			}
			case 59 -> capture(client, "gui scale 2, packs installed");
			case 60 -> {
				if (configCheckPending) {
					configCheckPending = false;
					Path file = EMUtilsPaths.configFile();
					check(configModified() != configModifiedBefore && !Files.exists(file.resolveSibling(file.getFileName() + ".tmp")), "a settings change is written about a second later, with no temporary file left");
				}
				if (MinecraftClientCompat.screen(client) instanceof PacksScreen screen) {
					screen.searchModrinthForSnapshot("");
				}
				next();
			}
			case 61 -> captureAfter(client, 60, "gui scale 2, packs modrinth");
			case 62 -> {
				if (MinecraftClientCompat.screen(client) instanceof PacksScreen screen) {
					screen.searchModrinthForSnapshot("faithful");
				}
				next();
			}
			case 63 -> captureAfter(client, 60, "gui scale 2, packs search");
			// The loading card: a tiny resource pack is turned on and off like the Pack Manager does.
			case 64 -> {
				client.gui.setScreen(new PacksScreen(null));
				writeTestPack(client);
				next();
			}
			case 65 -> {
				if (stepTicks == 50) {
					grab(client, "packs with the test pack installed");
				}
				if (stepTicks >= 60) {
					EMUtilsClient.LOGGER.info("EMUtils UI snapshot: enable test pack: {}", ResourcePackController.setResourcePackEnabled(client, TEST_PACK, true, TEST_PACK_ICON).message());
					next();
				}
			}
			case 66 -> captureAfter(client, 3, "loading card, resource pack");
			case 67 -> captureAfter(client, 60, "after the resource pack loaded");
			case 68 -> {
				ResourcePackController.setResourcePackEnabled(client, TEST_PACK, false);
				next();
			}
			case 69 -> {
				if (stepTicks >= 60) {
					deleteTestPack(client);
					next();
				}
			}
			// Minecraft's Resource Packs button opening the Pack Manager (#114), and Back returning to Options.
			case 70 -> {
				EMUtilsClient.config().setPackManagerReplaceResourcePacksButton(true);
				client.gui.setScreen(VersionedScreens.options(null, client));
				next();
			}
			case 71 -> {
				if (stepTicks >= 10) {
					pressResourcePacks(client);
					next();
				}
			}
			case 72 -> captureAfter(client, 40, "resource packs button opened: " + screenName(client));
			case 73 -> {
				escape(client);
				next();
			}
			case 74 -> captureAfter(client, 20, "back from the pack manager: " + screenName(client));
			case 75 -> {
				EMUtilsClient.config().setPackManagerReplaceResourcePacksButton(false);
				client.gui.setScreen(null);
				next();
			}
			// The Script Manager (#118), with a few test scripts in the run folder's minescript folder.
			case 76 -> {
				if (client.options.guiScale().get() != 2) {
					client.options.guiScale().set(2);
					client.resizeGui();
				}
				writeTestScripts();
				client.gui.setScreen(new ScriptsScreen(null));
				next();
			}
			case 77 -> {
				if (stepTicks >= 15 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/hello.py");
					next();
				}
			}
			case 78 -> captureAfter(client, 30, "scripts, gui scale 2, dark");
			case 79 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_DOWN, 0, 0));
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_DOWN, 0, 0));
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_END, 0, 0));
					" # edited".codePoints().forEach(codepoint -> screen.charTyped(VersionedInput.characterEvent(codepoint)));
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_UP, 0, InputConstants.MOD_SHIFT));
				}
				next();
			}
			case 80 -> captureAfter(client, 10, "scripts, edited");
			case 81 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.openKeybindForSnapshot();
				}
				next();
			}
			case 82 -> {
				if (stepTicks >= 10 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_K, 0, InputConstants.MOD_CONTROL));
					next();
				}
			}
			case 83 -> captureAfter(client, 15, "scripts, keybind dialog");
			case 84 -> {
				escape(client);
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.newScriptForSnapshot();
				}
				next();
			}
			case 85 -> captureAfter(client, 25, "scripts, new script dialog");
			case 86 -> {
				escape(client);
				EMUtilsClient.config().setSettingsUiDark(false);
				client.options.guiScale().set(3);
				client.resizeGui();
				next();
			}
			case 87 -> captureAfter(client, 30, "scripts, gui scale 3, light");
			case 88 -> {
				EMUtilsClient.config().setSettingsUiDark(true);
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.discardForSnapshot();
				}
				client.gui.setScreen(null);
				if (MinescriptCompat.isLoaded()) {
					client.options.guiScale().set(2);
					client.resizeGui();
					client.gui.setScreen(new ScriptsScreen(null));
					next();
				} else {
					EMUtilsClient.LOGGER.info("EMUtils UI snapshot: Minescript isn't installed, so no scripts are run");
					step = SCRIPTS_CLEANUP_STEP;
					stepTicks = 0;
				}
			}
			// With Minescript installed: run scripts in folders through the Run/Stop button (#118).
			case 89 -> {
				if (stepTicks >= 15 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/tools/marker.py");
					screen.runForSnapshot();
					next();
				}
			}
			case 90 -> waitForCheck(Files.isRegularFile(testScript("tools/marker.marker")), 200, "a script in a folder runs");
			case 91 -> captureAfter(client, 5, "scripts, ran a script in a folder");
			case 92 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/tools/auto_farm.py");
					screen.runForSnapshot();
				}
				next();
			}
			case 93 -> waitForCheck(MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen && screen.runningForSnapshot(), 200, "a running script in a folder shows as running");
			case 94 -> captureAfter(client, 25, "scripts, a script in a folder running");
			case 95 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.runForSnapshot();
				}
				next();
			}
			case 96 -> waitForCheck(MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen && !screen.runningForSnapshot() && MinescriptCompat.findActiveJobIdsForCommand(TEST_SCRIPT_FOLDER + "/tools/auto_farm").isEmpty(), 200, "Stop ends a script in a folder");
			case 97 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.newScriptForSnapshot();
				}
				next();
			}
			case 98 -> {
				if (stepTicks >= 10 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.keyPressed(selectAll());
					type(screen, TEST_SCRIPT_FOLDER + "/made/new_script");
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_RETURN, 0, 0));
					next();
				}
			}
			case 99 -> {
				if (stepTicks >= 5 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					check(Files.isRegularFile(testScript("made/new_script.py")), "the new script dialog creates a script in a new folder");
					check((TEST_SCRIPT_FOLDER + "/made/new_script.py").equals(screen.selectedForSnapshot()), "the new script opens in the editor");
					// Replace the template with a line that leaves a marker, save with Ctrl+S, and run it.
					screen.keyPressed(selectAll());
					type(screen, "open(__file__[:-3] + \".marker\", \"w\").write(\"ok\")");
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_S, 0, InputConstants.MOD_CONTROL));
					check(readTestScript("made/new_script.py").startsWith("open(__file__"), "Ctrl+S saves the edited script");
					screen.runForSnapshot();
					next();
				}
			}
			case 100 -> waitForCheck(Files.isRegularFile(testScript("made/new_script.marker")), 200, "a new script in a new folder runs");
			case 101 -> captureAfter(client, 5, "scripts, ran a new script in a new folder");
			// Minescript's Python warning (#122): break config.txt the way Minescript's Windows default does,
			// then let the banner find a working Python and fix it in one click.
			case 102 -> {
				client.gui.setScreen(null);
				savedMinescriptConfig = readMinescriptConfig();
				writeMinescriptConfig("python=\"%userprofile%\\AppData\\Local\\Microsoft\\WindowsApps\\python3.exe\"\n");
				client.gui.setScreen(new ScriptsScreen(null));
				next();
			}
			case 103 -> {
				if (stepTicks >= 5 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/hello.py");
					next();
				}
			}
			case 104 -> {
				MinescriptPython.Result python = MinescriptPython.result();
				waitForCheck(python.problem() == MinescriptPython.Problem.NOT_WORKING && !python.searching() && python.suggestion() != null, 400, "a broken Python is noticed and a working one is found: " + (python.suggestion() == null ? "none" : python.suggestion().path()));
			}
			case 105 -> captureAfter(client, 20, "scripts, python warning");
			case 106 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					MinescriptPython.Python suggestion = MinescriptPython.result().suggestion();
					screen.fixPythonForSnapshot();
					check(suggestion != null && readMinescriptConfig().contains("python=\"" + suggestion.path() + "\""), "the fix writes the Python to config.txt");
					check(!MinescriptPython.result().broken(), "the warning goes away after the fix");
					deleteQuietly(testScript("tools/marker.marker"));
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/tools/marker.py");
					screen.runForSnapshot();
				}
				next();
			}
			case 107 -> waitForCheck(Files.isRegularFile(testScript("tools/marker.marker")), 200, "scripts run with the fixed Python");
			case 108 -> captureAfter(client, 10, "scripts, python fixed");
			case 109 -> {
				if (savedMinescriptConfig != null) {
					writeMinescriptConfig(savedMinescriptConfig);
					MinescriptCompat.reloadConfig();
				}
				next();
			}
			// Finishing the editor (#125): editing keys, find, run errors and file management.
			case 110 -> {
				client.gui.setScreen(null);
				// A keybind on a script that gets moved below, so the move can check it comes along.
				MinescriptKeybindStore store = MinescriptKeybindStore.load();
				MinescriptKeyBinding binding = MinescriptKeyBinding.from(TEST_SCRIPT_FOLDER + "/tools/marker", VersionedInput.keyEvent(InputConstants.KEY_K, 'k', InputConstants.MOD_CONTROL | InputConstants.MOD_ALT));
				if (binding != null) {
					store.put(binding);
				}
				client.gui.setScreen(new ScriptsScreen(null));
				next();
			}
			case 111 -> {
				if (stepTicks >= 10 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/edit.py");
					// Brackets and quotes close themselves and typing the closer steps over it; Enter indents after
					// a colon and keeps the indentation; Shift+Tab outdents.
					type(screen, "def greet(name");
					type(screen, "):");
					press(screen, InputConstants.KEY_RETURN, 0);
					type(screen, "print(\"hi");
					type(screen, "\")");
					press(screen, InputConstants.KEY_RETURN, 0);
					press(screen, InputConstants.KEY_TAB, InputConstants.MOD_SHIFT);
					type(screen, "greet(1)");
					check(screen.editorTextForSnapshot().equals(EDIT_EXPECTED), "typing closes pairs, indents after a colon and Shift+Tab outdents: " + screen.editorTextForSnapshot().replace("\n", "\\n"));

					screen.keyPressed(selectAll());
					press(screen, InputConstants.KEY_TAB, 0);
					check(screen.editorTextForSnapshot().equals("    def greet(name):\n        print(\"hi\")\n    greet(1)"), "Tab indents every selected line");
					press(screen, InputConstants.KEY_TAB, InputConstants.MOD_SHIFT);
					check(screen.editorTextForSnapshot().equals(EDIT_EXPECTED), "Shift+Tab outdents every selected line");
					press(screen, InputConstants.KEY_SLASH, InputConstants.MOD_CONTROL);
					check(screen.editorTextForSnapshot().equals("# def greet(name):\n#     print(\"hi\")\n# greet(1)"), "Ctrl+/ comments the selected lines");
					press(screen, InputConstants.KEY_SLASH, InputConstants.MOD_CONTROL);
					check(screen.editorTextForSnapshot().equals(EDIT_EXPECTED), "Ctrl+/ again uncomments them");

					press(screen, InputConstants.KEY_END, 0);
					press(screen, InputConstants.KEY_D, InputConstants.MOD_CONTROL);
					check(screen.editorTextForSnapshot().equals(EDIT_EXPECTED + "\ngreet(1)"), "Ctrl+D duplicates the line");
					press(screen, InputConstants.KEY_UP, 0);
					press(screen, InputConstants.KEY_UP, 0);
					press(screen, InputConstants.KEY_END, 0);
					press(screen, InputConstants.KEY_RETURN, 0);
					check(screen.editorTextForSnapshot().split("\n", -1)[2].equals("    "), "Enter keeps the indentation");
					press(screen, InputConstants.KEY_BACKSPACE, 0);
					check(screen.editorTextForSnapshot().split("\n", -1)[2].isEmpty(), "Backspace removes a whole indentation level");
					press(screen, InputConstants.KEY_BACKSPACE, 0);
					check(screen.editorTextForSnapshot().equals(EDIT_EXPECTED + "\ngreet(1)"), "Backspace at the line start joins the lines");

					press(screen, InputConstants.KEY_F, InputConstants.MOD_CONTROL);
					type(screen, "greet");
					int[] found = screen.findForSnapshot();
					check(found[1] == 3 && found[0] > 0, "Ctrl+F finds every match and selects one: " + found[0] + " of " + found[1]);
					next();
				}
			}
			case 112 -> captureAfter(client, 15, "scripts, find");
			case 113 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					int before = screen.findForSnapshot()[0];
					press(screen, InputConstants.KEY_RETURN, 0);
					check(screen.findForSnapshot()[0] == before % 3 + 1, "Enter in the find bar goes to the next match");
					press(screen, InputConstants.KEY_ESCAPE, 0);
					screen.discardForSnapshot();
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/broken.py");
					screen.runForSnapshot();
				}
				next();
			}
			case 114 -> {
				MinescriptCompat.ScriptError error = MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen ? screen.errorForSnapshot() : null;
				waitForCheck(error != null && error.line() == 2 && error.message().startsWith("NameError"), 200, "a failed run shows its line and error: " + error);
			}
			case 115 -> captureAfter(client, 15, "scripts, run error");
			case 116 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					type(screen, "x");
				}
				next();
			}
			case 117 -> {
				if (stepTicks >= 2 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					check(screen.errorForSnapshot() == null, "editing the script clears the error");
					screen.discardForSnapshot();
					screen.newFolderForSnapshot(TEST_SCRIPT_FOLDER);
					next();
				}
			}
			case 118 -> {
				if (stepTicks >= 5 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					// The dialog selects just "new_folder", so typing replaces the name and keeps the parent.
					type(screen, "lib");
					press(screen, InputConstants.KEY_RETURN, 0);
					next();
				}
			}
			case 119 -> {
				if (stepTicks >= 5 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					check(Files.isDirectory(testScript("lib")), "New Folder creates a folder inside the selected one");
					screen.renameForSnapshot(TEST_SCRIPT_FOLDER + "/tools/marker.py");
					next();
				}
			}
			case 120 -> captureAfter(client, 20, "scripts, rename dialog");
			case 121 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.keyPressed(selectAll());
					type(screen, TEST_SCRIPT_FOLDER + "/lib/marker_moved");
					press(screen, InputConstants.KEY_RETURN, 0);
				}
				next();
			}
			case 122 -> {
				if (stepTicks >= 5 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					check(Files.isRegularFile(testScript("lib/marker_moved.py")) && !Files.exists(testScript("tools/marker.py")), "renaming moves a script to another folder");
					check(MinescriptKeybindStore.load().get(TEST_SCRIPT_FOLDER + "/lib/marker_moved").isPresent(), "the keybind moves with the script");
					screen.renameForSnapshot(TEST_SCRIPT_FOLDER + "/lib");
					next();
				}
			}
			case 123 -> {
				if (stepTicks >= 5 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.keyPressed(selectAll());
					type(screen, TEST_SCRIPT_FOLDER + "/library");
					press(screen, InputConstants.KEY_RETURN, 0);
					next();
				}
			}
			case 124 -> {
				if (stepTicks >= 5 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					check(Files.isRegularFile(testScript("library/marker_moved.py")), "renaming a folder moves its scripts");
					check(MinescriptKeybindStore.load().get(TEST_SCRIPT_FOLDER + "/library/marker_moved").isPresent(), "keybinds follow a renamed folder");
					screen.menuForSnapshot(TEST_SCRIPT_FOLDER + "/library", 150, 150);
					next();
				}
			}
			case 125 -> captureAfter(client, 15, "scripts, folder menu");
			case 126 -> {
				escape(client);
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.deleteFolderForSnapshot(TEST_SCRIPT_FOLDER + "/library");
				}
				next();
			}
			case 127 -> captureAfter(client, 20, "scripts, delete folder");
			case 128 -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					press(screen, InputConstants.KEY_RETURN, 0);
				}
				next();
			}
			case 129 -> {
				if (stepTicks >= 5) {
					check(!Files.exists(testScript("library")), "Delete folder removes the folder and its scripts");
					check(MinescriptKeybindStore.load().get(TEST_SCRIPT_FOLDER + "/library/marker_moved").isEmpty(), "deleting a folder removes its scripts' keybinds");
					next();
				}
			}
			case SCRIPTS_CLEANUP_STEP -> {
				if (MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.discardForSnapshot();
				}
				client.gui.setScreen(null);
				MinescriptKeybindStore.load().removeFolder(TEST_SCRIPT_FOLDER);
				EMUtilsClient.minescriptKeybinds().reload();
				deleteTestScripts();
				next();
			}
			// Command Shortcuts (#131): add one through the sheet, try a second on the same keys, then the list.
			case 131 -> {
				shortcutsBefore = EMUtilsClient.commandShortcuts().store().shortcuts().stream().map(CommandShortcut::id).toList();
				client.options.guiScale().set(2);
				client.resizeGui();
				client.gui.setScreen(new CommandShortcutsScreen(null));
				next();
			}
			case 132 -> captureAfter(client, 25, "shortcuts, empty");
			case 133 -> {
				if (MinecraftClientCompat.screen(client) instanceof CommandShortcutsScreen screen) {
					screen.openSheetForSnapshot(null);
					// A new shortcut starts in the text field; Tab goes on to the keys, and again to the name.
					type(screen, "/home");
					press(screen, InputConstants.KEY_TAB, 0);
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_H, 'h', InputConstants.MOD_CONTROL));
					press(screen, InputConstants.KEY_TAB, 0);
					type(screen, "Home");
					press(screen, InputConstants.KEY_RETURN, 0);
					check(EMUtilsClient.commandShortcuts().store().shortcuts().stream().anyMatch(shortcut -> shortcut.displayName().equals("Home") && shortcut.displayText().equals("/home") && shortcut.keyCombo().ctrl()), "the sheet adds a shortcut with its name, command and keys");
				}
				next();
			}
			case 134 -> {
				if (stepTicks >= 15 && MinecraftClientCompat.screen(client) instanceof CommandShortcutsScreen screen) {
					screen.openSheetForSnapshot(null);
					type(screen, "hello everyone");
					press(screen, InputConstants.KEY_TAB, 0);
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_H, 'h', InputConstants.MOD_CONTROL));
					int before = EMUtilsClient.commandShortcuts().store().shortcuts().size();
					press(screen, InputConstants.KEY_RETURN, 0);
					check(EMUtilsClient.commandShortcuts().store().shortcuts().size() == before, "keys another shortcut uses aren't saved");
					next();
				}
			}
			case 135 -> captureAfter(client, 20, "shortcuts, keys taken");
			case 136 -> {
				if (MinecraftClientCompat.screen(client) instanceof CommandShortcutsScreen screen) {
					press(screen, InputConstants.KEY_TAB, InputConstants.MOD_SHIFT);
					press(screen, InputConstants.KEY_TAB, 0);
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_G, 'g', InputConstants.MOD_CONTROL));
					press(screen, InputConstants.KEY_RETURN, 0);
					check(EMUtilsClient.commandShortcuts().store().shortcuts().stream().anyMatch(shortcut -> shortcut.displayText().equals("hello everyone") && !shortcut.isCommand()), "other keys save it as a chat message");
				}
				next();
			}
			case 137 -> captureAfter(client, 25, "shortcuts, list");
			case 138 -> {
				if (MinecraftClientCompat.screen(client) instanceof CommandShortcutsScreen screen) {
					screen.openMenuForSnapshot(620, 150);
				}
				next();
			}
			case 139 -> captureAfter(client, 15, "shortcuts, menu");
			case 140 -> {
				escape(client);
				EMUtilsClient.config().setSettingsUiDark(false);
				client.options.guiScale().set(3);
				client.resizeGui();
				next();
			}
			case 141 -> captureAfter(client, 30, "shortcuts, gui scale 3, light");
			case 142 -> {
				// Opened from the settings screen, like from the hub: Run now closes both into the game.
				EMUtilsClient.config().setSettingsUiDark(true);
				client.options.guiScale().set(2);
				client.resizeGui();
				client.gui.setScreen(new CommandShortcutsScreen(new SettingsScreen(null)));
				next();
			}
			case 143 -> {
				if (stepTicks >= 10 && MinecraftClientCompat.screen(client) instanceof CommandShortcutsScreen screen) {
					screen.runFirstForSnapshot();
					next();
				}
			}
			case 144 -> waitForCheck(MinecraftClientCompat.screen(client) == null, 40, "Run now closes every menu, back to the game");
			case 145 -> {
				for (CommandShortcut shortcut : EMUtilsClient.commandShortcuts().store().shortcuts()) {
					if (!shortcutsBefore.contains(shortcut.id())) {
						EMUtilsClient.commandShortcuts().store().remove(shortcut.id());
					}
				}
				EMUtilsClient.commandShortcuts().reload();
				client.gui.setScreen(null);
				next();
			}
			// The Mass Drop list (#134): search, add an item, and see it in the list with how many you carry.
			case 146 -> {
				massDropBefore = EMUtilsClient.massDrop().store().itemIds();
				if (client.getConnection() != null) {
					client.getConnection().sendCommand("give @s minecraft:cobblestone 40");
				}
				client.gui.setScreen(new MassDropItemsScreen(null));
				next();
			}
			case 147 -> captureAfter(client, 25, "mass drop, list");
			case 148 -> {
				if (MinecraftClientCompat.screen(client) instanceof MassDropItemsScreen screen) {
					screen.searchForSnapshot("cobblestone");
					List<String> shown = screen.shownForSnapshot();
					check(!shown.isEmpty() && shown.contains("minecraft:cobblestone"), "searching finds items by name: " + shown.size() + " results");
					String first = shown.isEmpty() ? "" : shown.getFirst();
					if (!massDropBefore.contains(first)) {
						screen.toggleFirstForSnapshot();
					}
					check(EMUtilsClient.massDrop().store().contains(first), "clicking a result adds it to the list: " + first);
				}
				next();
			}
			case 149 -> captureAfter(client, 15, "mass drop, search");
			case 150 -> {
				if (MinecraftClientCompat.screen(client) instanceof MassDropItemsScreen screen) {
					screen.searchForSnapshot("");
					check(screen.shownForSnapshot().stream().allMatch(EMUtilsClient.massDrop().store()::contains), "with no search, the list shows the dropped items");
				}
				next();
			}
			case 151 -> captureAfter(client, 15, "mass drop, list with items");
			case 152 -> {
				for (String id : EMUtilsClient.massDrop().store().itemIds()) {
					if (!massDropBefore.contains(id)) {
						EMUtilsClient.massDrop().store().toggle(id);
					}
				}
				client.gui.setScreen(null);
				next();
			}
			// The HUD Layout Editor (#136): select an element, nudge it, and cancel without saving.
			case 153 -> {
				if (HudLayoutManager.beginEditorSession(EMUtilsClient.MOD_ID, client)) {
					client.gui.setScreen(new HudEditorScreen(null));
				}
				next();
			}
			case 154 -> captureAfter(client, 20, "hud editor");
			case 155 -> {
				if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen) {
					screen.selectFirstForSnapshot();
					HudLayoutDraft before = screen.selectedDraftForSnapshot();
					for (int i = 0; i < 3; i++) {
						press(screen, InputConstants.KEY_RIGHT, 0);
					}
					HudLayoutDraft after = screen.selectedDraftForSnapshot();
					check(before != null && after != null && after.x() == before.x() + 3, "arrow keys nudge the selected element: " + (before == null ? "none" : before.x()) + " -> " + (after == null ? "none" : after.x()));
				}
				next();
			}
			case 156 -> captureAfter(client, 15, "hud editor, selected");
			// Dragging the Size slider over several frames: the card must stay put and the size only grow.
			case 157 -> {
				if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen) {
					if (stepTicks == 1) {
						sliderCardX = screen.cardXForSnapshot();
						sliderScales.clear();
					}
					screen.dragSizeSliderForSnapshot(0.1F + stepTicks * 0.04F);
					HudLayoutDraft draft = screen.selectedDraftForSnapshot();
					sliderScales.add(draft == null ? -1 : draft.scale());
					boolean steady = screen.cardXForSnapshot() == sliderCardX;
					if (stepTicks >= 12 || !steady) {
						boolean rising = true;
						for (int i = 1; i < sliderScales.size(); i++) {
							rising &= sliderScales.get(i) >= sliderScales.get(i - 1);
						}
						check(steady && rising, "dragging the Size slider keeps the card still and the size steady: " + sliderScales);
						screen.dragSizeSliderForSnapshot(null);
						next();
					}
				}
			}
			case 158 -> captureAfter(client, 10, "hud editor, resized");
			case 159 -> {
				if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen && stepTicks <= 12) {
					// Picking the smallest element under the mouse, and the Show menu that hides elements in the editor (#204).
					if (stepTicks == 1) {
						String problem = screen.hitOrderProblemForSnapshot();
						check(problem == null, "a click picks the smallest element under the mouse" + (problem == null ? "" : ": " + problem));
						String cycle = screen.cycleProblemForSnapshot();
						check(cycle == null, "clicking the selected element again goes through the ones under it" + (cycle == null ? "" : ": " + cycle));
						check(screen.hidingWorksForSnapshot(), "a hidden element can't be picked, and can again once shown");
						screen.setMenuOpenForSnapshot(true);
					}
					if (stepTicks == 4) {
						sliderCardX = screen.toolbarWidthForSnapshot();
						screen.setHiddenForSnapshot(HudLayoutManager.editorElements().getFirst().id(), true);
					}
					if (stepTicks == 8) {
						check(screen.toolbarWidthForSnapshot() == sliderCardX, "hiding an element doesn't change the toolbar's size (" + sliderCardX + " -> " + screen.toolbarWidthForSnapshot() + ")");
						screen.setHiddenForSnapshot(HudLayoutManager.editorElements().getFirst().id(), false);
					}
					if (stepTicks == 12) {
						grab(client, "hud editor, show menu");
						screen.setMenuOpenForSnapshot(false);
					}
				} else if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					check(MinecraftClientCompat.screen(client) instanceof HudEditorScreen, "Esc first deselects, keeping the editor open");
					press(screen, InputConstants.KEY_ESCAPE, 0);
					check(MinecraftClientCompat.screen(client) == null && !HudLayoutManager.isEditing(), "Esc again cancels and closes the editor");
					next();
				}
			}
			// The Spotify players (#129), with whatever the real Spotify app is playing on this machine.
			case 160 -> {
				EMUtilsClient.config().setSpotifyEnabled(true);
				EMUtilsClient.config().setSpotifyHudOverlay(true);
				EMUtilsClient.config().setSpotifyPlayerEnabled(true);
				EMUtilsClient.config().setSettingsUiDark(true);
				setGuiScale(client, 2);
				EMUtilsClient.spotify().refreshSoon();
				next();
			}
			case 161 -> {
				SpotifyTrackState state = EMUtilsClient.spotify().state();
				// Waits for the song, then a moment longer for its cover.
				if (stepTicks >= 100 || (state.hasTrack() && stepTicks >= 60)) {
					EMUtilsClient.LOGGER.info("EMUtils UI snapshot: Spotify state {} '{}' by '{}', {}/{} ms, cover {}", state.kind(), state.title(), state.artist(), state.positionMs(), state.durationMs(), state.artUrl().isEmpty() ? "none" : "found");
					next();
				}
			}
			case 162 -> captureAfter(client, 0, "spotify hud, gui scale 2, dark");
			case 163 -> {
				client.gui.setScreen(new PauseScreen(true));
				next();
			}
			case 164 -> {
				if (stepTicks == 5 && MinecraftClientCompat.screen(client) instanceof PauseScreen pause) {
					checkIconRow(pause, "pause menu");
				}
				captureAfter(client, 20, "spotify pause menu, gui scale 2, dark");
			}
			case 165 -> {
				EMUtilsClient.config().setSettingsUiDark(false);
				setGuiScale(client, 3);
				next();
			}
			case 166 -> captureAfter(client, 20, "spotify pause menu, gui scale 3, light");
			case 167 -> {
				client.gui.setScreen(null);
				next();
			}
			case 168 -> captureAfter(client, 15, "spotify hud, gui scale 3, light");
			case 169 -> {
				EMUtilsClient.config().setSettingsUiDark(true);
				setGuiScale(client, 4);
				next();
			}
			case 170 -> captureAfter(client, 15, "spotify hud, gui scale 4, dark");
			case 171 -> {
				setGuiScale(client, 2);
				if (HudLayoutManager.beginEditorSession(EMUtilsClient.MOD_ID, client)) {
					HudLayoutManager.setDraftLayout(EMUtilsHudElements.SPOTIFY, 20, 20, 200, 60);
					client.gui.setScreen(new HudEditorScreen(null));
				}
				next();
			}
			case 172 -> captureAfter(client, 20, "spotify hud at 200% with a 60% background, hud editor");
			case 173 -> {
				if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					press(screen, InputConstants.KEY_ESCAPE, 0);
				}
				next();
			}
			// Play/pause shows right away and holds while Spotify catches up, then toggles back.
			case 174 -> {
				SpotifyTrackState before = EMUtilsClient.spotify().state();
				if (!before.hasTrack()) {
					EMUtilsClient.LOGGER.info("EMUtils UI snapshot: no Spotify track, skipping the play/pause check");
					step = 177;
					stepTicks = 0;
					return;
				}
				spotifyWasPlaying = before.playing();
				EMUtilsClient.spotify().playPause();
				check(EMUtilsClient.spotify().state().playing() != spotifyWasPlaying, "play/pause shows the new state right away");
				next();
			}
			case 175 -> {
				if (stepTicks >= 20) {
					check(EMUtilsClient.spotify().state().playing() != spotifyWasPlaying, "play/pause still shows the new state after Spotify's polls: " + EMUtilsClient.spotify().state().playing());
					EMUtilsClient.spotify().playPause();
					next();
				}
			}
			case 176 -> {
				if (stepTicks >= 20) {
					check(EMUtilsClient.spotify().state().playing() == spotifyWasPlaying, "play/pause again returns to the old state");
					next();
				}
			}
			// A small window: the pause menu card shrinks to fit below the menu's buttons.
			case 177 -> {
				setGuiScale(client, 4);
				client.gui.setScreen(new PauseScreen(true));
				next();
			}
			case 178 -> captureAfter(client, 20, "spotify pause menu, gui scale 4");
			// A title too long for the card scrolls through after a pause.
			case 179 -> {
				client.gui.setScreen(null);
				setGuiScale(client, 2);
				EMUtilsClient.spotify().setStateForSnapshot(SpotifyTrackState.track("A Real Hero (feat. Electric Youth) - Drive Original Soundtrack", "College, Electric Youth", true, "", 65_000L, 267_000L));
				next();
			}
			case 180 -> captureAfter(client, 10, "spotify hud, long title before scrolling");
			case 181 -> captureAfter(client, 60, "spotify hud, long title scrolling");
			case 182 -> {
				EMUtilsClient.config().setSpotifyHudScrollTitles(false);
				next();
			}
			case 183 -> captureAfter(client, 5, "spotify hud, long title with scrolling off");
			case 184 -> {
				EMUtilsClient.config().setSpotifyHudScrollTitles(true);
				EMUtilsClient.spotify().setStateForSnapshot(null);
				next();
			}
			// The HUD Overlay (#93) with every line on.
			case 185 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				config.setSpotifyHudOverlay(false);
				config.setHudOverlay(true);
				config.setHudShowIcons(true);
				config.setHudShowCoordinates(true);
				config.setHudShowNetherCoordinates(true);
				config.setHudShowChunkRegion(true);
				config.setHudShowBiome(true);
				config.setHudShowPing(true);
				config.setHudShowFps(true);
				config.setHudShowFacing(true);
				config.setHudShowSpeed(true);
				config.setHudShowServerTime(true);
				config.setHudShowRealTime(true);
				config.setHudShowMemory(true);
				config.setSettingsUiDark(true);
				setGuiScale(client, 2);
				next();
			}
			case 186 -> captureAfter(client, 20, "hud overlay, gui scale 2, dark");
			// Values change every tick; they come from cached glyphs, so no new text textures appear. The first
			// 10 s let every digit show once (the clock's seconds go through all ten), so a glyph drawn for the
			// first time doesn't count as one made by a changing value (#252).
			case 187 -> {
				if (stepTicks == 200) {
					hudTextures = UiFontRenderer.texturesMade();
				}
				if (stepTicks >= 260) {
					int made = UiFontRenderer.texturesMade() - hudTextures;
					check(made <= 2, "the HUD overlay's changing values make no new text textures: " + made + " in 3 s");
					next();
				}
			}
			case 188 -> {
				EMUtilsClient.config().setSettingsUiDark(false);
				setGuiScale(client, 3);
				next();
			}
			case 189 -> captureAfter(client, 15, "hud overlay, gui scale 3, light");
			case 190 -> {
				EMUtilsClient.config().setSettingsUiDark(true);
				setGuiScale(client, 4);
				next();
			}
			case 191 -> captureAfter(client, 15, "hud overlay, gui scale 4, dark");
			case 192 -> {
				setGuiScale(client, 2);
				if (HudLayoutManager.beginEditorSession(EMUtilsClient.MOD_ID, client)) {
					HudLayoutManager.setDraftLayout(EMUtilsHudElements.INFO_OVERLAY, 20, 20, 200, 20);
					client.gui.setScreen(new HudEditorScreen(null));
				}
				next();
			}
			case 193 -> captureAfter(client, 20, "hud overlay at 200% with a 20% background, hud editor");
			case 194 -> {
				if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					press(screen, InputConstants.KEY_ESCAPE, 0);
				}
				next();
			}
			// Profiles (#89): the switcher, the list and its sheets, then switching by hand and automatically.
			case 195 -> {
				setGuiScale(client, 2);
				EMUtilsClient.config().setSettingsUiDark(true);
				ProfileManager profiles = EMUtilsClient.profiles();
				if (profiles.byName("Hypixel") == null) {
					profiles.create("Hypixel", ProfileIcon.SWORDS, ProfileColor.ORANGE, List.of("hypixel.net"), false, true);
				}
				if (profiles.byName("Singleplayer") == null) {
					profiles.create("Singleplayer", ProfileIcon.HOUSE, ProfileColor.GREEN, List.of(), true, false);
				}
				SettingsScreen settings = new SettingsScreen(null);
				client.gui.setScreen(settings);
				settings.openProfileMenuForSnapshot();
				next();
			}
			case 196 -> captureAfter(client, 15, "settings, profile menu");
			case 197 -> {
				client.gui.setScreen(new ProfilesScreen(MinecraftClientCompat.screen(client)));
				next();
			}
			case 198 -> captureAfter(client, 15, "profiles, dark");
			case 199 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					screen.openSheetForSnapshot(null, "Building", "play.example.net, hypixel.net", false);
				}
				next();
			}
			case 200 -> captureAfter(client, 15, "profiles, new profile sheet taking a server from another profile");
			case 201 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					screen.openSheetForSnapshot("Hypixel", null, "", false);
				}
				next();
			}
			case 202 -> captureAfter(client, 15, "profiles, edit sheet");
			case 203 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
				}
				checkProfileSwitching(client);
				next();
			}
			case 204 -> {
				setGuiScale(client, 3);
				EMUtilsClient.config().setSettingsUiDark(false);
				next();
			}
			case 205 -> captureAfter(client, 20, "profiles, gui scale 3, light, singleplayer profile active");
			case 206 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					screen.confirmDeleteForSnapshot("Hypixel");
				}
				next();
			}
			case 207 -> captureAfter(client, 15, "profiles, delete dialog");
			// The server list picker, a refused duplicate name, the two-column sheet, and a long profile list.
			case 208 -> {
				seedServerList(client);
				setGuiScale(client, 2);
				EMUtilsClient.config().setSettingsUiDark(true);
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					screen.openSheetForSnapshot("Singleplayer", null, "", false);
				}
				next();
			}
			case 209 -> {
				if (stepTicks == 2 && MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					String picked = screen.pickFirstServerForSnapshot();
					check("mc.hypixel.net".equals(picked), "the server picker lists the multiplayer servers (" + picked + ")");
				}
				captureAfter(client, 15, "profiles, edit sheet with the server list open");
			}
			// A long server list: typing filters it, it scrolls, and it stays on a short screen.
			case 210 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					type(screen, "wynn");
					check(screen.pickerCountForSnapshot() == 1 && "play.wynncraft.com".equals(screen.pickerFirstForSnapshot()), "typing filters the server list (" + screen.pickerCountForSnapshot() + " shown)");
				}
				next();
			}
			case 211 -> captureAfter(client, 10, "profiles, server list filtered");
			case 212 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					check(screen.pickerCountForSnapshot() == 27, "Esc clears the filter and keeps the list open (" + screen.pickerCountForSnapshot() + " shown)");
				}
				next();
			}
			case 213 -> {
				if (stepTicks == 3 && MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					check(screen.pickerScrollToEndForSnapshot(), "a long server list scrolls");
				}
				captureAfter(client, 25, "profiles, server list with 27 servers, scrolled to the end");
			}
			case 214 -> {
				setGuiScale(client, 4);
				next();
			}
			case 215 -> {
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					check(screen.pickerFitsForSnapshot(), "the server list stays on screen at gui scale 4");
				}
				captureAfter(client, 15, "profiles, server list at gui scale 4");
			}
			case 216 -> {
				setGuiScale(client, 2);
				next();
			}
			case 217 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					press(screen, InputConstants.KEY_ESCAPE, 0);
					screen.openSheetForSnapshot(null, "hypixel ", "", false);
					check(screen.sheetNameTakenForSnapshot(), "a name another profile has is refused, ignoring case");
				}
				next();
			}
			case 218 -> captureAfter(client, 15, "profiles, new profile sheet with a taken name");
			case 219 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
					setGuiScale(client, 4);
					screen.openSheetForSnapshot(null, "Building", "", false);
				}
				next();
			}
			case 220 -> {
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					check(screen.sheetWideForSnapshot() && screen.sheetBottomForSnapshot() <= screen.height, "the sheet fits a short window in two columns (bottom " + screen.sheetBottomForSnapshot() + " of " + screen.height + ")");
				}
				captureAfter(client, 15, "profiles, new profile sheet at gui scale 4");
			}
			case 221 -> {
				if (MinecraftClientCompat.screen(client) instanceof ProfilesScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
				}
				ProfileManager profiles = EMUtilsClient.profiles();
				for (int i = 1; profiles.profiles().size() < 14; i++) {
					profiles.create("Test " + i, ProfileIcon.values()[i % ProfileIcon.values().length], ProfileColor.values()[i % ProfileColor.values().length], List.of(), false, false);
				}
				setGuiScale(client, 3);
				SettingsScreen settings = new SettingsScreen(null);
				client.gui.setScreen(settings);
				settings.openProfileMenuForSnapshot();
				next();
			}
			case 222 -> {
				if (stepTicks == 3 && MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					check(screen.scrollProfileMenuForSnapshot(), "a profile list taller than the window scrolls");
				}
				captureAfter(client, 25, "settings, profile menu with 14 profiles, scrolled to the end");
			}
			case 223 -> {
				checkProfileReset();
				next();
			}
			case 224 -> {
				ProfileManager profiles = EMUtilsClient.profiles();
				profiles.pick(profiles.profiles().getFirst());
				for (Profile profile : profiles.profiles()) {
					profiles.delete(profile);
				}
				check(profiles.profiles().size() == 1 && profiles.active().isDefault(), "profiles deleted, back on Default");
				setGuiScale(client, 2);
				EMUtilsClient.config().setSettingsUiDark(true);
				client.gui.setScreen(null);
				next();
			}
			// Free Camera: the world keeps rendering around the camera, not just around the player.
			case 225 -> {
				EMUtilsClient.config().setTweakFreeCamera(true);
				next();
			}
			case 226 -> {
				if (stepTicks == 5 && client.player != null) {
					check(EMUtilsClient.tweaks().freeCamera().isActive() && client.getCameraEntity() != client.player, "free camera takes over the view");
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(client.player.getX(), client.player.getY() + 30, client.player.getZ(), client.player.getYRot(), 35.0F);
				}
				captureAfter(client, 60, "free camera, 30 blocks above the player");
			}
			case 227 -> {
				if (stepTicks == 1 && client.player != null) {
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(client.player.getX() + 64, client.player.getY() + 20, client.player.getZ() + 64, 135.0F, 20.0F);
				}
				captureAfter(client, 80, "free camera, 90 blocks from the player, looking back");
			}
			case 228 -> {
				if (stepTicks == 1 && client.player != null) {
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(client.player.getX() - 48, client.player.getY() + 12, client.player.getZ(), -90.0F, 10.0F);
				}
				captureAfter(client, 80, "free camera, 48 blocks west, looking east");
			}
			case 229 -> {
				if (stepTicks == 1 && client.player != null) {
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(client.player.getX(), client.player.getY() - 6, client.player.getZ(), 0.0F, 0.0F);
				}
				if (stepTicks == 60) {
					grab(client, "free camera, inside the ground");
				}
				// In a single block up in the air, so a view that isn't covered shows the bright sky.
				if (stepTicks == 65 && client.player != null) {
					BlockPos eye = client.player.blockPosition().above(30);
					command(client, "setblock " + eye.getX() + " " + eye.getY() + " " + eye.getZ() + " minecraft:stone");
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(eye.getX() + 0.5, eye.getY() + 0.5 - client.player.getEyeHeight(), eye.getZ() + 0.5, 0.0F, -20.0F);
				}
				if (stepTicks == 90 && client.player != null) {
					BlockPos camera = BlockPos.containing(client.gameRenderer.mainCamera().position());
					check(client.level.getBlockState(camera).is(net.minecraft.world.level.block.Blocks.STONE), "the free camera is inside a stone block");
					grab(client, "free camera, inside a block in the air");
				}
				if (stepTicks == 120 && client.player != null) {
					int brightness = savedBrightness(client, "free camera, inside a block in the air");
					check(brightness > 60, "the free camera's view stays clear inside a block (brightness " + brightness + " of 255)");
					BlockPos eye = client.player.blockPosition().above(30);
					command(client, "setblock " + eye.getX() + " " + eye.getY() + " " + eye.getZ() + " minecraft:air");
					next();
				}
			}
			case 230 -> {
				EMUtilsClient.config().setTweakFreeCamera(false);
				next();
			}
			case 231 -> {
				if (stepTicks == 5) {
					check(!EMUtilsClient.tweaks().freeCamera().isActive() && client.getCameraEntity() == client.player, "turning free camera off gives the view back to the player");
					next();
				}
			}
			// Menu settings (#120): theme, accent (picked, custom, or the profile's color) and fonts.
			case 232 -> {
				setGuiScale(client, 2);
				EMUtilsClient.config().resetMenuSettings();
				SettingsScreen settings = new SettingsScreen(null);
				client.gui.setScreen(settings);
				settings.openSheet("menus");
				next();
			}
			case 233 -> captureAfter(client, 15, "menu settings, dark");
			case 234 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setUiAccent(0xFF2F6FD6);
					check(UiTheme.current().accent() == 0xFF2F6FD6, "the picked accent colors the menus");
				}
				captureAfter(client, 20, "menu settings, blue accent");
			}
			case 235 -> {
				if (stepTicks == 1) {
					ProfileManager profiles = EMUtilsClient.profiles();
					Profile orange = profiles.create("Accent test", ProfileIcon.SWORDS, ProfileColor.ORANGE, List.of(), false, true);
					if (orange != null) {
						profiles.pick(orange);
					}
					EMUtilsClient.config().setUiAccentFromProfile(true);
					check(UiTheme.accentColor() == ProfileColor.ORANGE.argb() && EMUtilsClient.config().uiAccent() == 0xFF2F6FD6, "the accent follows the profile, and the picked one is kept (and carried over to the new profile)");
				}
				captureAfter(client, 20, "menu settings, accent from the orange profile");
			}
			case 236 -> {
				if (stepTicks == 1) {
					ProfileManager profiles = EMUtilsClient.profiles();
					Profile test = profiles.byName("Accent test");
					profiles.pick(profiles.profiles().getFirst());
					if (test != null) {
						profiles.delete(test);
					}
					check(EMUtilsClient.config().uiAccentFromProfile(), "menu settings carry over when switching back to Default");
					EMUtilsClient.config().setUiAccentFromProfile(false);
					EMUtilsClient.config().setUiAccent(0xFFFFD84D);
					EMUtilsClient.config().setSettingsUiDark(false);
					check(UiTheme.current().onAccent() == 0xFF141817, "text on a light accent turns dark");
				}
				captureAfter(client, 25, "menu settings, light theme, yellow custom accent");
			}
			case 237 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					EMUtilsClient.config().resetMenuSettings();
					screen.searchFor("");
					Component sample = Component.literal("Every little job");
					int nunito = UiText.width(client.font, sample, UiText.Size.BODY);
					EMUtilsClient.config().setUiFont(UiFontFamily.INTER);
					int inter = UiText.width(client.font, sample, UiText.Size.BODY);
					check(nunito != inter, "switching the font changes how text measures (" + nunito + " to " + inter + ")");
				}
				captureAfter(client, 15, "settings, Inter");
			}
			case 238 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setUiFont(UiFontFamily.RUBIK);
				}
				captureAfter(client, 15, "settings, Rubik");
			}
			case 239 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setUiFont(UiFontFamily.FIGTREE);
				}
				captureAfter(client, 15, "settings, Figtree");
			}
			case 240 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setUiFont(UiFontFamily.MINECRAFT);
				}
				captureAfter(client, 15, "settings, Minecraft font");
			}
			case 241 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					screen.openSheet("menus");
				}
				captureAfter(client, 15, "menu settings, Minecraft font");
			}
			case 242 -> {
				EMUtilsClient.config().setUiFont(UiFontFamily.NUNITO);
				EMUtilsClient.config().setUiCodeFont(UiCodeFont.FIRA_CODE);
				EMUtilsClient.config().setUiCodeSize(130);
				writeTestScripts();
				client.gui.setScreen(new ScriptsScreen(null));
				next();
			}
			case 243 -> {
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof ScriptsScreen screen) {
					screen.openForSnapshot(TEST_SCRIPT_FOLDER + "/hello.py");
				}
				captureAfter(client, 40, "scripts, Fira Code at 130%");
			}
			case 244 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setUiCodeFont(UiCodeFont.CASCADIA_CODE);
					EMUtilsClient.config().setUiCodeSize(100);
				}
				captureAfter(client, 20, "scripts, Cascadia Code");
			}
			// More menu settings (#149): text size, compact cards, corners, contrast, background and motion.
			case 245 -> {
				EMUtilsClient.config().resetMenuSettings();
				EMUtilsClient.config().setUiTextSize(125);
				client.gui.setScreen(new SettingsScreen(null));
				next();
			}
			case 246 -> captureAfter(client, 15, "settings, text at 125%");
			case 247 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setUiTextSize(100);
					EMUtilsClient.config().setUiCompactCards(true);
				}
				captureAfter(client, 15, "settings, compact cards");
			}
			case 248 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setUiCompactCards(false);
					EMUtilsClient.config().setUiCornerRoundness(0);
					EMUtilsClient.config().setUiHighContrast(true);
					EMUtilsClient.config().setUiCategoryColors(false);
					check(UiTheme.current().groupColor(HubFeature.Group.RENDER) == UiTheme.current().muted(), "category colors can be turned off");
					check(UiTheme.current().muted() != UiTheme.DARK.muted(), "high contrast strengthens secondary text");
				}
				captureAfter(client, 15, "settings, square corners, high contrast, no category colors");
			}
			case 249 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					screen.openSheet("menus");
				}
				captureAfter(client, 15, "menu settings, square corners, high contrast");
			}
			case 250 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					EMUtilsClient.config().resetMenuSettings();
					EMUtilsClient.config().setUiBackgroundBlur(0);
					EMUtilsClient.config().setUiBackgroundDim(30);
					EMUtilsClient.config().setUiPanelOpacity(70);
					screen.searchFor("");
				}
				captureAfter(client, 20, "settings, no blur, 30% dimming, 70% panel");
			}
			case 251 -> {
				EMUtilsClient.config().resetMenuSettings();
				EMUtilsClient.config().setUiMotion(UiMotion.OFF);
				UiAnim motion = new UiAnim();
				motion.transition("check", 0.0F, 0.2F, true);
				boolean instant = motion.transition("check", 1.0F, 0.2F, true) == 1.0F && motion.towards("hover", 0.0F, 16.0F) == 0.0F && motion.towards("hover", 1.0F, 16.0F) == 1.0F;
				EMUtilsClient.config().setUiMotion(UiMotion.FAST);
				UiAnim fast = new UiAnim();
				fast.transition("check", 0.0F, 10.0F);
				fast.transition("check", 1.0F, 10.0F);
				boolean moving = fast.transition("check", 1.0F, 10.0F) < 1.0F;
				check(instant && moving, "Animations Off jumps straight to the end, Fast still animates");
				EMUtilsClient.config().setUiMotion(UiMotion.NORMAL);
				next();
			}
			// The menu settings' tabs (#149).
			case 252 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().resetMenuSettings();
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("menus");
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 20, "menu settings, Fonts tab");
			}
			case 253 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					screen.selectSheetSectionForSnapshot(2);
				}
				captureAfter(client, 15, "menu settings, Layout tab");
			}
			case 254 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
					screen.selectSheetSectionForSnapshot(3);
				}
				captureAfter(client, 15, "menu settings, Effects tab");
			}
			// Quick wins (#40, #41, #42, #51), checked in the world with commands (the test world allows them).
			// Copy Coordinates (#42): the player's position in the Coord Format, or the free camera's.
			case 255 -> {
				client.gui.setScreen(null);
				setGuiScale(client, 2);
				// Start on the surface: the world is new every run and may spawn the player in a cave,
				// where beacon beams can't reach the sky.
				BlockPos spawn = client.player.blockPosition();
				quickWinsOrigin = new BlockPos(spawn.getX(), client.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ()), spawn.getZ());
				command(client, "difficulty peaceful");
				command(client, "time set day");
				command(client, "tp @s " + at(0, 0, 0) + " 0 0");
				EMUtilsClient.config().setWaypointCoordinateFormat(WaypointCoordinateFormat.COMMA);
				EMUtilsClient.config().setCopyCoordinatesFeedback(true);
				next();
			}
			case 256 -> {
				if (stepTicks == 10) {
					EMUtilsClient.waypoint().copyCurrentCoordinates(client);
					BlockPos pos = client.player.blockPosition();
					check(pos.equals(quickWinsOrigin), "the player stands on the surface for the quick wins checks: " + pos);
					String copied = client.keyboardHandler.getClipboard();
					check((pos.getX() + ", " + pos.getY() + ", " + pos.getZ()).equals(copied), "Copy Coordinates copies the player's position in the Coord Format (" + copied + ")");
				}
				captureAfter(client, 20, "copy coordinates, chat feedback");
			}
			case 257 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setTweakFreeCamera(true);
				}
				if (stepTicks == 10) {
					BlockPos camera = EMUtilsClient.tweaks().freeCamera().cameraBlockPosition();
					EMUtilsClient.waypoint().copyCurrentCoordinates(client);
					String copied = client.keyboardHandler.getClipboard();
					check(camera != null && WaypointCoordinates.format(camera.getX(), camera.getY(), camera.getZ(), WaypointCoordinateFormat.COMMA).equals(copied), "with Free Camera on, Copy Coordinates copies the camera's position (" + copied + ")");
					EMUtilsClient.config().setTweakFreeCamera(false);
					EMUtilsClient.config().setWaypointCoordinateFormat(WaypointCoordinateFormat.PLAIN);
					next();
				}
			}
			case 258 -> openSheetAndCapture(client, "waypoints", "waypoints sheet, copy coords feedback");
			// Anti Durability Break (#40): Protect At in durability and percent, and the low durability warning.
			case 259 -> {
				client.gui.setScreen(null);
				EMUtilsConfig config = EMUtilsClient.config();
				config.resetAntiDurabilityBreakDefaults();
				config.setTweakAntiDurabilityBreak(true);
				config.setAntiDurabilityWarning(true);
				warningsBefore = AntiDurabilityBreak.warningsForSnapshot();
				command(client, "item replace entity @s weapon.mainhand with minecraft:iron_pickaxe[damage=240]");
				next();
			}
			case 260 -> waitForCheck(client.player.getMainHandItem().is(Items.IRON_PICKAXE), 60, "the worn test pickaxe arrives in hand");
			case 261 -> {
				if (stepTicks == 1) {
					// 10 of 250 durability left.
					ItemStack pickaxe = client.player.getMainHandItem();
					EMUtilsConfig config = EMUtilsClient.config();
					check(AntiDurabilityBreak.warningsForSnapshot() > warningsBefore, "picking up a pickaxe below Warn At shows the low durability warning");
					check(!AntiDurabilityBreak.protects(pickaxe), "at the default Protect At of 5, a pickaxe with 10 left can still be used");
					config.setAntiDurabilityProtectAt(10);
					check(AntiDurabilityBreak.protects(pickaxe), "Protect At 10 protects a pickaxe with 10 left");
					config.setAntiDurabilityUnit(AntiDurabilityUnit.PERCENT);
					config.setAntiDurabilityProtectAt(4);
					boolean fourPercent = AntiDurabilityBreak.protects(pickaxe);
					config.setAntiDurabilityProtectAt(3);
					check(fourPercent && !AntiDurabilityBreak.protects(pickaxe), "in Percent, a pickaxe at 4% is protected at 4% but not at 3%");
				}
				captureAfter(client, 3, "anti durability, low durability warning");
			}
			case 262 -> openSheetAndCapture(client, "anti_durability_break", "anti durability sheet, percent");
			case 263 -> {
				EMUtilsClient.config().resetAntiDurabilityBreakDefaults();
				command(client, "item replace entity @s weapon.mainhand with minecraft:air");
				client.gui.setScreen(null);
				next();
			}
			// Clear Weather's Hide Thunder Flash and Hide Lightning Bolts (#41), with real lightning at night.
			case 264 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				config.setTweakClearWeather(true);
				config.setTweakClearWeatherHideThunderFlash(true);
				SkyFlashAccess sky = (SkyFlashAccess) client.level;
				client.level.setSkyFlashTime(5);
				boolean hidden = sky.emutils$visibleSkyFlashTime() == 0;
				config.setTweakClearWeatherHideThunderFlash(false);
				boolean shown = sky.emutils$visibleSkyFlashTime() == 5 || client.options.hideLightningFlash().get();
				client.level.setSkyFlashTime(0);
				check(hidden && shown, "Hide Thunder Flash keeps the sky from flashing, and turning it off brings the flash back");
				config.resetClearWeatherDefaults();
				command(client, "time set midnight");
				command(client, "tp @s ~ ~ ~ 0 -15");
				next();
			}
			case 265 -> {
				if (stepTicks == 20) {
					command(client, "execute at @s anchored eyes run summon minecraft:lightning_bolt ^ ^ ^16");
				}
				if (stepTicks > 20) {
					captureLightning(client, "lightning, flash and bolt shown");
				}
			}
			case 266 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setTweakClearWeather(true);
					config.setTweakClearWeatherHideThunderFlash(true);
					config.setTweakClearWeatherHideLightningBolts(true);
				}
				// Let the first bolt fade before striking again.
				if (stepTicks == 60) {
					command(client, "execute at @s anchored eyes run summon minecraft:lightning_bolt ^ ^ ^16");
				}
				if (stepTicks > 60) {
					captureLightning(client, "lightning, flash and bolt hidden");
				}
			}
			case 267 -> openSheetAndCapture(client, "clear_weather", "clear weather sheet");
			case 268 -> {
				EMUtilsClient.config().resetClearWeatherDefaults();
				command(client, "time set day");
				client.gui.setScreen(null);
				next();
			}
			// Beacon Radius Outline and Light Level Overlay caps and filters (#51).
			case 269 -> {
				// Close enough to the player to open it: the pyramid floats two blocks up, beside them.
				EMUtilsClient.config().resetBeaconRadiusDefaults();
				EMUtilsClient.config().setBeaconRadiusOutline(true);
				command(client, "fill " + at(2, 2, -1) + " " + at(4, 2, 1) + " minecraft:iron_block");
				command(client, "setblock " + at(3, 3, 0) + " minecraft:beacon");
				// A second beacon next to it, so the two cages overlap.
				command(client, "fill " + at(2, 2, 3) + " " + at(4, 2, 5) + " minecraft:iron_block");
				command(client, "setblock " + at(3, 3, 4) + " minecraft:beacon");
				command(client, "tp @s ~ ~ ~ -90 -30");
				next();
			}
			case 270 -> {
				waitForCheck(BeaconRadiusRenderer.outlinedBeaconsForSnapshot() >= 2, 300, "beacons on iron pyramids get an outline");
				if (step != 270) {
					List<Integer> colors = BeaconRadiusRenderer.outlineColorsForSnapshot();
					check(colors.contains(0xFFFFFFFF) && colors.contains(0xFFB4B4B4), "of two touching beacons without an effect, one cage is white and the other light gray: " + hexColors(colors));
					checkXaeroMapIntegration();
				}
			}
			case 271 -> {
				// Turn the camera inside the cage, looking up, where lines run behind the camera: each
				// frame should show the same still lines, not ones jumping across the screen.
				if (stepTicks >= 10) {
					client.player.setYRot(-90.0F + (stepTicks - 10) * 6.0F);
					client.player.setXRot(-55.0F);
				}
				if (stepTicks >= 12 && stepTicks % 2 == 0) {
					grab(client, "beacon radius outline, turning " + (stepTicks - 10) / 2);
				}
				if (stepTicks >= 20) {
					next();
				}
			}
			case 272 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setBeaconRadiusActiveOnly(true);
				}
				if (stepTicks == 3) {
					check(BeaconRadiusRenderer.outlinedBeaconsForSnapshot() == 0, "Only Active Beacons skips a beacon without an effect");
					command(client, "item replace entity @s weapon.mainhand with minecraft:iron_ingot");
					next();
				}
			}
			case 273 -> waitForCheck(client.player.getMainHandItem().is(Items.IRON_INGOT), 60, "an iron ingot to pay the beacon with arrives in hand");
			// Pick the effect the way a player does: open the beacon, pay, and confirm. The server doesn't
			// send the beacon's new effect back, so this is what the outline has to notice.
			case 274 -> {
				if (stepTicks == 1) {
					BlockPos beacon = quickWinsOrigin.offset(3, 3, 0);
					client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(beacon), Direction.WEST, beacon, false));
				}
				// The beacon counts its pyramid only every 80 ticks; paying for an effect before that is refused,
				// and the server kicks the player for it.
				waitForCheck(MinecraftClientCompat.screen(client) instanceof BeaconScreen screen && screen.getMenu().getLevels() > 0, 120, "right-clicking the beacon opens it, with its pyramid counted");
			}
			case 275 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof BeaconScreen screen) {
					// Beacon menu slots: 0 is the payment, 28-36 the hotbar.
					int hand = 28 + client.player.getInventory().getSelectedSlot();
					client.gameMode.handleContainerInput(screen.getMenu().containerId, hand, 0, ContainerInput.PICKUP, client.player);
					client.gameMode.handleContainerInput(screen.getMenu().containerId, 0, 0, ContainerInput.PICKUP, client.player);
				}
				if (stepTicks == 5) {
					// What the beacon screen's Done button does.
					client.getConnection().send(new ServerboundSetBeaconPacket(Optional.of(MobEffects.HASTE), Optional.empty()));
					client.player.closeContainer();
					next();
				}
			}
			case 276 -> waitForCheck(BeaconRadiusRenderer.outlinedBeaconsForSnapshot() >= 1, 60, "Only Active Beacons outlines a beacon right after you pick its effect in the beacon screen");
			case 277 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setBeaconRadiusActiveOnly(false);
					client.player.setYRot(-60.0F);
					client.player.setXRot(-45.0F);
				}
				if (stepTicks == 3) {
					List<Integer> colors = BeaconRadiusRenderer.outlineColorsForSnapshot();
					int haste = 0xFF000000 | MobEffects.HASTE.value().getColor();
					check(colors.contains(haste) && colors.contains(0xFFFFFFFF), "the Haste beacon's cage is Haste's color and the other stays white: " + hexColors(colors));
				}
				if (stepTicks == 10) {
					grab(client, "beacon radius outline, haste next to no effect");
					EMUtilsClient.config().setBeaconRadiusRange(2);
				}
				if (stepTicks == 12) {
					check(BeaconRadiusRenderer.outlinedBeaconsForSnapshot() >= 1, "a beacon in the player's chunk stays outlined at the smallest Max Distance");
					next();
				}
			}
			case 278 -> {
				if (stepTicks == 1) {
					beaconLinesBefore = BeaconRadiusRenderer.lineCountForSnapshot();
					EMUtilsClient.config().setBeaconRadiusGridSpacing(4);
					EMUtilsClient.config().setBeaconRadiusLineWidth(3);
				}
				if (stepTicks == 3) {
					int lines = BeaconRadiusRenderer.lineCountForSnapshot();
					check(lines > beaconLinesBefore * 3, "a 4-block Grid Spacing draws a much tighter grid (" + lines + " lines instead of " + beaconLinesBefore + ")");
				}
				if (stepTicks == 10) {
					grab(client, "beacon radius outline, 4-block grid, 3 px lines");
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("beacon_radius_outline");
				}
				captureAfter(client, 35, "beacon radius sheet");
			}
			case 279 -> {
				command(client, "fill " + at(2, 2, -1) + " " + at(4, 3, 5) + " minecraft:air");
				EMUtilsClient.config().resetBeaconRadiusDefaults();
				EMUtilsClient.config().resetLightLevelDefaults();
				EMUtilsClient.config().setLightLevelOverlay(true);
				// A torch where the player stands: lit numbers nearby, dark spots further out.
				command(client, "setblock " + at(0, 0, 0) + " minecraft:torch");
				command(client, "tp @s ~ ~ ~ -90 40");
				client.gui.setScreen(null);
				next();
			}
			case 280 -> waitForCheck(LightLevelOverlayRenderer.numberCountsForSnapshot()[0] > 0 && LightLevelOverlayRenderer.numberCountsForSnapshot()[1] > 0, 100, "the light level overlay numbers lit and dark spots");
			case 281 -> captureAfter(client, 10, "light level overlay, all spots");
			case 282 -> {
				if (stepTicks == 1) {
					lightLevelSpotsBefore = LightLevelOverlayRenderer.numberCountsForSnapshot()[0];
					EMUtilsClient.config().setLightLevelSpawnableOnly(true);
				}
				if (stepTicks == 3) {
					int[] counts = LightLevelOverlayRenderer.numberCountsForSnapshot();
					check(counts[0] > 0 && counts[1] == 0 && counts[0] < lightLevelSpotsBefore, "Only Spawnable Spots leaves only the spots at block light 0 (" + counts[0] + " of " + lightLevelSpotsBefore + ")");
					lightLevelSpotsBefore = counts[0];
				}
				captureAfter(client, 15, "light level overlay, only spawnable spots");
			}
			case 283 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setLightLevelRange(8);
				}
				if (stepTicks == 3) {
					int spots = LightLevelOverlayRenderer.numberCountsForSnapshot()[0];
					check(spots < lightLevelSpotsBefore, "a smaller Range scans fewer spots (" + spots + " instead of " + lightLevelSpotsBefore + ")");
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("light_level_overlay");
				}
				captureAfter(client, 25, "light level sheet, range 8");
			}
			case 284 -> {
				command(client, "setblock " + at(0, 0, 0) + " minecraft:air");
				command(client, "tp @s ~ ~ ~ 0 0");
				EMUtilsClient.config().resetLightLevelDefaults();
				client.gui.setScreen(null);
				next();
			}
			// The Keybinds page (#155): every EMUtils key, the × that unbinds one, the hint while one waits
			// for a key, conflicts, and the link to a feature's sheet. Freelook is put on Q, like Drop Item.
			case 285 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					EMUtilsClient.config().setSettingsUiDark(true);
					KeyMapping freelook = KeyMapping.get("key.emutils.freelook");
					freelook.setKey(InputConstants.getKey(VersionedInput.keyEvent(InputConstants.KEY_Q, 0, 0)));
					KeyMapping.resetMapping();
					client.gui.setScreen(new KeybindsScreen(new SettingsScreen(null)));
				}
				if (stepTicks == 5 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					List<String> general = screen.generalKeysForSnapshot();
					check(general.contains("key.emutils.open_settings_hub"), "Open Settings is listed under General on the Keybinds page " + general);
					check(!general.contains("key.emutils.zoom"), "keys a feature lists aren't under General");
				}
				captureAfter(client, 20, "keybinds page, freelook clashing with Drop Item");
			}
			case 286 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					screen.hoverClearForSnapshot("key.emutils.zoom");
				}
				captureAfter(client, 15, "keybinds page, the x on a hovered key");
			}
			case 287 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					screen.hoverClearForSnapshot(null);
					screen.listenForSnapshot("key.emutils.zoom");
				}
				captureAfter(client, 15, "keybinds page, waiting for a key with the hint");
			}
			case 288 -> {
				if (MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					KeyMapping zoom = KeyMapping.get("key.emutils.zoom");
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_ESCAPE, 0, 0));
					check(!zoom.isUnbound() && MinecraftClientCompat.screen(client) == screen, "Esc cancels waiting for a key and keeps the page open");
					screen.clickClearForSnapshot("key.emutils.zoom");
					check(zoom.isUnbound(), "the x unbinds the key right away");
					screen.listenForSnapshot("key.emutils.zoom");
					MouseButtonInfo right = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0);
					screen.mouseClicked(new MouseButtonEvent(0, 0, right), false);
					check(zoom.isDefault(), "a right click while waiting for a key resets it to its default");

					// /emutils export and import (#157) carry the keybinds along with the settings.
					EMUtilsConfig config = EMUtilsClient.config();
					boolean fullbright = config.tweakFullbright();
					zoom.setKey(InputConstants.getKey(VersionedInput.keyEvent(InputConstants.KEY_G, 0, 0)));
					KeyMapping.resetMapping();
					String exported = ConfigTransfer.export();
					zoom.setKey(zoom.getDefaultKey());
					KeyMapping.resetMapping();
					config.setTweakFullbright(!fullbright);
					boolean imported = ConfigTransfer.importFrom(exported);
					EMUtilsConfig saved = EMUtilsConfig.read(EMUtilsClient.config().file());
					check(imported && zoom.saveString().equals("key.keyboard.g"), "/emutils import binds the exported keys (zoom is " + zoom.saveString() + ")");
					check(EMUtilsClient.config().tweakFullbright() == fullbright && saved != null && saved.tweakFullbright() == fullbright, "/emutils import restores the settings and writes them to disk");
					check(!ConfigTransfer.importFrom("{\"keybinds\": {\"key.emutils.zoom\": \"key.keyboard.h\"}}") && zoom.saveString().equals("key.keyboard.g"), "text without EMUtils settings is refused and binds nothing");
					zoom.setKey(zoom.getDefaultKey());
					KeyMapping.resetMapping();
					client.options.save();
				}
				next();
			}
			case 289 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					screen.setConflictsOnlyForSnapshot(true);
				}
				if (stepTicks == 5 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					// Only Freelook on Q clashes (with Drop Item): Zoom's C is shared with Save Hotbar Activator
					// and F3+C only as key combos, which don't count (#158).
					int conflicts = screen.conflictCountForSnapshot();
					check(conflicts == 1 && screen.visibleRowsForSnapshot() == 1, "Conflicts only shows just the clashing key, not vanilla key combos (" + screen.visibleRowsForSnapshot() + " rows, " + conflicts + " conflicts)");
				}
				captureAfter(client, 15, "keybinds page, conflicts only");
			}
			case 290 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					screen.setConflictsOnlyForSnapshot(false);
					screen.searchForSnapshot("waypoint");
				}
				captureAfter(client, 15, "keybinds page, search waypoint");
			}
			case 291 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					screen.searchForSnapshot("");
					check(screen.openFeatureSheetForSnapshot("key.emutils.freelook"), "the feature link opens Freelook's sheet over the Keybinds page");
				}
				captureAfter(client, 20, "keybinds page, freelook sheet from the link");
			}
			case 292 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof KeybindsScreen screen) {
					screen.closeSheetForSnapshot();
					setGuiScale(client, 3);
					EMUtilsClient.config().setSettingsUiDark(false);
				}
				captureAfter(client, 20, "keybinds page, gui scale 3, light");
			}
			case 293 -> {
				KeyMapping freelook = KeyMapping.get("key.emutils.freelook");
				freelook.setKey(freelook.getDefaultKey());
				KeyMapping.resetMapping();
				client.options.save();
				deleteTestScripts();
				EMUtilsClient.config().resetMenuSettings();
				client.gui.setScreen(null);
				next();
			}
			// The HUD Overlay's new lines (#47, #48): targeted block, dimension, slime chunk, TPS and day/night,
			// then the text shadow and hiding it in containers.
			case 294 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetHudDefaults();
					config.setHudOverlay(true);
					config.setHudShowTargetBlock(true);
					config.setHudShowDimension(true);
					config.setHudShowSlimeChunk(true);
					config.setHudShowTps(true);
					config.setHudShowDayNight(true);
					command(client, "time set 12000");
					// Look down at the ground, so there's a block to target.
					client.player.setXRot(60.0F);
				}
				if (stepTicks == 40) {
					HudOverlayData data = HudOverlayRenderer.hudOverlayData();
					check(data.targetBlock().matches("-?\\d+ -?\\d+ -?\\d+"), "the Looking At line shows the targeted block (" + data.targetBlock() + ")");
					check(data.dimension().equals("Overworld"), "the Dimension line names the Overworld (" + data.dimension() + ")");
					check(data.slimeChunk().equals("Yes") || data.slimeChunk().equals("No"), "singleplayer knows the seed, so the Slime Chunk line says yes or no (" + data.slimeChunk() + ")");
					check(data.tps().value().matches("\\d+\\.\\d \u00b7 \\d+\\.\\d ms") && data.tps().health() == HudTpsTracker.Health.GOOD, "singleplayer TPS is exact, with milliseconds per tick (" + data.tps().value() + ")");
					check(data.dayNight().startsWith("Night in "), "at time 12000 the Day/Night line counts down to night (" + data.dayNight() + ")");
					// On a server TPS is estimated from the world time sent every 20 ticks.
					long[][] steady = {{0, 0}, {20, 1000}, {40, 2000}, {60, 3000}};
					long[][] halfSpeed = {{0, 0}, {20, 2000}, {40, 4000}};
					HudTpsTracker.Reading full = HudTpsTracker.estimateForSnapshot(steady, 3100);
					HudTpsTracker.Reading half = HudTpsTracker.estimateForSnapshot(halfSpeed, 4100);
					HudTpsTracker.Reading stalled = HudTpsTracker.estimateForSnapshot(steady, 9000);
					HudTpsTracker.Reading early = HudTpsTracker.estimateForSnapshot(new long[][] {{0, 0}, {20, 1000}}, 1100);
					check(full.value().equals("~20.0") && full.health() == HudTpsTracker.Health.GOOD, "a steady server is estimated at ~20 TPS (" + full.value() + ")");
					check(half.value().equals("~10.0") && half.health() == HudTpsTracker.Health.BAD, "a server at half speed is estimated at ~10 TPS, in red (" + half.value() + ")");
					check(stalled.value().equals("~6.7"), "with no time update for 6 s the estimate drifts down (" + stalled.value() + ")");
					check(early.value().equals("--"), "one second of updates is too little for an estimate (" + early.value() + ")");
				}
				captureAfter(client, 40, "hud overlay, new lines");
			}
			case 295 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setHudTextShadow(HudTextShadow.ON);
					EMUtilsClient.config().setHudTpsCompact(true);
					EMUtilsClient.config().setSettingsUiDark(false);
				}
				captureAfter(client, 10, "hud overlay, light, text shadow on, compact tps");
			}
			case 296 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setSettingsUiDark(true);
					EMUtilsClient.config().setHudHideInContainers(true);
					client.gui.setScreen(new InventoryScreen(client.player));
				}
				captureAfter(client, 15, "hud overlay hidden while the inventory is open");
			}
			case 297 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setHudHideInContainers(false);
					setGuiScale(client, 2);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("hud_overlay");
					settings.selectSheetSectionForSnapshot(2);
				}
				captureAfter(client, 20, "hud overlay sheet, performance tab");
			}
			// Freelook turns all the way around (#167): a full circle of mouse movement, through vanilla's own
			// turnPlayer, turns the camera 360 degrees while the player keeps facing the same way.
			case 298 -> {
				KeyMapping freelookKey = KeyMapping.get("key.emutils.freelook");
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					EMUtilsClient.config().setTweakFreelook(true);
					client.options.setCameraType(CameraType.FIRST_PERSON);
					client.player.setYRot(0.0F);
					client.player.setXRot(0.0F);
					freelookKey.setDown(true);
				}
				if (stepTicks == 5) {
					FreelookManager freelook = EMUtilsClient.tweaks().freelook();
					MouseAccess mouse = (MouseAccess) client.mouseHandler;
					double sensitivity = Math.pow(client.options.sensitivity().get() * 0.6 + 0.2, 3.0) * 8.0;
					float yawBefore = client.player.getYRot();
					// 24 moves of 15 degrees each, 360 in all.
					for (int i = 0; i < 24; i++) {
						mouse.emutils$setAccumulatedDX(100.0 / sensitivity);
						mouse.emutils$turnPlayer(0.0);
					}
					mouse.emutils$setAccumulatedDX(0.0);
					float turned = freelook.cameraYaw() - yawBefore;
					check(freelook.isActive() && Math.abs(turned - 360.0F) < 1.0F, "Freelook turns the camera a full 360 degrees (" + turned + ")");
					check(client.player.getYRot() == yawBefore, "the player keeps facing the same way while Freelook turns the camera");
					check(client.options.getCameraType() == CameraType.THIRD_PERSON_BACK, "by default Freelook switches from first to third person");
					freelookKey.setDown(false);
				}
				// Keep Perspective (#171): Freelook stays in first person.
				if (stepTicks == 8) {
					check(client.options.getCameraType() == CameraType.FIRST_PERSON, "letting go of Freelook goes back to first person");
					EMUtilsClient.config().setFreelookKeepPerspective(true);
					freelookKey.setDown(true);
				}
				if (stepTicks == 12) {
					FreelookManager freelook = EMUtilsClient.tweaks().freelook();
					MouseAccess mouse = (MouseAccess) client.mouseHandler;
					float yawBefore = freelook.cameraYaw();
					mouse.emutils$setAccumulatedDX(600.0 / (Math.pow(client.options.sensitivity().get() * 0.6 + 0.2, 3.0) * 8.0));
					mouse.emutils$turnPlayer(0.0);
					mouse.emutils$setAccumulatedDX(0.0);
					check(freelook.isActive() && client.options.getCameraType() == CameraType.FIRST_PERSON, "with Keep Perspective, Freelook stays in first person");
					check(Math.abs(freelook.cameraYaw() - yawBefore - 90.0F) < 1.0F, "and still turns the camera in first person");
					freelookKey.setDown(false);
				}
				if (stepTicks == 15) {
					EMUtilsClient.config().resetFreelookDefaults();
					next();
				}
			}
			// Cosmetica 2 capes (#52), from api.cloaks.gg: real users from Cosmetica's leaderboard, one with an
			// animated cape and one with a still one, and Notch, who isn't a Cosmetica user. The old API gave
			// every player an "Update Cosmetica" placeholder cape. Needs the network, like the Pack Manager.
			case 299 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setCustomCapes(true);
					config.setCapeOptifine(false);
					config.setCapeLabyMod(false);
					config.setCapeMinecraftCapes(false);
					config.setCapeCloaksPlus(false);
					config.setCapeCosmetica(true);
					int animatedBefore = CapeAnimations.count();
					CompletableFuture.runAsync(() -> {
						// These are live lookups; a known Cosmetica user is tried again when one times out (#252).
						String animated = resolveCapeForSnapshot(new GameProfile(UUID.fromString("cd19cb6e-c829-46b3-a6df-63bbe2c5a0dd"), "Lythogeor"));
						// Counted now: the setting changes below reload the capes, which clears animations.
						int animatedAfter = CapeAnimations.count();
						String still = resolveCapeForSnapshot(new GameProfile(UUID.fromString("4f507640-5bc3-4e87-acdd-896a9cf0fe6c"), "Redjie"));
						String notch = CustomCapeManager.resolveForSnapshot(new GameProfile(UUID.fromString("069a79f4-44e9-4726-a5be-fca90e38aaf5"), "Notch"));
						// The priority list (#52), with a stand-in for an official cape: by default a provider's cape
						// wins; with Minecraft first the official one does, and a provider's still shows for
						// players without one; with Minecraft off official capes are hidden.
						GameProfile user = new GameProfile(UUID.fromString("4f507640-5bc3-4e87-acdd-896a9cf0fe6c"), "Redjie");
						GameProfile notchProfile = new GameProfile(UUID.fromString("069a79f4-44e9-4726-a5be-fca90e38aaf5"), "Notch");
						Identifier standIn = Identifier.withDefaultNamespace("textures/entity/official_cape_stand_in.png");
						ClientAsset.Texture official = new ClientAsset.Texture() {
							@Override
							public Identifier id() {
								return standIn;
							}

							@Override
							public Identifier texturePath() {
								return standIn;
							}
						};
						boolean providerWins = CustomCapeManager.capeTextureFor(user, official) != official;
						EMUtilsClient.config().moveCapeSource(CapeSource.MINECRAFT, -10);
						resolveCapeForSnapshot(user);
						boolean officialWins = CustomCapeManager.capeTextureFor(user, official) == official;
						boolean fallsBack = CustomCapeManager.capeTextureFor(user, null) != null;
						EMUtilsClient.config().setCapeMinecraft(false);
						resolveCapeForSnapshot(user);
						CustomCapeManager.resolveForSnapshot(notchProfile);
						boolean hidden = CustomCapeManager.capeTextureFor(notchProfile, official) == null;
						boolean providerInstead = CustomCapeManager.capeTextureFor(user, official) != official && CustomCapeManager.capeTextureFor(user, official) != null;
						EMUtilsConfig migrated = EMUtilsConfig.fromJson("{\"capePreferredProvider\": \"LABYMOD\"}", EMUtilsClient.config().file());
						client.execute(() -> {
							check("Cosmetica".equals(animated) && "Cosmetica".equals(still), "Cosmetica 2 users get their capes (" + animated + ", " + still + ")");
							check(animatedAfter > animatedBefore, "an animated Cosmetica cape animates (" + animatedAfter + " animated)");
							check(notch == null, "a player who isn't a Cosmetica user gets no Cosmetica cape, and no placeholder (" + notch + ")");
							check(providerWins, "by default a provider's cape wins over the official one");
							check(officialWins && fallsBack, "with Minecraft first the official cape wins, and players without one still get a provider's");
							check(hidden && providerInstead, "with Minecraft off official capes are hidden, and a provider's shows instead");
							check(migrated != null && migrated.capeOrder().getFirst() == CapeSource.LABYMOD && migrated.capeOrder().getLast() == CapeSource.MINECRAFT, "an old Preferred Provider becomes the top of the priority list");
							EMUtilsClient.config().resetCapesDefaults();
							next();
						});
					});
				}
				if (stepTicks > 600) {
					check(false, "the Cosmetica capes load within 30 seconds");
					EMUtilsClient.config().resetCapesDefaults();
					next();
				}
			}
			// The Capes sheet's priority list (#52), with Minecraft moved up one and Cosmetica switched off.
			case 300 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					EMUtilsClient.config().moveCapeSource(CapeSource.MINECRAFT, -1);
					EMUtilsClient.config().setCapeCosmetica(false);
				}
				openSheetAndCapture(client, "capes", "capes sheet, priority list");
				if (step != 300) {
					EMUtilsClient.config().resetCapesDefaults();
				}
			}
			// Look-At Info (#45): the card for a block, then for a mob with an effect, in the light theme on the
			// right side of the screen, and the sample the layout editor shows while nothing is targeted.
			case 301 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetHudDefaults();
					config.resetLookAtInfoDefaults();
					config.setLookAtInfo(true);
					BlockPos feet = client.player.blockPosition();
					// Stand in the middle of the block, facing south and looking down at dirt right in front, then obsidian.
					command(client, "tp @s " + (feet.getX() + 0.5) + " " + feet.getY() + " " + (feet.getZ() + 0.5) + " 0 60");
					// A clear, flat spot, so trees or roots where the world put the player don't get in the way (#252).
					command(client, "fill ~-2 ~ ~-2 ~2 ~4 ~5 minecraft:air");
					command(client, "fill ~-2 ~-1 ~-2 ~2 ~-1 ~5 minecraft:stone");
					command(client, "setblock ~ ~ ~1 minecraft:dirt");
					command(client, "setblock ~ ~1 ~1 minecraft:air");
					command(client, "time set 6000");
					command(client, "item replace entity @s hotbar.8 with minecraft:air");
					client.player.getInventory().setSelectedSlot(8);
				}
				if (stepTicks == 5) {
					client.player.setYRot(0.0F);
					client.player.setXRot(60.0F);
				}
				if (stepTicks == 20) {
					// Dirt drops with anything, so there's no Can Harvest line (#45).
					LookAtInfoData data = LookAtInfoData.current();
					check(data != null && data.id().equals("minecraft:dirt") && lookAtValue(data, "emutils.hud.look_at.harvest").isEmpty(), "a block that drops with anything has no Can Harvest line");
					command(client, "setblock ~ ~ ~1 minecraft:obsidian");
				}
				if (stepTicks == 40) {
					LookAtInfoData data = LookAtInfoData.current();
					check(data != null && data.id().equals("minecraft:obsidian") && data.name().equals("Obsidian"), "Look-At Info names the targeted block (" + (data == null ? "nothing" : data.name() + ", " + data.id()) + ")");
					check(data != null && lookAtValue(data, "emutils.hud.look_at.hardness").equals("50"), "obsidian's hardness is 50");
					check(data != null && lookAtValue(data, "emutils.hud.look_at.tool").equals("Pickaxe · Diamond+"), "obsidian needs a diamond pickaxe (" + (data == null ? "" : lookAtValue(data, "emutils.hud.look_at.tool")) + ")");
					check(data != null && lookAtValue(data, "emutils.hud.look_at.harvest").equals("No"), "an empty hand can't harvest obsidian");
					check(data != null && lookAtValue(data, "emutils.hud.look_at.position").matches("-?\\d+ -?\\d+ -?\\d+"), "the Position line shows the block's coordinates");
					List<Map.Entry<Block, String>> tools = List.of(
						Map.entry(Blocks.STONE, "Pickaxe · Wood+"),
						Map.entry(Blocks.IRON_ORE, "Pickaxe · Stone+"),
						Map.entry(Blocks.DIAMOND_ORE, "Pickaxe · Iron+"),
						Map.entry(Blocks.OAK_LOG, "Axe"),
						Map.entry(Blocks.DIRT, "Shovel"),
						Map.entry(Blocks.HAY_BLOCK, "Hoe"),
						Map.entry(Blocks.GLASS, "Any"),
						Map.entry(Blocks.BEDROCK, "Any")
					);
					for (Map.Entry<Block, String> tool : tools) {
						String value = LookAtInfoData.toolForSnapshot(tool.getKey().defaultBlockState());
						check(value.equals(tool.getValue()), "the Tool line for " + tool.getKey().getName().getString() + " is " + tool.getValue() + " (" + value + ")");
					}
					String cobweb = LookAtInfoData.toolForSnapshot(Blocks.COBWEB.defaultBlockState());
					check(cobweb.startsWith("Sword") || cobweb.startsWith("Shears"), "a cobweb needs a sword or shears (" + cobweb + ")");
				}
				captureAfter(client, 40, "look-at info, block");
			}
			case 302 -> {
				if (stepTicks == 1) {
					// A clear stone floor, so grass or a slope doesn't get between the player and the mob.
					command(client, "fill ~-1 ~-1 ~1 ~1 ~-1 ~4 minecraft:stone");
					command(client, "fill ~-1 ~ ~1 ~1 ~2 ~4 minecraft:air");
					// The quick wins (255) made the world peaceful, where a husk can't be summoned (#252); it has no AI.
					command(client, "difficulty easy");
					command(client, "summon minecraft:husk ~ ~ ~3 {NoAI:1b,Silent:1b,active_effects:[{id:\"minecraft:speed\",amplifier:1b,duration:2400}]}");
					command(client, "damage @e[type=minecraft:husk,limit=1,sort=nearest] 5 minecraft:generic");
					client.player.setXRot(10.0F);
				}
				if (stepTicks == 40) {
					LookAtInfoData data = LookAtInfoData.current();
					check(data != null && data.id().equals("minecraft:husk"), "Look-At Info names the targeted mob (" + (data == null ? "nothing" : data.id()) + ")");
					String health = data == null ? "" : lookAtValue(data, "emutils.hud.look_at.health");
					check(health.equals("15 / 20"), "the Health line shows health and max health (" + health + ")");
					String speed = data == null ? "" : lookAtValue(data, "effect.minecraft.speed");
					check(speed.startsWith("II · "), "in singleplayer the mob's effects show, with their level (" + speed + ")");
				}
				captureAfter(client, 40, "look-at info, mob with an effect");
				if (step != 302) {
					command(client, "difficulty peaceful");
				}
			}
			case 303 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setSettingsUiDark(false);
					config.setLookAtInfoTextShadow(HudTextShadow.ON);
					int width = client.getWindow().getGuiScaledWidth();
					config.setHudCustomLayoutEntry(EMUtilsHudElements.LOOK_AT_INFO, width - 178, 40, 100, 100);
				}
				captureAfter(client, 10, "look-at info, light, right side lines up right");
			}
			case 304 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setSettingsUiDark(true);
					EMUtilsClient.config().resetLookAtInfoDefaults();
					EMUtilsClient.config().setLookAtInfo(true);
					client.player.setXRot(-90.0F);
					// Nothing within reach overhead, such as a tree the new world put there (#252).
					command(client, "fill ~-1 ~2 ~-1 ~1 ~8 ~1 minecraft:air");
				}
				if (stepTicks == 5 && HudLayoutManager.beginEditorSession(EMUtilsClient.MOD_ID, client)) {
					check(LookAtInfoData.current() == null, "looking at the sky targets nothing");
					client.gui.setScreen(new HudEditorScreen(null));
				}
				captureAfter(client, 25, "hud editor, look-at info sample");
			}
			case 305 -> {
				if (stepTicks == 1) {
					HudLayoutManager.cancelEditor(EMUtilsClient.config());
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("look_at_info");
				}
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 35, "look-at info sheet, block tab");
				if (step != 305) {
					command(client, "kill @e[type=minecraft:husk]");
					EMUtilsClient.config().resetLookAtInfoDefaults();
					client.player.setXRot(0.0F);
					client.gui.setScreen(null);
				}
			}
			// Keystrokes (#43): held keys light up, clicks per second count every press of the attack key,
			// then a light, square variant in a color of its own, and the Style tab of its settings.
			case 306 -> {
				Options options = client.options;
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetKeystrokesDefaults();
					config.setKeystrokes(true);
					config.setKeystrokesSneak(true);
					options.keyUp.setDown(true);
					options.keyJump.setDown(true);
					InputConstants.Key attack = ((KeyBindingAccess) options.keyAttack).emhelpers$getBoundKey();
					for (int i = 0; i < 6; i++) {
						KeyMapping.click(attack);
					}
				}
				if (stepTicks == 10) {
					check(ClickCounter.leftCps() == 6 && ClickCounter.rightCps() == 0, "six attack presses in a second are 6 left CPS and no right ones (" + ClickCounter.leftCps() + ", " + ClickCounter.rightCps() + ")");
					int sliding = ClickCounter.countForSnapshot(new long[] {0L, 300L, 600L, 900L, 1200L}, 1250L);
					check(sliding == 4, "CPS only counts the last second (" + sliding + ")");
				}
				captureAfter(client, 12, "keystrokes, forward and jump held, 6 cps");
				if (step != 306) {
					options.keyUp.setDown(false);
					options.keyJump.setDown(false);
				}
			}
			case 307 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setSettingsUiDark(false);
					config.setKeystrokesStyle(KeystrokesStyle.SQUARE);
					config.setKeystrokesMenuAccent(false);
					config.setKeystrokesPressedColor(0xFFC23D7A);
					client.options.keyLeft.setDown(true);
				}
				captureAfter(client, 10, "keystrokes, light, square, own color, left held");
				if (step != 307) {
					client.options.keyLeft.setDown(false);
				}
			}
			case 308 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setSettingsUiDark(true);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("keystrokes");
				}
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 35, "keystrokes sheet, style tab");
			}
			case 309 -> {
				EMUtilsClient.config().resetKeystrokesDefaults();
				client.gui.setScreen(null);
				next();
			}
			// Inventory Search (#46): a chest with a few items, a shulker box with diamonds inside, a barrel with dirt,
			// and a map named in its lore. Ctrl+F focuses the box, typing doesn't close the screen, and matches
			// are outlined, including the shulker box with diamonds inside.
			case 310 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.setInventoryToolsEnabled(true);
					config.setInventorySearch(true);
					config.setInventorySearchDim(true);
					config.setInventorySearchShulkers(true);
					config.setInventorySearchRemember(true);
					InventorySearch.setQueryForSnapshot("");
					searchChest = client.player.blockPosition().offset(2, 0, 0);
					String chest = searchChest.getX() + " " + searchChest.getY() + " " + searchChest.getZ();
					clearAbove(client, searchChest);
					command(client, "clear @s");
					command(client, "setblock " + chest + " minecraft:chest{Items:[{Slot:0b,id:\"minecraft:diamond\",count:5},{Slot:1b,id:\"minecraft:stone\",count:64},{Slot:2b,id:\"minecraft:oak_log\",count:12},{Slot:3b,id:\"minecraft:iron_ingot\",count:9}]}");
					command(client, "give @s minecraft:shulker_box[minecraft:container=[{slot:0,item:{id:\"minecraft:diamond\",count:3}}]]");
					command(client, "give @s minecraft:barrel[minecraft:container=[{slot:0,item:{id:\"minecraft:dirt\",count:32}}]]");
					command(client, "give @s minecraft:paper[minecraft:custom_name=\"Treasure Map\",minecraft:lore=[\"Buried near spawn\"]]");
				}
				if (stepTicks == 15) {
					client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(searchChest), Direction.UP, searchChest, false));
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
					press(screen, InputConstants.KEY_F, InputConstants.MOD_CONTROL);
					type(screen, "diamond");
					// The inventory key would close the screen; while typing it's just a letter.
					press(screen, InputConstants.KEY_E, 0);
				}
				if (stepTicks == 35) {
					Screen screen = MinecraftClientCompat.screen(client);
					check(screen instanceof ContainerScreen, "typing E into the search box doesn't close the chest");
					if (screen instanceof ContainerScreen chest) {
						check(searchMatch(chest, Items.DIAMOND) == InventorySearch.Match.ITEM, "diamonds in the chest match \"diamond\"");
						check(searchMatch(chest, Items.STONE) == InventorySearch.Match.MISS, "stone doesn't match \"diamond\"");
						check(searchMatch(chest, Items.SHULKER_BOX) == InventorySearch.Match.INSIDE, "the shulker box with diamonds inside is marked as holding a match");
						check(searchMatch(chest, Items.BARREL) == InventorySearch.Match.MISS, "a barrel with only dirt inside doesn't match");
					}
				}
				captureAfter(client, 40, "inventory search, diamond in a chest");
			}
			case 311 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof ContainerScreen chest) {
					InventorySearch.setQueryForSnapshot("buried spawn");
					check(searchMatch(chest, Items.PAPER) == InventorySearch.Match.ITEM, "every word is found in the map's lore");
					check(searchMatch(chest, Items.DIAMOND) == InventorySearch.Match.MISS, "diamonds don't match \"buried spawn\"");
					InventorySearch.setQueryForSnapshot("iron_ingot");
					check(searchMatch(chest, Items.IRON_INGOT) == InventorySearch.Match.ITEM, "an item ID matches");
					press(chest, InputConstants.KEY_RETURN, 0);
					InventorySearch.setQueryForSnapshot("diamond");
				}
				if (stepTicks == 5) {
					client.gui.setScreen(new InventoryScreen(client.player));
				}
				captureAfter(client, 20, "inventory search, own inventory keeps the text");
			}
			// With Search in Creative on, the creative inventory gets the box too, above its tabs, and it only
			// marks your own inventory's slots.
			case 312 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof InventoryScreen screen) {
					check(searchMatch(screen, Items.SHULKER_BOX) == InventorySearch.Match.INSIDE, "the search carries over to the inventory");
					client.gui.setScreen(null);
					command(client, "gamemode creative");
					EMUtilsClient.config().setInventorySearchCreative(true);
				}
				if (stepTicks == 15) {
					client.gui.setScreen(new CreativeModeInventoryScreen(client.player, client.player.connection.enabledFeatures(), client.options.operatorItemsTab().get()));
				}
				if (stepTicks == 25 && MinecraftClientCompat.screen(client) instanceof CreativeModeInventoryScreen screen) {
					press(screen, InputConstants.KEY_F, InputConstants.MOD_CONTROL);
					type(screen, "x");
					check(InventorySearch.queryForSnapshot().equals("diamondx"), "typing in the creative inventory goes to the search box, not the creative search tab (" + InventorySearch.queryForSnapshot() + ")");
					press(screen, InputConstants.KEY_BACKSPACE, 0);
					press(screen, InputConstants.KEY_RETURN, 0);
				}
				captureAfter(client, 35, "inventory search, creative inventory");
			}
			// The Inventory Tools sheet, split into tabs; the Search tab.
			case 313 -> {
				if (stepTicks == 1) {
					InventorySearch.setQueryForSnapshot("");
					EMUtilsClient.config().setInventorySearchCreative(false);
					command(client, "gamemode survival");
					command(client, "setblock " + searchChest.getX() + " " + searchChest.getY() + " " + searchChest.getZ() + " minecraft:air");
					command(client, "clear @s");
					client.gui.setScreen(null);
				}
				// After the game mode change has come back from the server, which closes the creative screen.
				if (stepTicks == 10) {
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("inventory");
				}
				if (stepTicks == 25 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(2);
				}
				captureAfter(client, 45, "inventory tools sheet, search tab");
				if (step != 313) {
					client.gui.setScreen(null);
				}
			}
			// A left click on a container's sort button sorts it (#177): on 26.3 the left button is 1, not 0, so
			// the click is built from InputConstants like a real one.
			case 314 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.setInventoryToolsEnabled(true);
					config.setSortButtonsEnabled(true);
					config.setSortSpeed(InventorySortSpeed.NORMAL);
					config.setSortMode(InventorySortMode.NAME);
					sortChest = client.player.blockPosition().offset(2, 0, 0);
					String chest = sortChest.getX() + " " + sortChest.getY() + " " + sortChest.getZ();
					clearAbove(client, sortChest);
					command(client, "setblock " + chest + " minecraft:chest{Items:[{Slot:0b,id:\"minecraft:stone\",count:8},{Slot:1b,id:\"minecraft:apple\",count:3},{Slot:2b,id:\"minecraft:diamond\",count:2}]}");
				}
				if (stepTicks == 15) {
					client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(sortChest), Direction.UP, sortChest, false));
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
					int[] button = EMUtilsClient.inventoryTools().containerSortButtonForSnapshot(client, screen);
					check(button != null, "the chest has a sort button");
					if (button != null) {
						HandledScreenAccessor panel = (HandledScreenAccessor) screen;
						MouseButtonInfo left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
						double x = panel.emutils$getLeftPos() + button[0];
						double y = panel.emutils$getTopPos() + button[1];
						screen.mouseClicked(new MouseButtonEvent(x, y, left), false);
						screen.mouseReleased(new MouseButtonEvent(x, y, left));
					}
				}
				if (stepTicks == 70 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
					ItemStack first = screen.getMenu().getSlot(0).getItem();
					check(first.is(Items.APPLE), "a left click on the sort button sorts the chest by name, apples first (" + first + ")");
				}
				captureAfter(client, 72, "chest sorted by a left click on its sort button");
				if (step != 314) {
					client.gui.setScreen(null);
					command(client, "setblock " + sortChest.getX() + " " + sortChest.getY() + " " + sortChest.getZ() + " minecraft:air");
				}
			}
			// Hide Effects (#176): the effect list beside the inventory, then without it, then the HUD without
			// the effect icons in its top-right corner.
			case 315 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsClient.config().resetHideEffectsDefaults();
					command(client, "effect give @s minecraft:speed 120 1");
					command(client, "effect give @s minecraft:resistance 120 0");
				}
				if (stepTicks == 15) {
					client.gui.setScreen(new InventoryScreen(client.player));
				}
				captureAfter(client, 30, "inventory with the effect list");
			}
			case 316 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setTweakHideEffects(true);
					check(EMUtilsClient.config().hideInventoryEffects() && EMUtilsClient.config().hideHudEffects(), "Hide Effects hides both the inventory list and the HUD icons by default");
				}
				captureAfter(client, 10, "inventory, effects hidden");
			}
			case 317 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
				}
				captureAfter(client, 15, "hud, effect icons hidden");
				if (step != 317) {
					command(client, "effect clear @s");
					EMUtilsClient.config().resetHideEffectsDefaults();
				}
			}
			// Armor Status (#44): worn armor with an elytra, a low helmet in the warning color with its sound,
			// the fireworks carried, then a light card with Remaining / Max, and the Display tab of its settings.
			case 318 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetArmorStatusDefaults();
					config.setArmorStatus(true);
					config.setArmorStatusSound(true);
					config.setArmorStatusFlash(false);
					armorStatusSounds = ArmorStatusRenderer.soundsForSnapshot();
					command(client, "item replace entity @s armor.head with minecraft:diamond_helmet[damage=350]");
					command(client, "item replace entity @s armor.chest with minecraft:elytra[damage=120]");
					command(client, "item replace entity @s armor.legs with minecraft:iron_leggings");
					command(client, "item replace entity @s armor.feet with minecraft:netherite_boots[damage=90]");
					command(client, "item replace entity @s weapon.mainhand with minecraft:diamond_pickaxe[damage=700]");
					command(client, "item replace entity @s weapon.offhand with minecraft:torch 40");
					command(client, "give @s minecraft:firework_rocket 23");
				}
				if (stepTicks == 25) {
					check(ArmorStatusRenderer.soundsForSnapshot() == armorStatusSounds + 1, "putting on a low helmet plays the low durability sound once (" + (ArmorStatusRenderer.soundsForSnapshot() - armorStatusSounds) + ")");
				}
				captureAfter(client, 30, "armor status, low helmet, elytra with fireworks");
			}
			case 319 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setSettingsUiDark(false);
					config.setArmorStatusDisplay(ArmorStatusDisplay.REMAINING_MAX);
				}
				captureAfter(client, 10, "armor status, light, remaining out of max");
			}
			case 320 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setSettingsUiDark(true);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("armor_status");
				}
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 35, "armor status sheet, display tab");
			}
			case 321 -> {
				EMUtilsClient.config().resetArmorStatusDefaults();
				client.gui.setScreen(null);
				for (String slot : new String[] {"armor.head", "armor.chest", "armor.legs", "armor.feet", "weapon.mainhand", "weapon.offhand"}) {
					command(client, "item replace entity @s " + slot + " with minecraft:air");
				}
				command(client, "clear @s minecraft:firework_rocket");
				next();
			}
			// Custom Scoreboard (#169): a sidebar with a styled title, a team prefix and suffix, and a line with a
			// blank number format; then vanilla bars and a fixed number format; the EMUtils font in a light card
			// with a left bold title; the numbers turned off; the HUD Layout Editor; at most 15 lines, and long
			// text cut to fit the screen; and the settings sheet.
			case 322 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetScoreboardDefaults();
					config.setSettingsUiDark(true);
					config.setScoreboard(true);
					command(client, "scoreboard objectives add emsb dummy {\"text\":\"Sidebar\",\"color\":\"gold\",\"bold\":true}");
					command(client, "scoreboard players set Diamonds emsb 12");
					command(client, "scoreboard players set Emeralds emsb 9");
					command(client, "scoreboard players set Iron emsb 7");
					command(client, "scoreboard players set Coal emsb 3");
					command(client, "scoreboard players set Blank emsb 1");
					command(client, "scoreboard players display numberformat Blank emsb blank");
					command(client, "team add emteam");
					command(client, "team modify emteam prefix {\"text\":\"[VIP] \",\"color\":\"red\"}");
					command(client, "team modify emteam suffix {\"text\":\" *\",\"color\":\"green\"}");
					command(client, "team join emteam Emeralds");
					command(client, "scoreboard objectives setdisplay sidebar emsb");
				}
				if (stepTicks == 25) {
					check(ScoreboardRenderer.linesForSnapshot(client) == 5, "the sidebar has its 5 lines (" + ScoreboardRenderer.linesForSnapshot(client) + ")");
					check("Diamonds|12".equals(ScoreboardRenderer.lineForSnapshot(client, 0)), "the highest score comes first: " + ScoreboardRenderer.lineForSnapshot(client, 0));
					check("[VIP] Emeralds *|9".equals(ScoreboardRenderer.lineForSnapshot(client, 1)), "a line has its team prefix and suffix: " + ScoreboardRenderer.lineForSnapshot(client, 1));
					check("Blank|".equals(ScoreboardRenderer.lineForSnapshot(client, 4)), "a blank number format shows no score: " + ScoreboardRenderer.lineForSnapshot(client, 4));
				}
				captureAfter(client, 30, "scoreboard, card, styled title, team prefix and suffix");
			}
			case 323 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setScoreboardStyle(HudStyle.VANILLA);
					command(client, "scoreboard objectives modify emsb numberformat fixed {\"text\":\"pts\",\"color\":\"aqua\"}");
				}
				if (stepTicks == 20) {
					check("Diamonds|pts".equals(ScoreboardRenderer.lineForSnapshot(client, 0)), "a fixed number format replaces the score: " + ScoreboardRenderer.lineForSnapshot(client, 0));
					check("Blank|".equals(ScoreboardRenderer.lineForSnapshot(client, 4)), "a line's own blank format wins: " + ScoreboardRenderer.lineForSnapshot(client, 4));
				}
				captureAfter(client, 25, "scoreboard, vanilla bars, fixed number format");
			}
			case 324 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setSettingsUiDark(false);
					config.setScoreboardStyle(HudStyle.CARD);
					config.setScoreboardFont(HudFont.EMUTILS);
					config.setScoreboardTitleAlignment(ScoreboardTitleAlignment.LEFT);
					config.setScoreboardTitleBold(true);
				}
				captureAfter(client, 15, "scoreboard, EMUtils font, light card, left bold title");
			}
			case 325 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setSettingsUiDark(true);
					config.setScoreboardFont(HudFont.MINECRAFT);
					config.setScoreboardTitleAlignment(ScoreboardTitleAlignment.CENTERED);
					config.setScoreboardTitleBold(false);
					scoreboardWidth = ScoreboardRenderer.cardWidthForSnapshot(client, config);
					config.setScoreboardShowNumbers(false);
				}
				if (stepTicks == 2) {
					int narrow = ScoreboardRenderer.cardWidthForSnapshot(client, EMUtilsClient.config());
					check(narrow < scoreboardWidth, "hiding the numbers narrows the card: " + scoreboardWidth + " -> " + narrow);
				}
				captureAfter(client, 15, "scoreboard, numbers hidden");
			}
			case 326 -> {
				EMUtilsClient.config().setScoreboardShowNumbers(true);
				if (HudLayoutManager.beginEditorSession(EMUtilsClient.MOD_ID, client)) {
					client.gui.setScreen(new HudEditorScreen(null));
				}
				next();
			}
			case 327 -> captureAfter(client, 20, "hud editor, scoreboard");
			case 328 -> {
				if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
				}
				check(MinecraftClientCompat.screen(client) == null && !HudLayoutManager.isEditing(), "Esc closes the editor");
				next();
			}
			case 329 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setHudCustomLayoutEntry(EMUtilsHudElements.SCOREBOARD, 300, 0, 300, 100);
					for (int i = 1; i <= 14; i++) {
						command(client, "scoreboard players set Filler" + i + " emsb " + (20 - i));
					}
					command(client, "scoreboard players set " + "W".repeat(60) + " emsb 30");
				}
				if (stepTicks == 25) {
					int cap = client.getWindow().getGuiScaledWidth() * 100 / 300 - 8;
					int width = ScoreboardRenderer.cardWidthForSnapshot(client, EMUtilsClient.config());
					check(ScoreboardRenderer.linesForSnapshot(client) == 15, "at most 15 lines show out of 20 (" + ScoreboardRenderer.linesForSnapshot(client) + ")");
					check(width <= cap && width > cap - 20, "a long line is cut to fit the screen at 300%: " + width + " of at most " + cap);
				}
				captureAfter(client, 30, "scoreboard, 15 lines, long text cut to the screen, 300 percent");
			}
			case 330 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().resetScoreboardDefaults();
					EMUtilsClient.config().setScoreboard(true);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("scoreboard");
				}
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 35, "scoreboard sheet, content tab");
			}
			// With the custom scoreboard off, vanilla draws its own sidebar again.
			case 331 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().resetScoreboardDefaults();
					client.gui.setScreen(null);
				}
				captureAfter(client, 15, "scoreboard turned off, vanilla's own sidebar");
			}
			case 332 -> {
				EMUtilsClient.config().resetScoreboardDefaults();
				client.gui.setScreen(null);
				command(client, "scoreboard objectives remove emsb");
				command(client, "team remove emteam");
				next();
			}
			// Custom Tab List (#170): made-up players with a header and footer; 48 players in 3 columns with ping
			// as bars and numbers; at most 2 columns and sorting by name and by ping; vanilla bars; the EMUtils
			// font in a light card with list scores; hearts; the HUD Layout Editor; the settings sheet; the real
			// list in singleplayer with a list objective; and vanilla's own list with the feature off.
			case 333 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetTabListDefaults();
					config.setSettingsUiDark(true);
					config.setTabList(true);
					TabListRenderer.showFakePlayersForSnapshot(client, 12, 0, true);
				}
				if (stepTicks == 5) {
					String order = TabListRenderer.orderForSnapshot(client, EMUtilsClient.config());
					check(order.endsWith(",Luna"), "vanilla's order puts the spectator last: " + order);
					check("1x12".equals(TabListRenderer.gridForSnapshot(client, EMUtilsClient.config())), "12 players fit one column: " + TabListRenderer.gridForSnapshot(client, EMUtilsClient.config()));
				}
				captureAfter(client, 15, "tab list, card, header and footer, 12 players");
			}
			case 334 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setTabListPing(TabListPing.BOTH);
					TabListRenderer.showFakePlayersForSnapshot(client, 48, 0, true);
				}
				if (stepTicks == 5) {
					check("3x16".equals(TabListRenderer.gridForSnapshot(client, EMUtilsClient.config())), "48 players make 3 columns of 16, as vanilla does: " + TabListRenderer.gridForSnapshot(client, EMUtilsClient.config()));
				}
				captureAfter(client, 15, "tab list, 48 players, ping bars and numbers");
			}
			case 335 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setTabListMaxColumns(2);
					config.setTabListSort(TabListSort.NAME);
				}
				if (stepTicks == 5) {
					String[] names = TabListRenderer.orderForSnapshot(client, EMUtilsClient.config()).split(",");
					boolean sorted = true;
					for (int i = 1; i < names.length; i++) {
						sorted &= String.CASE_INSENSITIVE_ORDER.compare(names[i - 1], names[i]) <= 0;
					}
					check(sorted, "Sort Players by name orders every player by name");
					check("2x24".equals(TabListRenderer.gridForSnapshot(client, EMUtilsClient.config())), "Columns at most 2 makes 2 columns of 24: " + TabListRenderer.gridForSnapshot(client, EMUtilsClient.config()));
					EMUtilsClient.config().setTabListSort(TabListSort.PING);
					String[] pings = TabListRenderer.pingsForSnapshot(client, EMUtilsClient.config()).split(",");
					boolean ascending = true;
					boolean unknownLast = true;
					boolean seenUnknown = false;
					int previous = -1;
					for (String value : pings) {
						int ping = Integer.parseInt(value);
						if (ping < 0) {
							seenUnknown = true;
						} else {
							unknownLast &= !seenUnknown;
							ascending &= ping >= previous;
							previous = ping;
						}
					}
					check(ascending && unknownLast, "Sort Players by ping puts the lowest first and unknown pings last: " + String.join(",", pings));
					EMUtilsClient.config().setTabListSort(TabListSort.NAME);
				}
				captureAfter(client, 15, "tab list, 2 columns at most, sorted by name");
			}
			case 336 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setTabListMaxColumns(0);
					config.setTabListSort(TabListSort.VANILLA);
					config.setTabListPing(TabListPing.BARS);
					config.setTabListStyle(HudStyle.VANILLA);
					TabListRenderer.showFakePlayersForSnapshot(client, 24, 0, true);
				}
				captureAfter(client, 15, "tab list, vanilla bars, 24 players");
			}
			case 337 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setSettingsUiDark(false);
					config.setTabListStyle(HudStyle.CARD);
					config.setTabListFont(HudFont.EMUTILS);
					config.setTabListPing(TabListPing.NUMBER);
					TabListRenderer.showFakePlayersForSnapshot(client, 24, 1, true);
				}
				if (stepTicks == 5) {
					check(TabListRenderer.legacyCodesReadForSnapshot(client), "legacy color codes in server text are read, not drawn, in both fonts");
				}
				captureAfter(client, 15, "tab list, EMUtils font, light card, ping numbers, list scores");
			}
			case 338 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setSettingsUiDark(true);
					config.setTabListFont(HudFont.MINECRAFT);
					config.setTabListPing(TabListPing.BARS);
					TabListRenderer.showFakePlayersForSnapshot(client, 12, 2, false);
				}
				captureAfter(client, 15, "tab list, hearts, no header or footer");
			}
			case 339 -> {
				TabListRenderer.clearFakePlayersForSnapshot();
				if (HudLayoutManager.beginEditorSession(EMUtilsClient.MOD_ID, client)) {
					client.gui.setScreen(new HudEditorScreen(null));
				}
				next();
			}
			case 340 -> captureAfter(client, 20, "hud editor, tab list");
			case 341 -> {
				if (MinecraftClientCompat.screen(client) instanceof HudEditorScreen screen) {
					press(screen, InputConstants.KEY_ESCAPE, 0);
				}
				check(MinecraftClientCompat.screen(client) == null && !HudLayoutManager.isEditing(), "Esc closes the editor");
				next();
			}
			case 342 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().resetTabListDefaults();
					EMUtilsClient.config().setTabList(true);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("tab_list");
				}
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 35, "tab list sheet, players tab");
			}
			case 343 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					EMUtilsClient.config().resetTabListDefaults();
					EMUtilsClient.config().setTabList(true);
					command(client, "scoreboard objectives add emlist dummy {\"text\":\"Points\",\"color\":\"gold\"}");
					command(client, "scoreboard players set @s emlist 7");
					command(client, "scoreboard objectives setdisplay list emlist");
					client.options.keyPlayerList.setDown(true);
				}
				if (stepTicks == 20) {
					String order = TabListRenderer.orderForSnapshot(client, EMUtilsClient.config());
					check(order.equals(client.player.getScoreboardName()), "the real list has the local player: " + order);
				}
				captureAfter(client, 25, "tab list, the real list in singleplayer with a list objective");
			}
			case 344 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setTabList(false);
				}
				captureAfter(client, 15, "tab list turned off, vanilla's own list");
			}
			case 345 -> {
				client.options.keyPlayerList.setDown(false);
				EMUtilsClient.config().resetTabListDefaults();
				command(client, "scoreboard objectives remove emlist");
				next();
			}
			// The tab list's opening and closing animation: the list part way open a moment after Tab is pressed,
			// fully open and fully closed once it settles, instant with Animation turned off, and instant with the
			// menus' animations off.
			case 346 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetTabListDefaults();
					config.setSettingsUiDark(true);
					config.setUiMotion(UiMotion.NORMAL);
					config.setTabList(true);
					TabListRenderer.clearFakePlayersForSnapshot();
				}
				if (stepTicks == 5) {
					TabListRenderer.showFakePlayersForSnapshot(client, 12, 0, true);
				}
				if (stepTicks == 6) {
					float progress = TabListRenderer.openProgressForSnapshot();
					check(progress > 0.05F && progress < 0.95F, "the list is part way open a moment after Tab is pressed: " + progress);
				}
				captureAfter(client, 6, "tab list, opening");
			}
			case 347 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				if (stepTicks == 15) {
					check(TabListRenderer.openProgressForSnapshot() == 1.0F, "the list opens fully: " + TabListRenderer.openProgressForSnapshot());
					TabListRenderer.clearFakePlayersForSnapshot();
				}
				if (stepTicks == 16) {
					check(TabListRenderer.openProgressForSnapshot() < 1.0F, "the list starts closing when Tab is let go: " + TabListRenderer.openProgressForSnapshot());
				}
				if (stepTicks == 25) {
					check(TabListRenderer.openProgressForSnapshot() == 0.0F, "the list closes fully: " + TabListRenderer.openProgressForSnapshot());
					config.setTabListAnimation(false);
					TabListRenderer.showFakePlayersForSnapshot(client, 12, 0, true);
				}
				if (stepTicks == 27) {
					check(TabListRenderer.openProgressForSnapshot() == 1.0F, "with Animation off the list opens at once: " + TabListRenderer.openProgressForSnapshot());
					TabListRenderer.clearFakePlayersForSnapshot();
				}
				if (stepTicks == 29) {
					check(TabListRenderer.openProgressForSnapshot() == 0.0F, "with Animation off the list closes at once: " + TabListRenderer.openProgressForSnapshot());
					config.setTabListAnimation(true);
					config.setUiMotion(UiMotion.OFF);
					TabListRenderer.showFakePlayersForSnapshot(client, 12, 0, true);
				}
				if (stepTicks == 31) {
					check(TabListRenderer.openProgressForSnapshot() == 1.0F, "with the menus' animations off the list opens at once: " + TabListRenderer.openProgressForSnapshot());
					TabListRenderer.clearFakePlayersForSnapshot();
				}
				if (stepTicks == 33) {
					check(TabListRenderer.openProgressForSnapshot() == 0.0F, "with the menus' animations off the list closes at once: " + TabListRenderer.openProgressForSnapshot());
					config.setUiMotion(UiMotion.NORMAL);
					config.resetTabListDefaults();
					next();
				}
			}
			// The tab list's Always Centered: with a saved place off to the left, one column and three columns both
			// sit in the middle of the screen; turned off, the card follows its saved place instead.
			case 348 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetTabListDefaults();
					config.setSettingsUiDark(true);
					config.setTabList(true);
					config.setTabListAnimation(false);
					config.setHudCustomLayoutEntry(EMUtilsHudElements.TAB_LIST, 37, 40, 100, 100);
					TabListRenderer.showFakePlayersForSnapshot(client, 12, 0, true);
				}
				if (stepTicks == 5) {
					int one = TabListRenderer.centerOffsetForSnapshot(client, EMUtilsClient.config());
					check(Math.abs(one) <= 1, "with Always Centered one column is in the middle even with a saved place at the left: " + one);
					TabListRenderer.showFakePlayersForSnapshot(client, 48, 0, true);
				}
				if (stepTicks == 7) {
					int three = TabListRenderer.centerOffsetForSnapshot(client, EMUtilsClient.config());
					check(Math.abs(three) <= 1, "with Always Centered three columns are in the middle too: " + three);
					TabListRenderer.showFakePlayersForSnapshot(client, 12, 0, true);
					EMUtilsClient.config().setTabListCentered(false);
				}
				if (stepTicks == 9) {
					int off = TabListRenderer.centerOffsetForSnapshot(client, EMUtilsClient.config());
					check(Math.abs(off) > 20, "with Always Centered off the card follows its saved place: " + off);
					EMUtilsClient.config().setTabListCentered(true);
				}
				captureAfter(client, 12, "tab list, always centered with a saved place at the left");
			}
			case 349 -> {
				TabListRenderer.clearFakePlayersForSnapshot();
				EMUtilsClient.config().resetTabListDefaults();
				next();
			}
			// Free Camera settings (#49): Collision stops the camera at a wall and without it the camera flies
			// through; Double-Tap to Start; the camera keeps facing the same way through a dimension change;
			// Camera FOV.
			case 350 -> {
				if (stepTicks == 1 && client.player != null) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.setTweakFreeCamera(false);
					config.resetFreeCameraSettings();
					config.setFreeCameraCollision(true);
					freeCameraStart = client.player.position();
					freeCameraWallX = client.player.blockPosition().getX() + 6;
					BlockPos base = client.player.blockPosition();
					command(client, "fill " + freeCameraWallX + " " + (base.getY() - 3) + " " + (base.getZ() - 4) + " " + freeCameraWallX + " " + (base.getY() + 8) + " " + (base.getZ() + 4) + " minecraft:stone");
					// A clear way up to the wall, so a hill or tree doesn't stop the camera first (#252).
					command(client, "fill " + base.getX() + " " + base.getY() + " " + (base.getZ() - 1) + " " + (freeCameraWallX - 1) + " " + (base.getY() + 2) + " " + (base.getZ() + 1) + " minecraft:air");
					config.setTweakFreeCamera(true);
				}
				if (stepTicks == 10) {
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(freeCameraStart.x, freeCameraStart.y, freeCameraStart.z, -90.0F, 0.0F);
					client.options.keyUp.setDown(true);
				}
				if (stepTicks == 50) {
					client.options.keyUp.setDown(false);
					Vec3 camera = EMUtilsClient.tweaks().freeCamera().positionForSnapshot();
					check(camera != null && camera.x > freeCameraStart.x + 3 && camera.x + 0.25 <= freeCameraWallX + 0.001, "with Collision on, the camera flies up to the wall and stops there (" + (camera == null ? "none" : String.format("%.2f", camera.x)) + ", wall at " + freeCameraWallX + ")");
					next();
				}
			}
			case 351 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setFreeCameraCollision(false);
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(freeCameraStart.x, freeCameraStart.y, freeCameraStart.z, -90.0F, 0.0F);
					client.options.keyUp.setDown(true);
				}
				if (stepTicks == 40) {
					client.options.keyUp.setDown(false);
					Vec3 camera = EMUtilsClient.tweaks().freeCamera().positionForSnapshot();
					check(camera != null && camera.x > freeCameraWallX + 2, "with Collision off, the camera flies through the wall (" + (camera == null ? "none" : String.format("%.2f", camera.x)) + ")");
					next();
				}
			}
			case 352 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				FreeCameraManager freeCamera = EMUtilsClient.tweaks().freeCamera();
				if (stepTicks == 1) {
					config.setTweakFreeCamera(false);
					config.setFreeCameraDoubleTap(true);
				}
				if (stepTicks == 5) {
					freeCamera.pressKeyForSnapshot();
				}
				if (stepTicks == 8) {
					check(!config.tweakFreeCamera(), "with Double-Tap to Start, one press doesn't start Free Camera");
					freeCamera.pressKeyForSnapshot();
				}
				if (stepTicks == 10) {
					check(config.tweakFreeCamera() && freeCamera.isActive(), "a second press right after starts it");
					freeCamera.pressKeyForSnapshot();
				}
				if (stepTicks == 12) {
					check(!config.tweakFreeCamera() && !freeCamera.isActive(), "one press ends it");
					config.setFreeCameraDoubleTap(false);
					next();
				}
			}
			case 353 -> {
				FreeCameraManager freeCamera = EMUtilsClient.tweaks().freeCamera();
				if (stepTicks == 1) {
					EMUtilsClient.config().setTweakFreeCamera(true);
					command(client, "effect give @s minecraft:resistance 60 4");
					command(client, "effect give @s minecraft:fire_resistance 60 0");
				}
				if (stepTicks == 5) {
					freeCamera.placeForSnapshot(freeCameraStart.x, freeCameraStart.y + 8, freeCameraStart.z, 45.0F, 20.0F);
					command(client, "execute in minecraft:the_nether run tp @s " + (int) freeCameraStart.x + " 70 " + (int) freeCameraStart.z);
				}
				if (stepTicks == 1) {
					freeCameraArrivedTick = -1;
				}
				if (freeCameraArrivedTick < 0 && stepTicks > 5 && client.level != null && client.level.dimension() == Level.NETHER && freeCamera.dimensionForSnapshot() == Level.NETHER) {
					freeCameraArrivedTick = stepTicks;
					command(client, "fill ~-1 ~ ~-1 ~1 ~2 ~1 minecraft:air");
					check(Math.abs(freeCamera.yawForSnapshot() - 45.0F) < 0.01F, "after going to the Nether, the free camera is on in the Nether, facing the same way (" + freeCamera.yawForSnapshot() + ")");
				}
				if (freeCameraArrivedTick >= 0) {
					captureAfter(client, freeCameraArrivedTick + 40, "free camera in the nether, facing the same way");
				} else if (stepTicks == 400) {
					check(false, "went to the Nether with Free Camera on");
					next();
				}
			}
			case 354 -> {
				FreeCameraManager freeCamera = EMUtilsClient.tweaks().freeCamera();
				if (stepTicks == 1) {
					command(client, "execute in minecraft:overworld run tp @s " + freeCameraStart.x + " " + freeCameraStart.y + " " + freeCameraStart.z);
				}
				if (stepTicks > 1 && client.level != null && client.level.dimension() == Level.OVERWORLD && freeCamera.dimensionForSnapshot() == Level.OVERWORLD) {
					check(freeCamera.isActive() && Math.abs(freeCamera.yawForSnapshot() - 45.0F) < 0.01F, "back in the Overworld, the free camera is still on, facing the same way");
					next();
				} else if (stepTicks == 400) {
					check(false, "came back to the Overworld with Free Camera on");
					next();
				}
			}
			case 355 -> {
				if (stepTicks == 1 && client.player != null) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setFreeCameraCustomFov(true);
					config.setFreeCameraFov(30);
					EMUtilsClient.tweaks().freeCamera().placeForSnapshot(freeCameraStart.x - 12, freeCameraStart.y + 4, freeCameraStart.z, -90.0F, 10.0F);
				}
				if (stepTicks == 20) {
					float fov = VersionedGame.cameraFov(client);
					check(Math.abs(fov - 30.0F) < 0.5F, "with Camera FOV at 30, the detached camera's field of view is 30 (" + fov + ")");
				}
				captureAfter(client, 30, "free camera with a 30 degree field of view, looking at the wall");
			}
			case 356 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				config.setTweakFreeCamera(false);
				config.resetFreeCameraSettings();
				BlockPos base = BlockPos.containing(freeCameraStart);
				command(client, "fill " + freeCameraWallX + " " + (base.getY() - 3) + " " + (base.getZ() - 4) + " " + freeCameraWallX + " " + (base.getY() + 8) + " " + (base.getZ() + 4) + " minecraft:air");
				command(client, "effect clear @s");
				next();
			}
			// Auto Tool enchantment priorities and hotbar slots (#50): Fortune on ores, Silk Touch on glass,
			// the fastest pickaxe on stone and obsidian; then reordered, a slot left out, and the sheet's
			// Enchantments tab.
			case 357 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsClient.config().resetAutoToolDefaults();
					command(client, "item replace entity @s hotbar.0 with minecraft:diamond_pickaxe[enchantments={efficiency:5}]");
					command(client, "item replace entity @s hotbar.1 with minecraft:iron_pickaxe[enchantments={fortune:3}]");
					command(client, "item replace entity @s hotbar.2 with minecraft:diamond_pickaxe[enchantments={silk_touch:1}]");
					command(client, "item replace entity @s hotbar.8 with minecraft:air");
					client.player.getInventory().setSelectedSlot(8);
				}
				if (stepTicks == 20) {
					EMUtilsConfig config = EMUtilsClient.config();
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.DIAMOND_ORE.defaultBlockState()) == 1, "Auto Tool picks the Fortune pickaxe for diamond ore (" + AutoToolManager.bestSlotForSnapshot(client, Blocks.DIAMOND_ORE.defaultBlockState()) + ")");
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.GLASS.defaultBlockState()) == 2, "Auto Tool picks the Silk Touch pickaxe for glass (" + AutoToolManager.bestSlotForSnapshot(client, Blocks.GLASS.defaultBlockState()) + ")");
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.STONE.defaultBlockState()) == 0, "Auto Tool picks the Efficiency pickaxe for stone (" + AutoToolManager.bestSlotForSnapshot(client, Blocks.STONE.defaultBlockState()) + ")");
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.OBSIDIAN.defaultBlockState()) == 0, "Auto Tool leaves out the iron pickaxe, which can't get obsidian (" + AutoToolManager.bestSlotForSnapshot(client, Blocks.OBSIDIAN.defaultBlockState()) + ")");
					config.moveAutoToolEnchantment(AutoToolEnchantment.SILK_TOUCH, -1);
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.DIAMOND_ORE.defaultBlockState()) == 2, "with Silk Touch first, Auto Tool picks the Silk Touch pickaxe for diamond ore");
					config.setAutoToolHotbarSlot(2, false);
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.DIAMOND_ORE.defaultBlockState()) == 1, "with slot 3 left out, Auto Tool falls back to the Fortune pickaxe");
					config.setAutoToolHotbarSlot(2, true);
					config.moveAutoToolEnchantment(AutoToolEnchantment.EFFICIENCY, -2);
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.DIAMOND_ORE.defaultBlockState()) == 0, "with Efficiency first, Auto Tool picks the fastest pickaxe for diamond ore");
					config.setAutoToolEnchantmentEnabled(AutoToolEnchantment.EFFICIENCY, false);
					check(AutoToolManager.bestSlotForSnapshot(client, Blocks.DIAMOND_ORE.defaultBlockState()) == 2, "with Efficiency off, the next enchantment decides");
					config.setAutoToolEnchantmentEnabled(AutoToolEnchantment.EFFICIENCY, true);
					config.setAutoToolHotbarSlot(8, false);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("auto_tool");
				}
				if (stepTicks == 35 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 55, "auto tool sheet, enchantments tab, efficiency first");
			}
			case 358 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(2);
				}
				captureAfter(client, 20, "auto tool sheet, hotbar slots tab, slot 9 left out");
			}
			case 359 -> {
				EMUtilsClient.config().resetAutoToolDefaults();
				client.gui.setScreen(null);
				for (int slot = 0; slot < 3; slot++) {
					command(client, "item replace entity @s hotbar." + slot + " with minecraft:air");
				}
				next();
			}
			// Waypoint markers (#105): one aimed at shows its name and distance, the others sit at the screen edge when out of view.
			case 360 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 3);
					client.gui.setScreen(null);
					// Start from none, so a run that stopped halfway doesn't leave waypoints behind for this one.
					EMUtilsClient.waypoint().clearForCurrentWorld(client);
					EMUtilsClient.waypoint().clearOtherDimensionsForSnapshot(client);
					seedWaypoints(client);
					EMUtilsClient.waypoint().captureDeath(client);
					command(client, "tp @s ~10 ~ ~10");
				}
				if (stepTicks >= 20) {
					next();
				}
			}
			case 361 -> {
				if (stepTicks == 1) {
					faceWaypoint(client, "Home base", 0.0F);
				}
				captureAfter(client, 10, "waypoint markers, aimed at one");
			}
			case 362 -> {
				if (stepTicks == 1) {
					// A small marker size, so the far markers are small enough to lose their letter if it were dropped.
					EMUtilsClient.config().setWaypointSize(35);
					faceWaypoint(client, "Home base", 180.0F);
				}
				captureAfter(client, 10, "waypoint markers, pinned to the screen edge");
			}
			// The EMUtils font, with a dark panel behind the label (both off by default).
			case 363 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setWaypointFont(HudFont.EMUTILS);
					EMUtilsClient.config().setWaypointLabelBackground(60);
					// A label of digits, whose first character has a wide left side bearing.
					for (Waypoint waypoint : EMUtilsClient.waypoint().waypointsForCurrentWorld(client)) {
						if (waypoint.label().equals("Stronghold")) {
							waypoint.setLabel("123");
						}
					}
					faceWaypoint(client, "123", 0.0F);
				}
				captureAfter(client, 10, "waypoint markers, EMUtils font and a label background");
			}
			// Editing a waypoint (#105): the sheet starts from its values, and saving changes it in place.
			case 364 -> {
				checkWaypointFixes(client);
				client.gui.setScreen(new WaypointsScreen(null));
				next();
			}
			case 365 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WaypointsScreen screen) {
					List<Waypoint> waypoints = EMUtilsClient.waypoint().waypointsForCurrentWorld(client);
					screen.openEditSheetForSnapshot();
					check(!waypoints.isEmpty() && waypoints.getFirst().label().equals(screen.sheetNameForSnapshot()), "the edit sheet starts from the waypoint's name (" + screen.sheetNameForSnapshot() + ")");
					if (!waypoints.isEmpty()) {
						Waypoint first = waypoints.getFirst();
						String id = first.id();
						int originalX = first.x();
						check(EMUtilsClient.waypoint().update(id, "Renamed", originalX + 5, first.y(), first.z(), 0xFFFF55FF, true, first.set()), "saving an edit succeeds");
						Waypoint updated = EMUtilsClient.waypoint().waypointsForCurrentWorld(client).stream().filter(waypoint -> waypoint.id().equals(id)).findFirst().orElse(null);
						check(updated != null && updated.label().equals("Renamed") && updated.x() == originalX + 5 && updated.beaconEnabled() && updated.color() == 0xFFFF55FF, "an edit changes the waypoint in place, keeping its id");
					}
				}
				captureAfter(client, 20, "edit waypoint sheet");
			}
			// Organizing waypoints (#105): sets as groups, a search, the sort, and the waypoints of other dimensions.
			case 366 -> {
				if (stepTicks == 1) {
					seedOrganization(client);
					setGuiScale(client, 2);
					EMUtilsClient.config().setWaypointShowOtherDimensions(true);
					client.gui.setScreen(new WaypointsScreen(null));
				}
				captureAfter(client, 10, "waypoints, in sets with other dimensions");
			}
			case 367 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WaypointsScreen screen) {
					checkWaypointOrganization(client, screen);
					EMUtilsClient.config().setWaypointSort(WaypointSort.NAME);
					WaypointsScreen.setCollapsedForSnapshot("Far trips", true);
				}
				captureAfter(client, 10, "waypoints, sorted by name with a set folded up");
			}
			// Shared coordinates (#197): read from chat, offered as a waypoint, or added at once.
			case 368 -> {
				if (stepTicks == 1) {
					String key = checkWaypointSharing(client);
					setGuiScale(client, 2);
					WaypointChatShare.open(client, key);
					check(MinecraftClientCompat.screen(client) instanceof WaypointsScreen screen && "Steve".equals(screen.sheetNameForSnapshot()), "the offer's button opens Add Waypoint named after the sender");
				}
				captureAfter(client, 15, "add waypoint sheet from shared coordinates");
			}
			case 369 -> {
				checkDeathWaypoints(client);
				WaypointsScreen.setCollapsedForSnapshot("Far trips", false);
				EMUtilsClient.waypoint().clearOtherDimensionsForSnapshot(client);
				EMUtilsClient.config().resetDeathWaypointDefaults();
				EMUtilsClient.waypoint().clearForCurrentWorld(client);
				next();
			}
						// EMUtils waypoints on Xaero's maps (#185), when Xaero is installed.
			case 370 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().resetBeaconRadiusDefaults();
					seedXaeroWaypoints(client);
				}
				if (!FabricLoader.getInstance().isModLoaded("xaerominimap")) {
					check(!XaeroMapIntegration.waypointsWanted(), "without Xaero's Minimap no waypoints are put on the maps");
					EMUtilsClient.waypoint().clearForCurrentWorld(client);
					next();
					next();
				} else if (stepTicks > 20) {
					check(XaeroMapIntegration.waypointsWanted(), "with Xaero's Minimap installed, waypoints are wanted on its maps");
					check(XaeroMapIntegration.waypointsAttachedForSnapshot(), "waypoints are added to Xaero's minimap and world map");
					grab(client, "waypoints on xaero's minimap");
					next();
				}
			}
			case 371 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					Screen map = XaeroMapIntegration.worldMapScreenForSnapshot(client, null);
					check(map != null, "Xaero's World Map opens");
					if (map != null) {
						client.gui.setScreen(map);
					}
				}
				if (stepTicks == 40) {
					grab(client, "waypoints on xaero's world map");
					client.gui.setScreen(null);
					EMUtilsClient.config().setWaypointXaero(false);
				}
				if (stepTicks == 45) {
					check(!XaeroMapIntegration.waypointsWanted(), "with Show on Xaero's Maps off, waypoints are not put on the maps");
					EMUtilsClient.config().setWaypointXaero(true);
					EMUtilsClient.waypoint().clearForCurrentWorld(client);
					next();
				}
			}
			// Low Shield and Small Totem (#193): the same shield, down and raised, and the same totem pop and held totems, drawn normally and with the tweaks on.
			case 372 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().resetLowShieldDefaults();
					EMUtilsClient.config().resetSmallTotemDefaults();
					setGuiScale(client, 2);
					client.gui.setScreen(null);
					command(client, "gamemode survival");
					command(client, "item replace entity @s weapon.mainhand with minecraft:shield");
					command(client, "tp @s ~ ~ ~ -90 0");
				}
				if (stepTicks == 12) {
					grab(client, "shield down, normal");
					EMUtilsClient.config().setTweakLowShield(true);
					EMUtilsClient.config().setLowShieldAmount(100);
				}
				if (stepTicks == 22) {
					check(!client.player.isUsingItem(), "the shield is down for the Low Shield snapshots");
					grab(client, "shield down, low shield at the most");
					EMUtilsClient.config().resetLowShieldDefaults();
				}
				if (stepTicks == 35) {
					// Held down, or the game lets go of the shield again on the next tick.
					client.options.keyUse.setDown(true);
				}
				if (stepTicks == 50) {
					check(client.player.isUsingItem(), "the shield is raised for the Low Shield snapshots");
					grab(client, "shield raised, normal");
					EMUtilsClient.config().setTweakLowShield(true);
				}
				if (stepTicks == 60) {
					grab(client, "shield raised, low shield");
					EMUtilsClient.config().setLowShieldAmount(100);
				}
				if (stepTicks == 70) {
					grab(client, "shield raised, low shield at the most");
					client.options.keyUse.setDown(false);
					EMUtilsClient.config().resetLowShieldDefaults();
					command(client, "item replace entity @s weapon.offhand with minecraft:totem_of_undying");
				}
				if (stepTicks == 80) {
					command(client, "damage @s 100 minecraft:generic");
				}
				if (stepTicks == 100) {
					grab(client, "totem pop, normal");
				}
				if (stepTicks >= 150) {
					command(client, "item replace entity @s weapon.offhand with minecraft:totem_of_undying");
					EMUtilsClient.config().setTweakSmallTotem(true);
					next();
				}
			}
			case 373 -> {
				if (stepTicks == 10) {
					command(client, "damage @s 100 minecraft:generic");
				}
				if (stepTicks == 30) {
					grab(client, "totem pop, small totem");
					EMUtilsClient.config().setSmallTotemSize(20);
				}
				if (stepTicks == 80) {
					command(client, "item replace entity @s weapon.offhand with minecraft:totem_of_undying");
				}
				if (stepTicks == 90) {
					command(client, "damage @s 100 minecraft:generic");
				}
				if (stepTicks == 110) {
					grab(client, "totem pop, smallest");
				}
				if (stepTicks == 140) {
					EMUtilsClient.config().resetSmallTotemDefaults();
					command(client, "effect clear @s");
					command(client, "item replace entity @s weapon.mainhand with minecraft:totem_of_undying");
					command(client, "item replace entity @s weapon.offhand with minecraft:totem_of_undying");
				}
				if (stepTicks == 155) {
					grab(client, "totems held, normal");
					EMUtilsClient.config().setTweakLowTotem(true);
				}
				if (stepTicks == 165) {
					grab(client, "totems held, low totem");
					EMUtilsClient.config().setLowTotemAmount(100);
				}
				if (stepTicks == 175) {
					grab(client, "totems held, low totem at the most");
					EMUtilsClient.config().resetLowTotemDefaults();
					EMUtilsClient.config().setTweakSmallTotem(true);
					EMUtilsClient.config().setSmallTotemSize(20);
				}
				if (stepTicks == 185) {
					grab(client, "totems held, smallest totem");
					EMUtilsClient.config().resetSmallTotemDefaults();
					command(client, "item replace entity @s weapon.mainhand with minecraft:air");
					command(client, "item replace entity @s weapon.offhand with minecraft:air");
					next();
				}
			}
			// Typing /emutils in chat opens the menu (#211). Chat needs a player, so this runs before leaving the world;
			// the chat screen can't even open on the title screen (#252).
			// Then outside a world: the settings can be opened from the title screen, and so can their screens.
			case 374 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(new net.minecraft.client.gui.screens.ChatScreen("/emutils", false));
				}
				if (stepTicks == 5) {
					Screen chat = MinecraftClientCompat.screen(client);
					chat.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_RETURN, 0, 0));
				}
				if (stepTicks == 20) {
					check(MinecraftClientCompat.screen(client) instanceof SettingsScreen, "typing /emutils in chat opens the menu, screen is " + MinecraftClientCompat.screen(client));
					grab(client, "settings opened by the /emutils command");
					client.gui.setScreen(null);
				}
				if (stepTicks == 22) {
					EMUtilsClient.config().resetHudDefaults();
					SmokeLaunchVerifier.stopEnteringTestWorld();
					leftWorld = true;
					client.disconnectFromWorld(Component.literal("EMUtils UI snapshots"));
					next();
				}
			}
			case 375 -> {
				if (client.level == null && MinecraftClientCompat.screen(client) != null && stepTicks > 20) {
					client.gui.setScreen(new WaypointsScreen(MinecraftClientCompat.screen(client)));
					next();
				} else if (stepTicks > 400) {
					check(false, "left the world for the outside-a-world snapshots");
					next();
				}
			}
			case 376 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WaypointsScreen screen) {
					screen.openAddSheetForSnapshot();
					check(!screen.sheetOpenForSnapshot(), "Add waypoint doesn't open outside a world");
					// Vanilla caps menus outside a world at 60 FPS; EMUtils menus use the Max Framerate (#162).
					int limit = client.getFramerateLimitTracker().getFramerateLimit();
					check(limit == client.options.framerateLimit().get(), "an EMUtils menu outside a world uses the Max Framerate (" + limit + " FPS)");
				}
				capture(client, "waypoints, not in a world");
			}
			// The EMUtils icon on the title screen (#160), first in the row of small icons.
			case 377 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					client.gui.setScreen(new TitleScreen());
				}
				if (stepTicks == 10 && MinecraftClientCompat.screen(client) instanceof TitleScreen title) {
					checkIconRow(title, "title screen");
				}
				captureAfter(client, 20, "title screen, EMUtils icon");
			}
			// Closing back to a vanilla screen shows it right away, with the panel fading out over it (#164).
			case 378 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					TitleScreen title = new TitleScreen();
					client.gui.setScreen(title);
					client.gui.setScreen(new SettingsScreen(title));
				}
				if (stepTicks == 15) {
					Screen settings = MinecraftClientCompat.screen(client);
					settings.onClose();
					check(settings instanceof SettingsScreen && MinecraftClientCompat.screen(client) instanceof TitleScreen, "closing the settings goes back to the title screen right away");
					// A resize re-initializes the title screen, and with it its Fabric events; the fade goes on.
					client.resizeGui();
				}
				captureAfter(client, 16, "settings closing back to the title screen, mid-fade after a resize");
			}
			// Back into a test world for the steps after this, which need one (#252). Each of them starts from a
			// new world when run on its own too, so they find it as they expect.
			case 379 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					SmokeLaunchVerifier.enterTestWorldAgain();
					rejoinedAt = -1;
				}
				if (client.level != null && client.player != null) {
					if (rejoinedAt < 0) {
						rejoinedAt = stepTicks;
						// The new world may put the player in water, and the long steps after this would drown them.
						command(client, "effect give @s minecraft:water_breathing infinite 0 true");
					}
					if (stepTicks - rejoinedAt >= 40) {
						leftWorld = false;
						check(true, "went back into a test world for the steps that need one");
						next();
					}
				} else if (stepTicks > 2400) {
					check(false, "went back into a test world for the steps that need one");
					finish(client);
				}
			}
			// Remember last menu position (#192): category, scroll and open sheet come back; off forgets them.
			case 380 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					EMUtilsClient.config().resetMenuSettings();
					EMUtilsClient.config().setUiRememberPosition(true);
					SettingsScreen first = new SettingsScreen(null);
					client.gui.setScreen(first);
					first.openSheet("menus");
				}
				if (stepTicks == 5 && MinecraftClientCompat.screen(client) instanceof SettingsScreen first) {
					check(first.sheetOpen(), "the menu settings sheet opens");
					first.onClose();
				}
				if (stepTicks == 6) {
					client.gui.setScreen(new SettingsScreen(null));
				}
				if (stepTicks == 12 && MinecraftClientCompat.screen(client) instanceof SettingsScreen again) {
					check(again.sheetOpen(), "the open sheet is remembered");
					again.onClose();
					EMUtilsClient.config().setUiRememberPosition(false);
					client.gui.setScreen(new SettingsScreen(null));
				}
				if (stepTicks == 18 && MinecraftClientCompat.screen(client) instanceof SettingsScreen off) {
					check(!off.sheetOpen(), "turning the setting off forgets the position");
				}
				captureAfter(client, 20, "settings, position not remembered");
			}
			// Minimap (#212): sampled chunks drawn with block textures, square and turning with you at first,
			// then closer, north-up, round and far out, with waypoints on it and one pinned to its edge.
			case 381 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					command(client, "time set day");
					EMUtilsConfig config = EMUtilsClient.config();
					config.resetMinimapDefaults();
					config.setMinimap(true);
					EMUtilsClient.waypoint().clearForCurrentWorld(client);
					int x = client.player.getBlockX();
					int y = client.player.getBlockY();
					int z = client.player.getBlockZ();
					EMUtilsClient.waypoint().addCustom(client, "Home", x + 18, y, z - 12, 0xFFFF5555, false, "");
					EMUtilsClient.waypoint().addCustom(client, "Mine", x - 14, y, z + 22, 0xFF5555FF, false, "");
					EMUtilsClient.waypoint().addCustom(client, "Far away", x + 300, y, z + 40, 0xFFAA00AA, false, "");
					client.player.setYRot(30.0F);
					client.player.setXRot(20.0F);
				}
				if (stepTicks == 90) {
					checkMinimap();
				}
				captureAfter(client, 100, "minimap, square, turning, 1x");
			}
			case 382 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setMinimapZoom(MinimapZoom.FOUR);
				}
				captureAfter(client, 50, "minimap, 4x, block textures");
			}
			case 383 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setMinimapZoom(MinimapZoom.EIGHT);
					EMUtilsClient.config().setMinimapRotate(false);
				}
				captureAfter(client, 50, "minimap, 8x, north up");
			}
			case 384 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setMinimapShape(MinimapShape.ROUND);
					EMUtilsClient.config().setMinimapRotate(true);
					EMUtilsClient.config().setMinimapZoom(MinimapZoom.HALF);
				}
				captureAfter(client, 60, "minimap, round, 0.5x");
			}
			case 385 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setMinimapZoom(MinimapZoom.QUARTER);
					// Far away is 300 blocks off, past the map's edge, so with pinning off it isn't drawn.
					EMUtilsClient.config().setMinimapWaypointsPinned(false);
				}
				captureAfter(client, 80, "minimap, round, 0.25x, not pinned");
			}
			case 386 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(new MapSettingsScreen(null, MapSettingsScreen.MINIMAP));
				}
				captureAfter(client, 20, "map settings, minimap");
			}
			case 387 -> {
				EMUtilsClient.config().resetMinimapDefaults();
				EMUtilsClient.config().setMinimap(false);
				client.gui.setScreen(null);
				next();
			}
			// World map (#215): what was sampled is saved and read back the same, the minimap grows into
			// the world map, which shows the explored area with waypoints, zooms far out on the regions'
			// overviews, and shrinks back into the minimap on closing.
			case 388 -> {
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setMinimap(true);
					config.setMinimapShape(MinimapShape.ROUND);
					config.setWorldMap(true);
				}
				if (stepTicks == 60) {
					String problem = MapManager.roundTripForSnapshot(client);
					check(problem.isEmpty(), "the region you stand in is saved and read back the same" + (problem.isEmpty() ? "" : " (" + problem + ")"));
					WorldMapScreen.open(client, null);
				}
				captureAfter(client, 63, "world map opening out of the minimap");
			}
			case 389 -> captureAfter(client, 40, "world map");
			// Right-click menu and the add sheet over the map, instead of the waypoint list.
			case 390 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.openMenuForSnapshot(map.width / 2 + 40, map.height / 2 - 30);
				}
				captureAfter(client, 10, "world map right-click menu");
			}
			case 391 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.addWaypointForSnapshot();
				}
				if (stepTicks == 30) {
					check(MinecraftClientCompat.screen(client) instanceof WorldMapScreen, "adding a waypoint from the world map keeps the map open under the sheet");
				}
				captureAfter(client, 31, "world map add waypoint sheet");
				if (step != 391) {
					MinecraftClientCompat.screen(client).onClose();
				}
			}
			case 392 -> {
				// After the sheet's closing animation.
				if (stepTicks == 15 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.scrollForSnapshot(-14.0D);
					check(map.zoomForSnapshot() < 0.1F, "scrolling out zooms the world map far out (" + map.zoomForSnapshot() + ")");
				}
				if (stepTicks == 119 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					check(!map.loadingForSnapshot(), "the world map zoomed far out finishes loading");
				}
				captureAfter(client, 120, "world map zoomed far out");
			}
			// Zooming straight back in: the far tiles stand in until the close ones are drawn, so there are no holes.
			case 393 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.scrollForSnapshot(14.0D);
				}
				captureAfter(client, 8, "world map just after zooming back in");
			}
			case 394 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					// A waypoint's editor opens on a click, not on a drag of the map that starts on it (#231).
					EMUtilsClient.waypoint().addTemporary(client, null, client.player.getBlockX() + 40, client.player.getBlockY(), client.player.getBlockZ());
					check(!map.pressWaypointForSnapshot(30.0D), "a drag of the world map that starts on a waypoint moves the map, without opening its editor");
					check(map.pressWaypointForSnapshot(2.0D), "a click on a waypoint, wobbling a little, opens its editor");
					EMUtilsClient.waypoint().dropTemporary();
					map.onClose();
				}
				if (stepTicks == 25) {
					check(!(MinecraftClientCompat.screen(client) instanceof WorldMapScreen), "the world map closed after its animation");
				}
				captureAfter(client, 26, "world map closed");
			}
			// Singleplayer chunks generated away from you, as Chunky makes them, come onto the map from the
			// world's files: chunks 2000 blocks off are generated and saved by the server, never sent to the client.
			case 395 -> {
				int farX = client.player.getBlockX() + 2000;
				int farZ = client.player.getBlockZ();
				if (stepTicks == 1) {
					command(client, "forceload add " + (farX - 40) + " " + (farZ - 40) + " " + (farX + 40) + " " + (farZ + 40));
					// A patch of another biome, off the 4-block grid where the version allows it, for the check below.
					BlockPos patch = biomePatch(client);
					command(client, "fillbiome " + (patch.getX() + 3) + " " + (patch.getY() - 9) + " " + (patch.getZ() + 5) + " " + (patch.getX() + 8) + " " + (patch.getY() - 3) + " " + (patch.getZ() + 7) + " minecraft:desert");
				}
				if (stepTicks == 40) {
					var server = client.getSingleplayerServer();
					int[] biomes = server.submit(() -> MapManager.savedBiomesForSnapshot(server.getLevel(client.level.dimension()), biomePatch(client))).join();
					check(biomes[0] == 0 && biomes[1] >= 2, "a chunk's saved biomes read the same as in the world (" + biomes[0] + " wrong, " + biomes[1] + " biomes)");
				}
				if (stepTicks == 80) {
					check(saveServer(client), "the server wrote the generated chunks to disk");
				}
				if (stepTicks == 120) {
					MapManager.rescanForSnapshot();
				}
				if (stepTicks == 220) {
					check(MapManager.hasChunkForSnapshot(farX >> 4, farZ >> 4), "a chunk generated 2000 blocks away, never sent to the client, is on the map (" + MapManager.importedForSnapshot() + " imported)");
					WorldMapScreen.open(client, null);
					// The cave layer you're in fills in from the world's files too (#237).
					MapManager.toggleManualCaves();
				}
				if (stepTicks == 240 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.centerForSnapshot(farX, farZ);
				}
				if (stepTicks == 299) {
					check(MapManager.caveHasChunkForSnapshot(farX >> 4, farZ >> 4), "the cave layer you're in has that chunk too, from the world's files (" + MapManager.caveImportedForSnapshot() + " imported)");
					MapManager.toggleManualCaves();
				}
				captureAfter(client, 300, "world map, chunks generated far away");
			}
			// Another dimension's map shows that dimension's waypoints, and is kept while the settings are open
			// over it (#228): it's the same map when you're back, not one read in again.
			case 396 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					int x = client.player.getBlockX() / 8;
					int z = client.player.getBlockZ() / 8;
					EMUtilsClient.waypoint().addCustom(client, "minecraft:the_nether", "Nether hub", x + 6, 70, z - 4, 0xFFFF5555, false, "");
					map.switchDimensionForSnapshot("minecraft:the_nether");
					map.centerForSnapshot(x, z);
				}
				if (stepTicks == 20 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					check(map.waypointsDrawnForSnapshot() > 0, "another dimension's map shows its waypoints (" + map.waypointsDrawnForSnapshot() + " drawn)");
					netherShown = map.mapForSnapshot();
					map.openSettingsForSnapshot();
					netherMap = map;
				}
				if (stepTicks == 30 && netherMap != null) {
					client.gui.setScreen(netherMap);
					netherMap.centerForSnapshot(client.player.getBlockX() / 8 + 40, client.player.getBlockZ() / 8 + 300);
				}
				if (stepTicks == 90 && netherMap != null) {
					check(!netherMap.loadingForSnapshot(), "another dimension's map still loads after coming back from the settings");
					check(netherMap.mapForSnapshot() == netherShown, "another dimension's map is kept while the settings are open, not read in again");
					netherMap.centerForSnapshot(client.player.getBlockX() / 8, client.player.getBlockZ() / 8);
					netherMap = null;
				}
				captureAfter(client, 93, "world map, the Nether from the Overworld");
			}
			case 397 -> {
				if (stepTicks == 1) {
					command(client, "forceload remove all");
					if (MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
						map.onClose();
					}
				}
				if (stepTicks == 21) {
					EMUtilsClient.config().resetMinimapDefaults();
					EMUtilsClient.config().setMinimap(false);
					EMUtilsClient.config().setWorldMap(false);
					EMUtilsClient.waypoint().clearForCurrentWorld(client);
					EMUtilsClient.waypoint().clearOtherDimensionsForSnapshot(client);
					next();
				}
			}
			// Phase 3 of the maps (#219 to #222). Sampling under a roof and in cave layers, on made-up columns.
			case 398 -> {
				String problem = MapManager.samplingRulesForSnapshot();
				check(problem.isEmpty(), "under the Nether's roof the ground shows, and cave layers show the caves at their height" + (problem.isEmpty() ? "" : " (" + problem + ")"));
				String ids = net.emutils.client.emutils.map.MapServerWorlds.checkForSnapshot();
				check(ids.isEmpty(), "the world ids servers send map mods are read, Xaero's and the shared one" + (ids.isEmpty() ? "" : " (" + ids + ")"));
				next();
			}
			// The cave view (#222): in a sealed room dug deep underground, the minimap shows the cave layer.
			case 399 -> {
				int x = client.player.getBlockX();
				int z = client.player.getBlockZ();
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setMinimap(true);
					config.setMinimapRotate(false);
					config.setMinimapZoom(MinimapZoom.TWO);
					config.setWorldMap(true);
					config.setMapCaves(true);
					caveReturn = new int[] {x, client.player.getBlockY(), z};
					// A sealed stone room from -51 to -32, so nothing of the random terrain reaches into it.
					command(client, "fill " + (x - 8) + " -51 " + (z - 8) + " " + (x + 8) + " -32 " + (z + 8) + " stone hollow");
					command(client, "fill " + (x + 3) + " -50 " + (z - 4) + " " + (x + 6) + " -50 " + (z + 4) + " stone");
					command(client, "fill " + (x + 4) + " -50 " + (z - 3) + " " + (x + 5) + " -50 " + (z + 3) + " minecraft:water");
				}
				if (stepTicks == 5) {
					command(client, "tp @s " + x + " -50 " + z);
					sawBackdrop = false;
				}
				if (stepTicks > 5 && MapManager.backdropTiles() != null) {
					sawBackdrop = true;
				}
				if (stepTicks == 110) {
					Integer layer = MapManager.caveLayerForSnapshot();
					check(layer != null && layer == Math.floorDiv(-50 + 2, 16), "underground, the minimap shows the cave layer at your height (" + layer + ")");
					String column = MapManager.caveColumnForSnapshot(client);
					check(column.equals("floor at -51"), "the cave layer found the room's floor under you (" + column + ")");
					check(sawBackdrop, "going underground, the surface stays under the cave layer while it draws, so the map doesn't flash empty");
				}
				captureAfter(client, 111, "minimap, cave view");
			}
			case 400 -> {
				if (stepTicks == 1) {
					WorldMapScreen.open(client, null);
				}
				if (stepTicks == 40 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.openChipMenuForSnapshot(false);
				}
				captureAfter(client, 50, "world map, cave layer and its menu");
			}
			case 401 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.onClose();
				}
				if (stepTicks == 25 && caveReturn != null) {
					command(client, "tp @s " + caveReturn[0] + " " + caveReturn[1] + " " + caveReturn[2]);
				}
				if (stepTicks == 90) {
					check(MapManager.caveLayerForSnapshot() == null, "back under the sky, the minimap shows the surface again");
					next();
				}
			}
			// Several worlds (#219): the chunks around you are recognised as the world saved before, a new world
			// can be started by hand, and waypoints made in one world don't show in another.
			case 402 -> {
				if (stepTicks == 1) {
					MapManager.saveForSnapshot();
					String first = MapManager.worldNameForSnapshot();
					String firstId = MapManager.worldIdForSnapshot();
					String matched = MapManager.matchForSnapshot(client);
					check(first != null && first.equals(matched), "the chunks around you are recognised as the world they were saved in (" + first + ", matched " + matched + ")");
					MapManager.useWorldForSnapshot(null);
					String second = MapManager.worldNameForSnapshot();
					check(MapManager.worldCountForSnapshot() == 2 && second != null && !second.equals(first), "a new world can be started by hand (" + second + ")");
					firstWorld = first;
					Waypoint mark = EMUtilsClient.waypoint().addCustom(client, null, "World two", client.player.getBlockX() + 6, client.player.getBlockY(), client.player.getBlockZ(), 0xFF55FFFF, false, "");
					secondWorldId = MapManager.worldIdForSnapshot();
					secondWorldMark = mark;
					if (mark != null) {
						mark.setWorld(secondWorldId);
					}
					String dimension = WaypointManager.dimensionId(client.level);
					boolean inSecond = EMUtilsClient.waypoint().entriesIn(client, dimension, secondWorldId, false).stream().anyMatch(entry -> entry.waypoint() == mark);
					boolean inFirst = EMUtilsClient.waypoint().entriesIn(client, dimension, firstId, false).stream().anyMatch(entry -> entry.waypoint() == mark);
					check(inSecond && !inFirst, "a waypoint made in one world shows there and not in the other (" + inSecond + ", " + inFirst + ")");
					WorldMapScreen.open(client, null);
				}
				if (stepTicks == 30) {
					// Once the new world has sampled the chunks around you, they still match the first world's saved map.
					String again = MapManager.matchForSnapshot(client);
					check(firstWorld != null && firstWorld.equals(again), "the chunks around you aren't taken for the new world but for the one whose terrain matches (" + again + ")");
				}
				if (stepTicks == 40 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.openChipMenuForSnapshot(true);
				}
				captureAfter(client, 50, "world map, world menu");
			}
			case 403 -> {
				if (stepTicks == 1) {
					if (MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
						map.onClose();
					}
				}
				if (stepTicks == 25) {
					MapManager.useWorldForSnapshot(MapManager.matchForSnapshot(client));
					MapManager.deleteWorldForSnapshot("World 2");
					check(MapManager.worldCountForSnapshot() == 1, "a world can be deleted with its map (" + MapManager.worldCountForSnapshot() + " left)");
					check(secondWorldMark != null && secondWorldMark.world() == null, "the deleted world's waypoints are kept, in no world, instead of hidden");
					// A world made after a delete gets a new id, so it doesn't take over the deleted one's waypoints or files.
					String first = MapManager.worldNameForSnapshot();
					MapManager.useWorldForSnapshot(null);
					String third = MapManager.worldIdForSnapshot();
					check(third != null && !third.equals(secondWorldId), "a world made after one was deleted doesn't reuse its id (" + secondWorldId + ", then " + third + ")");
					MapManager.useWorldForSnapshot(first);
					MapManager.deleteWorldForSnapshot(MapManager.worldNameForSnapshot(third));
					EMUtilsClient.waypoint().clearForCurrentWorld(client);
					next();
				}
			}
			// The entity radar (#224): a hostile mob, a friendly one and an item show, each in its color; an
			// invisible mob doesn't; one far overhead is faded. You show as a player, beside your arrow.
			case 404 -> {
				int x = client.player.getBlockX();
				int y = client.player.getBlockY();
				int z = client.player.getBlockZ();
				if (stepTicks == 1) {
					EMUtilsConfig config = EMUtilsClient.config();
					config.setMinimap(true);
					config.setWorldMap(true);
					config.setMinimapRotate(false);
					config.setMinimapZoom(MinimapZoom.FOUR);
					config.setMapRadarShows(RadarGroup.ITEMS, true);
					// Named, as the client doesn't know entity tags, so the check can tell them from the mobs about.
					String still = "{NoAI:1b,Silent:1b,PersistenceRequired:1b,CustomName:\"emradar\",Tags:[\"emradar\"]}";
					String floating = "{NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,CustomName:\"emradar\",Tags:[\"emradar\"]}";
					command(client, "summon husk " + (x + 6) + " " + y + " " + (z - 4) + " " + still);
					command(client, "summon cow " + (x - 5) + " " + y + " " + (z + 3) + " " + still);
					command(client, "summon cow " + (x - 3) + " " + y + " " + (z - 6) + " {NoAI:1b,Silent:1b,CustomName:\"emradar\",Tags:[\"emradar\",\"emradar_hidden\"]}");
					command(client, "effect give @e[tag=emradar_hidden] invisibility infinite 0 true");
					// One above you, faded; one far above, left out.
					command(client, "summon husk " + (x + 3) + " " + (y + 12) + " " + (z + 6) + " " + floating);
					command(client, "summon husk " + (x - 6) + " " + (y + 40) + " " + (z - 2) + " " + floating);
					command(client, "summon item " + (x + 2) + " " + y + " " + (z + 5) + " {Item:{id:\"minecraft:diamond\",count:1},PickupDelay:32767,Age:-32768,NoGravity:1b,CustomName:\"emradar\",Tags:[\"emradar\"]}");
					MapRadar.showSelfForSnapshot(true);
					// A lineup of mobs in a ring around you, to see their faces on the radar.
					String[] lineup = {"pig", "sheep", "villager", "creeper", "spider", "zombie", "slime", "chicken", "skeleton", "wolf", "horse", "enderman"};
					for (int i = 0; i < lineup.length; i++) {
						double turn = Math.PI * 2.0D * i / lineup.length;
						int mx = x + (int) Math.round(Math.cos(turn) * 10.0D);
						int mz = z + (int) Math.round(Math.sin(turn) * 10.0D);
						command(client, "summon " + lineup[i] + " " + mx + " " + y + " " + mz + " {NoAI:1b,Silent:1b,PersistenceRequired:1b,NoGravity:1b,CustomName:\"emradar_faces\",Tags:[\"emradar\"]}");
					}
				}
				if (stepTicks == 40) {
					String npcRule = MapRadar.npcRuleForSnapshot();
					check(npcRule.isEmpty(), "server NPCs are told from players by their id, also while they're still in the tab list" + (npcRule.isEmpty() ? "" : " (" + npcRule + ")"));
					String overlap = MapRadar.nameOverlapForSnapshot();
					check(overlap.isEmpty(), "players' names that would overlap one nearer the middle are left out" + (overlap.isEmpty() ? "" : " (" + overlap + ")"));
					String faceless = MapRadar.facelessForSnapshot(client, "emradar_faces");
					check(faceless.isEmpty(), "every mob of the lineup shows its face on the radar (" + faceless + ")");
					// Hiding a group in the settings takes it off the radar.
					EMUtilsClient.config().setMapRadarShows(RadarGroup.HOSTILE, false);
					String withoutHostile = MapRadar.kindsForSnapshot(client, "emradar");
					EMUtilsClient.config().setMapRadarShows(RadarGroup.HOSTILE, true);
					check(!withoutHostile.contains("HOSTILE") && withoutHostile.contains("ANIMALS"), "hiding hostile mobs in the settings takes only them off the radar (" + withoutHostile + ")");
					String seen = MapRadar.kindsForSnapshot(client, "emradar");
					check(sortedKinds(seen).equals("ANIMALS, HOSTILE, HOSTILE, ITEMS, PLAYERS"), "the radar shows the mobs, the item and a player, but not the invisible mob or the one far above (" + seen + ")");
				}
				captureAfter(client, 45, "minimap, entity radar");
			}
			case 405 -> {
				if (stepTicks == 1) {
					WorldMapScreen.open(client, null);
				}
				if (stepTicks == 40 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					// In close, where the radar shows mobs and items too, around you.
					for (int i = 0; i < 40 && map.zoomForSnapshot() < 4.0F; i++) {
						map.scrollForSnapshot(1.0D);
					}
					map.centerForSnapshot(client.player.getX(), client.player.getZ());
				}
				if (stepTicks == 70) {
					grab(client, "world map, entity radar");
					if (MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
						map.onClose();
					}
				}
				if (stepTicks == 95) {
					MapRadar.showSelfForSnapshot(false);
					command(client, "kill @e[tag=emradar]");
					// With what they dropped.
					command(client, "kill @e[type=item,distance=..48]");
					next();
				}
			}
			// Saving the map as an image (#225): it's written, and the game reads it back as a picture with ground on it.
			case 406 -> {
				if (stepTicks == 1) {
					WorldMapScreen.open(client, null);
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					check(map.exportForSnapshot(), "saving the map as an image starts");
				}
				if (stepTicks == 34) {
					grab(client, "world map, saving the map as an image");
				}
				if (stepTicks > 34 && !MapExport.running()) {
					java.nio.file.Path saved = MapExport.lastSavedForSnapshot();
					String read = "nothing saved";
					if (saved != null) {
						try (java.io.InputStream in = java.nio.file.Files.newInputStream(saved); com.mojang.blaze3d.platform.NativeImage image = com.mojang.blaze3d.platform.NativeImage.read(in)) {
							int ground = 0;
							for (int py = 0; py < image.getHeight(); py += 7) {
								for (int px = 0; px < image.getWidth(); px += 7) {
									if ((image.getPixel(px, py) >>> 24) != 0) {
										ground++;
									}
								}
							}
							read = image.getWidth() + "x" + image.getHeight() + ", " + ground + " sampled pixels with ground";
							if (ground > 0) {
								read = "";
							}
						} catch (java.io.IOException | RuntimeException exception) {
							read = "it couldn't be read: " + exception;
						}
					}
					check(read.isEmpty(), "the map is saved as an image that reads back with ground on it (" + (saved == null ? "" : saved.getFileName() + ": ") + read + ")");
					if (MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
						map.onClose();
					}
					next();
				}
			}
			// Temporary waypoints (#226): one shows like the others, isn't written to disk, and goes once you get there.
			case 407 -> {
				int x = client.player.getBlockX();
				int z = client.player.getBlockZ();
				if (stepTicks == 1) {
					Waypoint temporary = EMUtilsClient.waypoint().addTemporary(client, null, x + 30, client.player.getBlockY(), z);
					temporaryMark = temporary;
					boolean shown = temporary != null && EMUtilsClient.waypoint().renderEntries(client).stream().anyMatch(entry -> entry.waypoint() == temporary);
					check(shown, "a temporary waypoint shows like the others");
					// Saving the others leaves it out of the file.
					Waypoint other = EMUtilsClient.waypoint().addCustom(client, null, "Kept", x - 30, client.player.getBlockY(), z, 0xFF55FF55, false, "");
					String file = "";
					try {
						file = java.nio.file.Files.readString(net.emutils.client.emutils.util.EMUtilsPaths.waypointFile());
					} catch (java.io.IOException exception) {
						file = "unreadable";
					}
					check(other != null && temporary != null && file.contains(other.id()) && !file.contains(temporary.id()), "a temporary waypoint isn't written to disk with the others");
					command(client, "tp @s " + (x + 30) + " ~ " + z);
				}
				if (stepTicks == 30) {
					Waypoint temporary = temporaryMark;
					boolean gone = EMUtilsClient.waypoint().renderEntries(client).stream().noneMatch(entry -> entry.waypoint() == temporary);
					check(gone, "a temporary waypoint goes once you get there");
					next();
				}
			}
			// A server's own teleport command (#227): Teleport is offered when you may use it, and moves you with it.
			case 408 -> {
				String server = WaypointManager.worldKey(client);
				if (stepTicks == 1) {
					teleportFrom = null;
					EMUtilsClient.config().setMapTeleportCommand(server, "execute as @s run tp @s {x} {y} {z}");
					// The teleport goes high up; falling back down mustn't end the run.
					command(client, "effect give @s slow_falling 60 0 true");
					WorldMapScreen.open(client, null);
				}
				if (stepTicks == 20 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.openMenuForSnapshot(map.width / 2 + 60, map.height / 2 - 120);
				}
				if (stepTicks == 28) {
					grab(client, "world map, right-click menu");
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					teleportFrom = new int[] {client.player.getBlockX(), client.player.getBlockZ(), client.player.getBlockY()};
					check(map.teleportForSnapshot(teleportFrom[0] + 40, 120, teleportFrom[1] - 25), "Teleport is offered with the server's own command");
				}
				int[] arrived = teleportFrom;
				boolean there = arrived != null && client.player.getBlockX() == arrived[0] + 40 && client.player.getBlockZ() == arrived[1] - 25;
				// Waits for the server to move you, which takes longer on a busy run.
				if (stepTicks > 40 && (there || stepTicks == 150)) {
					int[] from = teleportFrom;
					boolean moved = there;
					check(moved, "the server's own teleport command takes you there (" + client.player.getBlockX() + ", " + client.player.getBlockZ() + ")");
					EMUtilsClient.config().setMapTeleportCommand(server, null);
					if (from != null) {
						command(client, "tp @s " + from[0] + " " + from[2] + " " + from[1]);
					}
					EMUtilsClient.config().resetMinimapDefaults();
					EMUtilsClient.config().setMinimap(false);
					EMUtilsClient.config().setWorldMap(false);
					EMUtilsClient.waypoint().clearForCurrentWorld(client);
					next();
				}
			}
			// What the map costs (#228): logged for comparing, with a check that chunks stay small in memory.
			case 411 -> {
				if (stepTicks == 1) {
					EMUtilsClient.config().setMinimap(true);
					EMUtilsClient.config().setWorldMap(true);
					MinimapRenderer.frameMicrosForSnapshot();
				}
				if (stepTicks == 100) {
					MapManager.saveForSnapshot();
					String presence = MapManager.presenceForSnapshot(client);
					check(presence.isEmpty(), "which chunks a region has is read from its file without reading the region in" + (presence.isEmpty() ? "" : " (" + presence + ")"));
					int perChunk = MapManager.statsForSnapshot(client);
					check(perChunk > 0 && perChunk < 2_400, "the map's chunks stay small in memory (" + perChunk + " bytes each)");
					EMUtilsClient.config().resetMinimapDefaults();
					EMUtilsClient.config().setMinimap(false);
					EMUtilsClient.config().setWorldMap(false);
					next();
				}
			}
			// Every kind of mob's radar face (#224) in a grid, to see which come out well.
			case 409 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(new RadarFaceGallery());
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof RadarFaceGallery gallery) {
					check(gallery.count() > 40 && gallery.faceless() == 0, "every kind of mob has a face on the radar (" + gallery.count() + " kinds, " + gallery.faceless() + " without)");
				}
				if (stepTicks == 32) {
					grab(client, "entity radar, every mob's face");
				}
				if (stepTicks == 35) {
					client.gui.setScreen(null);
					next();
				}
			}
			// The Entity Radar settings (#224): a tab each for the groups shown, their icons, names, colors and display.
			case 410 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(new MapSettingsScreen(null, MapSettingsScreen.ENTITY_RADAR));
				}
				String[] tabs = {"entities", "icons", "names", "colors", "display"};
				for (int i = 0; i < tabs.length; i++) {
					int at = 20 + i * 20;
					if (stepTicks == at && MinecraftClientCompat.screen(client) instanceof MapSettingsScreen settings) {
						settings.selectSectionForSnapshot(i);
					}
					if (stepTicks == at + 12) {
						grab(client, "entity radar settings, " + tabs[i]);
					}
				}
				// Scrolled partway, the rows fade out at the top and bottom of the pane instead of being cut off.
				int scrolled = 20 + tabs.length * 20;
				if (stepTicks == scrolled && MinecraftClientCompat.screen(client) instanceof MapSettingsScreen settings) {
					settings.selectSectionForSnapshot(0);
				}
				if (stepTicks == scrolled + 4 && MinecraftClientCompat.screen(client) instanceof MapSettingsScreen settings) {
					settings.scrollToMiddleForSnapshot();
				}
				if (stepTicks == scrolled + 12) {
					grab(client, "entity radar settings, scrolled");
				}
				if (stepTicks == scrolled + 20) {
					client.gui.setScreen(null);
					next();
				}
			}
			// Unfair Features (#213): off, they all stop, keys say why, and their cards say so; on again, they're back.
			case 412 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				FreeCameraManager freeCamera = EMUtilsClient.tweaks().freeCamera();
				if (stepTicks == 1) {
					config.setMinimap(true);
					config.setMapRadar(true);
					config.setMapCaves(true);
					config.setTweakFastPlace(true);
					config.setTweakSafeWalk(true);
					config.setTweakFreeCamera(true);
				}
				if (stepTicks == 10) {
					check(freeCamera.isActive() && MapRadar.enabledForSnapshot() && MapManager.cavesAllowed(), "with Unfair Features on, Free Camera, the radar and cave view work");
					config.setUnfairFeatures(false);
				}
				if (stepTicks == 14) {
					check(!freeCamera.isActive() && !config.tweakFreeCamera(), "turning Unfair Features off ends Free Camera");
					check(!MapRadar.enabledForSnapshot() && !MapManager.cavesAllowed(), "with Unfair Features off, the radar and cave view are off");
					freeCamera.pressKeyForSnapshot();
				}
				if (stepTicks == 18) {
					check(!freeCamera.isActive() && !config.tweakFreeCamera(), "with Unfair Features off, the Free Camera key doesn't start it");
					check(config.tweakFastPlace() && config.tweakSafeWalk() && config.mapRadar(), "each feature keeps its own setting");
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.showGroupForSnapshot(HubFeature.Group.QOL);
				}
				if (stepTicks == 40) {
					grab(client, "unfair features off, qol cards");
					if (MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
						settings.showGroupForSnapshot(HubFeature.Group.MANAGEMENT);
					}
				}
				if (stepTicks == 55) {
					grab(client, "unfair features card");
					if (MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
						settings.openSheet("unfair_features");
					}
				}
				if (stepTicks == 75) {
					grab(client, "unfair features sheet");
					if (MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
						settings.scrollSheetToMiddleForSnapshot();
					}
				}
				// The rest of the list: every switch has a description (#248).
				if (stepTicks == 85) {
					grab(client, "unfair features sheet, middle");
					if (MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
						settings.scrollSheetToEndForSnapshot();
					}
				}
				if (stepTicks == 95) {
					grab(client, "unfair features sheet, end");
					client.gui.setScreen(null);
					config.setUnfairFeatures(true);
				}
				if (stepTicks == 100) {
					check(MapRadar.enabledForSnapshot() && MapManager.cavesAllowed() && !freeCamera.isActive(), "on again, the radar and cave view are back, and Free Camera stays off");
					config.setTweakFastPlace(false);
					config.setTweakSafeWalk(false);
					config.resetMinimapDefaults();
					config.setMinimap(false);
					next();
				}
			}
			// Moving over from Xaero's Minimap (#233): its waypoint files read for every world, imported once, and
			// custom waypoints no longer capped at 64 per world.
			case 413 -> {
				if (stepTicks == 1) {
					checkXaeroImport(client);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("waypoints");
				}
				if (stepTicks == 20 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(3);
				}
				if (stepTicks == 35) {
					grab(client, "waypoint settings with the xaero import");
					client.gui.setScreen(null);
					if (xaeroTestMade) {
						try {
							deleteTree(XaeroWaypointImport.folder(client));
							// The xaero folder too, unless something else is in it.
							java.io.File[] left = XaeroWaypointImport.folder(client).getParent().toFile().listFiles();
							if (left != null && left.length == 0) {
								java.nio.file.Files.deleteIfExists(XaeroWaypointImport.folder(client).getParent());
							}
						} catch (java.io.IOException exception) {
							EMUtilsClient.LOGGER.warn("EMUtils UI snapshot couldn't delete the test's Xaero files", exception);
						}
						xaeroTestMade = false;
					}
					next();
				}
			}
			// Loading Speed (#239): far regions whose overviews must be drawn again, as a pre-generated world's are,
			// redrawn at each speed, timed; Fastest must be quicker than Normal.
			case 414 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				int[] runs = {MapLoadSpeed.NORMAL.ordinal(), MapLoadSpeed.FAST.ordinal(), MapLoadSpeed.FASTEST.ordinal()};
				if (stepTicks == 1) {
					config.setMinimap(true);
					config.setWorldMap(true);
					loadBench = new long[runs.length];
					loadRun = 0;
					loadRunStart = -1;
				}
				if (stepTicks == 20) {
					// The benchmark copies a saved region, so there must be one.
					MapManager.saveForSnapshot();
				}
				if (stepTicks >= 40 && loadRun < runs.length) {
					MapLoadSpeed speed = MapLoadSpeed.values()[runs[loadRun]];
					int offset = 60 + loadRun * 20;
					int baseX = (client.player.getBlockX() >> 9) + offset;
					int baseZ = (client.player.getBlockZ() >> 9) + offset;
					if (loadRunStart < 0) {
						config.setMapLoadSpeed(speed);
						int copied = copyRegionsForSnapshot(baseX, baseZ, LOAD_BENCH_SIDE);
						check(copied == LOAD_BENCH_SIDE * LOAD_BENCH_SIDE, "the benchmark's far regions were written (" + copied + ")");
						MapManager.relistForSnapshot();
						WorldMapScreen.open(client, null);
						loadRunStart = stepTicks;
					} else if (stepTicks == loadRunStart + 10 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
						map.centerForSnapshot((baseX + LOAD_BENCH_SIDE / 2.0D) * 512.0D, (baseZ + LOAD_BENCH_SIDE / 2.0D) * 512.0D);
						map.scrollForSnapshot(-12.0D);
					} else if (stepTicks > loadRunStart + 20 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
						boolean done = MapManager.redrawsForSnapshot() == 0 && !map.loadingForSnapshot();
						if (done || stepTicks - loadRunStart > 1200) {
							loadBench[loadRun] = done ? stepTicks - loadRunStart - 20 : -1;
							EMUtilsClient.LOGGER.info("EMUtils map loading speed {}: {} far regions redrawn in {} ticks", speed, LOAD_BENCH_SIDE * LOAD_BENCH_SIDE, loadBench[loadRun]);
							grab(client, "world map far regions at " + speed.name().toLowerCase(java.util.Locale.ROOT));
							client.gui.setScreen(null);
							loadRun++;
							loadRunStart = -1;
						}
					}
				}
				if (loadRun >= runs.length) {
					// Copies of one region are read in whole on the map's one IO thread, which Normal and Fast share, so
					// those two come out close here; the kept big world (steps 900-903) tells them apart.
					check(loadBench[0] > 0 && loadBench[1] > 0 && loadBench[2] > 0 && loadBench[2] < loadBench[0],
						"Fastest draws far regions sooner than Normal (" + loadBench[0] + " ticks at Normal, " + loadBench[1] + " at Fast, " + loadBench[2] + " at Fastest)");
					config.setMapLoadSpeed(MapLoadSpeed.NORMAL);
					deleteBenchRegions();
					config.resetMinimapDefaults();
					config.setMinimap(false);
					config.setWorldMap(false);
					next();
				}
			}
			// Explorer maps (#241): the destination on the item, a tooltip line, the add sheet filled in from it, and
			// shown as a temporary waypoint while held, with the setting on.
			case 415 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				String map = "minecraft:filled_map[minecraft:map_decorations={\"+\":{type:\"minecraft:red_x\",x:120.0d,z:-340.0d,rotation:180.0f}}]";
				if (stepTicks == 1) {
					config.setWaypointEnabled(true);
					config.setWaypointExplorerMapPreview(false);
					ExplorerMaps.resetForSnapshot();
					EMUtilsClient.waypoint().dropTemporary();
					command(client, "item replace entity @s weapon.mainhand with " + map);
				}
				if (stepTicks == 15) {
					ExplorerMaps.Target target = ExplorerMaps.held(client.player);
					check(target != null && target.x() == 120 && target.z() == -340 && target.kind().equals("red_x") && target.name().equals("Treasure"),
						"an explorer map's destination is read from the item (" + target + ")");
					List<Component> lines = new ArrayList<>();
					ExplorerMaps.appendTooltip(client.player.getMainHandItem(), lines);
					check(lines.size() == 1 && lines.getFirst().getString().contains("120") && lines.getFirst().getString().contains("-340"),
						"an explorer map's tooltip says where it leads (" + lines + ")");
					check(ExplorerMaps.addFromHeld(client) && MinecraftClientCompat.screen(client) instanceof WaypointsScreen,
						"Add Waypoint while holding it opens the add sheet with its destination");
					Integer ground = ExplorerMaps.groundYForSnapshot(client, 120, -340);
					check(ground == null || ground > client.level.getMinY(), "the destination's height is the ground there or yours, never below the world (" + ground + ")");
				}
				if (stepTicks == 40) {
					grab(client, "explorer map waypoint");
					client.gui.setScreen(null);
					config.setWaypointExplorerMapPreview(true);
				}
				if (stepTicks == 45) {
					Waypoint shown = EMUtilsClient.waypoint().temporaryWaypoint();
					check(shown != null && shown.x() == 120 && shown.z() == -340 && shown.label().equals("Treasure") && shown.color() == 0xFFFF5555,
						"with Show Explorer Map Destinations on, holding it shows where it leads");
					command(client, "item replace entity @s weapon.mainhand with minecraft:air");
				}
				if (stepTicks == 55) {
					check(EMUtilsClient.waypoint().temporaryWaypoint() == null, "putting the map away takes that waypoint away");
					config.setWaypointExplorerMapPreview(false);
					next();
				}
			}
			// The map's settings in one screen (#243): the hub has one Map card for them, which search finds by any of
			// its areas, and the screen shows each area with its settings.
			case 416 -> {
				if (stepTicks == 1) {
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
				}
				if (stepTicks == 10 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					List<String> shown = settings.shownFeatureIdsForSnapshot();
					check(shown.contains("map") && !shown.contains("minimap") && !shown.contains("world_map") && !shown.contains("entity_radar") && shown.contains("waypoints"),
						"the hub has one Map card for the map's settings, and Waypoints keeps its own");
					settings.searchFor("radar");
				}
				if (stepTicks == 14 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					check(settings.shownFeatureIdsForSnapshot().contains("map"), "searching for the radar finds the Map card (" + settings.shownFeatureIdsForSnapshot() + ")");
					grab(client, "hub search finds the map card");
					settings.searchFor("caves");
					check(settings.shownFeatureIdsForSnapshot().contains("map"), "searching for one of its areas, caves, finds the Map card too (" + settings.shownFeatureIdsForSnapshot() + ")");
					settings.searchFor("");
					MapSettingsScreen map = new MapSettingsScreen(settings);
					client.gui.setScreen(map);
					check(map.areasForSnapshot().equals(List.of("minimap", "world_map", "entity_radar", "map_caves", "map_loading")),
						"the Map settings have the minimap, world map, radar, caves and loading (" + map.areasForSnapshot() + ")");
				}
				String[] areas = {MapSettingsScreen.WORLD_MAP, MapSettingsScreen.CAVES, MapSettingsScreen.LOADING};
				for (int i = 0; i < areas.length; i++) {
					int at = 30 + i * 20;
					if (stepTicks == at && MinecraftClientCompat.screen(client) instanceof MapSettingsScreen map) {
						map.selectAreaForSnapshot(areas[i]);
					}
					if (stepTicks == at + 12) {
						grab(client, "map settings, " + areas[i].replace('_', ' '));
					}
				}
				if (stepTicks == 30 + areas.length * 20) {
					client.gui.setScreen(null);
					next();
				}
			}
			// Unreadable data files (#250): kept as a .broken copy before anything replaces them, and reported in chat.
			case 417 -> {
				checkUnreadableWaypoints(client);
				next();
			}
			case 418 -> {
				checkForgedChatButtons(client);
				next();
			}
			// Auto Reconnect (#255): a kick right after joining keeps counting the tries, and a ban or an operator's
			// kick isn't retried on its own; the button still reconnects by hand.
			case 419 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				AutoReconnectManager manager = EMUtilsClient.autoReconnect();
				if (stepTicks == 1) {
					reconnectBefore = new int[] {config.autoReconnect() ? 1 : 0, config.autoReconnectUnlimitedTries() ? 1 : 0, config.autoReconnectMaxTries(), config.reconnectDelaySeconds()};
					config.setAutoReconnect(true);
					config.setAutoReconnectUnlimitedTries(false);
					config.setAutoReconnectMaxTries(3);
					config.setReconnectDelaySeconds(30);

					AutoReconnectManager tries = new AutoReconnectManager();
					tries.captureServer(new ServerData("EMUtils test", "emutils.invalid", ServerData.Type.OTHER));
					for (int i = 0; i < 3; i++) {
						tries.countAttemptForSnapshot();
						tries.captureCurrentServer(client);
						tries.onDisconnected();
					}
					check(tries.attemptsForSnapshot() == 3, "kicks right after joining keep counting toward Max Tries (" + tries.attemptsForSnapshot() + " of 3)");
					tries.joinedAtForSnapshot(System.currentTimeMillis() - 31_000L);
					tries.onDisconnected();
					check(tries.attemptsForSnapshot() == 0, "a session that stayed connected starts the tries over");

					check(AutoReconnectManager.noAutoReconnect(Component.translatable("multiplayer.disconnect.kicked")), "a kick by an operator isn't retried on its own");
					check(AutoReconnectManager.noAutoReconnect(Component.translatable("multiplayer.disconnect.banned.reason", "Griefing")), "a ban isn't retried on its own");
					check(AutoReconnectManager.noAutoReconnect(Component.translatable("multiplayer.disconnect.duplicate_login")), "a login elsewhere isn't retried on its own");
					check(!AutoReconnectManager.noAutoReconnect(Component.translatable("multiplayer.disconnect.idling")), "an idle kick is still retried");
					check(!AutoReconnectManager.noAutoReconnect(Component.literal("Server restarting")), "a server's own reason is still retried");

					manager.captureServer(new ServerData("EMUtils test", "emutils.invalid", ServerData.Type.OTHER));
					client.gui.setScreen(new DisconnectedScreen(new TitleScreen(), Component.literal("Connection Lost"), Component.translatable("multiplayer.disconnect.kicked")));
				}
				if (stepTicks == 20) {
					check(MinecraftClientCompat.screen(client) instanceof DisconnectedScreen && manager.buttonText().getString().equals("Reconnect"), "after a kick the button reconnects by hand, without a countdown: " + manager.buttonText().getString());
					grab(client, "disconnected after a kick, reconnect by hand");
					client.gui.setScreen(new DisconnectedScreen(new TitleScreen(), Component.literal("Connection Lost"), Component.translatable("multiplayer.disconnect.idling")));
				}
				if (stepTicks == 40) {
					check(MinecraftClientCompat.screen(client) instanceof DisconnectedScreen && manager.buttonText().getString().startsWith("Reconnect in"), "after an idle kick the button counts down: " + manager.buttonText().getString());
					grab(client, "disconnected after an idle kick, counting down");
					client.gui.setScreen(null);
					config.setAutoReconnect(reconnectBefore[0] == 1);
					config.setAutoReconnectUnlimitedTries(reconnectBefore[1] == 1);
					config.setAutoReconnectMaxTries(reconnectBefore[2]);
					config.setReconnectDelaySeconds(reconnectBefore[3]);
					next();
				}
			}
			// Capes (#256): a provider switched off while a player's capes are being looked up with it on doesn't
			// show; the lookup that started first is dropped and done again. The lookup is held just before it
			// shows what it found, and the setting changes right then.
			case 420 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				GameProfile profile = new GameProfile(UUID.fromString("cd19cb6e-c829-46b3-a6df-63bbe2c5a0dd"), "Lythogeor");
				if (stepTicks == 1) {
					capesBefore = new boolean[] {config.customCapes(), config.capeCosmetica()};
					capeSwitchedAt = -1;
					config.setCustomCapes(true);
					config.setCapeCosmetica(true);
					CustomCapeManager.clear();
					CustomCapeManager.holdLookupsForSnapshot();
					CustomCapeManager.onLoadTexture(profile);
				}
				if (capeSwitchedAt < 0 && CustomCapeManager.lookupHeldForSnapshot()) {
					config.setCapeCosmetica(false);
					CustomCapeManager.releaseLookupsForSnapshot();
					capeSwitchedAt = stepTicks;
				}
				String provider = capeSwitchedAt < 0 ? null : CustomCapeManager.settledProviderForSnapshot(profile);
				if (provider != null || stepTicks > 600) {
					check(capeSwitchedAt >= 0 && provider != null && !"Cosmetica".equals(provider), "Cosmetica switched off during a cape lookup doesn't show once settled (" + (capeSwitchedAt < 0 ? "the lookup never reached the hold" : provider) + ")");
					CustomCapeManager.releaseLookupsForSnapshot();
					config.setCustomCapes(capesBefore[0]);
					config.setCapeCosmetica(capesBefore[1]);
					next();
				}
			}
			// Pack downloads (#257): a stalled, a damaged and a good download from a local server; only the good one
			// leaves a file, the stalled one gives up, and leftovers from before are cleaned up.
			case 421 -> {
				if (stepTicks == 1) {
					packDownloadChecks = CompletableFuture.supplyAsync(UiSnapshotter::checkPackDownloads);
				}
				if (packDownloadChecks != null && packDownloadChecks.isDone()) {
					List<String> failures = packDownloadChecks.join();
					packDownloadChecks = null;
					for (String result : failures) {
						check(result.startsWith("ok: "), result.startsWith("ok: ") ? result.substring(4) : result);
					}
					next();
				} else if (stepTicks > 1200) {
					check(false, "the pack download checks finished within a minute");
					next();
				}
			}
			// Server map restrictions (#269): Xaero's and JourneyMap's codes, arriving as system messages, hide the
			// minimap and turn off the entity radar and cave view; Xaero's reset brings Xaero's back, not JourneyMap's.
			case 422 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					MapServerRules.reset();
					config.setUnfairFeatures(true);
					config.setMinimap(true);
					config.setMapRadar(true);
					check(MapServerRules.minimapAllowed() && MapServerRules.radarAllowed() && MapManager.cavesAllowed(), "with no codes the server allows the minimap, radar and cave view");
					serverMessage(client, "Welcome!");
					check(MapServerRules.minimapAllowed() && MapServerRules.radarAllowed() && MapManager.cavesAllowed(), "a message without codes changes nothing");
					serverMessage(client, "Welcome! §f§a§i§r§x§a§e§r§o");
					check(MapServerRules.minimapAllowed() && !MapServerRules.radarAllowed() && !MapManager.cavesAllowed() && MapManager.cavesOffByServer(), "Xaero's fair-play code turns off the radar and cave view, not the minimap");
				}
				if (stepTicks == 10) {
					grab(client, "server map restrictions, fair play: chat line, minimap without radar");
					serverMessage(client, "§r§e§s§e§t§x§a§e§r§o");
					check(MapServerRules.radarAllowed() && MapManager.cavesAllowed(), "Xaero's reset code allows them again");
					serverMessage(client, "§n§o§m§i§n§i§m§a§p");
					check(!MapServerRules.minimapAllowed() && MapServerRules.radarAllowed(), "Xaero's no-minimap code hides the minimap only");
				}
				if (stepTicks == 20) {
					grab(client, "server map restrictions, no minimap");
					serverMessage(client, "§r§e§s§e§t§x§a§e§r§o");
					serverMessage(client, "§3 §6 §3 §6 §3 §6 §e");
					check(MapServerRules.minimapAllowed() && !MapServerRules.radarAllowed() && MapManager.cavesAllowed(), "JourneyMap's radar code turns off the radar only");
					serverMessage(client, "§3 §6 §3 §6 §3 §6 §d");
					check(!MapManager.cavesAllowed(), "JourneyMap's cave code turns off cave view");
					serverMessage(client, "§r§e§s§e§t§x§a§e§r§o");
					check(!MapServerRules.radarAllowed() && !MapManager.cavesAllowed(), "Xaero's reset code leaves JourneyMap's codes in place");
					MapServerRules.reset();
					check(MapServerRules.radarAllowed() && MapManager.cavesAllowed(), "leaving the server clears every code");
					config.setMinimap(false);
					next();
				}
			}
			// A long world menu (#281): with many worlds the world chip's menu stays on screen and scrolls, opens
			// scrolled to the world shown, and the mouse wheel over it scrolls it instead of closing it.
			case 423 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 3);
					EMUtilsConfig config = EMUtilsClient.config();
					config.setMinimap(true);
					config.setWorldMap(true);
				}
				// Worlds can only be made once the map has taken the chunks around you for one.
				if (stepTicks == 2 && MapManager.worldIdForSnapshot() == null) {
					stepTicks = 1;
					if (++manyWorldsWait > 400) {
						check(false, "the map picked a world for the long world menu within 20 seconds");
						next();
					}
					return;
				}
				if (stepTicks == 3) {
					manyWorldsFirst = MapManager.worldIdForSnapshot();
					manyWorldsBefore = MapManager.worldCountForSnapshot();
					manyWorldsMade.clear();
					for (int i = 0; i < 30; i++) {
						MapManager.useWorldForSnapshot(null);
						manyWorldsMade.add(MapManager.worldIdForSnapshot());
					}
					check(MapManager.worldCountForSnapshot() == manyWorldsBefore + 30, "30 more worlds were made for the long world menu (" + MapManager.worldCountForSnapshot() + ")");
					WorldMapScreen.open(client, null);
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.openChipMenuForSnapshot(true);
				}
				if (stepTicks == 40 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					UiContextMenu menu = map.menuForSnapshot();
					if (menu == null) {
						check(false, "the world menu opened");
					} else {
						int[] bounds = menu.boundsForSnapshot();
						int screenHeight = client.getWindow().getGuiScaledHeight();
						check(bounds[1] >= 0 && bounds[1] + bounds[3] <= screenHeight,
							"the long world menu stays on screen (" + bounds[1] + " to " + (bounds[1] + bounds[3]) + " of " + screenHeight + ")");
						check(menu.maxScrollForSnapshot() > 0, "the long world menu scrolls (" + menu.maxScrollForSnapshot() + " px)");
						// The world shown is the newest, at the bottom of the worlds, so the menu opens scrolled down to it.
						check(menu.scrollOffsetForSnapshot() > 0, "the long world menu opens scrolled to the world shown (" + menu.scrollOffsetForSnapshot() + " px)");
					}
				}
				captureAfter(client, 45, "world map, long world menu opens at the world shown");
			}
			case 424 -> {
				// It opens at the bottom, at the world shown; the wheel goes up to the first world and back down.
				for (int[] at : new int[][] {{1, 1}, {25, -1}}) {
					if (stepTicks == at[0] && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map && map.menuForSnapshot() != null) {
						UiContextMenu menu = map.menuForSnapshot();
						int[] bounds = menu.boundsForSnapshot();
						for (int i = 0; i < 40; i++) {
							map.mouseScrolled(bounds[0] + bounds[2] / 2.0, bounds[1] + bounds[3] / 2.0, 0.0, at[1]);
						}
						check(map.menuForSnapshot() == menu, "the mouse wheel over the long world menu keeps it open");
					}
				}
				if (stepTicks == 20 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					UiContextMenu menu = map.menuForSnapshot();
					check(menu != null && menu.scrollOffsetForSnapshot() == 0,
						"the mouse wheel scrolls the long world menu up to its first world (" + (menu == null ? "closed" : menu.scrollOffsetForSnapshot() + " px") + ")");
					grab(client, "world map, long world menu scrolled to its first worlds");
				}
				if (stepTicks == 45 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					UiContextMenu menu = map.menuForSnapshot();
					check(menu != null && menu.scrollOffsetForSnapshot() == menu.maxScrollForSnapshot(),
						"the mouse wheel scrolls the long world menu back down to its end, with its actions (" + (menu == null ? "closed" : menu.scrollOffsetForSnapshot() + " of " + menu.maxScrollForSnapshot()) + ")");
				}
				captureAfter(client, 50, "world map, long world menu scrolled back to its actions");
			}
			case 425 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.onClose();
				}
				if (stepTicks == 25) {
					MapManager.useWorldForSnapshot(manyWorldsFirst == null ? null : MapManager.worldNameForSnapshot(manyWorldsFirst));
					for (String id : manyWorldsMade) {
						String name = MapManager.worldNameForSnapshot(id);
						if (name != null) {
							MapManager.deleteWorldForSnapshot(name);
						}
					}
					check(MapManager.worldCountForSnapshot() == manyWorldsBefore, "the long world menu's extra worlds are deleted again (" + MapManager.worldCountForSnapshot() + " left, " + manyWorldsBefore + " before)");
					next();
				}
			}
			// Many dimensions in the top panel (#281): it stops at the screen's edge, and its chips scroll sideways
			// with the wheel and a drag, and bring the dimension shown into view.
			case 426 -> {
				if (stepTicks == 1) {
					try {
						check(WorldMapScreen.makeDimensionsForSnapshot(25).size() == 25, "25 dimensions were made for the long top panel");
					} catch (java.io.IOException exception) {
						check(false, "25 dimensions were made for the long top panel (" + exception + ")");
					}
					WorldMapScreen.open(client, null);
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					int[] chips = map.chipsForSnapshot();
					int screenWidth = client.getWindow().getGuiScaledWidth();
					check(map.dimensionsForSnapshot().size() > 25, "the top panel has a chip per dimension (" + map.dimensionsForSnapshot().size() + ")");
					check(chips[4] <= screenWidth, "the long top panel stops at the screen's edge (" + chips[4] + " of " + screenWidth + ")");
					check(chips[1] > 0, "the long top panel's chips scroll (" + chips[1] + " px)");
					check(chips[0] == 0 && chips[5] >= chips[2], "the long top panel opens at your own dimension, first (scrolled " + chips[0] + ")");
				}
				captureAfter(client, 32, "world map, long top panel");
			}
			case 427 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.scrollChipsForSnapshot(-100.0D);
				}
				if (stepTicks == 25 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					int[] chips = map.chipsForSnapshot();
					check(chips[1] > 0 && chips[0] == chips[1], "the mouse wheel over the top panel scrolls its chips to the end (" + chips[0] + " of " + chips[1] + ")");
					grab(client, "world map, long top panel scrolled to its end");
					String before = map.dimensionForSnapshot();
					map.dragChipsForSnapshot(60.0D);
					int[] dragged = map.chipsForSnapshot();
					check(dragged[7] == chips[0] - 60, "dragging the top panel's chips scrolls them back (" + chips[0] + " to " + dragged[7] + ")");
					check(before.equals(map.dimensionForSnapshot()), "dragging the top panel's chips doesn't switch dimension (" + map.dimensionForSnapshot() + ")");
					List<String> dimensions = map.dimensionsForSnapshot();
					// Back at the start, then a switch to the last dimension brings its chip into view.
					map.scrollChipsForSnapshot(100.0D);
					map.switchDimensionForSnapshot(dimensions.getLast());
				}
				if (stepTicks == 50 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					int[] chips = map.chipsForSnapshot();
					check(chips[0] > 0 && chips[5] >= chips[2] && chips[5] + chips[6] <= chips[2] + chips[3],
						"switching to the last dimension scrolls its chip into view (" + chips[5] + "+" + chips[6] + " in " + chips[2] + "+" + chips[3] + ")");
				}
				captureAfter(client, 52, "world map, long top panel shows the dimension switched to");
			}
			case 428 -> {
				if (stepTicks == 1 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
					map.onClose();
				}
				if (stepTicks == 25) {
					try {
						check(WorldMapScreen.removeDimensionsForSnapshot() == 0, "the long top panel's extra dimensions are deleted again");
					} catch (java.io.IOException exception) {
						check(false, "the long top panel's extra dimensions are deleted again (" + exception + ")");
					}
					setGuiScale(client, 2);
					next();
				}
			}
			// No Spyglass Overlay: looking through a spyglass, with the scope drawn and without it.
			case 429 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					EMUtilsClient.config().setTweakNoSpyglassOverlay(false);
					command(client, "gamemode survival");
					command(client, "item replace entity @s weapon.mainhand with minecraft:spyglass");
				}
				if (stepTicks == 15) {
					client.options.keyUse.setDown(true);
				}
				if (stepTicks == 40) {
					check(client.player.isUsingItem() && client.player.getUseItem().is(net.minecraft.world.item.Items.SPYGLASS), "the spyglass is up for the No Spyglass Overlay snapshots");
					grab(client, "spyglass, with its overlay");
					EMUtilsClient.config().setTweakNoSpyglassOverlay(true);
				}
				if (stepTicks == 50) {
					grab(client, "spyglass, no spyglass overlay");
				}
				if (stepTicks == 55) {
					client.options.keyUse.setDown(false);
					EMUtilsClient.config().setTweakNoSpyglassOverlay(false);
					command(client, "item replace entity @s weapon.mainhand with minecraft:air");
					next();
				}
			}
			// Hover Transfer (#284): in one press, items dragged out of a chest and back in move every time, not only
			// the first time each slot is passed. The drag goes chest slot 0, a player slot, then chest slot 0 again.
			case 430 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					EMUtilsConfig config = EMUtilsClient.config();
					config.setInventoryToolsEnabled(true);
					config.setHoverTransferEnabled(true);
					command(client, "clear @s");
					sortChest = client.player.blockPosition().offset(2, 0, 0);
					String chest = sortChest.getX() + " " + sortChest.getY() + " " + sortChest.getZ();
					clearAbove(client, sortChest);
					command(client, "setblock " + chest + " minecraft:chest{Items:[{Slot:0b,id:\"minecraft:diamond\",count:5}]}");
				}
				if (stepTicks == 15) {
					client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(sortChest), Direction.UP, sortChest, false));
				}
				if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
					// Chest slot 0 to the player's inventory: a quick move puts the diamonds in the last hotbar slot first.
					hoverDrag(screen, screen.getMenu().getSlot(0), true);
				}
				if (stepTicks == 40 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
					net.minecraft.world.inventory.Slot moved = null;
					for (net.minecraft.world.inventory.Slot slot : screen.getMenu().slots) {
						if (slot.container == client.player.getInventory() && slot.getItem().is(Items.DIAMOND)) {
							moved = slot;
						}
					}
					check(moved != null && !screen.getMenu().getSlot(0).hasItem(), "hovering the chest's diamonds moves them to the inventory");
					if (moved != null) {
						hoverDrag(screen, moved, false);
					}
				}
				if (stepTicks == 50 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
					check(screen.getMenu().getSlot(0).getItem().is(Items.DIAMOND), "hovering them in the inventory, still holding the button, moves them back to the chest");
					hoverDrag(screen, screen.getMenu().getSlot(0), false);
				}
				if (stepTicks == 60 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
					check(!screen.getMenu().getSlot(0).hasItem(), "hovering the chest slot again in the same drag moves them out again (#284)");
					MouseButtonInfo left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1);
					ScreenMouse.release(screen, new MouseButtonEvent(0, 0, left));
				}
				if (stepTicks == 65) {
					client.player.closeContainer();
					command(client, "setblock " + sortChest.getX() + " " + sortChest.getY() + " " + sortChest.getZ() + " minecraft:air");
					command(client, "clear @s");
				}
				// The server closes an open chest that's removed, which would close the next step's screen.
				if (stepTicks == 75) {
					next();
				}
			}
			// Chat history (#287): a longer history, search in the chat screen, and chat kept when a world or server is
			// left. Leaving is the HUD's own disconnect cleanup, called without leaving the test world.
			case 431 -> {
				var chat = MinecraftClientCompat.chat(client);
				var access = (net.emutils.client.emutils.chat.ChatHudAccess) chat;
				EMUtilsConfig config = EMUtilsClient.config();
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					client.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.FULL);
					config.setChatFeaturesEnabled(true);
					config.setChatSearch(true);
					config.setKeepChatAcrossServers(true);
					config.setChatHistoryLength(200);
					chat.clearMessages(true);
					for (int i = 1; i <= 250; i++) {
						chat.addClientSystemMessage(Component.literal((i % 50 == 0 ? "Apple pie " : "History line ") + i));
					}
					check(access.emutils$searchMatches() == 200, "chat keeps the 200 messages Chat History is set to, not vanilla's 100 (" + access.emutils$searchMatches() + ")");
					config.setChatHistoryLength(1000);
					chat.addRecentChat("hello from before");
					client.gui.setScreen(new net.minecraft.client.gui.screens.ChatScreen("", false));
				}
				if (stepTicks == 5 && MinecraftClientCompat.screen(client) instanceof net.minecraft.client.gui.screens.ChatScreen screen) {
					// Keys and clicks that move focus between widgets leave it in the chat input (#296).
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_UP, SDL_KEYCODE_UP, 0));
					check(chatInputFocused(screen), "Up recalls a sent message and stays in the chat input");
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_DOWN, SDL_KEYCODE_DOWN, 0));
					screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_TAB, SDL_KEYCODE_TAB, 0));
					check(chatInputFocused(screen), "Tab stays in the chat input");
					for (double[] spot : new double[][] {{0.5, 0.5}, {0.02, 0.9}, {0.5, 0.99}, {0.7, 0.96}, {0.98, 0.5}}) {
						chatClick(screen, screen.width * spot[0], screen.height * spot[1]);
						check(chatInputFocused(screen), "clicking chat at " + spot[0] + ", " + spot[1] + " stays in the chat input");
					}
				}
				if (stepTicks == 8) {
					grab(client, "chat search button");
				}
				if (stepTicks == 10 && MinecraftClientCompat.screen(client) instanceof net.minecraft.client.gui.screens.ChatScreen screen) {
					ChatSearchBox search = chatSearchBox(client);
					check(search != null && !search.isOpen(), "the chat screen has a search button, closed");
					if (search != null) {
						chatClick(screen, search.getX() + 8, search.getY() + 8);
						check(search.isOpen() && screen.getFocused() == search && !chatInput(screen).isFocused(), "clicking the search button opens the search box and types in it");
						for (char letter : "apple".toCharArray()) {
							screen.charTyped(VersionedInput.characterEvent(letter));
						}
						check(search.text().equals("apple") && chatInput(screen).getValue().isEmpty(), "typing goes to the search box");
					}
				}
				if (stepTicks == 16) {
					check(access.emutils$searchMatches() == 4, "searching chat for 'apple' finds the 4 messages with it (" + access.emutils$searchMatches() + ")");
					grab(client, "chat search");
				}
				if (stepTicks == 20 && MinecraftClientCompat.screen(client) instanceof net.minecraft.client.gui.screens.ChatScreen screen) {
					ChatSearchBox search = chatSearchBox(client);
					if (search != null) {
						chatClick(screen, screen.width / 2.0, screen.height / 2.0);
						check(chatInputFocused(screen), "a click elsewhere goes from the search box back to the chat input");
						check(search.isOpen() && access.emutils$searchMatches() == 4, "and keeps the search");
						KeyEvent escape = VersionedInput.keyEvent(InputConstants.KEY_ESCAPE, 0, 0);
						chatClick(screen, search.getX() + 40, search.getY() + 8);
						screen.keyPressed(escape);
						check(!search.isOpen() && access.emutils$searchMatches() == 200, "Escape in the search box closes it and shows all of chat again");
						check(MinecraftClientCompat.screen(client) == screen && chatInputFocused(screen), "Escape in the search box doesn't close chat, and goes back to the chat input");
						search.open();
						check(screen.getFocused() == search, "opening the search again gives it the keyboard");
						chatClick(screen, search.getX() + search.getWidth() - 6, search.getY() + 8);
						check(!search.isOpen() && chatInputFocused(screen), "its X closes it and goes back to the chat input");
						search.open();
						chatClick(screen, screen.width / 2.0, screen.height / 2.0);
						check(!search.isOpen() && chatInputFocused(screen), "a click elsewhere folds an empty search box back up");
						screen.charTyped(VersionedInput.characterEvent('h'));
						check(chatInput(screen).getValue().equals("h"), "typing goes to the chat input again");
					}
				}
				if (stepTicks == 25) {
					client.gui.setScreen(null);
					VersionedScreens.hud(client).onDisconnected();
					check(access.emutils$searchMatches() == 200 && chat.getRecentChat().contains("hello from before"),
						"leaving a world keeps chat and the sent messages with Keep Chat Across Servers on");
					net.emutils.client.emutils.chat.ChatHistory.onJoin(client);
					check(access.emutils$searchMatches() == 201, "joining the next world marks it in chat");
				}
				if (stepTicks == 30) {
					grab(client, "chat kept across worlds");
					config.setKeepChatAcrossServers(false);
					VersionedScreens.hud(client).onDisconnected();
					check(!access.emutils$hasMessages(), "leaving a world clears chat with Keep Chat Across Servers off");
					config.resetChatDefaults();
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("chat");
				}
				if (stepTicks == 45) {
					grab(client, "chat features settings");
				}
				if (stepTicks == 50) {
					client.gui.setScreen(null);
					next();
				}
			}
			// Item Pickup Log (#288): items summoned on the player are picked up and listed, more of the same item adds
			// to its row and moves it back to the top.
			case 432 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					config.setItemPickupLog(true);
					net.emutils.client.emutils.hud.ItemPickupLogRenderer.clear();
					command(client, "clear @s");
					command(client, "summon item ~ ~ ~ {Item:{id:\"minecraft:cobblestone\",count:12},PickupDelay:0}");
				}
				if (stepTicks == 10) {
					command(client, "summon item ~ ~ ~ {Item:{id:\"minecraft:oak_log\",count:4},PickupDelay:0}");
					command(client, "summon item ~ ~ ~ {Item:{id:\"minecraft:diamond\",count:1},PickupDelay:0}");
				}
				if (stepTicks == 20) {
					command(client, "summon item ~ ~ ~ {Item:{id:\"minecraft:cobblestone\",count:5},PickupDelay:0}");
				}
				if (stepTicks == 35) {
					List<String> rows = net.emutils.client.emutils.hud.ItemPickupLogRenderer.rowsForSnapshot();
					check(rows.contains("4 oak_log") && rows.contains("1 diamond"), "the pickup log lists the oak logs and the diamond picked up (" + rows + ")");
					check(!rows.isEmpty() && rows.getFirst().equals("17 cobblestone"), "more cobblestone adds to its row and moves it back to the top (" + rows + ")");
					check(rows.size() == 3, "the pickup log has a row per item (" + rows.size() + ")");
					grab(client, "item pickup log");
				}
				if (stepTicks == 40) {
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("item_pickup_log");
				}
				if (stepTicks == 55) {
					grab(client, "item pickup log settings");
				}
				if (stepTicks == 60) {
					client.gui.setScreen(null);
					config.resetItemPickupLogDefaults();
					net.emutils.client.emutils.hud.ItemPickupLogRenderer.clear();
					command(client, "clear @s");
					next();
				}
			}
			// Block Outline (#289): a stone block in front of the player, outlined in its own color and thickness, then
			// filled.
			case 433 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				net.minecraft.core.BlockPos feet = client.player.blockPosition();
				net.minecraft.core.BlockPos block = blockOutlineTarget == null ? feet.offset(0, 0, 2) : blockOutlineTarget;
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					blockOutlineTarget = block;
					// Facing south at a stone block on a clear, flat spot, like Look At Info's snapshots.
					command(client, "tp @s " + (feet.getX() + 0.5) + " " + feet.getY() + " " + (feet.getZ() + 0.5) + " 0 30");
					command(client, "fill ~-2 ~ ~-2 ~2 ~4 ~5 minecraft:air");
					command(client, "fill ~-2 ~-1 ~-2 ~2 ~-1 ~5 minecraft:grass_block");
					command(client, "setblock " + block.getX() + " " + block.getY() + " " + block.getZ() + " minecraft:stone");
					command(client, "time set 6000");
				}
				if (stepTicks == 5) {
					client.player.setYRot(0.0F);
					client.player.setXRot(30.0F);
					// Half broken, so every shot shows whether the breaking cracks still show through the outline.
					client.level.destroyBlockProgress(BLOCK_OUTLINE_BREAKER, block, 6);
				}
				if (stepTicks == 15) {
					check(client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit && hit.getBlockPos().equals(block),
						"the player looks at the stone block for the Block Outline snapshots (" + client.hitResult + ")");
					grab(client, "block outline, vanilla");
					blockOutlineDrawn = net.emutils.client.emutils.render.BlockOutlineRenderer.drawnForSnapshot();
					config.setBlockOutline(true);
					config.setBlockOutlineColor(0x55FFFF);
					config.setBlockOutlineOpacity(100);
					config.setBlockOutlineThickness(6);
				}
				if (stepTicks == 25) {
					check(net.emutils.client.emutils.render.BlockOutlineRenderer.drawnForSnapshot() > blockOutlineDrawn, "Block Outline draws the outline around the block looked at");
					grab(client, "block outline, custom color and thickness");
					config.setBlockOutlineFill(true);
					config.setBlockOutlineFillColor(0x55FFFF);
					config.setBlockOutlineFillOpacity(30);
				}
				if (stepTicks == 35) {
					grab(client, "block outline, filled");
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("block_outline");
				}
				if (stepTicks == 50) {
					grab(client, "block outline settings");
				}
				if (stepTicks == 55) {
					client.gui.setScreen(null);
					config.resetBlockOutlineDefaults();
					client.level.destroyBlockProgress(BLOCK_OUTLINE_BREAKER, block, -1);
					command(client, "setblock " + block.getX() + " " + block.getY() + " " + block.getZ() + " minecraft:air");
					blockOutlineTarget = null;
					next();
				}
			}
			// What EMUtils adds to container slots (#297), which are widgets since 26.4: the shulker box preview and food
			// values in their tooltips, and a locked slot's icon and refused clicks.
			case 434 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					config.setTweakShulkerTooltipPreview(true);
					config.setFoodHud(true);
					config.setFoodHudTooltips(true);
					config.setFoodHudTooltipAlways(true);
					command(client, "clear @s");
					command(client, "item replace entity @s inventory.0 with minecraft:shulker_box[minecraft:container=[{slot:0,item:{id:\"minecraft:diamond\",count:3}},{slot:13,item:{id:\"minecraft:bread\",count:9}}]]");
					command(client, "item replace entity @s inventory.1 with minecraft:cooked_beef 5");
					command(client, "item replace entity @s inventory.2 with minecraft:emerald 7");
				}
				if (stepTicks == 10) {
					client.gui.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(client.player));
				}
				if (stepTicks >= 12 && stepTicks < 45 && MinecraftClientCompat.screen(client) instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen screen) {
					HandledScreenAccessor access = (HandledScreenAccessor) screen;
					double guiScale = client.getWindow().getGuiScale();
					int column = stepTicks < 25 ? 0 : stepTicks < 35 ? 1 : 2;
					net.emutils.client.mixin.MouseAccess mouse = (net.emutils.client.mixin.MouseAccess) client.mouseHandler;
					client.setLastInputType(net.minecraft.client.InputType.MOUSE);
					mouse.emutils$setX((access.emutils$getLeftPos() + 8 + 9 + column * 18) * guiScale);
					mouse.emutils$setY((access.emutils$getTopPos() + 84 + 9) * guiScale);
					Slot hovered = VersionedScreens.hoveredSlot(screen);
					if (stepTicks == 24) {
						check(hovered != null && hovered.getItem().is(Items.SHULKER_BOX), "the slot under the mouse is the shulker box's");
						grab(client, "slot tooltip shulker preview");
					}
					if (stepTicks == 34) {
						grab(client, "slot tooltip food values");
						// The emeralds' slot: the third of the main inventory.
						EMUtilsClient.inventoryTools().toggleLockForSnapshot(11);
					}
					if (stepTicks == 40) {
						grab(client, "slot locked");
						MouseButtonEvent click = new MouseButtonEvent(access.emutils$getLeftPos() + 53, access.emutils$getTopPos() + 93, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
						ScreenMouse.click(screen, click);
						ScreenMouse.release(screen, click);
						check(screen.getMenu().getCarried().isEmpty() && client.player.getInventory().getItem(11).is(Items.EMERALD), "a locked slot can't be picked up from");
						EMUtilsClient.inventoryTools().toggleLockForSnapshot(11);
						ScreenMouse.click(screen, click);
						check(screen.getMenu().getCarried().is(Items.EMERALD), "an unlocked one can");
						ScreenMouse.release(screen, click);
						ScreenMouse.click(screen, click);
						ScreenMouse.release(screen, click);
					}
				}
				if (stepTicks == 50) {
					client.gui.setScreen(null);
					config.resetFoodHudDefaults();
					command(client, "clear @s");
					next();
				}
			}
			// The shulker box preview in each box's color (#305): one row per nine boxes, then one with a long name and lore,
			// one with the item IDs of F3+H, one with a search running, and two in the plain chest look.
			case 435 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				String[] boxes = {"black", "gray", "light_gray", "white", "blue", "cyan", "light_blue", "lime", "yellow", "orange", "brown", "red", "purple", "magenta", "pink", "green", "", "long", "advanced", "search", "plain", "plain long"};
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					config.setTweakShulkerTooltipPreview(true);
					config.setInventorySearch(true);
					config.setInventorySearchShulkers(true);
					command(client, "clear @s");
					String contents = "minecraft:container=[{slot:1,item:{id:\"minecraft:copper_ingot\",count:17}},{slot:11,item:{id:\"minecraft:emerald\",count:12}},{slot:14,item:{id:\"minecraft:gold_ingot\",count:24}},{slot:16,item:{id:\"minecraft:diamond_pickaxe\",count:1,components:{\"minecraft:damage\":400}}},{slot:26,item:{id:\"minecraft:netherite_scrap\",count:15}}]";
					for (int i = 0; i < boxes.length; i++) {
						boolean dyed = i < 16;
						String id = dyed ? boxes[i] + "_shulker_box" : i == 17 || i == 21 ? "yellow_shulker_box" : "shulker_box";
						String extra = i == 17 || i == 21 ? ",minecraft:custom_name=\"Spare building blocks for the storage hall\",minecraft:lore=[\"Lore under the panel\",\"A second line of lore\"]" : "";
						command(client, "item replace entity @s inventory." + i + " with minecraft:" + id + "[" + contents + extra + "]");
					}
				}
				if (stepTicks == 10) {
					client.gui.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(client.player));
				}
				int box = (stepTicks - 12) / 8;
				if (stepTicks >= 12 && box < boxes.length && MinecraftClientCompat.screen(client) instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen screen) {
					HandledScreenAccessor access = (HandledScreenAccessor) screen;
					double guiScale = client.getWindow().getGuiScale();
					client.options.advancedItemTooltips = boxes[box].equals("advanced");
					if (stepTicks % 8 == 4) {
						config.setShulkerPreviewColored(!boxes[box].startsWith("plain"));
					}
					InventorySearch.setQueryForSnapshot(boxes[box].equals("search") ? "emerald" : "");
					net.emutils.client.mixin.MouseAccess mouse = (net.emutils.client.mixin.MouseAccess) client.mouseHandler;
					client.setLastInputType(net.minecraft.client.InputType.MOUSE);
					mouse.emutils$setX((access.emutils$getLeftPos() + 8 + 9 + box % 9 * 18) * guiScale);
					mouse.emutils$setY((access.emutils$getTopPos() + 84 + 9 + box / 9 * 18) * guiScale);
					if ((stepTicks - 12) % 8 == 7) {
						Slot hovered = VersionedScreens.hoveredSlot(screen);
						check(hovered != null && hovered.getItem().has(net.minecraft.core.component.DataComponents.CONTAINER), "the mouse is over shulker box " + box);
						grab(client, "shulker panel " + (boxes[box].isEmpty() ? "undyed" : boxes[box].replace('_', ' ')));
					}
				}
				if (stepTicks == 12 + boxes.length * 8) {
					config.resetShulkerPreviewDefaults();
					client.options.advancedItemTooltips = false;
					InventorySearch.setQueryForSnapshot("");
					client.gui.setScreen(null);
					command(client, "clear @s");
					next();
				}
			}
			// The sort and quick stack buttons (#307) in the title rows of every storage screen, at rest and lit up, with a
			// title that is too long; then a right click, which switches what the button sorts by.
			case 436 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				String[] blocks = {"chest", "chest", "shulker_box", "hopper", "dispenser", "chest[facing=west,type=left]"};
				String[] looks = {"chest", "chest with a long name", "shulker box", "hopper", "dispenser", "double chest"};
				BlockPos block = client.player.blockPosition().offset(2, 0, 0);
				String at = block.getX() + " " + block.getY() + " " + block.getZ();
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 3);
					InventorySearch.setQueryForSnapshot("");
					config.setInventoryToolsEnabled(true);
					config.setSortButtonsEnabled(true);
					config.setQuickStackEnabled(true);
					config.setSortMode(InventorySortMode.NAME);
					clearAbove(client, block);
					clearAbove(client, block.south());
					command(client, "clear @s");
					command(client, "give @s minecraft:stone 20");
				}
				int look = (stepTicks - 5) / 30;
				int t = (stepTicks - 5) % 30;
				if (stepTicks >= 5 && look < blocks.length) {
					if (t == 0) {
						client.gui.setScreen(null);
						command(client, "setblock " + at + " minecraft:air");
						String name = look == 1 ? ",CustomName:\"Spare building blocks for the storage hall\"" : "";
						command(client, "setblock " + at + " minecraft:" + blocks[look] + "{Items:[{Slot:0b,id:\"minecraft:stone\",count:8},{Slot:1b,id:\"minecraft:apple\",count:3}]" + name + "}");
						if (look == 5) {
							command(client, "setblock " + block.getX() + " " + block.getY() + " " + (block.getZ() - 1) + " minecraft:chest[facing=west,type=right]");
							command(client, "setblock " + block.getX() + " " + block.getY() + " " + (block.getZ() + 1) + " minecraft:chest[facing=west,type=right]");
						}
					}
					if (t == 10) {
						client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(block), Direction.UP, block, false));
					}
					if (t >= 14 && MinecraftClientCompat.screen(client) instanceof AbstractContainerScreen<?> screen) {
						int[] button = EMUtilsClient.inventoryTools().containerSortButtonForSnapshot(client, screen);
						boolean sortable = look != 3 && look != 4;
						if (t == 14) {
							check((button != null) == sortable, "the " + looks[look] + " has " + (sortable ? "a" : "no") + " sort button");
						}
						pointAt(client, screen, t < 22 || button == null ? new int[] {-20, -20} : button);
						if (t == 20) {
							grab(client, "container buttons, " + looks[look]);
						}
						if (t == 27 && look == 0) {
							grab(client, "container buttons, sort button lit up");
							clickPanel(screen, button, InputConstants.MOUSE_BUTTON_RIGHT);
							check(config.sortMode() == InventorySortMode.CATEGORY, "a right click on the sort button switches to sorting by category");
							check(screen.getMenu().getSlot(0).getItem().is(Items.STONE), "and doesn't sort yet");
							config.setSortMode(InventorySortMode.NAME);
						}
					}
				}
				if (stepTicks == 5 + blocks.length * 30) {
					client.gui.setScreen(null);
					for (int z = -1; z <= 1; z++) {
						command(client, "setblock " + block.getX() + " " + block.getY() + " " + (block.getZ() + z) + " minecraft:air");
					}
					next();
				}
			}
			// Server menus (#307) don't get the buttons: the server opens chests that hand their items out or put them back.
			case 437 -> {
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					ServerMenus.judgeSingleplayerForSnapshot(true);
					command(client, "clear @s");
				}
				// A menu with nameless glass panes, as most are.
				if (stepTicks == 5) {
					openFromServer(client, Component.literal("SkyBlock Menu"), true, true);
				}
				if (stepTicks == 15) {
					check(hasSortButton(client, false), "a menu with filler panes has no sort button");
					grab(client, "container buttons, none in a menu");
				}
				// One without them, which only shows by putting its item back.
				if (stepTicks == 20) {
					openFromServer(client, Component.literal("Rewards"), false, true);
				}
				if (stepTicks == 30) {
					check(hasSortButton(client, false), "a screen that no block opened has no sort button at first");
					clickFirstSlot(client);
				}
				if (stepTicks == 70) {
					check(hasSortButton(client, false), "nor after the server put back the item you clicked");
					check(client.player.containerMenu.getSlot(0).hasItem() && client.player.containerMenu.getCarried().isEmpty(), "the server did put it back");
				}
				// Storage that a command opens: the buttons come once an item could be taken.
				if (stepTicks == 75) {
					openFromServer(client, Component.literal("Vault 1"), false, false);
				}
				if (stepTicks == 85) {
					check(hasSortButton(client, false), "a vault has no sort button until you have moved something");
					clickFirstSlot(client);
				}
				if (stepTicks == 125) {
					check(hasSortButton(client, true), "and gets it once the server let you take an item");
					grab(client, "container buttons, in a vault");
				}
				if (stepTicks == 130) {
					openFromServer(client, Component.literal("Vault 2"), false, false);
				}
				if (stepTicks == 140) {
					check(hasSortButton(client, true), "the next vault has it right away");
				}
				// A chest in a claim you may look at but not take from.
				if (stepTicks == 145) {
					openFromServer(client, Component.translatable("container.chest"), false, true);
				}
				if (stepTicks == 155) {
					check(hasSortButton(client, true), "a screen with vanilla's chest title has a sort button");
					clickFirstSlot(client);
				}
				if (stepTicks == 195) {
					check(hasSortButton(client, false), "until the server puts an item back");
				}
				if (stepTicks == 200) {
					openFromServer(client, Component.translatable("container.chest"), false, false);
				}
				if (stepTicks == 210) {
					check(hasSortButton(client, true), "the next chest has it again");
					client.gui.setScreen(null);
					ServerMenus.judgeSingleplayerForSnapshot(false);
					command(client, "clear @s");
					next();
				}
			}
			// The settings of the shulker box panel (#305) and of the container buttons (#307).
			case 438 -> {
				if (stepTicks == 1) {
					setGuiScale(client, 2);
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("shulker_preview");
				}
				if (stepTicks == 30) {
					grab(client, "shulker preview sheet");
					client.gui.setScreen(null);
				}
				if (stepTicks == 35) {
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("inventory");
				}
				if (stepTicks == 50 && MinecraftClientCompat.screen(client) instanceof SettingsScreen settings) {
					settings.selectSheetSectionForSnapshot(1);
				}
				captureAfter(client, 70, "inventory tools sheet, moving tab");
				if (step != 438) {
					client.gui.setScreen(null);
				}
			}
			// Every look of a locked slot (#309): with a box, food, a stack, a worn tool and nothing in it, an empty armor
			// slot and a hotbar slot, next to a bound pair, which keeps its outline. The mouse is on the locked emeralds.
			case 439 -> {
				EMUtilsConfig config = EMUtilsClient.config();
				int[] locked = {9, 10, 11, 12, 13, 39, 0};
				if (stepTicks == 1) {
					client.gui.setScreen(null);
					setGuiScale(client, 2);
					command(client, "clear @s");
					command(client, "item replace entity @s inventory.0 with minecraft:shulker_box");
					command(client, "item replace entity @s inventory.1 with minecraft:cooked_beef 5");
					command(client, "item replace entity @s inventory.2 with minecraft:emerald 7");
					command(client, "item replace entity @s inventory.3 with minecraft:diamond_pickaxe[minecraft:damage=900]");
					command(client, "item replace entity @s inventory.9 with minecraft:stone 64");
					command(client, "item replace entity @s hotbar.0 with minecraft:oak_log 32");
					command(client, "item replace entity @s hotbar.1 with minecraft:torch 16");
					for (int index : locked) {
						EMUtilsClient.inventoryTools().toggleLockForSnapshot(index);
					}
					EMUtilsClient.inventoryTools().toggleBindingForSnapshot(18, 1);
				}
				if (stepTicks == 10) {
					client.gui.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(client.player));
				}
				if (stepTicks >= 12 && stepTicks < 60 && MinecraftClientCompat.screen(client) instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen screen) {
					HandledScreenAccessor access = (HandledScreenAccessor) screen;
					double guiScale = client.getWindow().getGuiScale();
					net.emutils.client.mixin.MouseAccess mouse = (net.emutils.client.mixin.MouseAccess) client.mouseHandler;
					client.setLastInputType(net.minecraft.client.InputType.MOUSE);
					mouse.emutils$setX((access.emutils$getLeftPos() + 53) * guiScale);
					mouse.emutils$setY((access.emutils$getTopPos() + 93) * guiScale);
				}
				SlotLockStyle[] styles = SlotLockStyle.values();
				for (int i = 0; i < styles.length; i++) {
					if (stepTicks == 12 + i * 10) {
						config.setSlotLockStyle(styles[i]);
					}
					if (stepTicks == 20 + i * 10) {
						grab(client, "locked slots " + styles[i].name().toLowerCase(java.util.Locale.ROOT).replace('_', ' '));
					}
				}
				if (stepTicks == 60) {
					config.setSlotLockStyle(SlotLockStyle.TINT);
					for (int index : locked) {
						EMUtilsClient.inventoryTools().toggleLockForSnapshot(index);
					}
					EMUtilsClient.inventoryTools().toggleBindingForSnapshot(18, 1);
					client.gui.setScreen(null);
					command(client, "clear @s");
					SettingsScreen settings = new SettingsScreen(null);
					client.gui.setScreen(settings);
					settings.openSheet("inventory");
				}
				captureAfter(client, 90, "inventory tools sheet, slots tab");
				if (step != 439) {
					client.gui.setScreen(null);
				}
			}
			// The big map tests (#239), in the kept world (-PemutilsTestWorld): generated once with Chunky, a
			// 2048-block radius around 0, 0, then the map measured opening it from nothing, at Fastest, Normal and
			// Fast. Normal runs never get here: their steps end before.
			case 900 -> generateBigWorld(client);
			case 901 -> measureBigWorld(client, MapLoadSpeed.FASTEST);
			case 902 -> measureBigWorld(client, MapLoadSpeed.NORMAL);
			case 903 -> measureBigWorld(client, MapLoadSpeed.FAST);
			default -> finish(client);
		}
	}

	/**
	 * Where the test's Xaero files go: Xaero's own folder when the test client has none, so the settings show the
	 * import ready to use, else a folder of the test's own.
	 */
	private static java.nio.file.Path xaeroTestRoot(Minecraft client) {
		java.nio.file.Path own = XaeroWaypointImport.folder(client);
		return !java.nio.file.Files.exists(own) || xaeroTestMade ? own : client.gameDirectory.toPath().resolve("emutils-test").resolve("xaero-minimap");
	}

	private static boolean xaeroTestMade;
	private static net.minecraft.core.BlockPos blockOutlineTarget;
	private static int blockOutlineDrawn;
	/** The made-up entity id the Block Outline snapshots break the stone block as. */
	private static final int BLOCK_OUTLINE_BREAKER = -4330;

	private static void deleteTree(java.nio.file.Path root) throws java.io.IOException {
		if (java.nio.file.Files.isDirectory(root)) {
			try (java.util.stream.Stream<java.nio.file.Path> walk = java.nio.file.Files.walk(root)) {
				walk.sorted(java.util.Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
			}
		}
	}

	private static void checkXaeroImport(Minecraft client) {
		java.nio.file.Path root = xaeroTestRoot(client);
		xaeroTestMade = root.equals(XaeroWaypointImport.folder(client));
		WaypointManager manager = EMUtilsClient.waypoint();
		try {
			if (!xaeroTestMade) {
				deleteTree(root);
			}
			String header = "#\n#waypoint:name:initials:x:y:z:color:disabled:type:set:rotate_on_tp:tp_yaw:visibility_type:destination\n#\nsets:gui.xaero_default:Farms\n";
			writeTest(root.resolve("XaeroTestWorld").resolve("dim%0").resolve("waypoints.txt"), header
				+ "waypoint:Base§§1:B:100:70:-200:12:true:0:Farms:false:0:0:false\n"
				+ "waypoint:gui.xaero_deathpoint:D:5:60:5:0:false:1:gui.xaero_default:false:0:0:false\n"
				+ "waypoint:Sky:S:7:~:8:3:false:0:gui.xaero_default:false:0:0:false\n"
				+ "waypoint:Going:G:9:64:9:3:false:0:gui.xaero_default:false:0:0:true\n");
			writeTest(root.resolve("Multiplayer_play.example.net_25566").resolve("dim%-1").resolve("mw$default_1.txt"), header
				+ "waypoint:Portal:P:10:40:10:4:false:0:gui.xaero_default:false:0:0:false\n");
			writeTest(root.resolve("Multiplayer_play.example.net_25566").resolve("dim%minecraft$the_end").resolve("waypoints.txt"), header
				+ "waypoint:City:C:500:80:500:13:false:0:gui.xaero_default:false:0:0:false\n");
			writeTest(root.resolve("backup").resolve("dim%0").resolve("waypoints.txt"), header
				+ "waypoint:Old:O:1:1:1:0:false:0:gui.xaero_default:false:0:0:false\n");
		} catch (java.io.IOException exception) {
			check(false, "the test's Xaero files could be written (" + exception + ")");
			return;
		}
		List<Waypoint> read = XaeroWaypointImport.read(client, root);
		check(read.size() == 5, "Xaero's waypoint files are read for every world and dimension, without its backups or temporary destination (" + read.size() + " read)");
		Waypoint base = read.stream().filter(waypoint -> waypoint.label().equals("Base:1")).findFirst().orElse(null);
		check(base != null && base.color() == 0xFFFF5555 && base.hidden() && base.set().equals("Farms")
			&& base.serverAddress().equals("singleplayer:XaeroTestWorld") && base.dimension().equals("minecraft:overworld") && base.y() == 70,
			"a Xaero waypoint keeps its name, color, hidden state, set, world and dimension");
		check(read.stream().anyMatch(waypoint -> waypoint.isDeath() && waypoint.label().equals("Death") && waypoint.nearPromptShown()), "Xaero's death waypoint comes over as a kept death waypoint");
		check(read.stream().anyMatch(waypoint -> waypoint.label().equals("Portal") && waypoint.serverAddress().equals("multiplayer:play.example.net:25566") && waypoint.dimension().equals("minecraft:the_nether")),
			"a server's waypoint goes to that server, port and all, in its dimension");
		check(read.stream().anyMatch(waypoint -> waypoint.label().equals("City") && waypoint.dimension().equals("minecraft:the_end")), "a dimension folder named by its id is read");
		java.util.function.Predicate<Waypoint> test = waypoint -> waypoint.serverAddress() != null
			&& (waypoint.serverAddress().equals("singleplayer:XaeroTestWorld") || waypoint.serverAddress().equals("multiplayer:play.example.net:25566"));
		manager.removeForSnapshot(test);
		int first = manager.importWaypoints(read);
		int again = manager.importWaypoints(XaeroWaypointImport.read(client, root));
		check(first == 5 && again == 0, "importing adds them once; importing again adds nothing (" + first + ", then " + again + ")");
		manager.removeForSnapshot(test);
		// More than 64 of your own in one world and dimension all stay.
		String worldKey = WaypointManager.worldKey(client);
		String dimension = WaypointManager.dimensionId(client.level);
		List<Waypoint> many = new ArrayList<>();
		for (int i = 0; i < 70; i++) {
			Waypoint waypoint = new Waypoint(3000 + i, 70, 3000, dimension, worldKey, System.currentTimeMillis() - 100_000L + i, "Limit " + i, 0xFFFFFFFF, WaypointType.CUSTOM);
			waypoint.setSet("emutils-limit-test");
			many.add(waypoint);
		}
		manager.importWaypoints(many);
		manager.addCustom(client, "Limit new", 3100, 70, 3000, 0xFFFFFFFF, false, "emutils-limit-test");
		long kept = manager.countForSnapshot(waypoint -> waypoint.set().equals("emutils-limit-test"));
		check(kept == 71, "more than 64 of your own waypoints in one world all stay (" + kept + " kept)");
		manager.removeForSnapshot(waypoint -> waypoint.set().equals("emutils-limit-test"));
	}

	private static void writeTest(java.nio.file.Path file, String text) throws java.io.IOException {
		java.nio.file.Files.createDirectories(file.getParent());
		java.nio.file.Files.writeString(file, text);
	}

	private static final String BIG_WORLD_DONE = "emutils-chunky-done.txt";
	private static final int BIG_WORLD_RADIUS = 2048;
	/** How long a measurement may take before it counts as too slow, in seconds. */
	private static final double BIG_WORLD_MAX_SECONDS = 900.0D;
	private static long bigWorldStart;
	private static double bigWorldImported = -1.0D;

	private static @Nullable Object chunkyApi() {
		try {
			Object chunky = Class.forName("org.popcraft.chunky.ChunkyProvider").getMethod("get").invoke(null);
			return chunky == null ? null : chunky.getClass().getMethod("getApi").invoke(chunky);
		} catch (ReflectiveOperationException | LinkageError exception) {
			return null;
		}
	}

	private static Object callChunky(Object api, String method, Object... arguments) throws ReflectiveOperationException {
		for (java.lang.reflect.Method candidate : api.getClass().getMethods()) {
			if (candidate.getName().equals(method) && candidate.getParameterCount() == arguments.length) {
				return candidate.invoke(api, arguments);
			}
		}
		throw new NoSuchMethodException(method);
	}

	/** Generates the kept world once, with Chunky, and marks it done so later runs go straight to measuring. */
	private static void generateBigWorld(Minecraft client) {
		IntegratedServer server = client.getSingleplayerServer();
		java.nio.file.Path save = server == null ? null : server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
		if (stepTicks == 1) {
			if (SmokeLaunchVerifier.keptWorld() == null || save == null) {
				check(false, "the big map tests run in the kept world: launch with -PemutilsTestWorld=\"EMUtils Map Bench\"");
				finish(client);
				return;
			}
			// The map stays off while the world generates, so it doesn't slow that down.
			EMUtilsClient.config().setMinimap(false);
			EMUtilsClient.config().setWorldMap(false);
			if (java.nio.file.Files.exists(save.resolve(BIG_WORLD_DONE))) {
				EMUtilsClient.LOGGER.info("EMUtils big map world was generated before");
				next();
			}
			return;
		}
		Object api = chunkyApi();
		if (api == null) {
			check(false, "Chunky is installed in the test client, to generate the big map world");
			finish(client);
			return;
		}
		try {
			if (stepTicks == 40) {
				boolean started = (Boolean) callChunky(api, "startTask", "minecraft:overworld", "square", 0.0D, 0.0D, (double) BIG_WORLD_RADIUS, (double) BIG_WORLD_RADIUS, "region");
				if (!started) {
					callChunky(api, "continueTask", "minecraft:overworld");
				}
				EMUtilsClient.LOGGER.info("EMUtils big map world: Chunky started generating a {}-block radius", BIG_WORLD_RADIUS);
			}
			if (stepTicks > 100 && stepTicks % 200 == 0) {
				boolean running = (Boolean) callChunky(api, "isRunning", "minecraft:overworld");
				long regions;
				java.nio.file.Path regionFolder = net.minecraft.world.level.dimension.DimensionType.getStorageFolder(net.minecraft.world.level.Level.OVERWORLD, save).resolve("region");
				if (java.nio.file.Files.isDirectory(regionFolder)) {
					try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.list(regionFolder)) {
						regions = files.count();
					}
				} else {
					regions = 0;
				}
				EMUtilsClient.LOGGER.info("EMUtils big map world: {} s, {} region files, Chunky {}", stepTicks / 20, regions, running ? "running" : "done");
				if (!running) {
					check(saveServer(client), "the big map world was saved after generating");
					java.nio.file.Files.writeString(save.resolve(BIG_WORLD_DONE), "Generated by Chunky, radius " + BIG_WORLD_RADIUS + "\n");
					next();
				} else if (stepTicks > 20 * 3600) {
					check(false, "Chunky generated the big map world within an hour");
					finish(client);
				}
			}
		} catch (ReflectiveOperationException | java.io.IOException exception) {
			check(false, "Chunky could be asked to generate the big map world (" + exception + ")");
			finish(client);
		}
	}

	/**
	 * Opens the kept world's map from nothing at a Loading Speed and times it: until every generated chunk is
	 * brought in from the world's files, and until the world map zoomed out over all of it is fully drawn.
	 * Logs how far it is every second, with screenshots along the way.
	 */
	private static void measureBigWorld(Minecraft client, MapLoadSpeed speed) {
		EMUtilsConfig config = EMUtilsClient.config();
		String name = speed.name().toLowerCase(java.util.Locale.ROOT);
		if (stepTicks == 1) {
			config.setMinimap(false);
			config.setWorldMap(false);
			client.gui.setScreen(null);
		}
		if (stepTicks == 5) {
			MapManager.forgetSavedMapForSnapshot(client);
			config.setMapLoadSpeed(speed);
			config.setMinimap(true);
			config.setWorldMap(true);
			bigWorldStart = System.nanoTime();
			bigWorldImported = -1.0D;
		}
		if (stepTicks == 30) {
			WorldMapScreen.open(client, null);
		}
		if (stepTicks == 50 && MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) {
			// A sixteenth of a GUI pixel a block: the whole generated square on screen, with room around it.
			map.setZoomForSnapshot(1.0F / 16.0F);
			map.centerForSnapshot(0.0D, 0.0D);
		}
		if (stepTicks <= 50 || stepTicks % 20 != 0) {
			return;
		}
		int[] progress = MapManager.progressForSnapshot();
		boolean loading = !(MinecraftClientCompat.screen(client) instanceof WorldMapScreen map) || map.loadingForSnapshot();
		double seconds = (System.nanoTime() - bigWorldStart) / 1.0E9D;
		if (progress[1] >= 1 && bigWorldImported < 0.0D) {
			bigWorldImported = seconds;
		}
		EMUtilsClient.LOGGER.info(
			"EMUtils big map {} {} s: {} chunks imported, {} passes, {} regions in memory, {} overviews to draw, {} regions known, {} waiting to redraw, {} imported waiting, {} workers busy, {}, {} fps",
			name, String.format(java.util.Locale.ROOT, "%.0f", seconds), progress[0], progress[1], progress[2], progress[3], progress[4], progress[5], progress[6], progress[7],
			loading ? "loading" : "drawn", client.getFps()
		);
		if (stepTicks == 50 + 20 * 15 || stepTicks == 50 + 20 * 60) {
			grab(client, "big world map " + name + " after " + (stepTicks - 50) / 20 + " s");
		}
		boolean done = progress[1] >= 1 && !loading && progress[3] == 0 && progress[5] == 0;
		if (done || seconds > BIG_WORLD_MAX_SECONDS) {
			EMUtilsClient.LOGGER.info("EMUtils big map {}: every chunk imported after {} s, the map fully drawn after {} s", name,
				String.format(java.util.Locale.ROOT, "%.0f", bigWorldImported), done ? String.format(java.util.Locale.ROOT, "%.0f", seconds) : "never");
			grab(client, "big world map " + name + " done");
			check(done, "at " + name + ", the big world's map is fully drawn within " + (int) BIG_WORLD_MAX_SECONDS + " s (" + String.format(java.util.Locale.ROOT, "%.0f", seconds) + " s)");
			client.gui.setScreen(null);
			config.setMapLoadSpeed(MapLoadSpeed.NORMAL);
			next();
		}
	}

	private static final int LOAD_BENCH_SIDE = 8;
	private static long[] loadBench = new long[0];
	private static int loadRun;
	private static int loadRunStart = -1;
	private static final List<java.nio.file.Path> benchRegions = new ArrayList<>();

	/**
	 * Copies the map's fullest region file to a square of far regions, each with an overview from other resource
	 * packs, so it must be read in and drawn again, as a region of a pre-generated world without one is. Returns
	 * how many were written.
	 */
	private static int copyRegionsForSnapshot(int baseX, int baseZ, int side) {
		java.nio.file.Path folder = MapManager.folderForSnapshot();
		if (folder == null) {
			return 0;
		}
		try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.list(folder)) {
			java.nio.file.Path source = files.filter(path -> path.getFileName().toString().endsWith(".emap"))
				.max(java.util.Comparator.comparingLong(path -> path.toFile().length())).orElse(null);
			if (source == null) {
				return 0;
			}
			byte[] raw;
			try (java.io.InputStream in = new java.util.zip.InflaterInputStream(java.nio.file.Files.newInputStream(source))) {
				raw = in.readAllBytes();
			}
			// After the magic, the version and the bottom: whether there's an overview, then its packs' fingerprint.
			if (raw[12] != 0) {
				raw[13] ^= 0x55;
			}
			java.io.ByteArrayOutputStream packed = new java.io.ByteArrayOutputStream();
			try (java.util.zip.DeflaterOutputStream out = new java.util.zip.DeflaterOutputStream(packed)) {
				out.write(raw);
			}
			int written = 0;
			for (int dz = 0; dz < side; dz++) {
				for (int dx = 0; dx < side; dx++) {
					java.nio.file.Path copy = folder.resolve("r." + (baseX + dx) + "." + (baseZ + dz) + ".emap");
					java.nio.file.Files.write(copy, packed.toByteArray());
					benchRegions.add(copy);
					written++;
				}
			}
			return written;
		} catch (java.io.IOException exception) {
			EMUtilsClient.LOGGER.warn("EMUtils UI snapshot couldn't write the benchmark's regions", exception);
			return 0;
		}
	}

	private static void deleteBenchRegions() {
		for (java.nio.file.Path path : benchRegions) {
			try {
				java.nio.file.Files.deleteIfExists(path);
			} catch (java.io.IOException exception) {
				// Left over; harmless.
			}
		}
		benchRegions.clear();
	}

	/** Has the singleplayer server save everything to disk, as /save-all flush would, and waits for it. */
	private static boolean saveServer(Minecraft client) {
		IntegratedServer server = client.getSingleplayerServer();
		if (server == null) {
			return false;
		}
		try {
			return server.submit(() -> server.saveEverything(true, true, true)).get(30L, java.util.concurrent.TimeUnit.SECONDS);
		} catch (Exception exception) {
			return false;
		}
	}

	/**
	 * The EMUtils icon is the first of the screen's small icon buttons, in the same row, the row's icons
	 * don't overlap, and there's no EMUtils button in the top-left corner any more (#160).
	 */
	private static void checkIconRow(Screen screen, String where) {
		AbstractWidget emutils = null;
		List<AbstractWidget> others = new ArrayList<>();
		boolean cornerButton = false;
		for (GuiEventListener child : screen.children()) {
			if (SettingsIconButton.is(child)) {
				emutils = (AbstractWidget) child;
			} else if (child instanceof AbstractWidget widget) {
				// The row is every widget at the icon's height, not only icons: 1.21.11's pause menu has no
				// icon row, so there the icon starts the Options button's row.
				others.add(widget);
				if (!(widget instanceof SpriteIconButton) && widget.getX() < 20 && widget.getY() < 20) {
					cornerButton = true;
				}
			}
		}
		AbstractWidget icon = emutils;
		boolean first = icon != null && !others.isEmpty() && others.stream().allMatch(other -> other.getY() != icon.getY() || other.getX() >= icon.getX() + icon.getWidth());
		boolean inRow = icon != null && others.stream().anyMatch(other -> other.getY() == icon.getY());
		check(first && inRow, "the EMUtils icon is the first of the " + where + "'s icon buttons, without overlapping them");
		check(!cornerButton, "no EMUtils button is left in the " + where + "'s top-left corner");
	}

	/**
	 * The minimap sampled the loaded chunks and drew tiles for them, and blocks are classed the way the map
	 * needs: grass and leaves cover their column (leaves with their holes filled), glass and plants show the
	 * ground under them, and water is a fluid with the biome's color (#212).
	 */
	private static void checkMinimap() {
		int[] counts = MapManager.countsForSnapshot();
		check(counts[0] > 25, "the minimap sampled the loaded chunks (" + counts[0] + " sampled, " + counts[1] + " waiting)");
		check(counts[2] > 0, "the minimap made tiles (" + counts[2] + ")");
		checkMapLook(Blocks.GRASS_BLOCK.defaultBlockState(), MapBlockLook.Kind.OPAQUE, true);
		checkMapLook(Blocks.OAK_LEAVES.defaultBlockState(), MapBlockLook.Kind.OPAQUE, true);
		checkMapLook(Blocks.STONE.defaultBlockState(), MapBlockLook.Kind.OPAQUE, false);
		checkMapLook(Blocks.GLASS.defaultBlockState(), MapBlockLook.Kind.SEE_THROUGH, false);
		checkMapLook(Blocks.SHORT_GRASS.defaultBlockState(), MapBlockLook.Kind.SEE_THROUGH, true);
		checkMapLook(Blocks.TORCH.defaultBlockState(), MapBlockLook.Kind.SEE_THROUGH, false);
		checkMapLook(Blocks.WATER.defaultBlockState(), MapBlockLook.Kind.FLUID, true);
		checkMapLook(Blocks.BARRIER.defaultBlockState(), MapBlockLook.Kind.INVISIBLE, false);
		MapBlockLook slab = MapBlockLooks.ensure(Blocks.OAK_SLAB.defaultBlockState(), Block.getId(Blocks.OAK_SLAB.defaultBlockState()));
		check(slab.kind() == MapBlockLook.Kind.OPAQUE && slab.side() != null, "an oak slab's top covers its column and it has a side (" + slab.kind() + ")");
		// A tile's square cut to a turned square is the 8-sided overlap of the two.
		float[] square = {0.0F, 0.0F, 10.0F, 0.0F, 10.0F, 10.0F, 0.0F, 10.0F};
		float[] diamond = {5.0F, -2.0F, 12.0F, 5.0F, 5.0F, 12.0F, -2.0F, 5.0F};
		check(MapDraw.clip(square, diamond).length == 16, "clipping a square to a turned square leaves 8 corners (" + MapDraw.clip(square, diamond).length / 2 + ")");
	}

	private static void checkMapLook(BlockState state, MapBlockLook.Kind kind, boolean tinted) {
		MapBlockLook look = MapBlockLooks.ensure(state, Block.getId(state));
		check(look.kind() == kind && (look.tint() != null) == tinted, state.getBlock() + " is " + kind + (tinted ? ", tinted" : "") + " on the map (" + look.kind() + ", tint " + look.tint() + ")");
	}

	private static void setGuiScale(Minecraft client, int guiScale) {
		if (client.options.guiScale().get() != guiScale) {
			client.options.guiScale().set(guiScale);
			client.resizeGui();
		}
	}

	private static void setup(Minecraft client, int guiScale, boolean dark) {
		EMUtilsClient.config().setSettingsUiDark(dark);
		if (client.options.guiScale().get() != guiScale) {
			client.options.guiScale().set(guiScale);
			client.resizeGui();
		}
		if (!(MinecraftClientCompat.screen(client) instanceof SettingsScreen)) {
			client.gui.setScreen(new SettingsScreen(null));
		}
		next();
	}

	private static void sheet(Minecraft client, String featureId, int guiScale) {
		if (client.options.guiScale().get() != guiScale) {
			client.options.guiScale().set(guiScale);
			client.resizeGui();
		}
		if (MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
			screen.openSheet(featureId);
		}
		next();
	}

	/**
	 * Presses keys while the Freelook sheet waits for a key, the way a player would: Esc keeps the key
	 * as it was, bound or not, and leaves the sheet open; Backspace unbinds; any other key binds.
	 */
	private static void checkKeybindInput(Minecraft client) {
		if (!(MinecraftClientCompat.screen(client) instanceof SettingsScreen screen)) {
			next();
			return;
		}
		KeyMapping freelook = KeyMapping.get("key.emutils.freelook");
		String before = freelook.saveString();
		screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_ESCAPE, 0, 0));
		boolean escKeepsBound = freelook.saveString().equals(before) && screen.sheetOpen();

		screen.listenForKeyInSheet();
		screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_BACKSPACE, 0, 0));
		boolean backspaceUnbinds = freelook.isUnbound();

		screen.listenForKeyInSheet();
		screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_ESCAPE, 0, 0));
		boolean escKeepsUnbound = freelook.isUnbound() && screen.sheetOpen();

		screen.listenForKeyInSheet();
		screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_G, 0, 0));
		boolean keyBinds = freelook.saveString().equals("key.keyboard.g");

		freelook.setKey(freelook.getDefaultKey());
		KeyMapping.resetMapping();
		client.options.save();
		EMUtilsClient.LOGGER.info(
			"EMUtils UI snapshot: keybind input (was {}): Esc keeps a bound key {}, Backspace unbinds {}, Esc keeps it unbound {}, G binds {}",
			before, escKeepsBound, backspaceUnbinds, escKeepsUnbound, keyBinds
		);
		next();
	}

	/** The cases from the PR review of profiles (#89): long names, overlapping domains, other JSON, damaged files. */
	private static void checkProfileReviewFixes(ProfileManager profiles, Profile hypixel) {
		Profile longName = profiles.create("Survival Hardcore Friends Server", ProfileIcon.STAR, ProfileColor.BLUE, List.of(), false, false);
		Profile copy = profiles.duplicate(longName);
		check(copy != null && !copy.name().getString().equalsIgnoreCase(longName.name().getString()), "a copy of a profile with a 32-character name gets a name of its own (" + (copy == null ? null : copy.name().getString()) + ")");
		profiles.delete(longName);
		if (copy != null) {
			profiles.delete(copy);
		}

		// Hypixel has hypixel.net and is higher in the list; the more specific rule still wins.
		Profile minigames = profiles.create("Minigames", ProfileIcon.GAMEPAD, ProfileColor.PURPLE, List.of("mc.hypixel.net"), false, false);
		check(profiles.profileForServer("mc.hypixel.net") == minigames && profiles.profileForServer("MC.Hypixel.net:25565") == minigames, "the most specific server rule wins over a domain higher in the list");
		check(profiles.profileForServer("play.hypixel.net") == hypixel && profiles.profileForServer("example.org") == null, "a domain still covers its other subdomains");
		profiles.delete(minigames);

		check(profiles.importProfile("{}") == null && profiles.importProfile("{\"someOtherMod\": true}") == null, "JSON that isn't an EMUtils config doesn't import");
		Profile plain = profiles.importProfile(EMUtilsClient.config().toJson());
		check(plain != null, "a plain /emutils export still imports");
		if (plain != null) {
			profiles.delete(plain);
		}

		// A damaged profile file is reported, not overwritten with the defaults.
		Profile damaged = profiles.create("Damaged", ProfileIcon.FLAME, ProfileColor.RED, List.of(), false, false);
		Path file = EMUtilsPaths.profilesDir().resolve(damaged.id() + ".json");
		try {
			Files.writeString(file, "not json");
			boolean reported = profiles.export(damaged) == null && profiles.duplicate(damaged) == null;
			check(reported && Files.readString(file).equals("not json"), "a damaged profile file is reported and left alone by export and duplicate");
		} catch (IOException exception) {
			check(false, "a damaged profile file can be written for the check: " + exception);
		}
		// A profile whose file is missing reads as the defaults, the way switching to it would load it.
		try {
			Files.deleteIfExists(file);
			check(profiles.export(damaged) != null, "a profile without a settings file exports as the defaults");
		} catch (IOException exception) {
			check(false, "a profile file can be removed for the check: " + exception);
		}
		profiles.delete(damaged);
	}

	/**
	 * An unreadable waypoints.json (#250) is kept as waypoints.json.broken and reported once in chat, instead of
	 * being cleared and saved over. The real file is put back afterwards.
	 */
	private static void checkUnreadableWaypoints(Minecraft client) {
		Path file = EMUtilsPaths.waypointFile();
		Path broken = DataFiles.brokenCopy(file);
		String damaged = "{\"waypoints\": [ not json";
		try {
			byte[] original = Files.exists(file) ? Files.readAllBytes(file) : null;
			byte[] originalBroken = Files.exists(broken) ? Files.readAllBytes(broken) : null;
			try {
				Files.writeString(file, damaged);
				new WaypointManager();
				check(Files.exists(broken) && Files.readString(broken).equals(damaged), "an unreadable waypoints.json is kept as waypoints.json.broken");
				check(Files.readString(file).equals(damaged), "an unreadable waypoints.json isn't saved over while loading");
				check(DataFiles.unreportedForSnapshot().contains(file), "an unreadable waypoints.json is waiting to be reported");
				DataFiles.reportBroken(client);
				check(!DataFiles.unreportedForSnapshot().contains(file), "an unreadable file is reported once, on joining a world");

				// A hand-edited list with an empty entry still loads the rest.
				Files.writeString(file, "{\"waypoints\": [null]}");
				new WaypointManager();
				check(DataFiles.unreportedForSnapshot().isEmpty(), "a waypoints.json with an empty entry still reads");
			} finally {
				if (original != null) {
					Files.write(file, original);
				} else {
					Files.deleteIfExists(file);
				}
				if (originalBroken != null) {
					Files.write(broken, originalBroken);
				} else {
					Files.deleteIfExists(broken);
				}
			}
		} catch (IOException | RuntimeException exception) {
			check(false, "unreadable waypoints can be checked: " + exception);
		}
	}

	/**
	 * EMUtils' chat buttons only act when EMUtils made them (#254): the same click events in text from a
	 * server, a sign or a book, without the session's token, do nothing.
	 */
	private static void checkForgedChatButtons(Minecraft client) {
		WaypointManager manager = EMUtilsClient.waypoint();
		manager.clearForCurrentWorld(client);
		int x = client.player.getBlockX();
		int y = client.player.getBlockY();
		int z = client.player.getBlockZ();
		manager.addCustom(client, "Home", x + 10, y, z, 0xFFFF5555, false, "");
		manager.addCustom(client, "Mine", x - 10, y, z, 0xFF5555FF, false, "");
		List<Waypoint> before = manager.waypointsForCurrentWorld(client);
		String id = before.isEmpty() ? "" : before.getFirst().id();

		boolean taken = WaypointClickHandler.tryHandle(WaypointMessage.CLEAR_WAYPOINT_ACTION, ChatActions.forgedForSnapshot(WaypointMessage.CLEAR_WAYPOINT_ACTION, Optional.empty()), client);
		check(taken && manager.waypointsForCurrentWorld(client).size() == 2, "a Remove click in server text without an id removes nothing (" + manager.waypointsForCurrentWorld(client).size() + " of 2 left)");
		WaypointClickHandler.tryHandle(WaypointMessage.CLEAR_WAYPOINT_ACTION, ChatActions.forgedForSnapshot(WaypointMessage.CLEAR_WAYPOINT_ACTION, Optional.of(id)), client);
		check(manager.waypointsForCurrentWorld(client).size() == 2, "a Remove click in server text with a waypoint's id, but not EMUtils' token, removes nothing");
		WaypointClickHandler.tryHandle(WaypointMessage.CLEAR_WAYPOINT_ACTION, ChatActions.click(WaypointMessage.CLEAR_WAYPOINT_ACTION, id), client);
		check(manager.waypointsForCurrentWorld(client).size() == 1, "EMUtils' own Remove button still removes its waypoint");

		check(ChatActions.value(ChatActions.forgedForSnapshot(ScreenshotMessage.COPY_SCREENSHOT_ACTION, Optional.of("C:/any/image.png")).payload()).isEmpty(), "a Copy Screenshot click in server text copies nothing");
		check(ChatActions.value(ChatActions.click(ScreenshotMessage.COPY_SCREENSHOT_ACTION, "shot.png").payload()).equals(Optional.of("shot.png")), "EMUtils' own Copy button still names its screenshot");
		manager.clearForCurrentWorld(client);
	}

	/**
	 * Pack downloads against a local server (#257), off the client thread: each result starts with "ok: " when
	 * it passed, and otherwise says what went wrong.
	 */
	private static List<String> checkPackDownloads() {
		List<String> results = new ArrayList<>();
		byte[] good = "EMUtils test pack".getBytes(StandardCharsets.UTF_8);
		com.sun.net.httpserver.HttpServer server = null;
		// Daemon threads, stopped at the end, so the stalled answer that's still waiting doesn't hold up quitting.
		java.util.concurrent.ExecutorService serverThreads = Executors.newCachedThreadPool(runnable -> {
			Thread thread = new Thread(runnable, "EMUtils Snapshot Pack Server");
			thread.setDaemon(true);
			return thread;
		});
		Path folder = null;
		try {
			server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
			server.setExecutor(serverThreads);
			server.createContext("/good", exchange -> {
				exchange.sendResponseHeaders(200, good.length);
				exchange.getResponseBody().write(good);
				exchange.close();
			});
			server.createContext("/stall", exchange -> {
				exchange.sendResponseHeaders(200, 100_000);
				exchange.getResponseBody().write(new byte[1000]);
				exchange.getResponseBody().flush();
				try {
					Thread.sleep(20_000L);
				} catch (InterruptedException ignored) {
					Thread.currentThread().interrupt();
				}
				exchange.close();
			});
			server.start();
			String base = "http://127.0.0.1:" + server.getAddress().getPort();
			folder = Files.createTempDirectory("emutils-pack-download");
			String goodSha1 = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-1").digest(good));
			ModrinthClient client = new ModrinthClient(java.time.Duration.ofSeconds(2));

			long started = System.nanoTime();
			String stalled = downloadOutcome(client, new ModrinthFile("stall.zip", base + "/stall", true, 100_000, Map.of()), folder);
			long seconds = (System.nanoTime() - started) / 1_000_000_000L;
			results.add((stalled.contains("stalled") && seconds < 10 ? "ok: " : "") + "a stalled download gives up after the stall timeout (" + stalled + ", " + seconds + " s)");
			results.add((leftovers(folder).isEmpty() ? "ok: " : "") + "a stalled download leaves no file behind " + leftovers(folder));

			String damaged = downloadOutcome(client, new ModrinthFile("damaged.zip", base + "/good", true, good.length, Map.of("sha1", "0000000000000000000000000000000000000000")), folder);
			results.add((damaged.contains("verification") && leftovers(folder).isEmpty() ? "ok: " : "") + "a download that fails its hash leaves no file behind (" + damaged + ") " + leftovers(folder));

			String fine = downloadOutcome(client, new ModrinthFile("fine.zip", base + "/good", true, good.length, Map.of("sha1", goodSha1)), folder);
			boolean installed = Files.isRegularFile(folder.resolve("fine.zip")) && java.util.Arrays.equals(Files.readAllBytes(folder.resolve("fine.zip")), good);
			results.add((fine.equals("installed") && installed && leftovers(folder).equals(List.of("fine.zip")) ? "ok: " : "") + "a good download is installed, with nothing else left (" + fine + ") " + leftovers(folder));

			Files.writeString(folder.resolve(".emutils-left-over.tmp"), "partial");
			ResourcePackController.removeLeftoverDownloads(folder);
			results.add((leftovers(folder).equals(List.of("fine.zip")) ? "ok: " : "") + "leftover downloads are cleaned up and packs are kept " + leftovers(folder));
		} catch (Exception exception) {
			results.add("the pack download checks could run: " + exception);
		} finally {
			if (server != null) {
				server.stop(0);
			}
			serverThreads.shutdownNow();
			if (folder != null) {
				try (Stream<Path> files = Files.list(folder)) {
					for (Path file : files.toList()) {
						Files.deleteIfExists(file);
					}
					Files.deleteIfExists(folder);
				} catch (IOException ignored) {
					// A temporary folder; the system cleans it up otherwise.
				}
			}
		}
		return results;
	}

	/** What downloading {@code file} into {@code folder} came to: "installed", or the error's message. */
	private static String downloadOutcome(ModrinthClient client, ModrinthFile file, Path folder) {
		try {
			ResourcePackController.downloadInto(client, file, folder, file.filename());
			return "installed";
		} catch (IOException exception) {
			return String.valueOf(exception.getMessage());
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			return "interrupted";
		}
	}

	/** The files in {@code folder}, by name, sorted. */
	private static List<String> leftovers(Path folder) {
		try (Stream<Path> files = Files.list(folder)) {
			return files.map(file -> file.getFileName().toString()).sorted().toList();
		} catch (IOException exception) {
			return List.of("unlistable: " + exception.getMessage());
		}
	}

	/** Resetting a profile puts its settings back to the defaults and keeps it active (#89). */
	private static void checkProfileReset() {
		ProfileManager profiles = EMUtilsClient.profiles();
		Profile hypixel = profiles.byName("Hypixel");
		if (hypixel == null) {
			check(false, "the Hypixel profile exists for the reset check");
			return;
		}
		profiles.pick(hypixel);
		EMUtilsClient.config().setTweakFullbright(true);
		boolean reset = profiles.resetToDefaults(hypixel);
		check(reset && profiles.active() == hypixel && !EMUtilsClient.config().tweakFullbright(), "resetting the active profile puts its settings back to the defaults");
	}

	/** Fills the multiplayer list up to 27 servers, Hypixel and Wynncraft first, for the server picker. */
	private static void seedServerList(Minecraft client) {
		ServerList list = new ServerList(client);
		list.load();
		if (list.size() == 0) {
			list.add(new ServerData("Hypixel", "mc.hypixel.net", ServerData.Type.OTHER), false);
			list.add(new ServerData("Wynncraft", "play.wynncraft.com", ServerData.Type.OTHER), false);
		}
		// Enough servers that the picker has to scroll and filtering matters.
		for (int i = list.size() + 1; list.size() < 27; i++) {
			list.add(new ServerData("Survival server " + i, "play-" + i + ".example.net", ServerData.Type.OTHER), false);
		}
		list.save();
	}

	/**
	 * Switching profiles swaps every setting, keeps the settings UI's look, and loads profiles by
	 * themselves on joining a world (#89). Leaves the Singleplayer profile active.
	 */
	private static void checkProfileSwitching(Minecraft client) {
		ProfileManager profiles = EMUtilsClient.profiles();
		Profile defaults = profiles.profiles().getFirst();
		Profile singleplayer = profiles.byName("Singleplayer");
		Profile hypixel = profiles.byName("Hypixel");
		if (singleplayer == null || hypixel == null) {
			check(false, "snapshot profiles exist");
			return;
		}
		profiles.pick(defaults);
		boolean fullbrightBefore = EMUtilsClient.config().tweakFullbright();
		EMUtilsClient.config().setTweakFullbright(true);
		EMUtilsClient.config().setSettingsUiDark(true);
		profiles.pick(singleplayer);
		check(profiles.active() == singleplayer && !EMUtilsClient.config().tweakFullbright(), "a profile started from the defaults has its own settings");
		check(EMUtilsClient.config().settingsUiDark(), "the settings UI keeps its look across profiles");
		profiles.pick(defaults);
		check(EMUtilsClient.config().tweakFullbright(), "switching back restores the Default profile's settings");
		EMUtilsClient.config().setTweakFullbright(fullbrightBefore);

		// Joining this singleplayer world loads the Singleplayer profile; without the link, it goes back.
		profiles.onJoin(client);
		check(profiles.active() == singleplayer, "joining a singleplayer world loads the singleplayer profile");
		profiles.update(singleplayer, "Singleplayer", singleplayer.icon(), singleplayer.color(), List.of(), false);
		profiles.onJoin(client);
		check(profiles.active() == defaults, "joining a place no profile is linked to goes back to the picked profile");
		profiles.update(singleplayer, "Singleplayer", singleplayer.icon(), singleplayer.color(), List.of(), true);

		// Giving a server to one profile takes it from another.
		profiles.update(singleplayer, "Singleplayer", singleplayer.icon(), singleplayer.color(), List.of("hypixel.net"), true);
		check(hypixel.servers().isEmpty() && singleplayer.servers().equals(List.of("hypixel.net")), "a server loads only the profile it was last given to");
		profiles.update(singleplayer, "Singleplayer", singleplayer.icon(), singleplayer.color(), List.of(), true);
		profiles.update(hypixel, "Hypixel", hypixel.icon(), hypixel.color(), List.of("hypixel.net"), false);

		// Export and import round trip, and text that isn't a profile.
		Profile imported = profiles.importProfile(profiles.export(hypixel));
		check(imported != null && imported.name().getString().equals("Hypixel 2") && imported.icon() == ProfileIcon.SWORDS, "an exported profile imports with its icon, and a number since its name is taken");
		if (imported != null) {
			profiles.delete(imported);
		}
		check(profiles.importProfile("not a profile") == null, "text that isn't a profile doesn't import");
		check(ProfileManager.parseServers(" Play.Example.net:25565 ,hypixel.net  mc.x.org.").equals(List.of("play.example.net", "hypixel.net", "mc.x.org")), "typed servers are split and normalized");

		checkProfileReviewFixes(profiles, hypixel);

		profiles.onJoin(client);
		check(profiles.active() == singleplayer, "singleplayer profile active for the light snapshot");
	}

	/**
	 * Checks for the waypoint fixes of #191: a marker pins in screen space on a wide screen, a change that
	 * can't be written is not kept (hide, beacon and delete), and a prompt nobody answered is not remembered as answered.
	 */
	private static void checkWaypointFixes(Minecraft client) {
		double[] edge = WaypointMarkerRenderer.pinToEdgeForSnapshot(0.8D, 0.892D, 1000, 500);
		check(Math.abs(edge[0] - 898.2D) < 1.0D && Math.abs(edge[1] - 28.0D) < 0.5D, "a marker past the top edge of a wide screen pins to (898, 28), not to the side (" + edge[0] + ", " + edge[1] + ")");
		double[] diagonal = WaypointMarkerRenderer.pinToEdgeForSnapshot(0.5D, 0.5D, 1000, 500);
		check(Math.abs(diagonal[2] / -diagonal[3] - 2.0D) < 0.01D, "the arrow points along the screen-space direction on a wide screen (" + diagonal[2] + ", " + diagonal[3] + ")");

		List<Waypoint> before = EMUtilsClient.waypoint().waypointsForCurrentWorld(client);
		check(before.stream().noneMatch(Waypoint::nearPromptShown), "a nearby-removal prompt nobody answered isn't saved as answered");
		if (before.isEmpty()) {
			return;
		}
		// A directory where the temporary file goes makes every write fail.
		Path blocker = EMUtilsPaths.waypointFile().resolveSibling(EMUtilsPaths.waypointFile().getFileName() + ".tmp");
		try {
			Files.createDirectories(blocker);
			Waypoint first = before.getFirst();
			boolean hidden = first.hidden();
			boolean beacon = first.beaconEnabled();
			EMUtilsClient.waypoint().toggleHidden(first.id());
			EMUtilsClient.waypoint().toggleBeacon(first.id());
			check(first.hidden() == hidden && first.beaconEnabled() == beacon, "hiding and the beacon toggle change nothing when the waypoints can't be saved");
			EMUtilsClient.waypoint().clear(client, first.id());
			check(EMUtilsClient.waypoint().waypointsForCurrentWorld(client).size() == before.size(), "a delete that can't be saved keeps the waypoint");
			String set = first.set();
			boolean edited = EMUtilsClient.waypoint().update(first.id(), first.label(), first.x(), first.y(), first.z(), first.color(), first.beaconEnabled(), "Unsaved set");
			check(!edited && first.set().equals(set), "an edit that can't be saved keeps the old set");
			// Clear all can't be checked this way: with nothing left it deletes the file instead of writing one.
		} catch (IOException exception) {
			check(false, "could not block the waypoints file: " + exception);
		} finally {
			try {
				Files.deleteIfExists(blocker);
			} catch (IOException exception) {
				EMUtilsClient.LOGGER.warn("Could not remove the blocking directory {}", blocker, exception);
			}
		}
	}

	/** Checks the death waypoints of #105: the history that is kept, and what reaching one does. Leaves waypoints behind for the cleanup. */
	private static void checkDeathWaypoints(Minecraft client) {
		if (client.player == null) {
			return;
		}
		WaypointManager manager = EMUtilsClient.waypoint();
		EMUtilsConfig config = EMUtilsClient.config();
		BlockPos base = client.player.blockPosition();
		config.resetDeathWaypointDefaults();
		check(config.waypointReachAction() == WaypointReachAction.ASK && config.deathWaypointKeep() == 3, "reaching a death waypoint asks in chat by default, and 3 deaths are kept");
		manager.clearForCurrentWorld(client);

		// Each death past the history drops the oldest, and never a waypoint that isn't a death.
		config.setDeathWaypointKeep(2);
		manager.addCustom(client, "Custom", base.getX(), base.getY(), base.getZ(), 0xFF55FF55, false, "");
		for (int i = 0; i < 4; i++) {
			manager.recordDeath(client, base.offset(100 + i * 50, 0, 0));
			pause();
		}
		List<Waypoint> deaths = manager.waypointsForCurrentWorld(client).stream().filter(Waypoint::isDeath).sorted(Comparator.comparingLong(Waypoint::timestamp)).toList();
		check(deaths.size() == 2 && deaths.get(0).x() == base.getX() + 200 && deaths.get(1).x() == base.getX() + 250, "with 2 deaths kept, the two newest stay: " + deaths.stream().map(Waypoint::x).toList());
		check(manager.waypointsForCurrentWorld(client).stream().anyMatch(waypoint -> !waypoint.isDeath() && waypoint.label().equals("Custom")), "a custom waypoint is never dropped for a death");
		manager.keep(client, deaths.get(0).id());
		manager.recordDeath(client, base.offset(400, 0, 0));
		long deathCount = manager.waypointsForCurrentWorld(client).stream().filter(Waypoint::isDeath).count();
		check(deathCount == 3 && manager.waypointsForCurrentWorld(client).stream().anyMatch(waypoint -> waypoint.id().equals(deaths.get(0).id())), "a death waypoint you kept stays and isn't counted in the history (" + deathCount + " left)");
		pause();

		// Reaching one: only after you have been away from it, and only as the setting says.
		manager.clearForCurrentWorld(client);
		config.setWaypointReachAction(WaypointReachAction.REMOVE);
		manager.recordDeath(client, base);
		manager.recordDeath(client, base.offset(300, 0, 0));
		pause();
		check(deathCount(client) == 2, "two death waypoints to reach");
		manager.checkReached(client, base.getX() + 0.5D, base.getY() + 1.25D, base.getZ() + 0.5D);
		check(deathCount(client) == 2, "a death waypoint you respawned next to isn't reached until you have been away from it");
		manager.checkReached(client, base.getX() + 60.5D, base.getY() + 1.25D, base.getZ() + 0.5D);
		manager.checkReached(client, base.getX() + 8.5D, base.getY() + 1.25D, base.getZ() + 0.5D);
		check(deathCount(client) == 2, "getting near a death waypoint isn't reaching it with Remove on, only getting right up to it is");
		manager.checkReached(client, base.getX() + 0.5D, base.getY() + 1.25D, base.getZ() + 0.5D);
		check(deathCount(client) == 1, "reaching a death waypoint after being away from it removes it");

		config.setWaypointReachAction(WaypointReachAction.KEEP);
		manager.checkReached(client, base.getX() + 360.5D, base.getY() + 1.25D, base.getZ() + 0.5D);
		manager.checkReached(client, base.getX() + 300.5D, base.getY() + 1.25D, base.getZ() + 0.5D);
		check(deathCount(client) == 1, "with Keep It, reaching a death waypoint leaves it");
		config.setWaypointReachAction(WaypointReachAction.ASK);
		manager.checkReached(client, base.getX() + 300.5D, base.getY() + 1.25D, base.getZ() + 0.5D);
		check(deathCount(client) == 1, "with Ask in Chat, reaching a death waypoint asks instead of removing it");
	}

	private static long deathCount(Minecraft client) {
		return EMUtilsClient.waypoint().waypointsForCurrentWorld(client).stream().filter(Waypoint::isDeath).count();
	}

	/** Waypoints are ordered by creation time in milliseconds, so keep each one's apart. */
	private static void pause() {
		try {
			Thread.sleep(3);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
		}
	}

	/** Checks the Xaero map side of the beacon outline (#188): trimming lines to the map, and the setting that switches it off. */
	private static void checkXaeroMapIntegration() {
		double[] inside = MapLineClip.toRectangle(-10.0D, 0.0D, 10.0D, 5.0D, 20.0D, 20.0D);
		check(inside != null && inside[0] == -10.0D && inside[3] == 5.0D, "a line inside the map is drawn whole");
		double[] cut = MapLineClip.toRectangle(-50.0D, 0.0D, 50.0D, 0.0D, 20.0D, 10.0D);
		check(cut != null && cut[0] == -20.0D && cut[2] == 20.0D, "a line across the map is cut at its edges");
		check(MapLineClip.toRectangle(30.0D, -5.0D, 30.0D, 5.0D, 20.0D, 20.0D) == null, "a line outside the map isn't drawn");
		double[] chord = MapLineClip.toCircle(-50.0D, 0.0D, 50.0D, 0.0D, 20.0D);
		check(chord != null && Math.abs(chord[0] + 20.0D) < 1.0E-9D && Math.abs(chord[2] - 20.0D) < 1.0E-9D, "a line across a round map is cut where it leaves the circle");
		check(MapLineClip.toCircle(15.0D, 15.0D, 40.0D, 15.0D, 20.0D) == null, "a line past a round map's corner isn't drawn");

		EMUtilsConfig config = EMUtilsClient.config();
		boolean setting = config.beaconRadiusXaero();
		boolean xaero = FabricLoader.getInstance().isModLoaded("xaerominimap");
		check(XaeroMapIntegration.beaconsWanted() == (xaero && setting), "the outline is on Xaero's maps only when Xaero is installed and the setting is on");
		config.setBeaconRadiusXaero(false);
		BeaconRadiusRenderer.tick();
		check(BeaconRadiusRenderer.mapRects().isEmpty() && !XaeroMapIntegration.beaconsWanted(), "with Xaero Map Integration off no map outlines are built");
		config.setBeaconRadiusXaero(true);
		BeaconRadiusRenderer.tick();
		int expected = xaero ? BeaconRadiusRenderer.outlinedBeaconsForSnapshot() : 0;
		check(BeaconRadiusRenderer.mapRects().size() == expected, "with it on, every outlined beacon has a map outline when Xaero is installed (" + BeaconRadiusRenderer.mapRects().size() + " of " + expected + ")");
		config.setBeaconRadiusXaero(setting);
	}

	private record ShareCase(String text, @Nullable String name, int x, @Nullable Integer y, int z, @Nullable String dimension) {
	}

	/** Checks reading and writing shared locations and what chat does with them; returns the key of the offer left open. */
	private static String checkWaypointSharing(Minecraft client) {
		String overworld = WaypointDimensions.OVERWORLD;
		String nether = WaypointDimensions.NETHER;
		ShareCase[] cases = {
			new ShareCase("<Ann> base (23 44 1)", null, 23, 44, 1, null),
			new ShareCase("x123, y23, z43", null, 123, 23, 43, null),
			new ShareCase("(x: 123, y: 23, z:54)", null, 123, 23, 54, null),
			new ShareCase("<Bob> my base is at x=-200 z=300", null, -200, null, 300, null),
			new ShareCase("coords: 100 64 -250", null, 100, 64, -250, null),
			new ShareCase("xaero-waypoint:Home:H:10:~:-20:5:false:0:Internal-overworld-waypoints", "Home", 10, null, -20, overworld),
			new ShareCase("<Zed> xaero-waypoint:A^col^B:A:1:2:3:0:false:0", "A:B", 1, 2, 3, null),
			new ShareCase("[name:Diamonds, x:5, y:-58, z:77, dim:-1]", "Diamonds", 5, -58, 77, nether),
			new ShareCase("[x:5, z:77]", null, 5, null, 77, null),
			new ShareCase("/execute in minecraft:the_nether run tp @s 10.5 64.0 -23.2 0.0 0.0", null, 10, 64, -24, nether),
			new ShareCase("<Eve> meet me 120 70 -80", null, 120, 70, -80, null)
		};
		for (ShareCase expected : cases) {
			SharedWaypoint found = WaypointShare.parse(expected.text());
			boolean same = found != null && found.x() == expected.x() && java.util.Objects.equals(found.y(), expected.y()) && found.z() == expected.z()
				&& java.util.Objects.equals(found.name(), expected.name()) && java.util.Objects.equals(found.dimension(), expected.dimension());
			check(same, "reads a location from \"" + expected.text() + "\": " + found);
		}
		SharedWaypoint colored = WaypointShare.parse("xaero-waypoint:Home:H:10:64:-20:5:false:0:Internal-overworld-waypoints");
		check(colored != null && colored.color() != null && colored.color() == 0xFFAA00AA, "Xaero's color number 5 is dark purple");
		for (String text : new String[] {"I have 3 4 5 apples", "the time is 12:30:45", "<Bob> we got 1 2 3", "xaero_waypoint_add:Home:H:10:64:-20", "[Steve] hello", "plain chat with no numbers"}) {
			check(WaypointShare.parse(text) == null, "no location in \"" + text + "\"");
		}

		// Command feedback that happens to end in three numbers (#201) is not someone sharing a location.
		for (String feedback : new String[] {"Changed the block at -26, 7, 26", "Teleported Steve to 10.5, 64.0, -23.2", "Set the world spawn point to 100, 80, 200"}) {
			check(WaypointShare.parse(feedback, true) != null && WaypointShare.parse(feedback, false) == null, "\"" + feedback + "\" counts only as something a player wrote");
		}
		for (String strict : new String[] {"xaero-waypoint:Home:H:10:64:-20:5:false:0:Internal-overworld-waypoints", "[name:Base, x:5, y:64, z:7]", "Base at x: 12, y: 64, z: -30", "coords: 100 64 -250", "(23 44 1)"}) {
			check(WaypointShare.parse(strict, false) != null, "the stricter forms still count without a player: " + strict);
		}

		// A name only mentioned in feedback isn't someone speaking, so "Teleported Alex to ..." has no sender.
		for (String spoken : new String[] {"<Alex> base 1 2 3", "Alex: base 1 2 3", "[VIP] Alex \u00bb base 1 2 3", "Alex > base 1 2 3"}) {
			check(WaypointChatShare.speaksForSnapshot(spoken, "Alex"), "a name written like a chat prefix is speaking: " + spoken);
		}
		for (String mentioned : new String[] {"Teleported Alex to 1.0, 64.0, 2.0", "Gave 1 [Diamond] to Alex", "Alexander: base 1 2 3"}) {
			check(!WaypointChatShare.speaksForSnapshot(mentioned, "Alex"), "a name that is only mentioned isn't speaking: " + mentioned);
		}

		Waypoint sample = new Waypoint(12, 64, -30, nether, "snapshot", 0L, "Base", 0xFF55FF55, WaypointType.CUSTOM);
		for (WaypointShareFormat format : WaypointShareFormat.values()) {
			String written = WaypointShare.format(sample, format, overworld);
			SharedWaypoint read = WaypointShare.parse(written);
			check(read != null && read.x() == 12 && Integer.valueOf(64).equals(read.y()) && read.z() == -30 && nether.equals(read.dimension()), format + " share reads back as the waypoint: " + written);
			if (format != WaypointShareFormat.PLAIN) {
				check(read != null && "Base".equals(read.name()), format + " share keeps the name");
			}
		}
		check(WaypointShare.format(sample, WaypointShareFormat.XAERO, overworld).startsWith("xaero-waypoint:Base:B:12:64:-30:10:false:0:Internal-the_nether-waypoints"), "a Xaero share is written the way Xaero writes it");

		EMUtilsConfig config = EMUtilsClient.config();
		WaypointManager manager = EMUtilsClient.waypoint();
		int before = WaypointChatShare.pendingCountForSnapshot();
		WaypointChatShare.receiveForSnapshot(client, "Changed the block at 1234, 66, -2345", null);
		check(WaypointChatShare.pendingCountForSnapshot() == before, "command feedback with no player in it gets no offer");
		int waypointsBefore = manager.waypointsForCurrentWorld(client).size();
		WaypointChatShare.receiveForSnapshot(client, "<Steve> base at (1234, 66, -2345)", "Steve");
		check(WaypointChatShare.pendingCountForSnapshot() == before + 1 && !manager.hasWaypointAt(client, null, 1234, 66, -2345), "shared coordinates get an offer, and are not added by themselves");
		String key = WaypointChatShare.newestKeyForSnapshot();
		WaypointChatShare.receiveForSnapshot(client, "<" + client.getUser().getName() + "> base at (1234, 66, -2345)", client.getUser().getName());
		check(WaypointChatShare.pendingCountForSnapshot() == before + 1, "your own messages get no offer");

		config.setWaypointChatAutoCreate(true);
		WaypointChatShare.receiveForSnapshot(client, "<Alex> x: 500, y: 70, z: -300", "Alex");
		check(manager.hasWaypointAt(client, null, 500, 70, -300) && manager.waypointsForCurrentWorld(client).stream().anyMatch(waypoint -> waypoint.label().equals("Alex")), "Auto-Add adds a waypoint named after the sender");
		int afterAdd = manager.waypointsForCurrentWorld(client).size();
		WaypointChatShare.receiveForSnapshot(client, "<Alex> x: 500, y: 70, z: -300", "Alex");
		check(manager.waypointsForCurrentWorld(client).size() == afterAdd && afterAdd == waypointsBefore + 1, "the same coordinates sent again add nothing");
		WaypointChatShare.receiveForSnapshot(client, "xaero-waypoint:Nether base:N:100:64:-50:3:false:0:Internal-the_nether-waypoints", "Zed");
		check(manager.hasWaypointAt(client, nether, 100, 64, -50) && !manager.hasWaypointAt(client, null, 100, 64, -50), "a Xaero waypoint from the Nether is added in the Nether");
		config.setWaypointChatAutoCreate(false);

		if (client.player != null) {
			float pitch = client.player.getXRot();
			client.player.setXRot(90.0F);
			SharedWaypoint target = WaypointTarget.lookedAt(client);
			check(target != null && target.y() != null && target.y() <= client.player.getBlockY() + 2, "the crosshair aimed at the ground gives a spot on it: " + target);
			client.player.setXRot(pitch);
		}
		return key == null ? "" : key;
	}

	/** Puts the seeded waypoints in sets and adds two from other dimensions, to show the organized list. */
	/** Waypoints around the player for the Xaero map snapshots: near ones, a death point, a hidden one and one far past the minimap's edge. */
	private static void seedXaeroWaypoints(Minecraft client) {
		if (client.player == null) {
			return;
		}
		EMUtilsClient.waypoint().clearForCurrentWorld(client);
		int x = client.player.getBlockX();
		int y = client.player.getBlockY();
		int z = client.player.getBlockZ();
		EMUtilsClient.waypoint().addCustom(client, "Base", x + 12, y, z, 0xFFFF5555, false, "");
		EMUtilsClient.waypoint().addCustom(client, "Mine", x - 20, y, z + 14, 0xFF5555FF, false, "");
		EMUtilsClient.waypoint().addCustom(client, "Farm", x + 4, y, z - 30, 0xFF55FF55, false, "");
		EMUtilsClient.waypoint().addCustom(client, "Yellow gate", x - 6, y, z - 9, 0xFFFFFF55, false, "");
		EMUtilsClient.waypoint().addCustom(client, "Far away", x + 400, y, z + 60, 0xFFAA00AA, false, "");
		EMUtilsClient.waypoint().recordDeath(client, new BlockPos(x + 16, y, z + 12));
	}

	private static void seedOrganization(Minecraft client) {
		if (client.player == null) {
			return;
		}
		for (Waypoint waypoint : EMUtilsClient.waypoint().waypointsForCurrentWorld(client)) {
			String set = switch (waypoint.label()) {
				case "Home base", "Iron farm" -> "Base";
				case "Ancient city entrance with a long name" -> "Far trips";
				default -> null;
			};
			if (set != null) {
				EMUtilsClient.waypoint().update(waypoint.id(), waypoint.label(), waypoint.x(), waypoint.y(), waypoint.z(), waypoint.color(), waypoint.beaconEnabled(), set);
			}
		}
		try {
			// Older by creation time than the Nether waypoint, so the Newest sort tells them apart.
			Thread.sleep(3);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
		}
		// A Nether waypoint that lands about 320 blocks east of the player in the Overworld, and one in the End.
		int netherX = Math.floorDiv(client.player.getBlockX(), 8) + 40;
		int netherZ = Math.floorDiv(client.player.getBlockZ(), 8) - 10;
		EMUtilsClient.waypoint().addCustom(client, WaypointDimensions.NETHER, "Nether hub", netherX, 70, netherZ, 0xFFFF5555, false, "Far trips");
		EMUtilsClient.waypoint().addCustom(client, "minecraft:the_end", "End portal", 0, 64, 0, 0xFFAA55FF, false, "");
	}

	/** Checks the organized list of #105: other dimensions, sets, sort and search. */
	private static void checkWaypointOrganization(Minecraft client, WaypointsScreen screen) {
		WaypointManager manager = EMUtilsClient.waypoint();
		EMUtilsConfig config = EMUtilsClient.config();
		screen.searchForSnapshot("");

		config.setWaypointShowOtherDimensions(false);
		List<String> shown = screen.shownForSnapshot();
		check(!shown.contains("Nether hub") && !shown.contains("End portal"), "waypoints from other dimensions stay out of the list until that is switched on");
		check(manager.renderEntries(client).stream().noneMatch(entry -> entry.waypoint().label().equals("Nether hub")), "...and out of the world");

		config.setWaypointShowOtherDimensions(true);
		shown = screen.shownForSnapshot();
		check(shown.contains("Nether hub") && shown.contains("End portal"), "with other dimensions on, the list has them");
		int netherX = Math.floorDiv(client.player.getBlockX(), 8) + 40;
		int netherZ = Math.floorDiv(client.player.getBlockZ(), 8) - 10;
		WaypointEntry hub = manager.entriesForCurrentWorld(client, true).stream().filter(entry -> entry.waypoint().label().equals("Nether hub")).findFirst().orElse(null);
		check(hub != null && hub.converted() && hub.x() == netherX * 8 && hub.z() == netherZ * 8 && hub.y() == 70, "a Nether waypoint shows in the Overworld at eight times its coordinates, keeping its height");
		WaypointEntry end = manager.entriesForCurrentWorld(client, true).stream().filter(entry -> entry.waypoint().label().equals("End portal")).findFirst().orElse(null);
		check(end != null && !end.placeable() && end.x() == 0 && end.y() == 64, "an End waypoint keeps its own coordinates and has no place in this dimension");
		List<String> inWorld = manager.renderEntries(client).stream().map(entry -> entry.waypoint().label()).toList();
		check(inWorld.contains("Nether hub") && !inWorld.contains("End portal"), "a converted waypoint is shown in the world, an End one is not");

		check(shown.indexOf("# Base") >= 0 && shown.indexOf("# Base") < shown.indexOf("Home base") && shown.indexOf("Home base") < shown.indexOf("# Far trips") && shown.indexOf("# Far trips") < shown.indexOf("# No set"), "waypoints are listed under their set's header, sets alphabetically and the ones in none last: " + shown);

		config.setWaypointSort(WaypointSort.DISTANCE);
		shown = screen.shownForSnapshot();
		check(shown.indexOf("Home base") < shown.indexOf("Iron farm") && shown.indexOf("Nether hub") < shown.indexOf("Ancient city entrance with a long name"), "sorted by distance, the nearer waypoint comes first in its set: " + shown);
		config.setWaypointSort(WaypointSort.NAME);
		shown = screen.shownForSnapshot();
		check(shown.indexOf("Ancient city entrance with a long name") < shown.indexOf("Nether hub"), "sorted by name, A comes before N in its set: " + shown);
		config.setWaypointSort(WaypointSort.NEWEST);
		shown = screen.shownForSnapshot();
		check(shown.indexOf("Nether hub") < shown.indexOf("Ancient city entrance with a long name"), "sorted by newest, the later waypoint comes first in its set: " + shown);
		config.setWaypointSort(WaypointSort.DISTANCE);

		screen.searchForSnapshot("iron");
		check(screen.shownForSnapshot().equals(List.of("# Base", "Iron farm")), "searching for a name narrows the list to the match: " + screen.shownForSnapshot());
		screen.searchForSnapshot("trips");
		shown = screen.shownForSnapshot();
		check(shown.contains("Nether hub") && shown.contains("Ancient city entrance with a long name") && !shown.contains("Home base"), "the search also matches a set's name: " + shown);
		screen.searchForSnapshot("zzz");
		check(screen.shownForSnapshot().isEmpty(), "a search with no match shows nothing");

		screen.searchForSnapshot("");
		WaypointsScreen.setCollapsedForSnapshot("Base", true);
		shown = screen.shownForSnapshot();
		check(shown.contains("# Base") && !shown.contains("Home base") && shown.contains("Nether hub"), "a folded set hides its waypoints and keeps its header: " + shown);
		screen.searchForSnapshot("home");
		check(screen.shownForSnapshot().contains("Home base"), "a search opens the folded sets it finds something in");
		screen.searchForSnapshot("");
		WaypointsScreen.setCollapsedForSnapshot("Base", false);

		Waypoint home = manager.waypointsForCurrentWorld(client).stream().filter(waypoint -> waypoint.label().equals("Home base")).findFirst().orElse(null);
		check(home != null && manager.update(home.id(), home.label(), home.x(), home.y(), home.z(), home.color(), home.beaconEnabled(), "Places") && home.set().equals("Places"), "editing a waypoint changes its set");
		if (home != null) {
			manager.update(home.id(), home.label(), home.x(), home.y(), home.z(), home.color(), home.beaconEnabled(), "Base");
		}
	}

	/** Turns the player toward the waypoint called {@code label}, plus {@code extraYaw} degrees. */
	private static void faceWaypoint(Minecraft client, String label, float extraYaw) {
		if (client.player == null) {
			return;
		}
		for (Waypoint waypoint : EMUtilsClient.waypoint().waypointsForCurrentWorld(client)) {
			if (waypoint.label().equals(label)) {
				double dx = waypoint.x() + 0.5D - client.player.getX();
				double dy = waypoint.y() + 1.25D - client.player.getEyeY();
				double dz = waypoint.z() + 0.5D - client.player.getZ();
				client.player.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)) + extraYaw);
				client.player.setXRot((float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
				return;
			}
		}
	}

	/** Adds a few waypoints around the player, one hidden and one with its beacon on, to show the list. */
	private static void seedWaypoints(Minecraft client) {
		if (client.player == null) {
			return;
		}
		int x = client.player.getBlockX();
		int y = client.player.getBlockY();
		int z = client.player.getBlockZ();
		String[] names = {"Home base", "Iron farm", "Stronghold", "Ancient city entrance with a long name"};
		int[] colors = {0xFF55FF55, 0xFFFFAA55, 0xFF55FFFF, 0xFFFF55FF};
		int[][] offsets = {{12, 0, -30}, {-220, -8, 140}, {1480, -40, -2210}, {-640, -52, 90}};
		for (int i = 0; i < names.length; i++) {
			EMUtilsClient.waypoint().addCustom(client, names[i], x + offsets[i][0], y + offsets[i][1], z + offsets[i][2], colors[i], i == 1, "");
			try {
				// The list is ordered by creation time in milliseconds, so keep each waypoint's apart.
				Thread.sleep(3);
			} catch (InterruptedException exception) {
				Thread.currentThread().interrupt();
			}
		}
		List<Waypoint> waypoints = EMUtilsClient.waypoint().waypointsForCurrentWorld(client);
		if (waypoints.size() > 2) {
			EMUtilsClient.waypoint().toggleHidden(waypoints.get(2).id());
		}
	}

	private static final String TEST_PACK = "EMUtils Snapshot Pack";
	/** The mod's own icon stands in for a pack's Modrinth icon, so the card's icon is captured too (#115). */
	private static final UiLoadingOverlay.Icon TEST_PACK_ICON = new UiLoadingOverlay.Icon(HubIcons.PACKAGE, Identifier.fromNamespaceAndPath("emutils", "icon.png"), 128, 128);

	/** A resource pack folder with just a pack.mcmeta, enough for Minecraft to list and load it. */
	private static void writeTestPack(Minecraft client) {
		try {
			Path folder = ResourcePackController.folder(client, PackType.RESOURCE).resolve(TEST_PACK);
			Files.createDirectories(folder);
			Files.writeString(folder.resolve("pack.mcmeta"), "{\"pack\":{\"description\":\"EMUtils UI snapshot test\",\"min_format\":65,\"max_format\":999}}");
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not write the snapshot test pack.", exception);
		}
	}

	/** A folder of its own inside the minescript folder, so the test never touches real scripts. */
	private static final String TEST_SCRIPT_FOLDER = "emutils_snapshot";
	private static final int SCRIPTS_CLEANUP_STEP = 130;
	private static List<String> shortcutsBefore = List.of();
	private static java.util.Set<String> massDropBefore = java.util.Set.of();
	private static int sliderCardX;
	private static final List<Integer> sliderScales = new java.util.ArrayList<>();
	private static final String EDIT_EXPECTED = "def greet(name):\n    print(\"hi\")\ngreet(1)";
	private static @Nullable String savedMinescriptConfig;

	private static String readMinescriptConfig() {
		try {
			return Files.readString(MinescriptCompat.scriptsDir().resolve("config.txt"));
		} catch (IOException exception) {
			return "";
		}
	}

	private static void writeMinescriptConfig(String text) {
		try {
			Files.writeString(MinescriptCompat.scriptsDir().resolve("config.txt"), text);
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not write the snapshot Minescript config.", exception);
		}
	}

	private static void deleteQuietly(Path file) {
		try {
			Files.deleteIfExists(file);
		} catch (IOException ignored) {
			// Checked by the step that follows.
		}
	}

	private static void writeTestScripts() {
		Path folder = MinescriptCompat.scriptsDir().resolve(TEST_SCRIPT_FOLDER);
		try {
			Files.createDirectories(folder.resolve("tools"));
			Files.writeString(folder.resolve("hello.py"), """
				import minescript

				# Greets the player and says where they stand.
				def greet(name):
				    x, y, z = minescript.player_position()
				    minescript.echo(f"Hello {name}! You're at {int(x)}, {int(y)}, {int(z)}.")
				    return True

				for step in range(3):
				\tgreet("world")  # a tab-indented line
				""");
			Files.writeString(folder.resolve("tools/fly_toggle.py"), "import minescript\n\nminescript.execute(\"/fly\")\n");
			Files.writeString(folder.resolve("tools/auto_farm.py"), "import time\n\nwhile True:\n    time.sleep(0.1)\n");
			Files.writeString(folder.resolve("edit.py"), "");
			Files.writeString(folder.resolve("broken.py"), "x = 1\nprint(undefined_name)\n");
			// Leaves a marker next to itself, so the snapshot can check that it ran.
			Files.writeString(folder.resolve("tools/marker.py"), "open(__file__[:-3] + \".marker\", \"w\").write(\"ok\")\n");
			Files.writeString(folder.resolve("legacy.pyj"), "# read-only in EMUtils\n");
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not write the snapshot test scripts.", exception);
		}
	}

	private static void deleteTestScripts() {
		Path folder = MinescriptCompat.scriptsDir().resolve(TEST_SCRIPT_FOLDER);
		if (!Files.isDirectory(folder)) {
			return;
		}
		try (Stream<Path> paths = Files.walk(folder)) {
			for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
				Files.delete(path);
			}
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not delete the snapshot test scripts.", exception);
		}
	}

	private static Path testScript(String relativePath) {
		return MinescriptCompat.scriptsDir().resolve(TEST_SCRIPT_FOLDER).resolve(relativePath);
	}

	private static String readTestScript(String relativePath) {
		try {
			return Files.readString(testScript(relativePath));
		} catch (IOException exception) {
			return "";
		}
	}

	/** Ctrl+A; 26.3 reads shortcuts from the key's layout character, so the event carries it too. */
	private static KeyEvent selectAll() {
		return VersionedInput.keyEvent(InputConstants.KEY_A, 'a', InputConstants.MOD_CONTROL);
	}

	/** How the search sees the first slot of the screen holding {@code item}, or NONE if there's none. */
	/** Moves the mouse to a point on a container screen's panel. */
	private static void pointAt(Minecraft client, AbstractContainerScreen<?> screen, int[] point) {
		HandledScreenAccessor panel = (HandledScreenAccessor) screen;
		double guiScale = client.getWindow().getGuiScale();
		net.emutils.client.mixin.MouseAccess mouse = (net.emutils.client.mixin.MouseAccess) client.mouseHandler;
		client.setLastInputType(net.minecraft.client.InputType.MOUSE);
		mouse.emutils$setX((panel.emutils$getLeftPos() + point[0] + 0.5) * guiScale);
		mouse.emutils$setY((panel.emutils$getTopPos() + point[1] + 0.5) * guiScale);
	}

	private static void clickPanel(AbstractContainerScreen<?> screen, int[] point, int button) {
		HandledScreenAccessor panel = (HandledScreenAccessor) screen;
		MouseButtonEvent click = new MouseButtonEvent(panel.emutils$getLeftPos() + point[0], panel.emutils$getTopPos() + point[1], new MouseButtonInfo(button, 0));
		screen.mouseClicked(click, false);
		screen.mouseReleased(click);
	}

	private static boolean hasSortButton(Minecraft client, boolean expected) {
		return MinecraftClientCompat.screen(client) instanceof ContainerScreen screen
			&& (EMUtilsClient.inventoryTools().containerSortButtonForSnapshot(client, screen) != null) == expected;
	}

	private static void clickFirstSlot(Minecraft client) {
		client.gameMode.handleContainerInput(client.player.containerMenu.containerId, 0, 0, ContainerInput.PICKUP, client.player);
	}

	/** Has the server open a chest screen, as its plugins do, with or without filler panes; a menu undoes every click. */
	private static void openFromServer(Minecraft client, Component title, boolean filler, boolean menu) {
		IntegratedServer server = client.getSingleplayerServer();
		java.util.UUID id = client.player.getUUID();
		server.execute(() -> {
			net.minecraft.world.SimpleContainer items = new net.minecraft.world.SimpleContainer(27);
			for (int slot = 0; slot < 27; slot++) {
				if (filler) {
					ItemStack pane = new ItemStack(Items.IRON_BARS);
					pane.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal(" "));
					items.setItem(slot, pane);
				}
			}
			items.setItem(0, new ItemStack(Items.DIAMOND, 3));
			items.setItem(13, new ItemStack(Items.NETHER_STAR));
			server.getPlayerList().getPlayer(id).openMenu(new net.minecraft.world.SimpleMenuProvider(
				(containerId, inventory, player) -> new net.minecraft.world.inventory.ChestMenu(net.minecraft.world.inventory.MenuType.GENERIC_9x3, containerId, inventory, items, 3) {
					@Override
					public void clicked(int slotId, int button, ContainerInput input, net.minecraft.world.entity.player.Player clicker) {
						if (!menu) {
							super.clicked(slotId, button, input, clicker);
						}
					}
				}, title));
		});
	}

	private static InventorySearch.Match searchMatch(AbstractContainerScreen<?> screen, Item item) {
		for (Slot slot : screen.getMenu().slots) {
			if (slot.getItem().is(item)) {
				return InventorySearch.match(slot.getItem());
			}
		}
		return InventorySearch.Match.NONE;
	}

	/** A system message as the server would send it, through the game's own handling, so mods' message events see it. */
	private static void serverMessage(Minecraft client, String text) {
		if (client.getConnection() != null) {
			client.getConnection().handleSystemChat(new net.minecraft.network.protocol.game.ClientboundSystemChatPacket(Component.literal(text), false));
		}
	}

	/** A chest with something solid above it won't open, and the terrain differs between Minecraft versions. */
	private static void clearAbove(Minecraft client, BlockPos pos) {
		BlockPos above = pos.above();
		command(client, "setblock " + above.getX() + " " + above.getY() + " " + above.getZ() + " minecraft:air");
	}

	private static void press(Screen screen, int key, int modifiers) {
		screen.keyPressed(VersionedInput.keyEvent(key, 0, modifiers));
	}

	private static void type(Screen screen, String text) {
		text.codePoints().forEach(codepoint -> screen.charTyped(VersionedInput.characterEvent(codepoint)));
	}

	/**
	 * A screenshot arriving between a frame and a click refreshes the gallery's list; clicking the first
	 * tile drawn in that frame must still open that screenshot, not whichever moved into its place (#143).
	 */
	private static void checkGalleryClickAfterRefresh(Minecraft client, GalleryScreen screen) {
		GalleryScreen.TileForSnapshot tile = screen.firstTileForSnapshot();
		if (tile == null) {
			check(false, "the gallery drew a tile to click");
			return;
		}
		Path copy = tile.path().resolveSibling("emutils-snapshot-newest.png");
		try {
			Files.copy(tile.path(), copy, StandardCopyOption.REPLACE_EXISTING);
			Files.setLastModifiedTime(copy, FileTime.fromMillis(System.currentTimeMillis() + 60_000L));
			screen.refreshForSnapshot();
			MouseButtonInfo left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
			screen.mouseClicked(new MouseButtonEvent(tile.x(), tile.y(), left), false);
			screen.mouseReleased(new MouseButtonEvent(tile.x(), tile.y(), left));
			check(tile.path().equals(screen.previewForSnapshot()), "a gallery click right after a new screenshot opens the screenshot that was clicked (" + screen.previewForSnapshot() + ")");
		} catch (IOException exception) {
			check(false, "the gallery click check could set up its screenshot: " + exception);
		} finally {
			screen.closePreviewForSnapshot();
			try {
				Files.deleteIfExists(copy);
			} catch (IOException ignored) {
			}
			screen.refreshForSnapshot();
		}
	}

	/** Text fields keep emoji (surrogate pairs) whole when placing the caret, deleting and cutting (#143). */
	private static void checkTextFieldSurrogates() {
		String emoji = new String(Character.toChars(0x1F600));
		UiTextField field = new UiTextField(new Object(), 32);
		field.setFocused(true);
		field.setText("a" + emoji + "b");
		field.select(2, 2);
		field.charTyped(VersionedInput.characterEvent('X'), () -> {
		});
		check(field.text().equals("aX" + emoji + "b"), "a caret placed inside an emoji moves before it");
		field.select(5, 5);
		field.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_BACKSPACE, 0, 0), () -> {
		});
		field.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_BACKSPACE, 0, 0), () -> {
		});
		check(field.text().equals("aX"), "Backspace removes a whole emoji");
		field.setFocused(false);
		UiTextField short_ = new UiTextField(new Object(), 3);
		short_.setText(emoji + emoji);
		check(short_.text().equals(emoji), "the length limit doesn't cut an emoji in half");
	}

	private static long configModified() {
		try {
			return Files.getLastModifiedTime(EMUtilsPaths.configFile()).toMillis();
		} catch (IOException exception) {
			return -1L;
		}
	}

	private static String hexColors(List<Integer> colors) {
		return colors.stream().map(color -> String.format(Locale.ROOT, "#%08X", color)).toList().toString();
	}

	/** Runs a command as the player; the test world is created with commands allowed. */
	/** The kinds in a comma separated list, sorted by name. */
	private static String sortedKinds(String kinds) {
		return String.join(", ", java.util.Arrays.stream(kinds.split(", ")).sorted().toList());
	}

	private static void command(Minecraft client, String command) {
		if (client.getConnection() != null) {
			client.getConnection().sendCommand(command);
		}
	}

	/** Absolute coordinates, as command text, of a block offset from where the quick wins section began. */
	private static String at(int dx, int dy, int dz) {
		return (quickWinsOrigin.getX() + dx) + " " + (quickWinsOrigin.getY() + dy) + " " + (quickWinsOrigin.getZ() + dz);
	}

	private static void openSheetAndCapture(Minecraft client, String featureId, String label) {
		if (stepTicks == 1) {
			SettingsScreen settings = new SettingsScreen(null);
			client.gui.setScreen(settings);
			settings.openSheet(featureId);
		}
		captureAfter(client, 20, label);
	}

	/** Takes a screenshot the frame after a lightning bolt shows up, while it still flashes. */
	private static void captureLightning(Minecraft client, String label) {
		boolean bolt = false;
		for (Entity entity : client.level.entitiesForRendering()) {
			if (entity instanceof LightningBolt) {
				bolt = true;
				break;
			}
		}
		if (bolt && lightningSeenAt < 0) {
			lightningSeenAt = stepTicks;
		}
		if (lightningSeenAt >= 0 && stepTicks > lightningSeenAt) {
			lightningSeenAt = -1;
			grab(client, label);
			next();
		} else if (stepTicks > 200) {
			check(false, "a summoned lightning bolt showed up for: " + label);
			lightningSeenAt = -1;
			next();
		}
	}

	/** The value of the Look-At Info line labeled {@code labelKey}, or an empty string. */
	private static String lookAtValue(LookAtInfoData data, String labelKey) {
		for (HudOverlayLine line : data.lines()) {
			if (line.labelKey().equals(labelKey)) {
				return line.value();
			}
		}
		return "";
	}

	/**
	 * Looks up a player who has a provider's cape, trying again a few times when the lookup finds none: the
	 * lookups are live, and a provider times out now and then (#252). Returns the provider, or null if none of
	 * the tries found one.
	 */
	private static @Nullable String resolveCapeForSnapshot(GameProfile profile) {
		String provider = null;
		for (int attempt = 0; attempt < 3 && provider == null; attempt++) {
			if (attempt > 0) {
				try {
					Thread.sleep(1000L);
				} catch (InterruptedException exception) {
					Thread.currentThread().interrupt();
					return null;
				}
			}
			provider = CustomCapeManager.resolveForSnapshot(profile);
		}
		return provider;
	}

	private static void check(boolean passed, String what) {
		if (passed) {
			EMUtilsClient.LOGGER.info("EMUtils UI snapshot check passed: {}", what);
		} else {
			EMUtilsClient.LOGGER.error("EMUtils UI snapshot check FAILED: {}", what);
		}
	}

	/** Moves on once the condition holds, or after the timeout with a failed check. */
	private static void waitForCheck(boolean condition, int timeoutTicks, String what) {
		if (condition || stepTicks >= timeoutTicks) {
			check(condition, what + " (" + stepTicks + " ticks)");
			next();
		}
	}

	private static void deleteTestPack(Minecraft client) {
		try {
			Path folder = ResourcePackController.folder(client, PackType.RESOURCE).resolve(TEST_PACK);
			Files.deleteIfExists(folder.resolve("pack.mcmeta"));
			Files.deleteIfExists(folder);
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not delete the snapshot test pack.", exception);
		}
	}

	private static void search(Minecraft client, String text) {
		if (client.options.guiScale().get() != 2) {
			client.options.guiScale().set(2);
			client.resizeGui();
		}
		if (MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
			screen.searchFor(text);
		}
		next();
	}

	private static void pickColor(Minecraft client) {
		if (stepTicks < SETTLE_TICKS) {
			return;
		}
		if (MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
			screen.openColorPickerInSheet();
		}
		next();
	}

	private static void closeScreen(Minecraft client) {
		if (MinecraftClientCompat.screen(client) instanceof SettingsScreen screen) {
			screen.onClose();
		}
		next();
	}

	/** Checks that the close animation hands back to the game instead of leaving the screen open. */
	private static void waitForClose(Minecraft client) {
		if (MinecraftClientCompat.screen(client) instanceof SettingsScreen) {
			if (stepTicks > 40) {
				EMUtilsClient.LOGGER.error("EMUtils UI snapshot: the settings screen did not close");
				next();
			}
			return;
		}
		EMUtilsClient.LOGGER.info("EMUtils UI snapshot: settings screen closed after {} ticks", stepTicks);
		next();
	}

	private static void capture(Minecraft client, String label) {
		captureAfter(client, SETTLE_TICKS, label);
	}

	private static void captureAfter(Minecraft client, int ticks, String label) {
		if (stepTicks < ticks) {
			return;
		}
		grab(client, label);
		next();
	}

	private static boolean screenshotMessageChecked;

	private static String screenshotName(String label) {
		String slug = label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
		return String.format(Locale.ROOT, "%03d-%s.png", step, slug);
	}

	/** The average brightness, 0 to 255, of the middle of a screenshot this step saved a moment ago; -1 if it's not there. */
	private static int savedBrightness(Minecraft client, String label) {
		java.nio.file.Path file = client.gameDirectory.toPath().resolve("screenshots").resolve(screenshotName(label));
		try (java.io.InputStream in = java.nio.file.Files.newInputStream(file); com.mojang.blaze3d.platform.NativeImage image = com.mojang.blaze3d.platform.NativeImage.read(in)) {
			long sum = 0;
			int count = 0;
			for (int y = image.getHeight() / 4; y < image.getHeight() * 3 / 4; y += 8) {
				for (int x = image.getWidth() / 4; x < image.getWidth() * 3 / 4; x += 8) {
					int pixel = image.getPixel(x, y);
					sum += ((pixel >> 16 & 255) + (pixel >> 8 & 255) + (pixel & 255)) / 3;
					count++;
				}
			}
			return (int) (sum / count);
		} catch (java.io.IOException exception) {
			return -1;
		}
	}

	/** Saves a screenshot named after the step and {@code label}, replacing one from an earlier run. */
	private static void grab(Minecraft client, String label) {
		String name = screenshotName(label);
		EMUtilsClient.LOGGER.info("EMUtils UI snapshot: {} ({})", label, name);
		Screenshot.grab(client.gameDirectory, name, client.gameRenderer.mainRenderTarget(), 1, message -> {
			// What the game would put in chat; the snapshots keep it out of the pictures. With the Screenshot Helper on it is EMUtils' own message with its buttons.
			if (!screenshotMessageChecked) {
				screenshotMessageChecked = true;
				String text = message.getString();
				check(EMUtilsClient.config().screenshotHelper() == text.contains("[Copy]"), "a screenshot's chat message is EMUtils' own, with its buttons, when the Screenshot Helper is on (" + text + ")");
			}
		});
	}

	/**
	 * Deletes this range's screenshots from earlier runs, so each screen is taken fresh: the gallery
	 * check needs its screenshot to be new, not a file it already listed.
	 */
	private static void clearOldSnapshots(Minecraft client) {
		int first = step;
		Path folder = client.gameDirectory.toPath().resolve("screenshots");
		if (!Files.isDirectory(folder)) {
			return;
		}
		try (Stream<Path> files = Files.list(folder)) {
			for (Path file : files.toList()) {
				String name = file.getFileName().toString();
				if (!name.matches("\\d{3}-.*\\.png")) {
					continue;
				}
				int fileStep = Integer.parseInt(name.substring(0, 3));
				if (fileStep >= first && fileStep <= LAST_STEP) {
					Files.deleteIfExists(file);
				}
			}
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("EMUtils UI snapshot: couldn't clear old screenshots", exception);
		}
	}

	private static void finish(Minecraft client) {
		EMUtilsClient.LOGGER.info("EMUtils UI snapshots done; stopping Minecraft.");
		enabled = false;
		client.stop();
	}

	/** Presses the Options screen's Resource Packs button with Enter, which runs its real press handler. */
	private static void pressResourcePacks(Minecraft client) {
		Screen screen = MinecraftClientCompat.screen(client);
		if (screen == null) {
			return;
		}
		Component label = Component.translatable("options.resourcepack");
		for (GuiEventListener child : screen.children()) {
			if (child instanceof Button button && button.getMessage().equals(label)) {
				screen.setFocused(button);
				screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_RETURN, 0, 0));
				return;
			}
		}
		EMUtilsClient.LOGGER.warn("EMUtils UI snapshot: no Resource Packs button on {}", screenName(client));
	}

	private static void escape(Minecraft client) {
		Screen screen = MinecraftClientCompat.screen(client);
		if (screen != null) {
			screen.keyPressed(VersionedInput.keyEvent(InputConstants.KEY_ESCAPE, 0, 0));
		}
	}

	private static String screenName(Minecraft client) {
		Screen screen = MinecraftClientCompat.screen(client);
		return screen == null ? "no screen" : screen.getClass().getSimpleName();
	}

	private static @Nullable EditBox chatInput(Screen screen) {
		for (var child : screen.children()) {
			if (child instanceof EditBox box && box.getY() >= screen.height - 20) {
				return box;
			}
		}
		return null;
	}

	private static boolean chatInputFocused(Screen screen) {
		EditBox input = chatInput(screen);
		return input != null && screen.getFocused() == input && input.isFocused();
	}

	/** The corner of the chunk you're in, at a height where its section has blocks. */
	private static BlockPos biomePatch(Minecraft client) {
		return new BlockPos(client.player.getBlockX() >> 4 << 4, 31, client.player.getBlockZ() >> 4 << 4);
	}

	private static void chatClick(Screen screen, double x, double y) {
		ScreenMouse.click(screen, new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)));
	}

	/** The chat screen's search box (#287), or null. */
	private static @Nullable ChatSearchBox chatSearchBox(Minecraft client) {
		if (MinecraftClientCompat.screen(client) instanceof net.minecraft.client.gui.screens.ChatScreen screen) {
			for (var child : screen.children()) {
				if (child instanceof ChatSearchBox box) {
					return box;
				}
			}
		}
		return null;
	}

	/** Hover Transfer: Shift + left press on {@code slot} when {@code press}, else a Shift + left drag onto it. */
	static void hoverDrag(AbstractContainerScreen<?> screen, net.minecraft.world.inventory.Slot slot, boolean press) {
		HandledScreenAccessor panel = (HandledScreenAccessor) screen;
		MouseButtonInfo shiftLeft = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1);
		double x = panel.emutils$getLeftPos() + slot.x + 8;
		double y = panel.emutils$getTopPos() + slot.y + 8;
		if (press) {
			ScreenMouse.click(screen, new MouseButtonEvent(x, y, shiftLeft));
		} else {
			ScreenMouse.drag(screen, new MouseButtonEvent(x, y, shiftLeft), 1.0D, 1.0D);
		}
	}

	private static void next() {
		step++;
		stepTicks = 0;
	}
}
