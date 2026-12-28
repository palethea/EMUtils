package net.emutils.client.emutils.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.chat.ChatFeaturesRefresher;
import net.emutils.client.emutils.capes.CapeSource;
import net.emutils.client.emutils.capes.CustomCapeManager;
import net.emutils.client.emutils.compat.XaeroMapIntegration;
import net.emutils.client.emutils.waypoint.WaypointCoordinateFormat;
import net.emutils.client.emutils.hud.ArmorStatusDisplay;
import net.emutils.client.emutils.hud.HudOverlayAnchor;
import net.emutils.client.emutils.hud.HudTextShadow;
import net.emutils.client.emutils.hud.KeystrokesStyle;
import net.emutils.client.emutils.map.MapLoadSpeed;
import net.emutils.client.emutils.map.MinimapShape;
import net.emutils.client.emutils.map.RadarGroup;
import net.emutils.client.emutils.map.RadarIcon;
import net.emutils.client.emutils.map.MinimapZoom;
import net.emutils.client.emutils.hud.HudFont;
import net.emutils.client.emutils.waypoint.WaypointReachAction;
import net.emutils.client.emutils.waypoint.WaypointShareFormat;
import net.emutils.client.emutils.waypoint.WaypointSort;
import net.emutils.client.emutils.hud.HudStyle;
import net.emutils.client.emutils.hud.ScoreboardTitleAlignment;
import net.emutils.client.emutils.hud.TabListPing;
import net.emutils.client.emutils.hud.TabListSort;
import net.emutils.client.emutils.hud.layout.HudCustomLayoutEntry;
import net.emutils.client.emutils.hud.layout.HudElementId;
import net.emutils.client.emutils.hud.layout.HudLayoutConfig;
import net.emutils.client.emutils.hud.layout.HudLayoutManager;
import net.emutils.client.emutils.hud.layout.HudLayoutMode;
import net.emutils.client.emutils.inventory.BoundSlotColor;
import net.emutils.client.emutils.inventory.InventorySortMode;
import net.emutils.client.emutils.inventory.InventorySortSpeed;
import net.emutils.client.emutils.inventory.SlotLockColor;
import net.emutils.client.emutils.inventory.SlotLockStyle;
import net.emutils.client.emutils.screenshot.ScreenshotGallerySort;
import net.emutils.client.emutils.tweaks.AntiDurabilityUnit;
import net.emutils.client.emutils.tweaks.AutoToolEnchantment;
import net.emutils.client.emutils.tweaks.AutoToolMode;
import net.emutils.client.emutils.tweaks.FreeCameraHudMode;
import net.emutils.client.emutils.gui.ui.UiCodeFont;
import net.emutils.client.emutils.gui.ui.UiFontFamily;
import net.emutils.client.emutils.gui.ui.UiMotion;
import net.emutils.client.emutils.util.AtomicFiles;
import net.emutils.client.emutils.util.DataFiles;
import net.emutils.client.emutils.util.EMUtilsPaths;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

public final class EMUtilsConfig implements HudLayoutConfig {
	public static final int RECONNECT_DELAY_MIN = 5;
	public static final int RECONNECT_DELAY_MAX = 15;
	public static final int RECONNECT_MAX_TRIES_MIN = 3;
	public static final int RECONNECT_MAX_TRIES_MAX = 15;
	public static final int SCREENSHOT_MAX_COUNT_MIN = 50;
	public static final int SCREENSHOT_MAX_COUNT_MAX = 500;
	public static final int DEATH_WAYPOINT_KEEP_MIN = 1;
	public static final int DEATH_WAYPOINT_KEEP_MAX = 10;
	public static final int DEATH_WAYPOINT_KEEP_DEFAULT = 3;
	public static final int DEATH_WAYPOINT_OPACITY_MIN = 25;
	public static final int DEATH_WAYPOINT_OPACITY_MAX = 100;
	public static final int DEATH_WAYPOINT_SIZE_MIN = 25;
	public static final int DEATH_WAYPOINT_SIZE_MAX = 100;
	/** The choices for the waypoint max distance, in blocks; 0 is no limit. */
	public static final List<Integer> WAYPOINT_MAX_DISTANCES = List.of(0, 100, 250, 500, 1000, 2500, 5000);
	public static final int HUD_BACKGROUND_OPACITY_MIN = 25;
	public static final int HUD_BACKGROUND_OPACITY_MAX = 100;
	public static final int INVENTORY_PREVIEW_OPACITY_MIN = 25;
	public static final int INVENTORY_PREVIEW_OPACITY_MAX = 100;
	public static final int HUD_LAYOUT_SCALE_MIN = HudLayoutManager.LAYOUT_SCALE_MIN;
	public static final int HUD_LAYOUT_SCALE_MAX = HudLayoutManager.LAYOUT_SCALE_MAX;
	public static final int ZOOM_AMOUNT_MIN = 2;
	public static final int ZOOM_AMOUNT_MAX = 10;
	public static final int ZOOM_SCROLL_AMOUNT_MAX = 100;
	public static final int ZOOM_TRANSITION_SPEED_MIN = 4;
	public static final int ZOOM_TRANSITION_SPEED_MAX = 40;
	public static final int ZOOM_OUT_SPEED_MIN = 10;
	public static final int ZOOM_OUT_SPEED_MAX = 30;
	public static final int CHAT_MENTION_VOLUME_MIN = 0;
	public static final int CHAT_MENTION_VOLUME_MAX = 100;
	/** Chat History (#287): how many messages chat keeps, in steps of 100; vanilla keeps 100. */
	public static final int CHAT_HISTORY_MIN = 100;
	public static final int CHAT_HISTORY_MAX = 2000;
	public static final int CHAT_HISTORY_DEFAULT = 1000;
	public static final int DUPLICATE_MESSAGE_WINDOW_MIN = 30;
	public static final int DUPLICATE_MESSAGE_WINDOW_MAX = 120;
	public static final int PACK_MANAGER_SEARCH_LIMIT_MIN = 5;
	public static final int PACK_MANAGER_SEARCH_LIMIT_MAX = 50;
	public static final int FULLBRIGHT_STRENGTH_MIN = 1;
	public static final int FULLBRIGHT_STRENGTH_MAX = 100;
	public static final int FREE_CAMERA_BOOST_MULTIPLIER_MIN = 1;
	public static final int FREE_CAMERA_BOOST_MULTIPLIER_MAX = 10;
	public static final int FREE_CAMERA_SPEED_DEFAULT = 100;
	public static final int FREE_CAMERA_SPEED_MIN = 10;
	public static final int FREE_CAMERA_SPEED_MAX = 500;
	public static final int FREE_CAMERA_FOV_DEFAULT = 70;
	public static final int FREE_CAMERA_FOV_MIN = 30;
	public static final int FREE_CAMERA_FOV_MAX = 110;
	public static final int ANTI_DURABILITY_THRESHOLD_MIN = 1;
	public static final int ANTI_DURABILITY_THRESHOLD_MAX = 100;
	public static final int ANTI_DURABILITY_PROTECT_AT_DEFAULT = 5;
	public static final int ANTI_DURABILITY_WARN_AT_DEFAULT = 20;
	public static final int BEACON_RADIUS_RANGE_MIN = 2;
	public static final int BEACON_RADIUS_RANGE_MAX = 32;
	public static final int BEACON_RADIUS_GRID_SPACING_MIN = 4;
	public static final int BEACON_RADIUS_GRID_SPACING_MAX = 32;
	public static final int BEACON_RADIUS_GRID_SPACING_DEFAULT = 16;
	public static final int LOW_SHIELD_AMOUNT_MIN = 10;
	public static final int LOW_SHIELD_AMOUNT_MAX = 100;
	public static final int LOW_SHIELD_AMOUNT_DEFAULT = 40;
	public static final int LOW_TOTEM_AMOUNT_MIN = 10;
	public static final int LOW_TOTEM_AMOUNT_MAX = 100;
	public static final int LOW_TOTEM_AMOUNT_DEFAULT = 40;
	public static final int SMALL_TOTEM_SIZE_MIN = 20;
	public static final int SMALL_TOTEM_SIZE_MAX = 80;
	public static final int SMALL_TOTEM_SIZE_DEFAULT = 50;
	public static final int BEACON_RADIUS_LINE_WIDTH_MIN = 1;
	public static final int BEACON_RADIUS_LINE_WIDTH_MAX = 5;
	public static final int LIGHT_LEVEL_RANGE_MIN = 8;
	/** The entity radar's icon size (#224), in GUI pixels, and how far above or below it fades and hides entities, in blocks. */
	public static final int MAP_RADAR_ICON_SIZE_MIN = 6;
	public static final int MAP_RADAR_ICON_SIZE_MAX = 12;
	public static final int MAP_RADAR_ICON_SIZE_DEFAULT = 8;
	public static final int MAP_RADAR_FADE_MAX = 32;
	public static final int MAP_RADAR_FADE_DEFAULT = 6;
	public static final int MAP_RADAR_HIDE_MIN = 8;
	public static final int MAP_RADAR_HIDE_MAX = 128;
	public static final int MAP_RADAR_HIDE_DEFAULT = 24;
	public static final int LIGHT_LEVEL_RANGE_MAX = 32;
	public static final int LIGHT_LEVEL_RANGE_DEFAULT = 24;
	public static final int HOTBAR_SLOT_MIN = 1;
	public static final int HOTBAR_SLOT_MAX = 9;
	/** Every hotbar slot, as the bits of Auto Tool's Hotbar Slots. */
	public static final int AUTO_TOOL_HOTBAR_SLOTS_ALL = 0x1FF;
	public static final int UI_ACCENT_DEFAULT = 0xFF16A058;
	/** The Keystrokes overlay's own pressed-key color, used when it doesn't follow the menu accent. */
	public static final int KEYSTROKES_PRESSED_COLOR_DEFAULT = 0xFF2F6FD6;
	public static final int ARMOR_STATUS_LOW_PERCENT_DEFAULT = 10;
	public static final int ARMOR_STATUS_LOW_PERCENT_MIN = 1;
	public static final int ARMOR_STATUS_LOW_PERCENT_MAX = 50;
	public static final int ITEM_PICKUP_LOG_DURATION_MIN = 2;
	public static final int ITEM_PICKUP_LOG_DURATION_MAX = 15;
	public static final int ITEM_PICKUP_LOG_DURATION_DEFAULT = 5;
	public static final int ITEM_PICKUP_LOG_LINES_MIN = 1;
	public static final int ITEM_PICKUP_LOG_LINES_MAX = 10;
	public static final int ITEM_PICKUP_LOG_LINES_DEFAULT = 5;
	public static final int BLOCK_OUTLINE_THICKNESS_MIN = 1;
	public static final int BLOCK_OUTLINE_THICKNESS_MAX = 10;
	public static final int BLOCK_OUTLINE_THICKNESS_DEFAULT = 3;
	public static final int BLOCK_OUTLINE_OPACITY_DEFAULT = 80;
	public static final int BLOCK_OUTLINE_FILL_OPACITY_DEFAULT = 20;
	public static final int TAB_LIST_ROW_HEIGHT_DEFAULT = 10;
	public static final int TAB_LIST_ROW_HEIGHT_MIN = 9;
	public static final int TAB_LIST_ROW_HEIGHT_MAX = 18;
	public static final int TAB_LIST_MAX_COLUMNS_MAX = 6;
	public static final int UI_CODE_SIZE_MIN = 80;
	public static final int UI_CODE_SIZE_MAX = 150;
	public static final int UI_TEXT_SIZE_MIN = 90;
	public static final int UI_TEXT_SIZE_MAX = 125;
	public static final int UI_PANEL_OPACITY_MIN = 50;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	/** The names settings are saved under, to recognise an EMUtils config among other JSON. */
	private static final Set<String> SETTING_NAMES = Arrays.stream(EMUtilsConfig.class.getDeclaredFields())
		.filter(field -> !Modifier.isStatic(field.getModifiers()) && !Modifier.isTransient(field.getModifiers()))
		.map(Field::getName)
		.collect(Collectors.toUnmodifiableSet());
	private static final long SAVE_DELAY_MILLIS = 1000L;
	/** Unsaved changes; transient, so they're not part of the saved config. */
	private transient boolean dirty;
	private transient long lastChangeMillis;
	/** The file this config is saved to: {@code config.json} for the Default profile, or another profile's file (#89). */
	private transient @Nullable Path file;
	private static final int DEFAULT_DEATH_WAYPOINT_SIZE = 50;
	private static final float LEGACY_SIZE_REFERENCE_PERCENT = 15.0F;

	// Settings are saved under their field names. Never change a setting's type under the same name
	// (a Boolean becoming an object, say): configs and profiles written before would then fail to load
	// as a whole. Give the new type a new name and migrate the old value in applyDefaults instead.
	private Boolean autoReconnect = Boolean.TRUE;
	private Boolean autoReconnectUnlimitedTries = Boolean.FALSE;
	private Boolean screenshotHelper = Boolean.TRUE;
	private Boolean screenshotAutoCopy = Boolean.FALSE;
	private Boolean screenshotMetadataSaver = Boolean.TRUE;
	private Boolean screenshotGalleryDeleteConfirmation = Boolean.TRUE;
	private String screenshotGallerySort = ScreenshotGallerySort.NEWEST_FIRST.name();
	/** The Chat Features main toggle; null in configs from before it existed, then derived on load. */
	private Boolean chatFeaturesEnabled;
	private Boolean copyChat = Boolean.TRUE;
	private Boolean copyChatFormatting = Boolean.FALSE;
	private Boolean copyChatFeedback = Boolean.TRUE;
	private Boolean chatTimestamps = Boolean.FALSE;
	private Boolean chatTimestamp24Hour = Boolean.TRUE;
	private Boolean smartChatFilters = Boolean.FALSE;
	private Boolean duplicateMessageTimeWindow = Boolean.FALSE;
	private Boolean chatMentionAlerts = Boolean.FALSE;
	private Boolean chatMentionHighlight = Boolean.FALSE;
	private Boolean commandShortcutsEnabled = Boolean.TRUE;
	private Integer chatMentionHighlightColor = 0xFF7289DA;
	private Integer chatMentionHighlightStyle = 0;
	private Integer chatMentionAlertVolume = 100;
	private Integer chatMentionAlertSound = 0;
	private Integer chatHistoryLength = CHAT_HISTORY_DEFAULT;
	private Boolean keepChatAcrossServers = Boolean.TRUE;
	private Boolean chatSearch = Boolean.TRUE;
	private Boolean hudOverlay = Boolean.FALSE;
	private String hudOverlayAnchor = HudOverlayAnchor.TOP_LEFT.name();
	private String hudLayoutMode = HudLayoutMode.ANCHOR.name();
	private Map<String, HudCustomLayoutEntry> hudCustomLayout = new LinkedHashMap<>();
	/** The world map's teleport command per server (#227), by the server's waypoint key; /tp where there's none. */
	private Map<String, String> mapTeleportCommands = new LinkedHashMap<>();
	private Boolean hudShowCoordinates = Boolean.TRUE;
	private Boolean hudShowNetherCoordinates = Boolean.FALSE;
	private Boolean hudShowChunkRegion = Boolean.TRUE;
	private Boolean hudShowBiome = Boolean.TRUE;
	private Boolean hudShowPing = Boolean.TRUE;
	private Boolean hudShowFps = Boolean.TRUE;
	private Boolean hudShowMemory = Boolean.TRUE;
	private Boolean hudShowServerTime = Boolean.TRUE;
	private Boolean hudShowRealTime = Boolean.TRUE;
	private Boolean hudShowIcons = Boolean.TRUE;
	private Boolean hudHideWithDebug = Boolean.TRUE;
	private Boolean hudShowFacing = Boolean.TRUE;
	private Boolean hudShowSpeed = Boolean.FALSE;
	private Boolean hudShowDimension = Boolean.FALSE;
	private Boolean hudShowDayNight = Boolean.FALSE;
	private Boolean hudShowSlimeChunk = Boolean.FALSE;
	private Boolean hudShowTargetBlock = Boolean.FALSE;
	private Boolean hudShowTps = Boolean.FALSE;
	private Boolean hudTpsColors = Boolean.TRUE;
	private Boolean hudTpsCompact = Boolean.FALSE;
	private Boolean hudHideInContainers = Boolean.FALSE;
	private String hudTextShadow = HudTextShadow.AUTO.name();
	private Boolean lookAtInfo = Boolean.FALSE;
	private Boolean lookAtInfoBlocks = Boolean.TRUE;
	private Boolean lookAtInfoEntities = Boolean.TRUE;
	private Boolean lookAtInfoShowIcons = Boolean.TRUE;
	private Boolean lookAtInfoShowId = Boolean.TRUE;
	private Boolean lookAtInfoHideWithDebug = Boolean.TRUE;
	private Boolean lookAtInfoHideInContainers = Boolean.TRUE;
	private Boolean lookAtInfoPosition = Boolean.TRUE;
	private Boolean lookAtInfoHardness = Boolean.TRUE;
	private Boolean lookAtInfoBreakTime = Boolean.TRUE;
	private Boolean lookAtInfoTool = Boolean.TRUE;
	private Boolean lookAtInfoHarvest = Boolean.TRUE;
	private Boolean lookAtInfoHealth = Boolean.TRUE;
	private Boolean lookAtInfoArmor = Boolean.TRUE;
	private Boolean lookAtInfoEffects = Boolean.TRUE;
	private String lookAtInfoTextShadow = HudTextShadow.AUTO.name();
	private Boolean keystrokes = Boolean.FALSE;
	private Boolean keystrokesMouse = Boolean.TRUE;
	private Boolean keystrokesCps = Boolean.TRUE;
	private Boolean keystrokesSpace = Boolean.TRUE;
	private Boolean keystrokesSneak = Boolean.FALSE;
	private Boolean keystrokesHideInContainers = Boolean.TRUE;
	private Boolean keystrokesMenuAccent = Boolean.TRUE;
	private String keystrokesStyle = KeystrokesStyle.ROUNDED.name();
	private Integer keystrokesPressedColor = KEYSTROKES_PRESSED_COLOR_DEFAULT;
	/** Null until changed: the minimap starts on, unless Xaero's Minimap is installed (#212). */
	private Boolean minimap;
	/** Null until changed: the world map starts on, unless Xaero's World Map is installed (#215). */
	private Boolean worldMap;
	private String minimapShape = MinimapShape.SQUARE.name();
	private Boolean minimapRotate = Boolean.TRUE;
	private String minimapZoom = MinimapZoom.ONE.name();
	/** How hard the minimap and world map work to load (#239). */
	private String mapLoadSpeed = MapLoadSpeed.NORMAL.name();
	private Boolean minimapCoordinates = Boolean.TRUE;
	private Boolean minimapWaypoints = Boolean.TRUE;
	private Boolean minimapWaypointsPinned = Boolean.TRUE;
	private Boolean mapCaves = Boolean.TRUE;
	private Boolean mapCeilingFull = Boolean.FALSE;
	private Boolean mapRadar = Boolean.TRUE;
	/** Per radar group (#224), by its key: shown, its icon, and its color; a group not in them has its defaults. */
	private Map<String, Boolean> mapRadarShown = new LinkedHashMap<>();
	private Map<String, String> mapRadarIcons = new LinkedHashMap<>();
	private Map<String, Integer> mapRadarColors = new LinkedHashMap<>();
	private Integer mapRadarIconSize = MAP_RADAR_ICON_SIZE_DEFAULT;
	private Integer mapRadarFadeBlocks = MAP_RADAR_FADE_DEFAULT;
	private Integer mapRadarHideBlocks = MAP_RADAR_HIDE_DEFAULT;
	private Boolean mapRadarNames = Boolean.TRUE;
	private Boolean mapRadarNpcNames = Boolean.FALSE;
	private Boolean mapRadarNameColors = Boolean.TRUE;
	private Boolean mapRadarNameBackground = Boolean.TRUE;
	private Boolean mapRadarHideOverlappingNames = Boolean.TRUE;
	private Boolean mapRadarOnMinimap = Boolean.TRUE;
	private Boolean mapRadarOnWorldMap = Boolean.TRUE;
	private Boolean armorStatus = Boolean.FALSE;
	private Boolean armorStatusHelmet = Boolean.TRUE;
	private Boolean armorStatusChestplate = Boolean.TRUE;
	private Boolean armorStatusLeggings = Boolean.TRUE;
	private Boolean armorStatusBoots = Boolean.TRUE;
	private Boolean armorStatusMainHand = Boolean.TRUE;
	private Boolean armorStatusOffHand = Boolean.TRUE;
	private Boolean armorStatusFireworks = Boolean.TRUE;
	private Boolean armorStatusBar = Boolean.TRUE;
	private Boolean armorStatusFlash = Boolean.TRUE;
	private Boolean armorStatusSound = Boolean.FALSE;
	private Boolean armorStatusHideInContainers = Boolean.TRUE;
	private String armorStatusDisplay = ArmorStatusDisplay.REMAINING.name();
	private Integer armorStatusLowPercent = ARMOR_STATUS_LOW_PERCENT_DEFAULT;
	private Boolean itemPickupLog = Boolean.FALSE;
	private Integer itemPickupLogDuration = ITEM_PICKUP_LOG_DURATION_DEFAULT;
	private Integer itemPickupLogLines = ITEM_PICKUP_LOG_LINES_DEFAULT;
	private Boolean itemPickupLogShowTotal = Boolean.FALSE;
	private Boolean blockOutline = Boolean.FALSE;
	private Integer blockOutlineColor = 0xFFFFFFFF;
	private Integer blockOutlineOpacity = BLOCK_OUTLINE_OPACITY_DEFAULT;
	private Integer blockOutlineThickness = BLOCK_OUTLINE_THICKNESS_DEFAULT;
	private Boolean blockOutlineFill = Boolean.FALSE;
	private Integer blockOutlineFillColor = 0xFFFFFFFF;
	private Integer blockOutlineFillOpacity = BLOCK_OUTLINE_FILL_OPACITY_DEFAULT;
	private Boolean scoreboard = Boolean.FALSE;
	private String scoreboardStyle = HudStyle.CARD.name();
	private String scoreboardFont = HudFont.MINECRAFT.name();
	private String scoreboardTextShadow = HudTextShadow.AUTO.name();
	private Boolean scoreboardShowNumbers = Boolean.TRUE;
	private String scoreboardTitleAlignment = ScoreboardTitleAlignment.CENTERED.name();
	private Boolean scoreboardTitleBold = Boolean.FALSE;
	private Boolean scoreboardHideWithDebug = Boolean.TRUE;
	private Boolean tabList = Boolean.FALSE;
	private String tabListStyle = HudStyle.CARD.name();
	private String tabListFont = HudFont.MINECRAFT.name();
	private String tabListTextShadow = HudTextShadow.AUTO.name();
	private String tabListPing = TabListPing.BARS.name();
	private Boolean tabListPingColors = Boolean.TRUE;
	private Integer tabListMaxColumns = 0;
	private Integer tabListRowHeight = TAB_LIST_ROW_HEIGHT_DEFAULT;
	private Boolean tabListHeads = Boolean.TRUE;
	private Boolean tabListHighlightSelf = Boolean.TRUE;
	private Boolean tabListAnimation = Boolean.TRUE;
	private Boolean tabListCentered = Boolean.TRUE;
	private String tabListSort = TabListSort.VANILLA.name();
	private Boolean foodHud = Boolean.TRUE;
	private Boolean foodHudSaturationOverlay = Boolean.TRUE;
	private Boolean foodHudHeldFoodOverlay = Boolean.TRUE;
	private Boolean foodHudOffhandOverlay = Boolean.TRUE;
	private Boolean foodHudExhaustionUnderlay = Boolean.TRUE;
	private Boolean foodHudTooltips = Boolean.TRUE;
	private Boolean foodHudTooltipAlways = Boolean.TRUE;
	private Boolean foodHudVanillaAnimations = Boolean.TRUE;
	private Boolean deathWaypoint = Boolean.TRUE;
	private Boolean deathWaypointAutoCopyCoords = Boolean.FALSE;
	private String deathWaypointCoordinateFormat = WaypointCoordinateFormat.PLAIN.name();
	private Boolean copyCoordinatesFeedback = Boolean.TRUE;
	private Integer reconnectDelaySeconds = 8;
	private Integer autoReconnectMaxTries = 5;
	private Integer screenshotGalleryMaxCount = 200;
	private Integer duplicateMessageWindowSeconds = DUPLICATE_MESSAGE_WINDOW_MIN;
	private Integer deathWaypointOpacity = 75;
	private Integer deathWaypointSize = DEFAULT_DEATH_WAYPOINT_SIZE;
	private Integer waypointDefaultDeathColor = 0xFFFF5555;
	private Integer waypointDefaultCustomColor = 0xFF55FF55;
	private Boolean waypointEdgePin = Boolean.TRUE;
	private Boolean waypointXaero = Boolean.TRUE;
	private Integer waypointMaxDistance = 0;
	private String waypointFont = HudFont.MINECRAFT.name();
	private Integer waypointLabelBackground = 0;
	private String waypointSort = WaypointSort.DISTANCE.name();
	private Boolean waypointShowOtherDimensions = Boolean.FALSE;
	private Integer deathWaypointKeep = DEATH_WAYPOINT_KEEP_DEFAULT;
	private String waypointReachAction = WaypointReachAction.ASK.name();
	private Boolean waypointChatPrompt = Boolean.TRUE;
	/** While you hold an explorer map, its destination shows as a temporary waypoint (#241). */
	private Boolean waypointExplorerMapPreview = Boolean.FALSE;
	private Boolean waypointChatAutoCreate = Boolean.FALSE;
	private String waypointShareFormat = WaypointShareFormat.PLAIN.name();
	private Integer hudBackgroundOpacity = 100;
	private Integer hudScale = 100;
	private Boolean zoomEnabled = Boolean.TRUE;
	private Boolean zoomCinematicCamera = Boolean.TRUE;
	private Boolean zoomHideHand = Boolean.FALSE;
	private Boolean zoomSmoothTransition = Boolean.TRUE;
	private Boolean zoomHideHud = Boolean.FALSE;
	private Boolean zoomScaleSensitivity = Boolean.TRUE;
	private Boolean tweakFullbright = Boolean.FALSE;
	private Integer tweakFullbrightStrength = 100;
	private Boolean tweakNoFog = Boolean.FALSE;
	private Boolean tweakClearUnderwater = Boolean.TRUE;
	private Boolean tweakClearLava = Boolean.TRUE;
	private Boolean tweakNoEnvironmentFog = Boolean.TRUE;
	private Boolean tweakNoNetherParticles = Boolean.FALSE;
	private Boolean tweakNoFallingLeafParticles = Boolean.FALSE;
	@Deprecated
	private Boolean tweakNoCaveFog;
	@Deprecated
	private Boolean tweakNoNetherFog;
	@Deprecated
	private Boolean tweakNoEndFog;
	@Deprecated
	private Boolean tweakNoRainFog;
	@Deprecated
	private Boolean tweakNoWaterFog;
	@Deprecated
	private Boolean tweakNoLavaFog;
	@Deprecated
	private Boolean tweakClearFluidOverlay;
	private Boolean tweakNoHurtCam = Boolean.FALSE;
	private Boolean tweakFreelook = Boolean.FALSE;
	private Boolean freelookKeepPerspective = Boolean.FALSE;
	private Boolean beaconRadiusOutline = Boolean.FALSE;
	private Integer beaconRadiusRange = BEACON_RADIUS_RANGE_MAX;
	private Boolean beaconRadiusActiveOnly = Boolean.FALSE;
	private Integer beaconRadiusGridSpacing = BEACON_RADIUS_GRID_SPACING_DEFAULT;
	private Integer beaconRadiusLineWidth = BEACON_RADIUS_LINE_WIDTH_MIN;
	private Boolean beaconRadiusXaero = Boolean.TRUE;
	private Boolean lightLevelOverlay = Boolean.FALSE;
	private Integer lightLevelRange = LIGHT_LEVEL_RANGE_DEFAULT;
	private Boolean lightLevelSpawnableOnly = Boolean.FALSE;
	private Boolean tweakShulkerTooltipPreview = Boolean.TRUE;
	private Boolean shulkerPreviewColored = Boolean.TRUE;
	private Boolean tweakBundleTooltipPreview = Boolean.TRUE;
	private Boolean tweakClearWeather = Boolean.FALSE;
	private Boolean tweakClearWeatherHideRain = Boolean.TRUE;
	private Boolean tweakClearWeatherHideSnow = Boolean.TRUE;
	private Boolean tweakClearWeatherHideRainEffects = Boolean.TRUE;
	private Boolean tweakClearWeatherHideThunderFlash = Boolean.TRUE;
	private Boolean tweakClearWeatherHideLightningBolts = Boolean.FALSE;
	private Boolean tweakNoFireOverlay = Boolean.FALSE;
	private Boolean tweakLowFireOverlay = Boolean.FALSE;
	private Boolean tweakLowShield = Boolean.FALSE;
	private Integer lowShieldAmount = LOW_SHIELD_AMOUNT_DEFAULT;
	private Boolean tweakLowTotem = Boolean.FALSE;
	private Integer lowTotemAmount = LOW_TOTEM_AMOUNT_DEFAULT;
	private Boolean tweakSmallTotem = Boolean.FALSE;
	private Integer smallTotemSize = SMALL_TOTEM_SIZE_DEFAULT;
	private Boolean tweakNoNausea = Boolean.FALSE;
	private Boolean tweakNoSpyglassOverlay = Boolean.FALSE;
	private Boolean tweakNoPumpkinOverlay = Boolean.FALSE;
	private Boolean tweakHideEffects = Boolean.FALSE;
	private Boolean tweakHideEffectsHud = Boolean.TRUE;
	private Boolean tweakHideEffectsInventory = Boolean.TRUE;
	private Boolean tweakFastPlace = Boolean.FALSE;
	private Boolean tweakFastUse = Boolean.FALSE;
	private Boolean tweakAntiDurabilityBreak = Boolean.FALSE;
	private String antiDurabilityUnit = AntiDurabilityUnit.DURABILITY.name();
	private Integer antiDurabilityProtectAt = ANTI_DURABILITY_PROTECT_AT_DEFAULT;
	private Boolean antiDurabilityWarning = Boolean.FALSE;
	private Integer antiDurabilityWarnAt = ANTI_DURABILITY_WARN_AT_DEFAULT;
	private Boolean tweakSafeWalk = Boolean.FALSE;
	private Boolean tweakPlaceBelow = Boolean.FALSE;
	private Boolean tweakLockedYPlacement = Boolean.FALSE;
	private Boolean tweakFreeCamera = Boolean.FALSE;
	/**
	 * Off turns every feature that gives an edge over other players off at once (#213), such as Free Camera,
	 * cave view and the entity radar; each keeps its own setting for when they're allowed again.
	 */
	private Boolean unfairFeatures = Boolean.TRUE;
	private String freeCameraHudMode = FreeCameraHudMode.SPECTATOR.name();
	private Integer freeCameraBoostMultiplier = 3;
	private Integer freeCameraHorizontalSpeed = FREE_CAMERA_SPEED_DEFAULT;
	private Integer freeCameraVerticalSpeed = FREE_CAMERA_SPEED_DEFAULT;
	private Boolean freeCameraCollision = Boolean.FALSE;
	private Boolean freeCameraDoubleTap = Boolean.FALSE;
	private Boolean freeCameraCustomFov = Boolean.FALSE;
	private Integer freeCameraFov = FREE_CAMERA_FOV_DEFAULT;
	private Boolean autoFlightGearEnabled;
	private Boolean tweakAutoSwitchElytra = Boolean.FALSE;
	private Boolean tweakAutoSwitchRockets = Boolean.FALSE;
	private Boolean autoFlightDoubleJump = Boolean.FALSE;
	private Boolean autoFlightIgnoreShortFalls = Boolean.TRUE;
	private Integer autoSwitchRocketsHotbarSlot = 9;
	private Boolean autoToolEnabled = Boolean.FALSE;
	private String autoToolMode = AutoToolMode.LEGIT.name();
	private Boolean autoToolReturnToPreviousItem = Boolean.FALSE;
	/** Auto Tool's enchantment priority list (#50), as {@link AutoToolEnchantment} names; null until changed. */
	private List<String> autoToolEnchantmentOrder;
	private Boolean autoToolFortune = Boolean.TRUE;
	private Boolean autoToolSilkTouch = Boolean.TRUE;
	private Boolean autoToolEfficiency = Boolean.TRUE;
	private Integer autoToolHotbarSlots = AUTO_TOOL_HOTBAR_SLOTS_ALL;
	private Boolean tweakOwnNametag = Boolean.FALSE;
	private Boolean packManagerEnabled = Boolean.TRUE;
	private Boolean settingsUiDark = Boolean.TRUE;
	// How the menus look (#120). Shared by every profile, like the dark or light theme: see
	// copyMenuSettingsFrom.
	private Integer uiAccent = UI_ACCENT_DEFAULT;
	private Boolean uiAccentFromProfile = Boolean.FALSE;
	private String uiFont = UiFontFamily.NUNITO.name();
	private String uiCodeFont = UiCodeFont.JETBRAINS_MONO.name();
	private Integer uiCodeSize = 100;
	private Integer uiTextSize = 100;
	private String uiMotion = UiMotion.NORMAL.name();
	private Integer uiBackgroundBlur = 100;
	private Integer uiBackgroundDim = 100;
	private Integer uiPanelOpacity = 100;
	private Integer uiCornerRoundness = 100;
	private Boolean uiCompactCards = Boolean.FALSE;
	private Boolean uiCategoryColors = Boolean.TRUE;
	private Boolean uiHighContrast = Boolean.FALSE;
	/** Remember last menu position (#192), and where the menu was left: category, scroll and open sheet. */
	private Boolean uiRememberPosition = Boolean.FALSE;
	private String uiLastGroup;
	private Integer uiLastScroll;
	private String uiLastSheet;
	private Boolean packManagerShowShadersWithoutIris = Boolean.TRUE;
	private Boolean packManagerReplaceResourcePacksButton = Boolean.FALSE;
	private Boolean customCapes = Boolean.TRUE;
	private Boolean capeOptifine = Boolean.TRUE;
	private Boolean capeLabyMod = Boolean.TRUE;
	private Boolean capeMinecraftCapes = Boolean.TRUE;
	private Boolean capeCosmetica = Boolean.TRUE;
	private Boolean capeCloaksPlus = Boolean.TRUE;
	/** Only read to carry an old Preferred Provider over into {@link #capeOrder} (#52). */
	private String capePreferredProvider;
	/** The cape priority list (#52), as {@link CapeSource} names; null until changed, then the default order. */
	private List<String> capeOrder;
	private Boolean capeMinecraft = Boolean.TRUE;
	/** The Spotify Player main toggle; null in configs from before it existed, then derived on load. */
	private Boolean spotifyEnabled;
	private Boolean spotifyPlayerEnabled = Boolean.FALSE;
	private Boolean spotifyHudOverlay = Boolean.FALSE;
	private Boolean spotifyPlayerScrollTitles = Boolean.TRUE;
	private Boolean spotifyHudScrollTitles = Boolean.TRUE;
	private String spotifyHudAnchor = HudOverlayAnchor.BOTTOM_RIGHT.name();
	private Integer spotifyHudBackgroundOpacity = 100;
	private Integer spotifyHudScale = 100;
	private Boolean inventoryToolsEnabled = Boolean.TRUE;
	private Boolean slotLockingEnabled = Boolean.TRUE;
	private Boolean slotBindingEnabled = Boolean.TRUE;
	private Boolean slotBindingShowIcons = Boolean.TRUE;
	private Boolean slotBindingLockBoundSlots = Boolean.TRUE;
	private Boolean hoverTransferEnabled = Boolean.TRUE;
	private Boolean hoverTransferGlobal = Boolean.FALSE;
	private Boolean sortButtonsEnabled = Boolean.TRUE;
	private String sortMode = InventorySortMode.NAME.name();
	private String sortSpeed = InventorySortSpeed.NORMAL.name();
	private Boolean hideButtonsInMenus = Boolean.TRUE;
	private Boolean quickStackEnabled = Boolean.TRUE;
	private Boolean inventorySearch = Boolean.TRUE;
	private Boolean inventorySearchDim = Boolean.TRUE;
	private Boolean inventorySearchShulkers = Boolean.TRUE;
	private Boolean inventorySearchRemember = Boolean.TRUE;
	private Boolean inventorySearchCreative = Boolean.FALSE;
	private String quickStackSpeed = InventorySortSpeed.NORMAL.name();
	private Boolean autoRefillEnabled = Boolean.FALSE;
	private Boolean inventoryPreviewEnabled = Boolean.FALSE;
	private Boolean preserveContainerCursor = Boolean.TRUE;
	private String slotLockStyle = SlotLockStyle.TINT.name();
	private String slotLockColor = SlotLockColor.RED.name();
	private String boundSlotColor = BoundSlotColor.GRAY.name();
	private Integer slotLockArgb;
	private Integer boundSlotArgb;
	private Integer inventoryPreviewOpacity = 75;
	private Integer zoomAmount = 4;
	private Integer zoomTransitionSpeed = 24;
	private Integer zoomOutSpeedMultiplier = 18;
	private Integer packManagerSearchLimit = 20;

	public static EMUtilsConfig load() {
		return load(EMUtilsPaths.configFile());
	}

	/**
	 * Reads the config saved in {@code file}, or starts from the defaults when there is none. Settings
	 * added since the file was written get their defaults, and ones that were removed are dropped, so
	 * every profile is brought up to date the same way the main config is.
	 */
	public static EMUtilsConfig load(Path file) {
		EMUtilsConfig config = null;

		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file)) {
				config = GSON.fromJson(reader, EMUtilsConfig.class);
			} catch (IOException | JsonParseException | IllegalStateException exception) {
				EMUtilsClient.LOGGER.warn("Could not read the EMUtils config {}; starting from defaults.", file, exception);
			}
			if (config == null) {
				// Kept as <name>.broken before the defaults replace it.
				DataFiles.keepBrokenCopy(file);
			}
		}

		if (config == null) {
			config = new EMUtilsConfig();
		}

		config.file = file;
		config.applyDefaults();
		config.save();
		config.flush();
		return config;
	}

	/**
	 * Reads the config saved in {@code file} without writing anything back, for looking at a profile
	 * that isn't active. A missing file means the defaults, as in {@link #load(Path)}; null only when
	 * the file can't be read.
	 */
	public static @Nullable EMUtilsConfig read(Path file) {
		if (!Files.exists(file)) {
			EMUtilsConfig config = new EMUtilsConfig();
			config.file = file;
			config.applyDefaults();
			return config;
		}
		try (Reader reader = Files.newBufferedReader(file)) {
			EMUtilsConfig config = GSON.fromJson(reader, EMUtilsConfig.class);
			if (config == null) {
				return null;
			}
			config.file = file;
			config.applyDefaults();
			return config;
		} catch (IOException | JsonParseException | IllegalStateException exception) {
			EMUtilsClient.LOGGER.warn("Could not read the EMUtils config {}.", file, exception);
			return null;
		}
	}

	/** A config with every setting at its default, saved to {@code file}. */
	public static EMUtilsConfig defaults(Path file) {
		EMUtilsConfig config = new EMUtilsConfig();
		config.file = file;
		config.applyDefaults();
		config.save();
		return config;
	}

	/** A copy of this config's settings that saves to {@code file}. */
	public EMUtilsConfig copyTo(Path file) {
		EMUtilsConfig copy = GSON.fromJson(GSON.toJson(this), EMUtilsConfig.class);
		copy.file = file;
		copy.applyDefaults();
		copy.save();
		return copy;
	}

	public Path file() {
		return file == null ? EMUtilsPaths.configFile() : file;
	}

	public boolean autoReconnect() {
		return autoReconnect == null || autoReconnect;
	}

	public void setAutoReconnect(boolean enabled) {
		autoReconnect = enabled;
		save();
	}

	public boolean autoReconnectUnlimitedTries() {
		return autoReconnectUnlimitedTries != null && autoReconnectUnlimitedTries;
	}

	public void setAutoReconnectUnlimitedTries(boolean enabled) {
		autoReconnectUnlimitedTries = enabled;
		save();
	}

	public int autoReconnectMaxTries() {
		return clampReconnectMaxTries(autoReconnectMaxTries == null ? 5 : autoReconnectMaxTries);
	}

	public void setAutoReconnectMaxTries(int tries) {
		autoReconnectMaxTries = clampReconnectMaxTries(tries);
		save();
	}

	public boolean screenshotHelper() {
		return screenshotHelper == null || screenshotHelper;
	}

	public void setScreenshotHelper(boolean enabled) {
		screenshotHelper = enabled;
		save();
	}

	public boolean screenshotAutoCopy() {
		return screenshotAutoCopy != null && screenshotAutoCopy;
	}

	public void setScreenshotAutoCopy(boolean enabled) {
		screenshotAutoCopy = enabled;
		save();
	}

	public boolean screenshotMetadataSaver() {
		return screenshotMetadataSaver == null || screenshotMetadataSaver;
	}

	public void setScreenshotMetadataSaver(boolean enabled) {
		screenshotMetadataSaver = enabled;
		save();
	}

	public boolean screenshotGalleryDeleteConfirmation() {
		return screenshotGalleryDeleteConfirmation == null || screenshotGalleryDeleteConfirmation;
	}

	public void setScreenshotGalleryDeleteConfirmation(boolean enabled) {
		screenshotGalleryDeleteConfirmation = enabled;
		save();
	}

	public ScreenshotGallerySort screenshotGallerySort() {
		return ScreenshotGallerySort.fromName(screenshotGallerySort);
	}

	public void setScreenshotGallerySort(ScreenshotGallerySort sort) {
		screenshotGallerySort = (sort == null ? ScreenshotGallerySort.NEWEST_FIRST : sort).name();
		save();
	}

	public int screenshotGalleryMaxCount() {
		return clampScreenshotMaxCount(screenshotGalleryMaxCount == null ? 200 : screenshotGalleryMaxCount);
	}

	public void setScreenshotGalleryMaxCount(int maxCount) {
		screenshotGalleryMaxCount = clampScreenshotMaxCount(maxCount);
		save();
	}

	/** Chat's main toggle: with it off, none of the chat features below apply (#127). */
	public boolean chatFeaturesEnabled() {
		return chatFeaturesEnabled == null || chatFeaturesEnabled;
	}

	/** Turning chat on with every part off brings back Copy Chat, so the toggle always does something. */
	public void setChatFeaturesEnabled(boolean enabled) {
		chatFeaturesEnabled = enabled;
		if (enabled && !copyChat() && !chatTimestamps() && !smartChatFilters() && !chatMentionAlerts() && !chatMentionHighlight()
			&& !keepChatAcrossServers() && !chatSearch()) {
			copyChat = Boolean.TRUE;
		}
		save();
	}

	/** How many messages chat keeps (#287); vanilla's 100 with Chat Features off. */
	public int chatHistoryLength() {
		return clampChatHistory(chatHistoryLength == null ? CHAT_HISTORY_DEFAULT : chatHistoryLength);
	}

	public int effectiveChatHistoryLength() {
		return chatFeaturesEnabled() ? chatHistoryLength() : CHAT_HISTORY_MIN;
	}

	public void setChatHistoryLength(int length) {
		chatHistoryLength = clampChatHistory(length);
		save();
	}

	private static int clampChatHistory(int length) {
		int rounded = Math.round(length / 100.0F) * 100;
		return Math.max(CHAT_HISTORY_MIN, Math.min(CHAT_HISTORY_MAX, rounded));
	}

	/** Leaving a world or server keeps chat and the sent message history (#287). */
	public boolean keepChatAcrossServers() {
		return keepChatAcrossServers == null || keepChatAcrossServers;
	}

	public void setKeepChatAcrossServers(boolean enabled) {
		keepChatAcrossServers = enabled;
		save();
	}

	/** The chat screen's search box (#287). */
	public boolean chatSearch() {
		return chatSearch == null || chatSearch;
	}

	public void setChatSearch(boolean enabled) {
		chatSearch = enabled;
		save();
	}

	public boolean copyChat() {
		return copyChat == null || copyChat;
	}

	public void setCopyChat(boolean enabled) {
		copyChat = enabled;
		save();
	}

	public boolean copyChatFormatting() {
		return copyChatFormatting != null && copyChatFormatting;
	}

	public void setCopyChatFormatting(boolean enabled) {
		copyChatFormatting = enabled;
		save();
	}

	public boolean copyChatFeedback() {
		return copyChatFeedback == null || copyChatFeedback;
	}

	public void setCopyChatFeedback(boolean enabled) {
		copyChatFeedback = enabled;
		save();
	}

	public boolean chatTimestamps() {
		return chatTimestamps != null && chatTimestamps;
	}

	public void setChatTimestamps(boolean enabled) {
		chatTimestamps = enabled;
		save();
		ChatFeaturesRefresher.onTimestampSettingsChanged();
	}

	public boolean chatTimestamp24Hour() {
		return chatTimestamp24Hour == null || chatTimestamp24Hour;
	}

	public void setChatTimestamp24Hour(boolean enabled) {
		chatTimestamp24Hour = enabled;
		save();
		ChatFeaturesRefresher.onTimestampSettingsChanged();
	}

	public boolean smartChatFilters() {
		return smartChatFilters != null && smartChatFilters;
	}

	public void setSmartChatFilters(boolean enabled) {
		smartChatFilters = enabled;
		save();
	}

	public boolean duplicateMessageTimeWindow() {
		return duplicateMessageTimeWindow != null && duplicateMessageTimeWindow;
	}

	public void setDuplicateMessageTimeWindow(boolean enabled) {
		duplicateMessageTimeWindow = enabled;
		save();
	}

	public boolean chatMentionAlerts() {
		return chatMentionAlerts != null && chatMentionAlerts;
	}

	public void setChatMentionAlerts(boolean enabled) {
		chatMentionAlerts = enabled;
		save();
	}

	public boolean chatMentionHighlight() {
		return chatMentionHighlight != null && chatMentionHighlight;
	}

	public void setChatMentionHighlight(boolean enabled) {
		chatMentionHighlight = enabled;
		save();
		ChatFeaturesRefresher.onTimestampSettingsChanged();
	}

	public boolean commandShortcutsEnabled() {
		return commandShortcutsEnabled == null || commandShortcutsEnabled;
	}

	public void setCommandShortcutsEnabled(boolean enabled) {
		commandShortcutsEnabled = enabled;
		save();
	}

	public int chatMentionHighlightColor() {
		return chatMentionHighlightColor == null ? 0xFF7289DA : chatMentionHighlightColor;
	}

	public void setChatMentionHighlightColor(int color) {
		chatMentionHighlightColor = color;
		save();
		ChatFeaturesRefresher.onTimestampSettingsChanged();
	}

	public int chatMentionHighlightStyle() {
		return chatMentionHighlightStyle == null ? 0 : Math.max(0, Math.min(3, chatMentionHighlightStyle));
	}

	public void setChatMentionHighlightStyle(int style) {
		chatMentionHighlightStyle = Math.max(0, Math.min(3, style));
		save();
		ChatFeaturesRefresher.onTimestampSettingsChanged();
	}

	public int chatMentionAlertVolume() {
		return chatMentionAlertVolume == null ? 100 : Math.max(CHAT_MENTION_VOLUME_MIN, Math.min(CHAT_MENTION_VOLUME_MAX, chatMentionAlertVolume));
	}

	public void setChatMentionAlertVolume(int volume) {
		chatMentionAlertVolume = Math.max(CHAT_MENTION_VOLUME_MIN, Math.min(CHAT_MENTION_VOLUME_MAX, volume));
		save();
	}

	public int chatMentionAlertSound() {
		return chatMentionAlertSound == null ? 0 : Math.max(0, Math.min(6, chatMentionAlertSound));
	}

	public void setChatMentionAlertSound(int sound) {
		chatMentionAlertSound = Math.max(0, Math.min(6, sound));
		save();
	}

	public boolean hudOverlay() {
		return hudOverlay != null && hudOverlay;
	}

	public void setHudOverlay(boolean enabled) {
		hudOverlay = enabled;
		save();
	}

	public HudOverlayAnchor hudOverlayAnchor() {
		return HudOverlayAnchor.fromName(hudOverlayAnchor);
	}

	public void setHudOverlayAnchor(HudOverlayAnchor anchor) {
		hudOverlayAnchor = (anchor == null ? HudOverlayAnchor.TOP_LEFT : anchor).name();
		save();
	}

	public HudLayoutMode hudLayoutMode() {
		return HudLayoutMode.fromName(hudLayoutMode);
	}

	public void setHudLayoutMode(HudLayoutMode mode) {
		hudLayoutMode = (mode == null ? HudLayoutMode.ANCHOR : mode).name();
		save();
	}

	@Nullable
	public HudCustomLayoutEntry hudCustomLayoutEntry(HudElementId id) {
		if (hudCustomLayout == null) {
			hudCustomLayout = new LinkedHashMap<>();
		}

		return hudCustomLayout.get(id.configKey());
	}

	public void setHudCustomLayoutEntry(HudElementId id, int x, int y, int scale, int opacity) {
		if (hudCustomLayout == null) {
			hudCustomLayout = new LinkedHashMap<>();
		}

		HudCustomLayoutEntry entry = hudCustomLayout.computeIfAbsent(id.configKey(), ignored -> new HudCustomLayoutEntry());
		entry.setX(x);
		entry.setY(y);
		entry.setScale(HudLayoutManager.clampLayoutScale(scale));
		entry.setOpacity(HudLayoutManager.clampLayoutOpacity(opacity));
	}

	public int legacyHudScale() {
		return hudScale == null ? 100 : hudScale;
	}

	public int legacySpotifyHudScale() {
		return spotifyHudScale == null ? 100 : spotifyHudScale;
	}

	public Map<String, HudCustomLayoutEntry> hudCustomLayout() {
		if (hudCustomLayout == null) {
			hudCustomLayout = new LinkedHashMap<>();
		}

		return hudCustomLayout;
	}

	public boolean hudShowCoordinates() {
		return hudShowCoordinates == null || hudShowCoordinates;
	}

	public void setHudShowCoordinates(boolean enabled) {
		hudShowCoordinates = enabled;
		save();
	}

	public boolean hudShowNetherCoordinates() {
		return hudShowNetherCoordinates != null && hudShowNetherCoordinates;
	}

	public void setHudShowNetherCoordinates(boolean enabled) {
		hudShowNetherCoordinates = enabled;
		save();
	}

	public boolean hudShowChunkRegion() {
		return hudShowChunkRegion == null || hudShowChunkRegion;
	}

	public void setHudShowChunkRegion(boolean enabled) {
		hudShowChunkRegion = enabled;
		save();
	}

	public boolean hudShowBiome() {
		return hudShowBiome == null || hudShowBiome;
	}

	public void setHudShowBiome(boolean enabled) {
		hudShowBiome = enabled;
		save();
	}

	public boolean hudShowPing() {
		return hudShowPing == null || hudShowPing;
	}

	public void setHudShowPing(boolean enabled) {
		hudShowPing = enabled;
		save();
	}

	public boolean hudShowFps() {
		return hudShowFps == null || hudShowFps;
	}

	public void setHudShowFps(boolean enabled) {
		hudShowFps = enabled;
		save();
	}

	public boolean hudShowMemory() {
		return hudShowMemory == null || hudShowMemory;
	}

	public void setHudShowMemory(boolean enabled) {
		hudShowMemory = enabled;
		save();
	}

	public boolean hudShowServerTime() {
		return hudShowServerTime == null || hudShowServerTime;
	}

	public void setHudShowServerTime(boolean enabled) {
		hudShowServerTime = enabled;
		save();
	}

	public boolean hudShowRealTime() {
		return hudShowRealTime == null || hudShowRealTime;
	}

	public void setHudShowRealTime(boolean enabled) {
		hudShowRealTime = enabled;
		save();
	}

	public boolean hudShowIcons() {
		return hudShowIcons == null || hudShowIcons;
	}

	public void setHudShowIcons(boolean enabled) {
		hudShowIcons = enabled;
		save();
	}

	public boolean hudHideWithDebug() {
		return hudHideWithDebug == null || hudHideWithDebug;
	}

	public void setHudHideWithDebug(boolean enabled) {
		hudHideWithDebug = enabled;
		save();
	}

	public boolean hudShowFacing() {
		return hudShowFacing == null || hudShowFacing;
	}

	public void setHudShowFacing(boolean enabled) {
		hudShowFacing = enabled;
		save();
	}

	public boolean hudShowSpeed() {
		return hudShowSpeed != null && hudShowSpeed;
	}

	public void setHudShowSpeed(boolean enabled) {
		hudShowSpeed = enabled;
		save();
	}

	public boolean hudShowDimension() {
		return hudShowDimension != null && hudShowDimension;
	}

	public void setHudShowDimension(boolean enabled) {
		hudShowDimension = enabled;
		save();
	}

	public boolean hudShowDayNight() {
		return hudShowDayNight != null && hudShowDayNight;
	}

	public void setHudShowDayNight(boolean enabled) {
		hudShowDayNight = enabled;
		save();
	}

	public boolean hudShowSlimeChunk() {
		return hudShowSlimeChunk != null && hudShowSlimeChunk;
	}

	public void setHudShowSlimeChunk(boolean enabled) {
		hudShowSlimeChunk = enabled;
		save();
	}

	public boolean hudShowTargetBlock() {
		return hudShowTargetBlock != null && hudShowTargetBlock;
	}

	public void setHudShowTargetBlock(boolean enabled) {
		hudShowTargetBlock = enabled;
		save();
	}

	public boolean hudShowTps() {
		return hudShowTps != null && hudShowTps;
	}

	public void setHudShowTps(boolean enabled) {
		hudShowTps = enabled;
		save();
	}

	public boolean hudTpsColors() {
		return hudTpsColors == null || hudTpsColors;
	}

	public void setHudTpsColors(boolean enabled) {
		hudTpsColors = enabled;
		save();
	}

	public boolean hudTpsCompact() {
		return hudTpsCompact != null && hudTpsCompact;
	}

	public void setHudTpsCompact(boolean enabled) {
		hudTpsCompact = enabled;
		save();
	}

	public boolean hudHideInContainers() {
		return hudHideInContainers != null && hudHideInContainers;
	}

	public void setHudHideInContainers(boolean enabled) {
		hudHideInContainers = enabled;
		save();
	}

	public HudTextShadow hudTextShadow() {
		return HudTextShadow.fromName(hudTextShadow);
	}

	public void setHudTextShadow(HudTextShadow mode) {
		hudTextShadow = (mode == null ? HudTextShadow.AUTO : mode).name();
		save();
	}

	public boolean lookAtInfo() {
		return lookAtInfo != null && lookAtInfo;
	}

	public void setLookAtInfo(boolean enabled) {
		lookAtInfo = enabled;
		save();
	}

	public boolean lookAtInfoBlocks() {
		return lookAtInfoBlocks == null || lookAtInfoBlocks;
	}

	public void setLookAtInfoBlocks(boolean enabled) {
		lookAtInfoBlocks = enabled;
		save();
	}

	public boolean lookAtInfoEntities() {
		return lookAtInfoEntities == null || lookAtInfoEntities;
	}

	public void setLookAtInfoEntities(boolean enabled) {
		lookAtInfoEntities = enabled;
		save();
	}

	public boolean lookAtInfoShowIcons() {
		return lookAtInfoShowIcons == null || lookAtInfoShowIcons;
	}

	public void setLookAtInfoShowIcons(boolean enabled) {
		lookAtInfoShowIcons = enabled;
		save();
	}

	public boolean lookAtInfoShowId() {
		return lookAtInfoShowId == null || lookAtInfoShowId;
	}

	public void setLookAtInfoShowId(boolean enabled) {
		lookAtInfoShowId = enabled;
		save();
	}

	public boolean lookAtInfoHideWithDebug() {
		return lookAtInfoHideWithDebug == null || lookAtInfoHideWithDebug;
	}

	public void setLookAtInfoHideWithDebug(boolean enabled) {
		lookAtInfoHideWithDebug = enabled;
		save();
	}

	public boolean lookAtInfoHideInContainers() {
		return lookAtInfoHideInContainers == null || lookAtInfoHideInContainers;
	}

	public void setLookAtInfoHideInContainers(boolean enabled) {
		lookAtInfoHideInContainers = enabled;
		save();
	}

	public boolean lookAtInfoPosition() {
		return lookAtInfoPosition == null || lookAtInfoPosition;
	}

	public void setLookAtInfoPosition(boolean enabled) {
		lookAtInfoPosition = enabled;
		save();
	}

	public boolean lookAtInfoHardness() {
		return lookAtInfoHardness == null || lookAtInfoHardness;
	}

	public void setLookAtInfoHardness(boolean enabled) {
		lookAtInfoHardness = enabled;
		save();
	}

	public boolean lookAtInfoBreakTime() {
		return lookAtInfoBreakTime == null || lookAtInfoBreakTime;
	}

	public void setLookAtInfoBreakTime(boolean enabled) {
		lookAtInfoBreakTime = enabled;
		save();
	}

	public boolean lookAtInfoTool() {
		return lookAtInfoTool == null || lookAtInfoTool;
	}

	public void setLookAtInfoTool(boolean enabled) {
		lookAtInfoTool = enabled;
		save();
	}

	public boolean lookAtInfoHarvest() {
		return lookAtInfoHarvest == null || lookAtInfoHarvest;
	}

	public void setLookAtInfoHarvest(boolean enabled) {
		lookAtInfoHarvest = enabled;
		save();
	}

	public boolean lookAtInfoHealth() {
		return lookAtInfoHealth == null || lookAtInfoHealth;
	}

	public void setLookAtInfoHealth(boolean enabled) {
		lookAtInfoHealth = enabled;
		save();
	}

	public boolean lookAtInfoArmor() {
		return lookAtInfoArmor == null || lookAtInfoArmor;
	}

	public void setLookAtInfoArmor(boolean enabled) {
		lookAtInfoArmor = enabled;
		save();
	}

	public boolean lookAtInfoEffects() {
		return lookAtInfoEffects == null || lookAtInfoEffects;
	}

	public void setLookAtInfoEffects(boolean enabled) {
		lookAtInfoEffects = enabled;
		save();
	}

	public HudTextShadow lookAtInfoTextShadow() {
		return HudTextShadow.fromName(lookAtInfoTextShadow);
	}

	public void setLookAtInfoTextShadow(HudTextShadow mode) {
		lookAtInfoTextShadow = (mode == null ? HudTextShadow.AUTO : mode).name();
		save();
	}

	public boolean foodHud() {
		return foodHud == null || foodHud;
	}

	public void setFoodHud(boolean enabled) {
		foodHud = enabled;
		save();
	}

	public boolean foodHudSaturationOverlay() {
		return foodHudSaturationOverlay == null || foodHudSaturationOverlay;
	}

	public void setFoodHudSaturationOverlay(boolean enabled) {
		foodHudSaturationOverlay = enabled;
		save();
	}

	public boolean foodHudHeldFoodOverlay() {
		return foodHudHeldFoodOverlay == null || foodHudHeldFoodOverlay;
	}

	public void setFoodHudHeldFoodOverlay(boolean enabled) {
		foodHudHeldFoodOverlay = enabled;
		save();
	}

	public boolean foodHudOffhandOverlay() {
		return foodHudOffhandOverlay == null || foodHudOffhandOverlay;
	}

	public void setFoodHudOffhandOverlay(boolean enabled) {
		foodHudOffhandOverlay = enabled;
		save();
	}

	public boolean foodHudExhaustionUnderlay() {
		return foodHudExhaustionUnderlay == null || foodHudExhaustionUnderlay;
	}

	public void setFoodHudExhaustionUnderlay(boolean enabled) {
		foodHudExhaustionUnderlay = enabled;
		save();
	}

	public boolean foodHudTooltips() {
		return foodHudTooltips == null || foodHudTooltips;
	}

	public void setFoodHudTooltips(boolean enabled) {
		foodHudTooltips = enabled;
		save();
	}

	public boolean foodHudTooltipAlways() {
		return foodHudTooltipAlways == null || foodHudTooltipAlways;
	}

	public void setFoodHudTooltipAlways(boolean enabled) {
		foodHudTooltipAlways = enabled;
		save();
	}

	public boolean foodHudVanillaAnimations() {
		return foodHudVanillaAnimations == null || foodHudVanillaAnimations;
	}

	public void setFoodHudVanillaAnimations(boolean enabled) {
		foodHudVanillaAnimations = enabled;
		save();
	}

	public int hudBackgroundOpacity() {
		return clampHudBackgroundOpacity(hudBackgroundOpacity == null ? 100 : hudBackgroundOpacity);
	}

	public void setHudBackgroundOpacity(int opacity) {
		hudBackgroundOpacity = clampHudBackgroundOpacity(opacity);
		save();
	}

	public boolean deathWaypoint() {
		return deathWaypoint == null || deathWaypoint;
	}

	public void setDeathWaypoint(boolean enabled) {
		deathWaypoint = enabled;
		save();
	}

	public boolean deathWaypointAutoCopyCoords() {
		return deathWaypointAutoCopyCoords != null && deathWaypointAutoCopyCoords;
	}

	public void setDeathWaypointAutoCopyCoords(boolean enabled) {
		deathWaypointAutoCopyCoords = enabled;
		save();
	}

	public WaypointCoordinateFormat deathWaypointCoordinateFormat() {
		return WaypointCoordinateFormat.fromName(deathWaypointCoordinateFormat);
	}

	public void setDeathWaypointCoordinateFormat(WaypointCoordinateFormat format) {
		deathWaypointCoordinateFormat = (format == null ? WaypointCoordinateFormat.PLAIN : format).name();
		save();
	}

	public int deathWaypointOpacity() {
		return clampOpacity(deathWaypointOpacity == null ? 75 : deathWaypointOpacity);
	}

	public void setDeathWaypointOpacity(int opacity) {
		deathWaypointOpacity = clampOpacity(opacity);
		save();
	}

	public int deathWaypointSize() {
		return clampSize(deathWaypointSize == null ? DEFAULT_DEATH_WAYPOINT_SIZE : deathWaypointSize);
	}

	public void setDeathWaypointSize(int sizePercent) {
		deathWaypointSize = clampSize(sizePercent);
		save();
	}

	public boolean zoomEnabled() {
		return zoomEnabled == null || zoomEnabled;
	}

	public void setZoomEnabled(boolean enabled) {
		zoomEnabled = enabled;
		save();
	}

	public boolean zoomCinematicCamera() {
		return zoomCinematicCamera == null || zoomCinematicCamera;
	}

	public void setZoomCinematicCamera(boolean enabled) {
		zoomCinematicCamera = enabled;
		save();
	}

	public int zoomAmount() {
		return clampZoomAmount(zoomAmount == null ? 4 : zoomAmount);
	}

	public void setZoomAmount(int amount) {
		zoomAmount = clampZoomAmount(amount);
		save();
	}

	public int zoomTransitionSpeed() {
		return clampZoomTransitionSpeed(zoomTransitionSpeed == null ? 24 : zoomTransitionSpeed);
	}

	public void setZoomTransitionSpeed(int speed) {
		zoomTransitionSpeed = clampZoomTransitionSpeed(speed);
		save();
	}

	public boolean zoomHideHand() {
		return zoomHideHand != null && zoomHideHand;
	}

	public void setZoomHideHand(boolean enabled) {
		zoomHideHand = enabled;
		save();
	}

	public boolean zoomSmoothTransition() {
		return zoomSmoothTransition == null || zoomSmoothTransition;
	}

	public void setZoomSmoothTransition(boolean enabled) {
		zoomSmoothTransition = enabled;
		save();
	}

	/** Whether the mouse turns the view more slowly the more you zoom in, so it moves at the same speed on screen. */
	public boolean zoomScaleSensitivity() {
		return zoomScaleSensitivity == null || zoomScaleSensitivity;
	}

	public void setZoomScaleSensitivity(boolean enabled) {
		zoomScaleSensitivity = enabled;
		save();
	}

	public boolean zoomHideHud() {
		return zoomHideHud != null && zoomHideHud;
	}

	public void setZoomHideHud(boolean enabled) {
		zoomHideHud = enabled;
		save();
	}

	public float zoomOutSpeedMultiplier() {
		return (zoomOutSpeedMultiplier == null ? 18 : Math.max(ZOOM_OUT_SPEED_MIN, Math.min(ZOOM_OUT_SPEED_MAX, zoomOutSpeedMultiplier))) / 10.0F;
	}

	public int zoomOutSpeedMultiplierRaw() {
		return zoomOutSpeedMultiplier == null ? 18 : Math.max(ZOOM_OUT_SPEED_MIN, Math.min(ZOOM_OUT_SPEED_MAX, zoomOutSpeedMultiplier));
	}

	public void setZoomOutSpeedMultiplier(int value) {
		zoomOutSpeedMultiplier = Math.max(ZOOM_OUT_SPEED_MIN, Math.min(ZOOM_OUT_SPEED_MAX, value));
		save();
	}

	public boolean tweakFullbright() {
		return tweakFullbright != null && tweakFullbright;
	}

	public void setTweakFullbright(boolean enabled) {
		tweakFullbright = enabled;
		save();
	}

	public int tweakFullbrightStrength() {
		return clamp(tweakFullbrightStrength == null ? FULLBRIGHT_STRENGTH_MAX : tweakFullbrightStrength, FULLBRIGHT_STRENGTH_MIN, FULLBRIGHT_STRENGTH_MAX);
	}

	public float tweakFullbrightStrengthFactor() {
		if (!tweakFullbright()) {
			return 0.0F;
		}
		float rawFactor = tweakFullbrightStrength() / 100.0F;
		return (float) Math.pow(rawFactor, 6.0);
	}

	public void setTweakFullbrightStrength(int value) {
		tweakFullbrightStrength = clamp(value, FULLBRIGHT_STRENGTH_MIN, FULLBRIGHT_STRENGTH_MAX);
		save();
	}

	public boolean tweakNoFog() {
		return tweakNoFog != null && tweakNoFog;
	}

	public void setTweakNoFog(boolean enabled) {
		tweakNoFog = enabled;
		save();
	}

	public boolean tweakClearUnderwater() {
		return tweakClearUnderwater == null || tweakClearUnderwater;
	}

	public void setTweakClearUnderwater(boolean enabled) {
		tweakClearUnderwater = enabled;
		save();
	}

	public boolean tweakClearLava() {
		return tweakClearLava == null || tweakClearLava;
	}

	public void setTweakClearLava(boolean enabled) {
		tweakClearLava = enabled;
		save();
	}

	public boolean tweakNoEnvironmentFog() {
		return tweakNoEnvironmentFog == null || tweakNoEnvironmentFog;
	}

	public void setTweakNoEnvironmentFog(boolean enabled) {
		tweakNoEnvironmentFog = enabled;
		save();
	}

	public boolean tweakNoNetherParticles() {
		return tweakNoNetherParticles != null && tweakNoNetherParticles;
	}

	public void setTweakNoNetherParticles(boolean enabled) {
		tweakNoNetherParticles = enabled;
		save();
	}

	public boolean tweakNoFallingLeafParticles() {
		return tweakNoFallingLeafParticles != null && tweakNoFallingLeafParticles;
	}

	public void setTweakNoFallingLeafParticles(boolean enabled) {
		tweakNoFallingLeafParticles = enabled;
		save();
	}

	public boolean tweakNoHurtCam() {
		return tweakNoHurtCam != null && tweakNoHurtCam;
	}

	public void setTweakNoHurtCam(boolean enabled) {
		tweakNoHurtCam = enabled;
		save();
	}

	public boolean tweakFreelook() {
		return tweakFreelook != null && tweakFreelook;
	}

	public void setTweakFreelook(boolean enabled) {
		tweakFreelook = enabled;
		save();
	}

	/** Whether Freelook stays in the current perspective instead of switching from first to third person (#171). */
	public boolean freelookKeepPerspective() {
		return freelookKeepPerspective != null && freelookKeepPerspective;
	}

	public void setFreelookKeepPerspective(boolean enabled) {
		freelookKeepPerspective = enabled;
		save();
	}

	public void resetFreelookDefaults() {
		tweakFreelook = Boolean.FALSE;
		freelookKeepPerspective = Boolean.FALSE;
		save();
	}

	public boolean beaconRadiusOutline() {
		return beaconRadiusOutline != null && beaconRadiusOutline;
	}

	public void setBeaconRadiusOutline(boolean enabled) {
		beaconRadiusOutline = enabled;
		save();
	}

	public boolean lightLevelOverlay() {
		return lightLevelOverlay != null && lightLevelOverlay;
	}

	public void setLightLevelOverlay(boolean enabled) {
		lightLevelOverlay = enabled;
		save();
	}

	/** How far from the camera, in chunks, the Beacon Radius Outline looks for beacons; never past the render distance. */
	public int beaconRadiusRange() {
		return clamp(beaconRadiusRange == null ? BEACON_RADIUS_RANGE_MAX : beaconRadiusRange, BEACON_RADIUS_RANGE_MIN, BEACON_RADIUS_RANGE_MAX);
	}

	public void setBeaconRadiusRange(int chunks) {
		beaconRadiusRange = clamp(chunks, BEACON_RADIUS_RANGE_MIN, BEACON_RADIUS_RANGE_MAX);
		save();
	}

	/** Only outline beacons that give an effect, that is ones with a primary effect picked. */
	public boolean beaconRadiusActiveOnly() {
		return beaconRadiusActiveOnly != null && beaconRadiusActiveOnly;
	}

	public void setBeaconRadiusActiveOnly(boolean enabled) {
		beaconRadiusActiveOnly = enabled;
		save();
	}

	/** How many blocks apart the Beacon Radius Outline's grid lines are. */
	public int beaconRadiusGridSpacing() {
		return clamp(beaconRadiusGridSpacing == null ? BEACON_RADIUS_GRID_SPACING_DEFAULT : beaconRadiusGridSpacing, BEACON_RADIUS_GRID_SPACING_MIN, BEACON_RADIUS_GRID_SPACING_MAX);
	}

	public void setBeaconRadiusGridSpacing(int blocks) {
		beaconRadiusGridSpacing = clamp(blocks, BEACON_RADIUS_GRID_SPACING_MIN, BEACON_RADIUS_GRID_SPACING_MAX);
		save();
	}

	/** How wide the Beacon Radius Outline's grid lines are, in pixels; the cage's edges are half as wide again. */
	public int beaconRadiusLineWidth() {
		return clamp(beaconRadiusLineWidth == null ? BEACON_RADIUS_LINE_WIDTH_MIN : beaconRadiusLineWidth, BEACON_RADIUS_LINE_WIDTH_MIN, BEACON_RADIUS_LINE_WIDTH_MAX);
	}

	public void setBeaconRadiusLineWidth(int pixels) {
		beaconRadiusLineWidth = clamp(pixels, BEACON_RADIUS_LINE_WIDTH_MIN, BEACON_RADIUS_LINE_WIDTH_MAX);
		save();
	}

	/** Whether the beacon outline also shows on Xaero's Minimap and World Map when they are installed. */
	public boolean beaconRadiusXaero() {
		return beaconRadiusXaero == null || beaconRadiusXaero;
	}

	public void setBeaconRadiusXaero(boolean enabled) {
		beaconRadiusXaero = enabled;
		save();
	}

	public void resetBeaconRadiusDefaults() {
		beaconRadiusOutline = Boolean.FALSE;
		beaconRadiusRange = BEACON_RADIUS_RANGE_MAX;
		beaconRadiusActiveOnly = Boolean.FALSE;
		beaconRadiusGridSpacing = BEACON_RADIUS_GRID_SPACING_DEFAULT;
		beaconRadiusLineWidth = BEACON_RADIUS_LINE_WIDTH_MIN;
		beaconRadiusXaero = Boolean.TRUE;
		save();
	}

	/** How many blocks around the player the Light Level Overlay scans, in each direction. */
	public int lightLevelRange() {
		return clamp(lightLevelRange == null ? LIGHT_LEVEL_RANGE_DEFAULT : lightLevelRange, LIGHT_LEVEL_RANGE_MIN, LIGHT_LEVEL_RANGE_MAX);
	}

	public void setLightLevelRange(int blocks) {
		lightLevelRange = clamp(blocks, LIGHT_LEVEL_RANGE_MIN, LIGHT_LEVEL_RANGE_MAX);
		save();
	}

	/** Only mark spots at block light 0, where hostile mobs can spawn. */
	public boolean lightLevelSpawnableOnly() {
		return lightLevelSpawnableOnly != null && lightLevelSpawnableOnly;
	}

	public void setLightLevelSpawnableOnly(boolean enabled) {
		lightLevelSpawnableOnly = enabled;
		save();
	}

	public void resetLightLevelDefaults() {
		lightLevelOverlay = Boolean.FALSE;
		lightLevelRange = LIGHT_LEVEL_RANGE_DEFAULT;
		lightLevelSpawnableOnly = Boolean.FALSE;
		save();
	}

	public boolean tweakShulkerTooltipPreview() {
		return tweakShulkerTooltipPreview == null || tweakShulkerTooltipPreview;
	}

	public void setTweakShulkerTooltipPreview(boolean enabled) {
		tweakShulkerTooltipPreview = enabled;
		save();
	}

	public boolean shulkerPreviewColored() {
		return shulkerPreviewColored == null || shulkerPreviewColored;
	}

	public void setShulkerPreviewColored(boolean enabled) {
		shulkerPreviewColored = enabled;
		save();
	}

	public void resetShulkerPreviewDefaults() {
		tweakShulkerTooltipPreview = Boolean.TRUE;
		shulkerPreviewColored = Boolean.TRUE;
		save();
	}

	public boolean tweakBundleTooltipPreview() {
		return tweakBundleTooltipPreview == null || tweakBundleTooltipPreview;
	}

	public void setTweakBundleTooltipPreview(boolean enabled) {
		tweakBundleTooltipPreview = enabled;
		save();
	}

	public boolean tweakClearWeather() {
		return tweakClearWeather != null && tweakClearWeather;
	}

	public void setTweakClearWeather(boolean enabled) {
		tweakClearWeather = enabled;
		save();
	}

	public boolean tweakClearWeatherHideRain() {
		return tweakClearWeatherHideRain == null || tweakClearWeatherHideRain;
	}

	public void setTweakClearWeatherHideRain(boolean enabled) {
		tweakClearWeatherHideRain = enabled;
		save();
	}

	public boolean tweakClearWeatherHideSnow() {
		return tweakClearWeatherHideSnow == null || tweakClearWeatherHideSnow;
	}

	public void setTweakClearWeatherHideSnow(boolean enabled) {
		tweakClearWeatherHideSnow = enabled;
		save();
	}

	public boolean tweakClearWeatherHideRainEffects() {
		return tweakClearWeatherHideRainEffects == null || tweakClearWeatherHideRainEffects;
	}

	public void setTweakClearWeatherHideRainEffects(boolean enabled) {
		tweakClearWeatherHideRainEffects = enabled;
		save();
	}

	public boolean tweakClearWeatherHideThunderFlash() {
		return tweakClearWeatherHideThunderFlash == null || tweakClearWeatherHideThunderFlash;
	}

	public void setTweakClearWeatherHideThunderFlash(boolean enabled) {
		tweakClearWeatherHideThunderFlash = enabled;
		save();
	}

	public boolean tweakClearWeatherHideLightningBolts() {
		return tweakClearWeatherHideLightningBolts != null && tweakClearWeatherHideLightningBolts;
	}

	public void setTweakClearWeatherHideLightningBolts(boolean enabled) {
		tweakClearWeatherHideLightningBolts = enabled;
		save();
	}

	public boolean shouldHideThunderFlash() {
		return tweakClearWeather() && tweakClearWeatherHideThunderFlash();
	}

	public boolean shouldHideLightningBolts() {
		return tweakClearWeather() && tweakClearWeatherHideLightningBolts();
	}

	public boolean shouldHideClearWeatherRain() {
		return tweakClearWeather() && tweakClearWeatherHideRain();
	}

	public boolean shouldHideClearWeatherSnow() {
		return tweakClearWeather() && tweakClearWeatherHideSnow();
	}

	public boolean shouldHideClearWeatherRainEffects() {
		return tweakClearWeather() && (tweakClearWeatherHideRain() || tweakClearWeatherHideRainEffects());
	}

	public boolean tweakNoFireOverlay() {
		return tweakNoFireOverlay != null && tweakNoFireOverlay;
	}

	public void setTweakNoFireOverlay(boolean enabled) {
		tweakNoFireOverlay = enabled;
		save();
	}

	public boolean tweakLowFireOverlay() {
		return tweakLowFireOverlay != null && tweakLowFireOverlay;
	}

	public void setTweakLowFireOverlay(boolean enabled) {
		tweakLowFireOverlay = enabled;
		save();
	}

	/** Whether the raised shield is drawn lower on screen in first person. */
	public boolean tweakLowShield() {
		return tweakLowShield != null && tweakLowShield;
	}

	public void setTweakLowShield(boolean enabled) {
		tweakLowShield = enabled;
		save();
	}

	/** How far the raised shield is lowered, in percent of the most it can be. */
	public int lowShieldAmount() {
		return clamp(lowShieldAmount == null ? LOW_SHIELD_AMOUNT_DEFAULT : lowShieldAmount, LOW_SHIELD_AMOUNT_MIN, LOW_SHIELD_AMOUNT_MAX);
	}

	public void setLowShieldAmount(int percent) {
		lowShieldAmount = clamp(percent, LOW_SHIELD_AMOUNT_MIN, LOW_SHIELD_AMOUNT_MAX);
		save();
	}

	public void resetLowShieldDefaults() {
		tweakLowShield = Boolean.FALSE;
		lowShieldAmount = LOW_SHIELD_AMOUNT_DEFAULT;
		save();
	}

	/** Whether a Totem of Undying you hold is drawn lower on screen in first person. */
	public boolean tweakLowTotem() {
		return tweakLowTotem != null && tweakLowTotem;
	}

	public void setTweakLowTotem(boolean enabled) {
		tweakLowTotem = enabled;
		save();
	}

	/** How far the held totem is lowered, in percent of the most it can be. */
	public int lowTotemAmount() {
		return clamp(lowTotemAmount == null ? LOW_TOTEM_AMOUNT_DEFAULT : lowTotemAmount, LOW_TOTEM_AMOUNT_MIN, LOW_TOTEM_AMOUNT_MAX);
	}

	public void setLowTotemAmount(int percent) {
		lowTotemAmount = clamp(percent, LOW_TOTEM_AMOUNT_MIN, LOW_TOTEM_AMOUNT_MAX);
		save();
	}

	public void resetLowTotemDefaults() {
		tweakLowTotem = Boolean.FALSE;
		lowTotemAmount = LOW_TOTEM_AMOUNT_DEFAULT;
		save();
	}

	/** Whether the Totem of Undying pop animation is drawn smaller. */
	public boolean tweakSmallTotem() {
		return tweakSmallTotem != null && tweakSmallTotem;
	}

	public void setTweakSmallTotem(boolean enabled) {
		tweakSmallTotem = enabled;
		save();
	}

	/** How big the totem animation is, in percent of its normal size. */
	public int smallTotemSize() {
		return clamp(smallTotemSize == null ? SMALL_TOTEM_SIZE_DEFAULT : smallTotemSize, SMALL_TOTEM_SIZE_MIN, SMALL_TOTEM_SIZE_MAX);
	}

	public void setSmallTotemSize(int percent) {
		smallTotemSize = clamp(percent, SMALL_TOTEM_SIZE_MIN, SMALL_TOTEM_SIZE_MAX);
		save();
	}

	public void resetSmallTotemDefaults() {
		tweakSmallTotem = Boolean.FALSE;
		smallTotemSize = SMALL_TOTEM_SIZE_DEFAULT;
		save();
	}

	public boolean tweakNoNausea() {
		return tweakNoNausea != null && tweakNoNausea;
	}

	public void setTweakNoNausea(boolean enabled) {
		tweakNoNausea = enabled;
		save();
	}

	public boolean tweakNoSpyglassOverlay() {
		return tweakNoSpyglassOverlay != null && tweakNoSpyglassOverlay;
	}

	public void setTweakNoSpyglassOverlay(boolean enabled) {
		tweakNoSpyglassOverlay = enabled;
		save();
	}

	public boolean tweakHideEffects() {
		return tweakHideEffects != null && tweakHideEffects;
	}

	public void setTweakHideEffects(boolean enabled) {
		tweakHideEffects = enabled;
		save();
	}

	public boolean tweakHideEffectsHud() {
		return tweakHideEffectsHud == null || tweakHideEffectsHud;
	}

	public void setTweakHideEffectsHud(boolean enabled) {
		tweakHideEffectsHud = enabled;
		save();
	}

	public boolean tweakHideEffectsInventory() {
		return tweakHideEffectsInventory == null || tweakHideEffectsInventory;
	}

	public void setTweakHideEffectsInventory(boolean enabled) {
		tweakHideEffectsInventory = enabled;
		save();
	}

	/** Hide Effects (#176): whether the effect icons in the HUD's top-right corner are hidden. */
	public boolean hideHudEffects() {
		return tweakHideEffects() && tweakHideEffectsHud();
	}

	/** Hide Effects (#176): whether the effect list beside the inventory is hidden. */
	public boolean hideInventoryEffects() {
		return tweakHideEffects() && tweakHideEffectsInventory();
	}

	public void resetHideEffectsDefaults() {
		tweakHideEffects = Boolean.FALSE;
		tweakHideEffectsHud = Boolean.TRUE;
		tweakHideEffectsInventory = Boolean.TRUE;
		save();
	}

	public boolean tweakNoPumpkinOverlay() {
		return tweakNoPumpkinOverlay != null && tweakNoPumpkinOverlay;
	}

	public void setTweakNoPumpkinOverlay(boolean enabled) {
		tweakNoPumpkinOverlay = enabled;
		save();
	}

	public boolean tweakFastPlace() {
		return tweakFastPlace != null && tweakFastPlace;
	}

	public void setTweakFastPlace(boolean enabled) {
		tweakFastPlace = enabled;
		save();
	}

	public boolean tweakFastUse() {
		return tweakFastUse != null && tweakFastUse;
	}

	public void setTweakFastUse(boolean enabled) {
		tweakFastUse = enabled;
		save();
	}

	public boolean tweakAntiDurabilityBreak() {
		return tweakAntiDurabilityBreak != null && tweakAntiDurabilityBreak;
	}

	public void setTweakAntiDurabilityBreak(boolean enabled) {
		tweakAntiDurabilityBreak = enabled;
		save();
	}

	public AntiDurabilityUnit antiDurabilityUnit() {
		return AntiDurabilityUnit.fromName(antiDurabilityUnit);
	}

	public void setAntiDurabilityUnit(AntiDurabilityUnit unit) {
		antiDurabilityUnit = (unit == null ? AntiDurabilityUnit.DURABILITY : unit).name();
		save();
	}

	/** Protect At: items with this much durability left or less (in {@link #antiDurabilityUnit()}) are kept from breaking. */
	public int antiDurabilityProtectAt() {
		return clamp(antiDurabilityProtectAt == null ? ANTI_DURABILITY_PROTECT_AT_DEFAULT : antiDurabilityProtectAt, ANTI_DURABILITY_THRESHOLD_MIN, ANTI_DURABILITY_THRESHOLD_MAX);
	}

	public void setAntiDurabilityProtectAt(int value) {
		antiDurabilityProtectAt = clamp(value, ANTI_DURABILITY_THRESHOLD_MIN, ANTI_DURABILITY_THRESHOLD_MAX);
		save();
	}

	public boolean antiDurabilityWarning() {
		return antiDurabilityWarning != null && antiDurabilityWarning;
	}

	public void setAntiDurabilityWarning(boolean enabled) {
		antiDurabilityWarning = enabled;
		save();
	}

	public int antiDurabilityWarnAt() {
		return clamp(antiDurabilityWarnAt == null ? ANTI_DURABILITY_WARN_AT_DEFAULT : antiDurabilityWarnAt, ANTI_DURABILITY_THRESHOLD_MIN, ANTI_DURABILITY_THRESHOLD_MAX);
	}

	public void setAntiDurabilityWarnAt(int value) {
		antiDurabilityWarnAt = clamp(value, ANTI_DURABILITY_THRESHOLD_MIN, ANTI_DURABILITY_THRESHOLD_MAX);
		save();
	}

	public void resetAntiDurabilityBreakDefaults() {
		setAntiDurabilityBreakDefaults();
		save();
	}

	private void setAntiDurabilityBreakDefaults() {
		tweakAntiDurabilityBreak = Boolean.FALSE;
		antiDurabilityUnit = AntiDurabilityUnit.DURABILITY.name();
		antiDurabilityProtectAt = ANTI_DURABILITY_PROTECT_AT_DEFAULT;
		antiDurabilityWarning = Boolean.FALSE;
		antiDurabilityWarnAt = ANTI_DURABILITY_WARN_AT_DEFAULT;
	}

	public boolean tweakSafeWalk() {
		return tweakSafeWalk != null && tweakSafeWalk;
	}

	public void setTweakSafeWalk(boolean enabled) {
		tweakSafeWalk = enabled;
		save();
	}

	public boolean tweakPlaceBelow() {
		return tweakPlaceBelow != null && tweakPlaceBelow;
	}

	public void setTweakPlaceBelow(boolean enabled) {
		tweakPlaceBelow = enabled;
		save();
	}

	public boolean tweakLockedYPlacement() {
		return tweakLockedYPlacement != null && tweakLockedYPlacement;
	}

	public void setTweakLockedYPlacement(boolean enabled) {
		tweakLockedYPlacement = enabled;
		if (!enabled && net.emutils.client.EMUtilsClient.tweaks() != null) {
			net.emutils.client.EMUtilsClient.tweaks().lockedYPlacement().reset();
		}
		save();
	}

	/** Features that give an edge over other players may run (#213); see {@link #unfairFeatures}. */
	public boolean unfairFeatures() {
		return unfairFeatures == null || unfairFeatures;
	}

	public void setUnfairFeatures(boolean enabled) {
		unfairFeatures = enabled;
		save();
	}

	public boolean tweakFreeCamera() {
		return tweakFreeCamera != null && tweakFreeCamera;
	}

	public void setTweakFreeCamera(boolean enabled) {
		tweakFreeCamera = enabled;
		save();
	}

	public FreeCameraHudMode freeCameraHudMode() {
		return FreeCameraHudMode.fromName(freeCameraHudMode);
	}

	public void setFreeCameraHudMode(FreeCameraHudMode mode) {
		freeCameraHudMode = (mode == null ? FreeCameraHudMode.SPECTATOR : mode).name();
		save();
	}

	public int freeCameraBoostMultiplier() {
		return clamp(freeCameraBoostMultiplier == null ? 3 : freeCameraBoostMultiplier, FREE_CAMERA_BOOST_MULTIPLIER_MIN, FREE_CAMERA_BOOST_MULTIPLIER_MAX);
	}

	public void setFreeCameraBoostMultiplier(int multiplier) {
		freeCameraBoostMultiplier = clamp(multiplier, FREE_CAMERA_BOOST_MULTIPLIER_MIN, FREE_CAMERA_BOOST_MULTIPLIER_MAX);
		save();
	}

	/** Free Camera's horizontal speed, in percent of its base speed. */
	public int freeCameraHorizontalSpeed() {
		return clamp(freeCameraHorizontalSpeed == null ? FREE_CAMERA_SPEED_DEFAULT : freeCameraHorizontalSpeed, FREE_CAMERA_SPEED_MIN, FREE_CAMERA_SPEED_MAX);
	}

	public void setFreeCameraHorizontalSpeed(int percent) {
		freeCameraHorizontalSpeed = clamp(percent, FREE_CAMERA_SPEED_MIN, FREE_CAMERA_SPEED_MAX);
		save();
	}

	/** Free Camera's up and down speed, in percent of its base speed. */
	public int freeCameraVerticalSpeed() {
		return clamp(freeCameraVerticalSpeed == null ? FREE_CAMERA_SPEED_DEFAULT : freeCameraVerticalSpeed, FREE_CAMERA_SPEED_MIN, FREE_CAMERA_SPEED_MAX);
	}

	public void setFreeCameraVerticalSpeed(int percent) {
		freeCameraVerticalSpeed = clamp(percent, FREE_CAMERA_SPEED_MIN, FREE_CAMERA_SPEED_MAX);
		save();
	}

	public boolean freeCameraCollision() {
		return freeCameraCollision != null && freeCameraCollision;
	}

	public void setFreeCameraCollision(boolean enabled) {
		freeCameraCollision = enabled;
		save();
	}

	public boolean freeCameraDoubleTap() {
		return freeCameraDoubleTap != null && freeCameraDoubleTap;
	}

	public void setFreeCameraDoubleTap(boolean enabled) {
		freeCameraDoubleTap = enabled;
		save();
	}

	public boolean freeCameraCustomFov() {
		return freeCameraCustomFov != null && freeCameraCustomFov;
	}

	public void setFreeCameraCustomFov(boolean enabled) {
		freeCameraCustomFov = enabled;
		save();
	}

	public int freeCameraFov() {
		return clamp(freeCameraFov == null ? FREE_CAMERA_FOV_DEFAULT : freeCameraFov, FREE_CAMERA_FOV_MIN, FREE_CAMERA_FOV_MAX);
	}

	public void setFreeCameraFov(int fov) {
		freeCameraFov = clamp(fov, FREE_CAMERA_FOV_MIN, FREE_CAMERA_FOV_MAX);
		save();
	}

	/** Free Camera's settings, besides whether it is on. */
	public void resetFreeCameraSettings() {
		freeCameraHudMode = FreeCameraHudMode.SPECTATOR.name();
		freeCameraBoostMultiplier = 3;
		freeCameraHorizontalSpeed = FREE_CAMERA_SPEED_DEFAULT;
		freeCameraVerticalSpeed = FREE_CAMERA_SPEED_DEFAULT;
		freeCameraCollision = Boolean.FALSE;
		freeCameraDoubleTap = Boolean.FALSE;
		freeCameraCustomFov = Boolean.FALSE;
		freeCameraFov = FREE_CAMERA_FOV_DEFAULT;
		save();
	}

	public boolean tweakAutoSwitchElytra() {
		return tweakAutoSwitchElytra != null && tweakAutoSwitchElytra;
	}

	public boolean autoFlightGearEnabled() {
		return autoFlightGearEnabled != null && autoFlightGearEnabled;
	}

	public void setAutoFlightGearEnabled(boolean enabled) {
		autoFlightGearEnabled = enabled;
		if (enabled && !tweakAutoSwitchElytra() && !tweakAutoSwitchRockets()) {
			tweakAutoSwitchElytra = Boolean.TRUE;
			tweakAutoSwitchRockets = Boolean.TRUE;
		}
		save();
	}

	public void setTweakAutoSwitchElytra(boolean enabled) {
		tweakAutoSwitchElytra = enabled;
		save();
	}

	public boolean tweakAutoSwitchRockets() {
		return tweakAutoSwitchRockets != null && tweakAutoSwitchRockets;
	}

	public void setTweakAutoSwitchRockets(boolean enabled) {
		tweakAutoSwitchRockets = enabled;
		save();
	}

	public boolean autoFlightIgnoreShortFalls() {
		return autoFlightIgnoreShortFalls == null || autoFlightIgnoreShortFalls;
	}

	public boolean autoFlightDoubleJump() {
		return autoFlightDoubleJump != null && autoFlightDoubleJump;
	}

	public void setAutoFlightDoubleJump(boolean enabled) {
		autoFlightDoubleJump = enabled;
		save();
	}

	public void setAutoFlightIgnoreShortFalls(boolean enabled) {
		autoFlightIgnoreShortFalls = enabled;
		save();
	}

	public int autoSwitchRocketsHotbarSlot() {
		return autoSwitchRocketsHotbarSlot == null
			? HOTBAR_SLOT_MAX
			: clamp(autoSwitchRocketsHotbarSlot, HOTBAR_SLOT_MIN, HOTBAR_SLOT_MAX);
	}

	public void setAutoSwitchRocketsHotbarSlot(int slot) {
		autoSwitchRocketsHotbarSlot = clamp(slot, HOTBAR_SLOT_MIN, HOTBAR_SLOT_MAX);
		save();
	}

	public boolean autoToolEnabled() {
		return autoToolEnabled != null && autoToolEnabled;
	}

	public void setAutoToolEnabled(boolean enabled) {
		autoToolEnabled = enabled;
		save();
	}

	public AutoToolMode autoToolMode() {
		return AutoToolMode.fromName(autoToolMode);
	}

	public void setAutoToolMode(AutoToolMode mode) {
		autoToolMode = (mode == null ? AutoToolMode.LEGIT : mode).name();
		save();
	}

	public boolean autoToolReturnToPreviousItem() {
		return autoToolReturnToPreviousItem != null && autoToolReturnToPreviousItem;
	}

	public void setAutoToolReturnToPreviousItem(boolean enabled) {
		autoToolReturnToPreviousItem = enabled;
		save();
	}

	/**
	 * Auto Tool's enchantment priority list (#50): every {@link AutoToolEnchantment} once. Between tools
	 * that can mine a block, the first enchantment that tells them apart decides.
	 */
	public List<AutoToolEnchantment> autoToolEnchantmentOrder() {
		List<AutoToolEnchantment> order = new ArrayList<>();
		if (autoToolEnchantmentOrder != null) {
			for (String name : autoToolEnchantmentOrder) {
				AutoToolEnchantment enchantment = AutoToolEnchantment.fromName(name);
				if (enchantment != null && !order.contains(enchantment)) {
					order.add(enchantment);
				}
			}
		}
		for (AutoToolEnchantment enchantment : AutoToolEnchantment.DEFAULT_ORDER) {
			if (!order.contains(enchantment)) {
				order.add(enchantment);
			}
		}
		return order;
	}

	/** Moves {@code enchantment} {@code delta} places up (negative) or down in Auto Tool's priority list. */
	public void moveAutoToolEnchantment(AutoToolEnchantment enchantment, int delta) {
		List<AutoToolEnchantment> order = autoToolEnchantmentOrder();
		int from = order.indexOf(enchantment);
		int to = Math.clamp(from + delta, 0, order.size() - 1);
		if (from < 0 || from == to) {
			return;
		}
		order.remove(from);
		order.add(to, enchantment);
		autoToolEnchantmentOrder = order.stream().map(AutoToolEnchantment::name).collect(Collectors.toCollection(ArrayList::new));
		save();
	}

	public boolean autoToolEnchantmentEnabled(AutoToolEnchantment enchantment) {
		Boolean enabled = switch (enchantment) {
			case FORTUNE -> autoToolFortune;
			case SILK_TOUCH -> autoToolSilkTouch;
			case EFFICIENCY -> autoToolEfficiency;
		};
		return enabled == null || enabled;
	}

	public void setAutoToolEnchantmentEnabled(AutoToolEnchantment enchantment, boolean enabled) {
		switch (enchantment) {
			case FORTUNE -> autoToolFortune = enabled;
			case SILK_TOUCH -> autoToolSilkTouch = enabled;
			case EFFICIENCY -> autoToolEfficiency = enabled;
		}
		save();
	}

	/** Whether Auto Tool may use hotbar slot {@code slot} (0-8). */
	public boolean autoToolHotbarSlot(int slot) {
		int slots = autoToolHotbarSlots == null ? AUTO_TOOL_HOTBAR_SLOTS_ALL : autoToolHotbarSlots;
		return (slots & (1 << slot)) != 0;
	}

	public void setAutoToolHotbarSlot(int slot, boolean enabled) {
		int slots = autoToolHotbarSlots == null ? AUTO_TOOL_HOTBAR_SLOTS_ALL : autoToolHotbarSlots;
		autoToolHotbarSlots = (enabled ? slots | (1 << slot) : slots & ~(1 << slot)) & AUTO_TOOL_HOTBAR_SLOTS_ALL;
		save();
	}

	private void setAutoToolSelectionDefaults() {
		autoToolEnchantmentOrder = null;
		autoToolFortune = Boolean.TRUE;
		autoToolSilkTouch = Boolean.TRUE;
		autoToolEfficiency = Boolean.TRUE;
		autoToolHotbarSlots = AUTO_TOOL_HOTBAR_SLOTS_ALL;
	}

	public boolean tweakOwnNametag() {
		return tweakOwnNametag != null && tweakOwnNametag;
	}

	public void setTweakOwnNametag(boolean enabled) {
		tweakOwnNametag = enabled;
		save();
	}

	public boolean tweaksEnabled() {
		return tweakFullbright()
			|| tweakNoFog()
			|| tweakClearUnderwater()
			|| tweakClearLava()
			|| tweakNoEnvironmentFog()
			|| tweakNoNetherParticles()
			|| tweakNoFallingLeafParticles()
			|| tweakNoHurtCam()
			|| tweakFreelook()
			|| beaconRadiusOutline()
			|| lightLevelOverlay()
			|| tweakShulkerTooltipPreview()
			|| tweakBundleTooltipPreview()
			|| tweakClearWeather()
			|| tweakNoFireOverlay()
			|| tweakLowFireOverlay()
			|| tweakLowShield()
			|| tweakLowTotem()
			|| tweakSmallTotem()
			|| tweakNoNausea()
			|| tweakNoSpyglassOverlay()
			|| tweakNoPumpkinOverlay()
			|| tweakFastPlace()
			|| tweakFastUse()
			|| tweakAntiDurabilityBreak()
			|| tweakSafeWalk()
			|| tweakPlaceBelow()
			|| tweakLockedYPlacement()
			|| tweakFreeCamera()
			|| autoFlightGearEnabled()
			|| autoToolEnabled()
			|| tweakOwnNametag();
	}

	public boolean packManagerEnabled() {
		return packManagerEnabled == null || packManagerEnabled;
	}

	public void setPackManagerEnabled(boolean enabled) {
		packManagerEnabled = enabled;
		save();
	}

	public boolean settingsUiDark() {
		return settingsUiDark == null || settingsUiDark;
	}

	public void setSettingsUiDark(boolean dark) {
		settingsUiDark = dark;
		save();
	}

	/** The accent color picked for the menus, opaque. */
	public int uiAccent() {
		return uiAccent == null ? UI_ACCENT_DEFAULT : uiAccent | 0xFF000000;
	}

	public void setUiAccent(int argb) {
		uiAccent = argb | 0xFF000000;
		save();
	}

	/** Whether the active profile's color is the accent instead of {@link #uiAccent()}. */
	public boolean uiAccentFromProfile() {
		return uiAccentFromProfile != null && uiAccentFromProfile;
	}

	public void setUiAccentFromProfile(boolean fromProfile) {
		uiAccentFromProfile = fromProfile;
		save();
	}

	public UiFontFamily uiFont() {
		return UiFontFamily.byName(uiFont);
	}

	public void setUiFont(UiFontFamily family) {
		uiFont = family.name();
		save();
	}

	public UiCodeFont uiCodeFont() {
		return UiCodeFont.byName(uiCodeFont);
	}

	public void setUiCodeFont(UiCodeFont font) {
		uiCodeFont = font.name();
		save();
	}

	/** The code font's size, in percent of the normal size. */
	public int uiCodeSize() {
		return clamp(uiCodeSize == null ? 100 : uiCodeSize, UI_CODE_SIZE_MIN, UI_CODE_SIZE_MAX);
	}

	public void setUiCodeSize(int percent) {
		uiCodeSize = clamp(percent, UI_CODE_SIZE_MIN, UI_CODE_SIZE_MAX);
		save();
	}

	/** Menu text size in percent; code has {@link #uiCodeSize()}. */
	public int uiTextSize() {
		return clamp(uiTextSize == null ? 100 : uiTextSize, UI_TEXT_SIZE_MIN, UI_TEXT_SIZE_MAX);
	}

	public void setUiTextSize(int percent) {
		uiTextSize = clamp(percent, UI_TEXT_SIZE_MIN, UI_TEXT_SIZE_MAX);
		save();
	}

	public UiMotion uiMotion() {
		return UiMotion.byName(uiMotion);
	}

	public void setUiMotion(UiMotion motion) {
		uiMotion = motion.name();
		save();
	}

	/** How strongly the world behind menus is blurred, in percent. */
	public int uiBackgroundBlur() {
		return clamp(uiBackgroundBlur == null ? 100 : uiBackgroundBlur, 0, 100);
	}

	public void setUiBackgroundBlur(int percent) {
		uiBackgroundBlur = clamp(percent, 0, 100);
		save();
	}

	/** How strongly the world behind menus is darkened, in percent. */
	public int uiBackgroundDim() {
		return clamp(uiBackgroundDim == null ? 100 : uiBackgroundDim, 0, 100);
	}

	public void setUiBackgroundDim(int percent) {
		uiBackgroundDim = clamp(percent, 0, 100);
		save();
	}

	public int uiPanelOpacity() {
		return clamp(uiPanelOpacity == null ? 100 : uiPanelOpacity, UI_PANEL_OPACITY_MIN, 100);
	}

	public void setUiPanelOpacity(int percent) {
		uiPanelOpacity = clamp(percent, UI_PANEL_OPACITY_MIN, 100);
		save();
	}

	/** Corner radii in percent of the designed ones; 0 is square. */
	public int uiCornerRoundness() {
		return clamp(uiCornerRoundness == null ? 100 : uiCornerRoundness, 0, 100);
	}

	public void setUiCornerRoundness(int percent) {
		uiCornerRoundness = clamp(percent, 0, 100);
		save();
	}

	public boolean uiCompactCards() {
		return uiCompactCards != null && uiCompactCards;
	}

	public void setUiCompactCards(boolean compact) {
		uiCompactCards = compact;
		save();
	}

	public boolean uiCategoryColors() {
		return uiCategoryColors == null || uiCategoryColors;
	}

	public void setUiCategoryColors(boolean colors) {
		uiCategoryColors = colors;
		save();
	}

	public boolean uiHighContrast() {
		return uiHighContrast != null && uiHighContrast;
	}

	public void setUiHighContrast(boolean highContrast) {
		uiHighContrast = highContrast;
		save();
	}

	public boolean uiRememberPosition() {
		return uiRememberPosition != null && uiRememberPosition;
	}

	/** Turning it off forgets the saved position. */
	public void setUiRememberPosition(boolean remember) {
		uiRememberPosition = remember;
		if (!remember) {
			uiLastGroup = null;
			uiLastScroll = null;
			uiLastSheet = null;
		}
		save();
	}

	/** The hub category the menu was left on, or null for All. */
	public @Nullable String uiLastGroup() {
		return uiLastGroup;
	}

	public int uiLastScroll() {
		return uiLastScroll == null ? 0 : Math.max(0, uiLastScroll);
	}

	/** The feature whose sheet was open when the menu was left, or null. */
	public @Nullable String uiLastSheet() {
		return uiLastSheet;
	}

	public void setUiLastPosition(@Nullable String group, int scroll, @Nullable String sheet) {
		uiLastGroup = group;
		uiLastScroll = Math.max(0, scroll);
		uiLastSheet = sheet;
		save();
	}

	public void resetMenuSettings() {
		settingsUiDark = Boolean.TRUE;
		uiAccent = UI_ACCENT_DEFAULT;
		uiAccentFromProfile = Boolean.FALSE;
		uiFont = UiFontFamily.NUNITO.name();
		uiCodeFont = UiCodeFont.JETBRAINS_MONO.name();
		uiCodeSize = 100;
		uiTextSize = 100;
		uiMotion = UiMotion.NORMAL.name();
		uiBackgroundBlur = 100;
		uiBackgroundDim = 100;
		uiPanelOpacity = 100;
		uiCornerRoundness = 100;
		uiCompactCards = Boolean.FALSE;
		uiCategoryColors = Boolean.TRUE;
		uiHighContrast = Boolean.FALSE;
		uiRememberPosition = Boolean.FALSE;
		uiLastGroup = null;
		uiLastScroll = null;
		uiLastSheet = null;
		save();
	}

	/**
	 * Takes over how the menus look from {@code other}: the theme, accent and fonts belong to the
	 * player, not to a profile, so they carry over when profiles switch or a config is imported.
	 */
	public void copyMenuSettingsFrom(EMUtilsConfig other) {
		settingsUiDark = other.settingsUiDark();
		uiAccent = other.uiAccent();
		uiAccentFromProfile = other.uiAccentFromProfile();
		uiFont = other.uiFont().name();
		uiCodeFont = other.uiCodeFont().name();
		uiCodeSize = other.uiCodeSize();
		uiTextSize = other.uiTextSize();
		uiMotion = other.uiMotion().name();
		uiBackgroundBlur = other.uiBackgroundBlur();
		uiBackgroundDim = other.uiBackgroundDim();
		uiPanelOpacity = other.uiPanelOpacity();
		uiCornerRoundness = other.uiCornerRoundness();
		uiCompactCards = other.uiCompactCards();
		uiCategoryColors = other.uiCategoryColors();
		uiHighContrast = other.uiHighContrast();
		uiRememberPosition = other.uiRememberPosition();
		uiLastGroup = other.uiLastGroup();
		uiLastScroll = other.uiLastScroll();
		uiLastSheet = other.uiLastSheet();
		save();
	}

	public boolean packManagerShowShadersWithoutIris() {
		return packManagerShowShadersWithoutIris == null || packManagerShowShadersWithoutIris;
	}

	public void setPackManagerShowShadersWithoutIris(boolean enabled) {
		packManagerShowShadersWithoutIris = enabled;
		save();
	}

	/** Whether Minecraft's Resource Packs button in Options opens the Pack Manager instead (#114). */
	public boolean packManagerReplaceResourcePacksButton() {
		return packManagerReplaceResourcePacksButton != null && packManagerReplaceResourcePacksButton;
	}

	public void setPackManagerReplaceResourcePacksButton(boolean enabled) {
		packManagerReplaceResourcePacksButton = enabled;
		save();
	}

	public int packManagerSearchLimit() {
		return clampPackManagerSearchLimit(packManagerSearchLimit == null ? 20 : packManagerSearchLimit);
	}

	public void setPackManagerSearchLimit(int limit) {
		packManagerSearchLimit = clampPackManagerSearchLimit(limit);
		save();
	}

	public boolean customCapes() {
		return customCapes == null || customCapes;
	}

	public void setCustomCapes(boolean enabled) {
		customCapes = enabled;
		save();
		CustomCapeManager.reload();
	}

	public boolean capeOptifine() {
		return capeOptifine == null || capeOptifine;
	}

	public void setCapeOptifine(boolean enabled) {
		capeOptifine = enabled;
		save();
		CustomCapeManager.reload();
	}

	public boolean capeLabyMod() {
		return capeLabyMod == null || capeLabyMod;
	}

	public void setCapeLabyMod(boolean enabled) {
		capeLabyMod = enabled;
		save();
		CustomCapeManager.reload();
	}

	public boolean capeMinecraftCapes() {
		return capeMinecraftCapes == null || capeMinecraftCapes;
	}

	public void setCapeMinecraftCapes(boolean enabled) {
		capeMinecraftCapes = enabled;
		save();
		CustomCapeManager.reload();
	}

	public boolean capeCosmetica() {
		return capeCosmetica == null || capeCosmetica;
	}

	public void setCapeCosmetica(boolean enabled) {
		capeCosmetica = enabled;
		save();
		CustomCapeManager.reload();
	}

	public boolean capeCloaksPlus() {
		return capeCloaksPlus == null || capeCloaksPlus;
	}

	public void setCapeCloaksPlus(boolean enabled) {
		capeCloaksPlus = enabled;
		save();
		CustomCapeManager.reload();
	}

	/** Whether official Minecraft capes show; off hides them, even for players with no other cape (#52). */
	public boolean capeMinecraft() {
		return capeMinecraft == null || capeMinecraft;
	}

	public void setCapeMinecraft(boolean enabled) {
		capeMinecraft = enabled;
		save();
		CustomCapeManager.reload();
	}

	/**
	 * The cape priority list (#52): every {@link CapeSource} once, the first with a cape for a player wins.
	 * Configs from before it put their old Preferred Provider first, then the default order.
	 */
	public List<CapeSource> capeOrder() {
		List<CapeSource> order = new ArrayList<>();
		if (capeOrder != null) {
			for (String name : capeOrder) {
				CapeSource source = CapeSource.fromName(name);
				if (source != null && !order.contains(source)) {
					order.add(source);
				}
			}
		} else {
			CapeSource preferred = CapeSource.fromName(capePreferredProvider);
			if (preferred != null) {
				order.add(preferred);
			}
		}
		for (CapeSource source : CapeSource.DEFAULT_ORDER) {
			if (!order.contains(source)) {
				order.add(source);
			}
		}
		return order;
	}

	/** Moves {@code source} {@code delta} places up (negative) or down in the cape priority list. */
	public void moveCapeSource(CapeSource source, int delta) {
		List<CapeSource> order = capeOrder();
		int from = order.indexOf(source);
		int to = Math.clamp(from + delta, 0, order.size() - 1);
		if (from < 0 || from == to) {
			return;
		}
		order.remove(from);
		order.add(to, source);
		capeOrder = order.stream().map(CapeSource::name).collect(Collectors.toCollection(ArrayList::new));
		save();
		CustomCapeManager.reload();
	}

	public boolean capesEnabled() {
		return customCapes()
			&& (capeOptifine()
				|| capeLabyMod()
				|| capeMinecraftCapes()
				|| capeCosmetica()
				|| capeCloaksPlus());
	}

	/** Spotify's main toggle: with it off, neither the pause menu player nor the HUD player shows (#127). */
	public boolean spotifyEnabled() {
		return spotifyEnabled != null && spotifyEnabled;
	}

	/** Turning Spotify on with both players off turns both on, so the toggle always does something. */
	public void setSpotifyEnabled(boolean enabled) {
		spotifyEnabled = enabled;
		if (enabled && !spotifyPlayerEnabled() && !spotifyHudOverlay()) {
			spotifyPlayerEnabled = Boolean.TRUE;
			spotifyHudOverlay = Boolean.TRUE;
		}
		save();
	}

	public boolean spotifyPlayerEnabled() {
		return spotifyPlayerEnabled != null && spotifyPlayerEnabled;
	}

	public void setSpotifyPlayerEnabled(boolean enabled) {
		spotifyPlayerEnabled = enabled;
		save();
	}

	public boolean spotifyHudOverlay() {
		return spotifyHudOverlay != null && spotifyHudOverlay;
	}

	public void setSpotifyHudOverlay(boolean enabled) {
		spotifyHudOverlay = enabled;
		save();
	}

	/** Whether titles too long for the pause menu player scroll through, instead of ending in "...". */
	public boolean spotifyPlayerScrollTitles() {
		return spotifyPlayerScrollTitles == null || spotifyPlayerScrollTitles;
	}

	public void setSpotifyPlayerScrollTitles(boolean enabled) {
		spotifyPlayerScrollTitles = enabled;
		save();
	}

	/** Whether titles too long for the HUD card scroll through, instead of ending in "...". */
	public boolean spotifyHudScrollTitles() {
		return spotifyHudScrollTitles == null || spotifyHudScrollTitles;
	}

	public void setSpotifyHudScrollTitles(boolean enabled) {
		spotifyHudScrollTitles = enabled;
		save();
	}

	public HudOverlayAnchor spotifyHudAnchor() {
		return HudOverlayAnchor.fromName(spotifyHudAnchor);
	}

	public void setSpotifyHudAnchor(HudOverlayAnchor anchor) {
		spotifyHudAnchor = (anchor == null ? HudOverlayAnchor.BOTTOM_RIGHT : anchor).name();
		save();
	}

	public int spotifyHudBackgroundOpacity() {
		return clampHudBackgroundOpacity(spotifyHudBackgroundOpacity == null ? 100 : spotifyHudBackgroundOpacity);
	}

	public void setSpotifyHudBackgroundOpacity(int opacity) {
		spotifyHudBackgroundOpacity = clampHudBackgroundOpacity(opacity);
		save();
	}

	public boolean inventoryToolsEnabled() {
		return inventoryToolsEnabled == null || inventoryToolsEnabled;
	}

	public void setInventoryToolsEnabled(boolean enabled) {
		inventoryToolsEnabled = enabled;
		save();
	}

	public boolean slotLockingEnabled() {
		return slotLockingEnabled == null || slotLockingEnabled;
	}

	public void setSlotLockingEnabled(boolean enabled) {
		slotLockingEnabled = enabled;
		save();
	}

	public boolean slotBindingEnabled() {
		return slotBindingEnabled == null || slotBindingEnabled;
	}

	public void setSlotBindingEnabled(boolean enabled) {
		slotBindingEnabled = enabled;
		save();
	}

	public boolean slotBindingShowIcons() {
		return slotBindingShowIcons == null || slotBindingShowIcons;
	}

	public void setSlotBindingShowIcons(boolean enabled) {
		slotBindingShowIcons = enabled;
		save();
	}

	public boolean slotBindingLockBoundSlots() {
		return slotBindingLockBoundSlots == null || slotBindingLockBoundSlots;
	}

	public void setSlotBindingLockBoundSlots(boolean enabled) {
		slotBindingLockBoundSlots = enabled;
		save();
	}

	public boolean hoverTransferEnabled() {
		return hoverTransferEnabled == null || hoverTransferEnabled;
	}

	public void setHoverTransferEnabled(boolean enabled) {
		hoverTransferEnabled = enabled;
		save();
	}

	public boolean hoverTransferGlobal() {
		return hoverTransferGlobal != null && hoverTransferGlobal;
	}

	public void setHoverTransferGlobal(boolean enabled) {
		hoverTransferGlobal = enabled;
		save();
	}

	public boolean sortButtonsEnabled() {
		return sortButtonsEnabled == null || sortButtonsEnabled;
	}

	public void setSortButtonsEnabled(boolean enabled) {
		sortButtonsEnabled = enabled;
		save();
	}

	public InventorySortMode sortMode() {
		return InventorySortMode.fromName(sortMode);
	}

	public void setSortMode(InventorySortMode mode) {
		sortMode = (mode == null ? InventorySortMode.NAME : mode).name();
		save();
	}

	public boolean hideButtonsInMenus() {
		return hideButtonsInMenus == null || hideButtonsInMenus;
	}

	public void setHideButtonsInMenus(boolean enabled) {
		hideButtonsInMenus = enabled;
		save();
	}

	public InventorySortSpeed sortSpeed() {
		return InventorySortSpeed.fromName(sortSpeed);
	}

	public void setSortSpeed(InventorySortSpeed speed) {
		sortSpeed = (speed == null ? InventorySortSpeed.NORMAL : speed).name();
		save();
	}

	public boolean quickStackEnabled() {
		return quickStackEnabled == null || quickStackEnabled;
	}

	public void setQuickStackEnabled(boolean enabled) {
		quickStackEnabled = enabled;
		save();
	}

	public InventorySortSpeed quickStackSpeed() {
		return InventorySortSpeed.fromName(quickStackSpeed);
	}

	public void setQuickStackSpeed(InventorySortSpeed speed) {
		quickStackSpeed = (speed == null ? InventorySortSpeed.NORMAL : speed).name();
		save();
	}

	public boolean autoRefillEnabled() {
		return autoRefillEnabled != null && autoRefillEnabled;
	}

	public void setAutoRefillEnabled(boolean enabled) {
		autoRefillEnabled = enabled;
		save();
	}

	public boolean inventoryPreviewEnabled() {
		return inventoryPreviewEnabled != null && inventoryPreviewEnabled;
	}

	public void setInventoryPreviewEnabled(boolean enabled) {
		inventoryPreviewEnabled = enabled;
		save();
	}

	public boolean preserveContainerCursor() {
		return preserveContainerCursor == null || preserveContainerCursor;
	}

	public void setPreserveContainerCursor(boolean enabled) {
		preserveContainerCursor = enabled;
		save();
	}

	public SlotLockStyle slotLockStyle() {
		return SlotLockStyle.fromName(slotLockStyle);
	}

	public void setSlotLockStyle(SlotLockStyle style) {
		slotLockStyle = (style == null ? SlotLockStyle.TINT : style).name();
		save();
	}

	public SlotLockColor slotLockColor() {
		return SlotLockColor.fromName(slotLockColor);
	}

	public void setSlotLockColor(SlotLockColor color) {
		slotLockColor = (color == null ? SlotLockColor.RED : color).name();
		slotLockArgb = null;
		save();
	}

	public BoundSlotColor boundSlotColor() {
		return BoundSlotColor.fromName(boundSlotColor);
	}

	public void setBoundSlotColor(BoundSlotColor color) {
		boundSlotColor = (color == null ? BoundSlotColor.GRAY : color).name();
		boundSlotArgb = null;
		save();
	}

	public int slotLockOverlayColor() {
		if (slotLockArgb != null) {
			return slotLockArgb;
		}

		return slotLockColor().color();
	}

	public void setSlotLockOverlayColor(int argb) {
		slotLockArgb = argb;
		save();
	}

	public int boundSlotOverlayColor() {
		if (boundSlotArgb != null) {
			return boundSlotArgb;
		}

		return boundSlotColor().color();
	}

	public void setBoundSlotOverlayColor(int argb) {
		boundSlotArgb = argb;
		save();
	}

	public int inventoryPreviewOpacity() {
		return clampInventoryPreviewOpacity(inventoryPreviewOpacity == null ? 75 : inventoryPreviewOpacity);
	}

	public void setInventoryPreviewOpacity(int opacity) {
		inventoryPreviewOpacity = clampInventoryPreviewOpacity(opacity);
		save();
	}

	public boolean waypointEnabled() {
		return deathWaypoint == null || deathWaypoint;
	}

	public void setWaypointEnabled(boolean enabled) {
		deathWaypoint = enabled;
		save();
	}

	public boolean waypointAutoCopyCoords() {
		return deathWaypointAutoCopyCoords != null && deathWaypointAutoCopyCoords;
	}

	public void setWaypointAutoCopyCoords(boolean enabled) {
		deathWaypointAutoCopyCoords = enabled;
		save();
	}

	public WaypointCoordinateFormat waypointCoordinateFormat() {
		return WaypointCoordinateFormat.fromName(deathWaypointCoordinateFormat);
	}

	public void setWaypointCoordinateFormat(WaypointCoordinateFormat format) {
		deathWaypointCoordinateFormat = (format == null ? WaypointCoordinateFormat.PLAIN : format).name();
		save();
	}

	public boolean copyCoordinatesFeedback() {
		return copyCoordinatesFeedback == null || copyCoordinatesFeedback;
	}

	public void setCopyCoordinatesFeedback(boolean enabled) {
		copyCoordinatesFeedback = enabled;
		save();
	}

	public int waypointOpacity() {
		return clampOpacity(deathWaypointOpacity == null ? 75 : deathWaypointOpacity);
	}

	public void setWaypointOpacity(int opacity) {
		deathWaypointOpacity = clampOpacity(opacity);
		save();
	}

	public int waypointSize() {
		return clampSize(deathWaypointSize == null ? DEFAULT_DEATH_WAYPOINT_SIZE : deathWaypointSize);
	}

	public void setWaypointSize(int sizePercent) {
		deathWaypointSize = clampSize(sizePercent);
		save();
	}

	/** How much larger or smaller than normal waypoint markers are drawn: 1 at the default size. */
	public float waypointMarkerScale() {
		return waypointSize() / (float) DEFAULT_DEATH_WAYPOINT_SIZE;
	}

	public boolean waypointEdgePin() {
		return waypointEdgePin == null || waypointEdgePin;
	}

	public void setWaypointEdgePin(boolean enabled) {
		waypointEdgePin = enabled;
		save();
	}

	/** Whether waypoints also show on Xaero's Minimap and World Map when they are installed. */
	public boolean waypointXaero() {
		return waypointXaero == null || waypointXaero;
	}

	public void setWaypointXaero(boolean enabled) {
		waypointXaero = enabled;
		save();
	}

	/** The farthest a waypoint is still shown, in blocks; 0 for no limit. */
	public int waypointMaxDistance() {
		int value = waypointMaxDistance == null ? 0 : waypointMaxDistance;
		return value <= 0 ? 0 : Math.min(value, WAYPOINT_MAX_DISTANCES.getLast());
	}

	public void setWaypointMaxDistance(int blocks) {
		waypointMaxDistance = Math.max(0, blocks);
		save();
	}

	public HudFont waypointFont() {
		return HudFont.fromName(waypointFont);
	}

	public void setWaypointFont(HudFont font) {
		waypointFont = (font == null ? HudFont.MINECRAFT : font).name();
		save();
	}

	/** How dark the panel behind a waypoint's name and distance is, in percent; 0 for none. */
	public int waypointLabelBackground() {
		return Math.clamp(waypointLabelBackground == null ? 0 : waypointLabelBackground, 0, 100);
	}

	public void setWaypointLabelBackground(int percent) {
		waypointLabelBackground = Math.clamp(percent, 0, 100);
		save();
	}

	/** How the waypoints list is ordered. */
	public WaypointSort waypointSort() {
		return WaypointSort.fromName(waypointSort);
	}

	public void setWaypointSort(WaypointSort sort) {
		waypointSort = (sort == null ? WaypointSort.DISTANCE : sort).name();
		save();
	}

	/** Whether waypoints from other dimensions of the world show in the list, and in the world when they convert. */
	public boolean waypointShowOtherDimensions() {
		return waypointShowOtherDimensions != null && waypointShowOtherDimensions;
	}

	public void setWaypointShowOtherDimensions(boolean show) {
		waypointShowOtherDimensions = show;
		save();
	}

	/** How many death waypoints a world keeps; each new death drops the oldest past this. */
	public int deathWaypointKeep() {
		return Math.clamp(deathWaypointKeep == null ? DEATH_WAYPOINT_KEEP_DEFAULT : deathWaypointKeep, DEATH_WAYPOINT_KEEP_MIN, DEATH_WAYPOINT_KEEP_MAX);
	}

	public void setDeathWaypointKeep(int count) {
		deathWaypointKeep = Math.clamp(count, DEATH_WAYPOINT_KEEP_MIN, DEATH_WAYPOINT_KEEP_MAX);
		save();
	}

	/** What happens to a death waypoint when you reach it. */
	public WaypointReachAction waypointReachAction() {
		return WaypointReachAction.fromName(waypointReachAction);
	}

	public void setWaypointReachAction(WaypointReachAction action) {
		waypointReachAction = (action == null ? WaypointReachAction.ASK : action).name();
		save();
	}

	/** Whether coordinates sent in chat get an offer to add a waypoint. */
	public boolean waypointExplorerMapPreview() {
		return waypointExplorerMapPreview != null && waypointExplorerMapPreview;
	}

	public void setWaypointExplorerMapPreview(boolean enabled) {
		waypointExplorerMapPreview = enabled;
		save();
	}

	public boolean waypointChatPrompt() {
		return waypointChatPrompt == null || waypointChatPrompt;
	}

	public void setWaypointChatPrompt(boolean enabled) {
		waypointChatPrompt = enabled;
		save();
	}

	/** Whether coordinates sent in chat become a waypoint right away, without the offer. */
	public boolean waypointChatAutoCreate() {
		return waypointChatAutoCreate != null && waypointChatAutoCreate;
	}

	public void setWaypointChatAutoCreate(boolean enabled) {
		waypointChatAutoCreate = enabled;
		save();
	}

	/** How Share in chat writes a waypoint. */
	public WaypointShareFormat waypointShareFormat() {
		return WaypointShareFormat.fromName(waypointShareFormat);
	}

	public void setWaypointShareFormat(WaypointShareFormat format) {
		waypointShareFormat = (format == null ? WaypointShareFormat.PLAIN : format).name();
		save();
	}

	public int waypointDefaultDeathColor() {
		return waypointDefaultDeathColor == null ? 0xFFFF5555 : waypointDefaultDeathColor;
	}

	public void setWaypointDefaultDeathColor(int color) {
		waypointDefaultDeathColor = color;
		save();
	}

	public int waypointDefaultCustomColor() {
		return waypointDefaultCustomColor == null ? 0xFF55FF55 : waypointDefaultCustomColor;
	}

	public void setWaypointDefaultCustomColor(int color) {
		waypointDefaultCustomColor = color;
		save();
	}

	public int reconnectDelaySeconds() {
		return clampDelay(reconnectDelaySeconds == null ? 8 : reconnectDelaySeconds);
	}

	public void setReconnectDelaySeconds(int seconds) {
		reconnectDelaySeconds = clampDelay(seconds);
		save();
	}

	public int duplicateMessageWindowSeconds() {
		return clampDuplicateMessageWindow(duplicateMessageWindowSeconds == null ? DUPLICATE_MESSAGE_WINDOW_MIN : duplicateMessageWindowSeconds);
	}

	public void setDuplicateMessageWindowSeconds(int seconds) {
		duplicateMessageWindowSeconds = clampDuplicateMessageWindow(seconds);
		save();
	}

	public void resetAutoReconnectDefaults() {
		autoReconnect = Boolean.TRUE;
		reconnectDelaySeconds = 8;
		autoReconnectMaxTries = 5;
		autoReconnectUnlimitedTries = Boolean.FALSE;
		save();
	}

	public void resetScreenshotDefaults() {
		screenshotHelper = Boolean.TRUE;
		screenshotAutoCopy = Boolean.FALSE;
		screenshotMetadataSaver = Boolean.TRUE;
		screenshotGallerySort = ScreenshotGallerySort.NEWEST_FIRST.name();
		screenshotGalleryDeleteConfirmation = Boolean.TRUE;
		screenshotGalleryMaxCount = 200;
		save();
	}

	public void resetScreenshotHelperDefaults() {
		screenshotHelper = Boolean.TRUE;
		screenshotAutoCopy = Boolean.FALSE;
		screenshotMetadataSaver = Boolean.TRUE;
		save();
	}

	public void resetScreenshotGalleryDefaults() {
		screenshotGallerySort = ScreenshotGallerySort.NEWEST_FIRST.name();
		screenshotGalleryDeleteConfirmation = Boolean.TRUE;
		screenshotGalleryMaxCount = 200;
		save();
	}

	public void resetDeathWaypointDefaults() {
		deathWaypoint = Boolean.TRUE;
		deathWaypointAutoCopyCoords = Boolean.FALSE;
		deathWaypointCoordinateFormat = WaypointCoordinateFormat.PLAIN.name();
		copyCoordinatesFeedback = Boolean.TRUE;
		deathWaypointOpacity = 75;
		deathWaypointSize = DEFAULT_DEATH_WAYPOINT_SIZE;
		waypointDefaultDeathColor = 0xFFFF5555;
		waypointDefaultCustomColor = 0xFF55FF55;
		waypointEdgePin = Boolean.TRUE;
		waypointXaero = Boolean.TRUE;
		waypointMaxDistance = 0;
		waypointFont = HudFont.MINECRAFT.name();
		waypointLabelBackground = 0;
		waypointSort = WaypointSort.DISTANCE.name();
		waypointShowOtherDimensions = Boolean.FALSE;
		deathWaypointKeep = DEATH_WAYPOINT_KEEP_DEFAULT;
		waypointReachAction = WaypointReachAction.ASK.name();
		waypointChatPrompt = Boolean.TRUE;
		waypointExplorerMapPreview = Boolean.FALSE;
		waypointChatAutoCreate = Boolean.FALSE;
		waypointShareFormat = WaypointShareFormat.PLAIN.name();
		save();
	}

	public void resetChatDefaults() {
		chatFeaturesEnabled = Boolean.TRUE;
		copyChat = Boolean.TRUE;
		copyChatFormatting = Boolean.FALSE;
		copyChatFeedback = Boolean.TRUE;
		chatTimestamps = Boolean.FALSE;
		chatTimestamp24Hour = Boolean.TRUE;
		smartChatFilters = Boolean.FALSE;
		duplicateMessageTimeWindow = Boolean.FALSE;
		duplicateMessageWindowSeconds = DUPLICATE_MESSAGE_WINDOW_MIN;
		chatMentionAlerts = Boolean.FALSE;
		chatMentionHighlight = Boolean.FALSE;
		chatMentionHighlightColor = 0xFF7289DA;
		chatMentionHighlightStyle = 0;
		chatMentionAlertVolume = 100;
		chatMentionAlertSound = 0;
		chatHistoryLength = CHAT_HISTORY_DEFAULT;
		keepChatAcrossServers = Boolean.TRUE;
		chatSearch = Boolean.TRUE;
		save();
		ChatFeaturesRefresher.onTimestampSettingsChanged();
	}

	public void resetCommandShortcutsDefaults() {
		commandShortcutsEnabled = Boolean.TRUE;
		save();
	}

	public void resetHudDefaults() {
		hudOverlay = Boolean.FALSE;
		hudOverlayAnchor = HudOverlayAnchor.TOP_LEFT.name();
		hudCustomLayout = new LinkedHashMap<>();
		hudShowCoordinates = Boolean.TRUE;
		hudShowNetherCoordinates = Boolean.FALSE;
		hudShowChunkRegion = Boolean.TRUE;
		hudShowBiome = Boolean.TRUE;
		hudShowPing = Boolean.TRUE;
		hudShowFps = Boolean.TRUE;
		hudShowMemory = Boolean.TRUE;
		hudShowServerTime = Boolean.TRUE;
		hudShowRealTime = Boolean.TRUE;
		hudShowIcons = Boolean.TRUE;
		hudHideWithDebug = Boolean.TRUE;
		hudShowFacing = Boolean.TRUE;
		hudShowSpeed = Boolean.FALSE;
		hudShowDimension = Boolean.FALSE;
		hudShowDayNight = Boolean.FALSE;
		hudShowSlimeChunk = Boolean.FALSE;
		hudShowTargetBlock = Boolean.FALSE;
		hudShowTps = Boolean.FALSE;
		hudTpsColors = Boolean.TRUE;
		hudTpsCompact = Boolean.FALSE;
		hudHideInContainers = Boolean.FALSE;
		hudTextShadow = HudTextShadow.AUTO.name();
		hudBackgroundOpacity = 100;
		hudScale = 100;
		save();
	}

	public boolean keystrokes() {
		return keystrokes != null && keystrokes;
	}

	public void setKeystrokes(boolean enabled) {
		keystrokes = enabled;
		save();
	}

	public boolean keystrokesMouse() {
		return keystrokesMouse == null || keystrokesMouse;
	}

	public void setKeystrokesMouse(boolean enabled) {
		keystrokesMouse = enabled;
		save();
	}

	public boolean keystrokesCps() {
		return keystrokesCps == null || keystrokesCps;
	}

	public void setKeystrokesCps(boolean enabled) {
		keystrokesCps = enabled;
		save();
	}

	public boolean keystrokesSpace() {
		return keystrokesSpace == null || keystrokesSpace;
	}

	public void setKeystrokesSpace(boolean enabled) {
		keystrokesSpace = enabled;
		save();
	}

	public boolean keystrokesSneak() {
		return keystrokesSneak != null && keystrokesSneak;
	}

	public void setKeystrokesSneak(boolean enabled) {
		keystrokesSneak = enabled;
		save();
	}

	public boolean keystrokesHideInContainers() {
		return keystrokesHideInContainers == null || keystrokesHideInContainers;
	}

	public void setKeystrokesHideInContainers(boolean enabled) {
		keystrokesHideInContainers = enabled;
		save();
	}

	public boolean keystrokesMenuAccent() {
		return keystrokesMenuAccent == null || keystrokesMenuAccent;
	}

	public void setKeystrokesMenuAccent(boolean enabled) {
		keystrokesMenuAccent = enabled;
		save();
	}

	public KeystrokesStyle keystrokesStyle() {
		return KeystrokesStyle.fromName(keystrokesStyle);
	}

	public void setKeystrokesStyle(KeystrokesStyle style) {
		keystrokesStyle = (style == null ? KeystrokesStyle.ROUNDED : style).name();
		save();
	}

	public int keystrokesPressedColor() {
		return keystrokesPressedColor == null ? KEYSTROKES_PRESSED_COLOR_DEFAULT : keystrokesPressedColor | 0xFF000000;
	}

	public void setKeystrokesPressedColor(int argb) {
		keystrokesPressedColor = argb | 0xFF000000;
		save();
	}

	public boolean armorStatus() {
		return armorStatus != null && armorStatus;
	}

	public void setArmorStatus(boolean enabled) {
		armorStatus = enabled;
		save();
	}

	public boolean armorStatusHelmet() {
		return armorStatusHelmet == null || armorStatusHelmet;
	}

	public void setArmorStatusHelmet(boolean enabled) {
		armorStatusHelmet = enabled;
		save();
	}

	public boolean armorStatusChestplate() {
		return armorStatusChestplate == null || armorStatusChestplate;
	}

	public void setArmorStatusChestplate(boolean enabled) {
		armorStatusChestplate = enabled;
		save();
	}

	public boolean armorStatusLeggings() {
		return armorStatusLeggings == null || armorStatusLeggings;
	}

	public void setArmorStatusLeggings(boolean enabled) {
		armorStatusLeggings = enabled;
		save();
	}

	public boolean armorStatusBoots() {
		return armorStatusBoots == null || armorStatusBoots;
	}

	public void setArmorStatusBoots(boolean enabled) {
		armorStatusBoots = enabled;
		save();
	}

	public boolean armorStatusMainHand() {
		return armorStatusMainHand == null || armorStatusMainHand;
	}

	public void setArmorStatusMainHand(boolean enabled) {
		armorStatusMainHand = enabled;
		save();
	}

	public boolean armorStatusOffHand() {
		return armorStatusOffHand == null || armorStatusOffHand;
	}

	public void setArmorStatusOffHand(boolean enabled) {
		armorStatusOffHand = enabled;
		save();
	}

	public boolean armorStatusFireworks() {
		return armorStatusFireworks == null || armorStatusFireworks;
	}

	public void setArmorStatusFireworks(boolean enabled) {
		armorStatusFireworks = enabled;
		save();
	}

	public boolean armorStatusBar() {
		return armorStatusBar == null || armorStatusBar;
	}

	public void setArmorStatusBar(boolean enabled) {
		armorStatusBar = enabled;
		save();
	}

	public boolean armorStatusFlash() {
		return armorStatusFlash == null || armorStatusFlash;
	}

	public void setArmorStatusFlash(boolean enabled) {
		armorStatusFlash = enabled;
		save();
	}

	public boolean armorStatusSound() {
		return armorStatusSound != null && armorStatusSound;
	}

	public void setArmorStatusSound(boolean enabled) {
		armorStatusSound = enabled;
		save();
	}

	public boolean armorStatusHideInContainers() {
		return armorStatusHideInContainers == null || armorStatusHideInContainers;
	}

	public void setArmorStatusHideInContainers(boolean enabled) {
		armorStatusHideInContainers = enabled;
		save();
	}

	public ArmorStatusDisplay armorStatusDisplay() {
		return ArmorStatusDisplay.fromName(armorStatusDisplay);
	}

	public void setArmorStatusDisplay(ArmorStatusDisplay display) {
		armorStatusDisplay = (display == null ? ArmorStatusDisplay.REMAINING : display).name();
		save();
	}

	public int armorStatusLowPercent() {
		return armorStatusLowPercent == null ? ARMOR_STATUS_LOW_PERCENT_DEFAULT : Math.clamp(armorStatusLowPercent, ARMOR_STATUS_LOW_PERCENT_MIN, ARMOR_STATUS_LOW_PERCENT_MAX);
	}

	public void setArmorStatusLowPercent(int percent) {
		armorStatusLowPercent = Math.clamp(percent, ARMOR_STATUS_LOW_PERCENT_MIN, ARMOR_STATUS_LOW_PERCENT_MAX);
		save();
	}

	public boolean itemPickupLog() {
		return itemPickupLog != null && itemPickupLog;
	}

	public void setItemPickupLog(boolean enabled) {
		itemPickupLog = enabled;
		save();
	}

	/** How long a row of the Item Pickup Log stays, in seconds. */
	public int itemPickupLogDuration() {
		return Math.clamp(itemPickupLogDuration == null ? ITEM_PICKUP_LOG_DURATION_DEFAULT : itemPickupLogDuration, ITEM_PICKUP_LOG_DURATION_MIN, ITEM_PICKUP_LOG_DURATION_MAX);
	}

	public void setItemPickupLogDuration(int seconds) {
		itemPickupLogDuration = Math.clamp(seconds, ITEM_PICKUP_LOG_DURATION_MIN, ITEM_PICKUP_LOG_DURATION_MAX);
		save();
	}

	/** The most rows the Item Pickup Log shows. */
	public int itemPickupLogLines() {
		return Math.clamp(itemPickupLogLines == null ? ITEM_PICKUP_LOG_LINES_DEFAULT : itemPickupLogLines, ITEM_PICKUP_LOG_LINES_MIN, ITEM_PICKUP_LOG_LINES_MAX);
	}

	public void setItemPickupLogLines(int lines) {
		itemPickupLogLines = Math.clamp(lines, ITEM_PICKUP_LOG_LINES_MIN, ITEM_PICKUP_LOG_LINES_MAX);
		save();
	}

	public boolean itemPickupLogShowTotal() {
		return itemPickupLogShowTotal != null && itemPickupLogShowTotal;
	}

	public void setItemPickupLogShowTotal(boolean enabled) {
		itemPickupLogShowTotal = enabled;
		save();
	}

	/** Item Pickup Log (#288): its settings and its place in the HUD layout. */
	public void resetItemPickupLogDefaults() {
		itemPickupLog = Boolean.FALSE;
		itemPickupLogDuration = ITEM_PICKUP_LOG_DURATION_DEFAULT;
		itemPickupLogLines = ITEM_PICKUP_LOG_LINES_DEFAULT;
		itemPickupLogShowTotal = Boolean.FALSE;
		if (hudCustomLayout != null) {
			hudCustomLayout.remove(net.emutils.client.EMUtilsHudElements.ITEM_PICKUP_LOG.configKey());
		}
		save();
	}

	public boolean blockOutline() {
		return blockOutline != null && blockOutline;
	}

	public void setBlockOutline(boolean enabled) {
		blockOutline = enabled;
		save();
	}

	public int blockOutlineColor() {
		return (blockOutlineColor == null ? 0xFFFFFF : blockOutlineColor) | 0xFF000000;
	}

	public void setBlockOutlineColor(int color) {
		blockOutlineColor = color | 0xFF000000;
		save();
	}

	public int blockOutlineOpacity() {
		return Math.clamp(blockOutlineOpacity == null ? BLOCK_OUTLINE_OPACITY_DEFAULT : blockOutlineOpacity, 0, 100);
	}

	public void setBlockOutlineOpacity(int percent) {
		blockOutlineOpacity = Math.clamp(percent, 0, 100);
		save();
	}

	public int blockOutlineThickness() {
		return Math.clamp(blockOutlineThickness == null ? BLOCK_OUTLINE_THICKNESS_DEFAULT : blockOutlineThickness, BLOCK_OUTLINE_THICKNESS_MIN, BLOCK_OUTLINE_THICKNESS_MAX);
	}

	public void setBlockOutlineThickness(int thickness) {
		blockOutlineThickness = Math.clamp(thickness, BLOCK_OUTLINE_THICKNESS_MIN, BLOCK_OUTLINE_THICKNESS_MAX);
		save();
	}

	public boolean blockOutlineFill() {
		return blockOutlineFill != null && blockOutlineFill;
	}

	public void setBlockOutlineFill(boolean enabled) {
		blockOutlineFill = enabled;
		save();
	}

	public int blockOutlineFillColor() {
		return (blockOutlineFillColor == null ? 0xFFFFFF : blockOutlineFillColor) | 0xFF000000;
	}

	public void setBlockOutlineFillColor(int color) {
		blockOutlineFillColor = color | 0xFF000000;
		save();
	}

	public int blockOutlineFillOpacity() {
		return Math.clamp(blockOutlineFillOpacity == null ? BLOCK_OUTLINE_FILL_OPACITY_DEFAULT : blockOutlineFillOpacity, 0, 100);
	}

	public void setBlockOutlineFillOpacity(int percent) {
		blockOutlineFillOpacity = Math.clamp(percent, 0, 100);
		save();
	}

	/** Block Outline (#289). */
	public void resetBlockOutlineDefaults() {
		blockOutline = Boolean.FALSE;
		blockOutlineColor = 0xFFFFFFFF;
		blockOutlineOpacity = BLOCK_OUTLINE_OPACITY_DEFAULT;
		blockOutlineThickness = BLOCK_OUTLINE_THICKNESS_DEFAULT;
		blockOutlineFill = Boolean.FALSE;
		blockOutlineFillColor = 0xFFFFFFFF;
		blockOutlineFillOpacity = BLOCK_OUTLINE_FILL_OPACITY_DEFAULT;
		save();
	}

	/** Armor Status (#44): its settings and its place in the HUD layout. */
	public void resetArmorStatusDefaults() {
		armorStatus = Boolean.FALSE;
		armorStatusHelmet = Boolean.TRUE;
		armorStatusChestplate = Boolean.TRUE;
		armorStatusLeggings = Boolean.TRUE;
		armorStatusBoots = Boolean.TRUE;
		armorStatusMainHand = Boolean.TRUE;
		armorStatusOffHand = Boolean.TRUE;
		armorStatusFireworks = Boolean.TRUE;
		armorStatusBar = Boolean.TRUE;
		armorStatusFlash = Boolean.TRUE;
		armorStatusSound = Boolean.FALSE;
		armorStatusHideInContainers = Boolean.TRUE;
		armorStatusDisplay = ArmorStatusDisplay.REMAINING.name();
		armorStatusLowPercent = ARMOR_STATUS_LOW_PERCENT_DEFAULT;
		if (hudCustomLayout != null) {
			hudCustomLayout.remove(net.emutils.client.EMUtilsHudElements.ARMOR_STATUS.configKey());
		}
		save();
	}

	public boolean scoreboard() {
		return scoreboard != null && scoreboard;
	}

	public void setScoreboard(boolean enabled) {
		scoreboard = enabled;
		save();
	}

	public HudStyle scoreboardStyle() {
		return HudStyle.fromName(scoreboardStyle);
	}

	public void setScoreboardStyle(HudStyle style) {
		scoreboardStyle = (style == null ? HudStyle.CARD : style).name();
		save();
	}

	public HudFont scoreboardFont() {
		return HudFont.fromName(scoreboardFont);
	}

	public void setScoreboardFont(HudFont font) {
		scoreboardFont = (font == null ? HudFont.MINECRAFT : font).name();
		save();
	}

	public HudTextShadow scoreboardTextShadow() {
		return HudTextShadow.fromName(scoreboardTextShadow);
	}

	public void setScoreboardTextShadow(HudTextShadow mode) {
		scoreboardTextShadow = (mode == null ? HudTextShadow.AUTO : mode).name();
		save();
	}

	public boolean scoreboardShowNumbers() {
		return scoreboardShowNumbers == null || scoreboardShowNumbers;
	}

	public void setScoreboardShowNumbers(boolean enabled) {
		scoreboardShowNumbers = enabled;
		save();
	}

	public ScoreboardTitleAlignment scoreboardTitleAlignment() {
		return ScoreboardTitleAlignment.fromName(scoreboardTitleAlignment);
	}

	public void setScoreboardTitleAlignment(ScoreboardTitleAlignment alignment) {
		scoreboardTitleAlignment = (alignment == null ? ScoreboardTitleAlignment.CENTERED : alignment).name();
		save();
	}

	public boolean scoreboardTitleBold() {
		return scoreboardTitleBold != null && scoreboardTitleBold;
	}

	public void setScoreboardTitleBold(boolean enabled) {
		scoreboardTitleBold = enabled;
		save();
	}

	public boolean scoreboardHideWithDebug() {
		return scoreboardHideWithDebug == null || scoreboardHideWithDebug;
	}

	public void setScoreboardHideWithDebug(boolean enabled) {
		scoreboardHideWithDebug = enabled;
		save();
	}

	/** Custom Scoreboard (#169): its settings and its place in the HUD layout. */
	public void resetScoreboardDefaults() {
		scoreboard = Boolean.FALSE;
		scoreboardStyle = HudStyle.CARD.name();
		scoreboardFont = HudFont.MINECRAFT.name();
		scoreboardTextShadow = HudTextShadow.AUTO.name();
		scoreboardShowNumbers = Boolean.TRUE;
		scoreboardTitleAlignment = ScoreboardTitleAlignment.CENTERED.name();
		scoreboardTitleBold = Boolean.FALSE;
		scoreboardHideWithDebug = Boolean.TRUE;
		if (hudCustomLayout != null) {
			hudCustomLayout.remove(net.emutils.client.EMUtilsHudElements.SCOREBOARD.configKey());
		}
		save();
	}

	public boolean tabList() {
		return tabList != null && tabList;
	}

	public void setTabList(boolean enabled) {
		tabList = enabled;
		save();
	}

	public HudStyle tabListStyle() {
		return HudStyle.fromName(tabListStyle);
	}

	public void setTabListStyle(HudStyle style) {
		tabListStyle = (style == null ? HudStyle.CARD : style).name();
		save();
	}

	public HudFont tabListFont() {
		return HudFont.fromName(tabListFont);
	}

	public void setTabListFont(HudFont font) {
		tabListFont = (font == null ? HudFont.MINECRAFT : font).name();
		save();
	}

	public HudTextShadow tabListTextShadow() {
		return HudTextShadow.fromName(tabListTextShadow);
	}

	public void setTabListTextShadow(HudTextShadow mode) {
		tabListTextShadow = (mode == null ? HudTextShadow.AUTO : mode).name();
		save();
	}

	public TabListPing tabListPing() {
		return TabListPing.fromName(tabListPing);
	}

	public void setTabListPing(TabListPing ping) {
		tabListPing = (ping == null ? TabListPing.BARS : ping).name();
		save();
	}

	public boolean tabListPingColors() {
		return tabListPingColors == null || tabListPingColors;
	}

	public void setTabListPingColors(boolean enabled) {
		tabListPingColors = enabled;
		save();
	}

	/** The most columns the list may use; 0 is automatic, as many as it takes to keep the rows at 20. */
	public int tabListMaxColumns() {
		return tabListMaxColumns == null ? 0 : Math.clamp(tabListMaxColumns, 0, TAB_LIST_MAX_COLUMNS_MAX);
	}

	public void setTabListMaxColumns(int columns) {
		tabListMaxColumns = Math.clamp(columns, 0, TAB_LIST_MAX_COLUMNS_MAX);
		save();
	}

	public int tabListRowHeight() {
		return tabListRowHeight == null ? TAB_LIST_ROW_HEIGHT_DEFAULT : Math.clamp(tabListRowHeight, TAB_LIST_ROW_HEIGHT_MIN, TAB_LIST_ROW_HEIGHT_MAX);
	}

	public void setTabListRowHeight(int height) {
		tabListRowHeight = Math.clamp(height, TAB_LIST_ROW_HEIGHT_MIN, TAB_LIST_ROW_HEIGHT_MAX);
		save();
	}

	public boolean tabListHeads() {
		return tabListHeads == null || tabListHeads;
	}

	public void setTabListHeads(boolean enabled) {
		tabListHeads = enabled;
		save();
	}

	public boolean tabListHighlightSelf() {
		return tabListHighlightSelf == null || tabListHighlightSelf;
	}

	public void setTabListHighlightSelf(boolean enabled) {
		tabListHighlightSelf = enabled;
		save();
	}

	/** Whether the list fades and slides in and out as Tab is pressed and released, at the menus' animation speed. */
	public boolean tabListAnimation() {
		return tabListAnimation == null || tabListAnimation;
	}

	public void setTabListAnimation(boolean enabled) {
		tabListAnimation = enabled;
		save();
	}

	/** Whether the list stays in the middle of the screen however wide it gets; only its height is placed. */
	public boolean tabListCentered() {
		return tabListCentered == null || tabListCentered;
	}

	public void setTabListCentered(boolean enabled) {
		tabListCentered = enabled;
		save();
	}

	public TabListSort tabListSort() {
		return TabListSort.fromName(tabListSort);
	}

	public void setTabListSort(TabListSort sort) {
		tabListSort = (sort == null ? TabListSort.VANILLA : sort).name();
		save();
	}

	/** Custom Tab List (#170): its settings and its place in the HUD layout. */
	public void resetTabListDefaults() {
		tabList = Boolean.FALSE;
		tabListStyle = HudStyle.CARD.name();
		tabListFont = HudFont.MINECRAFT.name();
		tabListTextShadow = HudTextShadow.AUTO.name();
		tabListPing = TabListPing.BARS.name();
		tabListPingColors = Boolean.TRUE;
		tabListMaxColumns = 0;
		tabListRowHeight = TAB_LIST_ROW_HEIGHT_DEFAULT;
		tabListHeads = Boolean.TRUE;
		tabListHighlightSelf = Boolean.TRUE;
		tabListAnimation = Boolean.TRUE;
		tabListCentered = Boolean.TRUE;
		tabListSort = TabListSort.VANILLA.name();
		if (hudCustomLayout != null) {
			hudCustomLayout.remove(net.emutils.client.EMUtilsHudElements.TAB_LIST.configKey());
		}
		save();
	}

	/** The EMUtils minimap (#212): on by default, unless Xaero's Minimap is installed. */
	public boolean minimap() {
		return minimap == null ? !XaeroMapIntegration.minimapLoaded() : minimap;
	}

	public void setMinimap(boolean enabled) {
		minimap = enabled;
		save();
	}

	public MinimapShape minimapShape() {
		return MinimapShape.fromName(minimapShape);
	}

	public void setMinimapShape(MinimapShape shape) {
		minimapShape = (shape == null ? MinimapShape.SQUARE : shape).name();
		save();
	}

	/** The map turns with you, so the way you face is always up; off keeps north up. */
	public boolean minimapRotate() {
		return minimapRotate == null || minimapRotate;
	}

	public void setMinimapRotate(boolean enabled) {
		minimapRotate = enabled;
		save();
	}

	public MapLoadSpeed mapLoadSpeed() {
		return MapLoadSpeed.fromName(mapLoadSpeed);
	}

	public void setMapLoadSpeed(MapLoadSpeed speed) {
		mapLoadSpeed = (speed == null ? MapLoadSpeed.NORMAL : speed).name();
		save();
	}

	public MinimapZoom minimapZoom() {
		return MinimapZoom.fromName(minimapZoom);
	}

	public void setMinimapZoom(MinimapZoom zoom) {
		minimapZoom = (zoom == null ? MinimapZoom.ONE : zoom).name();
		save();
	}

	public boolean minimapCoordinates() {
		return minimapCoordinates == null || minimapCoordinates;
	}

	public void setMinimapCoordinates(boolean enabled) {
		minimapCoordinates = enabled;
		save();
	}

	public boolean minimapWaypoints() {
		return minimapWaypoints == null || minimapWaypoints;
	}

	public void setMinimapWaypoints(boolean enabled) {
		minimapWaypoints = enabled;
		save();
	}

	/** Waypoints past the minimap's edge stay on it, pinned to the edge in their direction; off leaves them out. */
	public boolean minimapWaypointsPinned() {
		return minimapWaypointsPinned == null || minimapWaypointsPinned;
	}

	public void setMinimapWaypointsPinned(boolean enabled) {
		minimapWaypointsPinned = enabled;
		save();
	}

	/** Underground, and in the Nether, the maps show the caves around your height (#222); on by default. */
	public boolean mapCaves() {
		return mapCaves == null || mapCaves;
	}

	public void setMapCaves(boolean enabled) {
		mapCaves = enabled;
		save();
	}

	/**
	 * In the Nether and other dimensions with a ceiling, the maps show every floor under the roof at once
	 * instead of the caves at your height (#222), like Xaero's full cave mode; off by default.
	 */
	public boolean mapCeilingFull() {
		return mapCeilingFull != null && mapCeilingFull;
	}

	public void setMapCeilingFull(boolean enabled) {
		mapCeilingFull = enabled;
		save();
	}

	/** The entity radar (#224): players, mobs and items around you on the minimap and the world map; on by default. */
	public boolean mapRadar() {
		return mapRadar == null || mapRadar;
	}

	public void setMapRadar(boolean enabled) {
		mapRadar = enabled;
		save();
	}

	/** Whether the radar shows a group of entities. */
	public boolean mapRadarShows(RadarGroup group) {
		Boolean shown = mapRadarShown == null ? null : mapRadarShown.get(group.key());
		return shown == null ? group.shownByDefault() : shown;
	}

	public void setMapRadarShows(RadarGroup group, boolean shown) {
		if (mapRadarShown == null) {
			mapRadarShown = new LinkedHashMap<>();
		}
		mapRadarShown.put(group.key(), shown);
		save();
	}

	/** How the radar draws a group: by its face, or as a dot. */
	public RadarIcon mapRadarIcon(RadarGroup group) {
		String icon = mapRadarIcons == null ? null : mapRadarIcons.get(group.key());
		if (icon != null) {
			for (RadarIcon value : RadarIcon.values()) {
				if (value.name().equals(icon)) {
					return value;
				}
			}
		}
		return group.defaultIcon();
	}

	public void setMapRadarIcon(RadarGroup group, RadarIcon icon) {
		if (mapRadarIcons == null) {
			mapRadarIcons = new LinkedHashMap<>();
		}
		mapRadarIcons.put(group.key(), icon.name());
		save();
	}

	/** The color a group's faces are framed in and its dots are, always opaque. */
	public int mapRadarColor(RadarGroup group) {
		Integer color = mapRadarColors == null ? null : mapRadarColors.get(group.key());
		return 0xFF000000 | (color == null ? group.defaultColor() : color);
	}

	public void setMapRadarColor(RadarGroup group, int color) {
		if (mapRadarColors == null) {
			mapRadarColors = new LinkedHashMap<>();
		}
		mapRadarColors.put(group.key(), 0xFF000000 | color);
		save();
	}

	/** How big faces are on the minimap, in GUI pixels; the world map's are a little bigger. */
	public int mapRadarIconSize() {
		return clamp(mapRadarIconSize == null ? MAP_RADAR_ICON_SIZE_DEFAULT : mapRadarIconSize, MAP_RADAR_ICON_SIZE_MIN, MAP_RADAR_ICON_SIZE_MAX);
	}

	public void setMapRadarIconSize(int size) {
		mapRadarIconSize = Math.clamp(size, MAP_RADAR_ICON_SIZE_MIN, MAP_RADAR_ICON_SIZE_MAX);
		save();
	}

	/** Entities more than this many blocks above or below you are faded; 0 fades none. */
	public int mapRadarFadeBlocks() {
		return clamp(mapRadarFadeBlocks == null ? MAP_RADAR_FADE_DEFAULT : mapRadarFadeBlocks, 0, MAP_RADAR_FADE_MAX);
	}

	public void setMapRadarFadeBlocks(int blocks) {
		mapRadarFadeBlocks = Math.clamp(blocks, 0, MAP_RADAR_FADE_MAX);
		save();
	}

	/** Entities more than this many blocks above or below you are left out, like mobs in the caves under you. */
	public int mapRadarHideBlocks() {
		return clamp(mapRadarHideBlocks == null ? MAP_RADAR_HIDE_DEFAULT : mapRadarHideBlocks, MAP_RADAR_HIDE_MIN, MAP_RADAR_HIDE_MAX);
	}

	public void setMapRadarHideBlocks(int blocks) {
		mapRadarHideBlocks = Math.clamp(blocks, MAP_RADAR_HIDE_MIN, MAP_RADAR_HIDE_MAX);
		save();
	}

	/** The radar shows players' names under their face. */
	public boolean mapRadarNames() {
		return mapRadarNames == null || mapRadarNames;
	}

	public void setMapRadarNames(boolean enabled) {
		mapRadarNames = enabled;
		save();
	}

	/** The radar shows NPCs' names under their face; off by default, as servers often give them made-up ones. */
	public boolean mapRadarNpcNames() {
		return mapRadarNpcNames != null && mapRadarNpcNames;
	}

	public void setMapRadarNpcNames(boolean enabled) {
		mapRadarNpcNames = enabled;
		save();
	}

	/** Names are in their team's color, which is how servers color ranks, instead of white. */
	public boolean mapRadarNameColors() {
		return mapRadarNameColors == null || mapRadarNameColors;
	}

	public void setMapRadarNameColors(boolean enabled) {
		mapRadarNameColors = enabled;
		save();
	}

	/** Names are on a dark tag, instead of with a shadow. */
	public boolean mapRadarNameBackground() {
		return mapRadarNameBackground == null || mapRadarNameBackground;
	}

	public void setMapRadarNameBackground(boolean enabled) {
		mapRadarNameBackground = enabled;
		save();
	}

	/** A name that would overlap one nearer the middle is left out. */
	public boolean mapRadarHideOverlappingNames() {
		return mapRadarHideOverlappingNames == null || mapRadarHideOverlappingNames;
	}

	public void setMapRadarHideOverlappingNames(boolean enabled) {
		mapRadarHideOverlappingNames = enabled;
		save();
	}

	/** The minimap shows the radar. */
	public boolean mapRadarOnMinimap() {
		return mapRadarOnMinimap == null || mapRadarOnMinimap;
	}

	public void setMapRadarOnMinimap(boolean enabled) {
		mapRadarOnMinimap = enabled;
		save();
	}

	/** The world map shows the radar where you are. */
	public boolean mapRadarOnWorldMap() {
		return mapRadarOnWorldMap == null || mapRadarOnWorldMap;
	}

	public void setMapRadarOnWorldMap(boolean enabled) {
		mapRadarOnWorldMap = enabled;
		save();
	}

	/** The entity radar (#224): every setting back to how it starts. */
	public void resetMapRadarDefaults() {
		mapRadar = Boolean.TRUE;
		mapRadarShown = new LinkedHashMap<>();
		mapRadarIcons = new LinkedHashMap<>();
		mapRadarColors = new LinkedHashMap<>();
		mapRadarIconSize = MAP_RADAR_ICON_SIZE_DEFAULT;
		mapRadarFadeBlocks = MAP_RADAR_FADE_DEFAULT;
		mapRadarHideBlocks = MAP_RADAR_HIDE_DEFAULT;
		mapRadarNames = Boolean.TRUE;
		mapRadarNpcNames = Boolean.FALSE;
		mapRadarNameColors = Boolean.TRUE;
		mapRadarNameBackground = Boolean.TRUE;
		mapRadarHideOverlappingNames = Boolean.TRUE;
		mapRadarOnMinimap = Boolean.TRUE;
		mapRadarOnWorldMap = Boolean.TRUE;
		save();
	}

	/** The command the world map teleports with on a server (#227), with {x}, {y} and {z} in it, or null for /tp. */
	public @Nullable String mapTeleportCommand(String server) {
		return mapTeleportCommands == null ? null : mapTeleportCommands.get(server);
	}

	/** Sets the world map's teleport command for a server, or goes back to /tp with null. */
	public void setMapTeleportCommand(String server, @Nullable String command) {
		if (mapTeleportCommands == null) {
			mapTeleportCommands = new LinkedHashMap<>();
		}
		if (command == null) {
			mapTeleportCommands.remove(server);
		} else {
			mapTeleportCommands.put(server, command);
		}
		save();
	}

	/** The EMUtils world map (#215): on by default, unless Xaero's World Map is installed. Also keeps the map saved while the minimap is off. */
	public boolean worldMap() {
		return worldMap == null ? !XaeroMapIntegration.worldMapLoaded() : worldMap;
	}

	public void setWorldMap(boolean enabled) {
		worldMap = enabled;
		save();
	}

	/** The world map (#215). */
	public void resetWorldMapDefaults() {
		worldMap = null;
		save();
	}

	/** The minimap (#212): its settings and its place in the HUD layout. */
	public void resetMinimapDefaults() {
		minimap = null;
		minimapShape = MinimapShape.SQUARE.name();
		minimapRotate = Boolean.TRUE;
		minimapZoom = MinimapZoom.ONE.name();
		mapLoadSpeed = MapLoadSpeed.NORMAL.name();
		minimapCoordinates = Boolean.TRUE;
		minimapWaypoints = Boolean.TRUE;
		minimapWaypointsPinned = Boolean.TRUE;
		mapCaves = Boolean.TRUE;
		mapCeilingFull = Boolean.FALSE;
		if (hudCustomLayout != null) {
			hudCustomLayout.remove(net.emutils.client.EMUtilsHudElements.MINIMAP.configKey());
		}
		save();
	}

	/** Keystrokes (#43): its settings and its place in the HUD layout. */
	public void resetKeystrokesDefaults() {
		keystrokes = Boolean.FALSE;
		keystrokesMouse = Boolean.TRUE;
		keystrokesCps = Boolean.TRUE;
		keystrokesSpace = Boolean.TRUE;
		keystrokesSneak = Boolean.FALSE;
		keystrokesHideInContainers = Boolean.TRUE;
		keystrokesMenuAccent = Boolean.TRUE;
		keystrokesStyle = KeystrokesStyle.ROUNDED.name();
		keystrokesPressedColor = KEYSTROKES_PRESSED_COLOR_DEFAULT;
		if (hudCustomLayout != null) {
			hudCustomLayout.remove(net.emutils.client.EMUtilsHudElements.KEYSTROKES.configKey());
		}
		save();
	}

	/** Look-At Info (#45): its settings and its place in the HUD layout. */
	public void resetLookAtInfoDefaults() {
		lookAtInfo = Boolean.FALSE;
		lookAtInfoBlocks = Boolean.TRUE;
		lookAtInfoEntities = Boolean.TRUE;
		lookAtInfoShowIcons = Boolean.TRUE;
		lookAtInfoShowId = Boolean.TRUE;
		lookAtInfoHideWithDebug = Boolean.TRUE;
		lookAtInfoHideInContainers = Boolean.TRUE;
		lookAtInfoPosition = Boolean.TRUE;
		lookAtInfoHardness = Boolean.TRUE;
		lookAtInfoBreakTime = Boolean.TRUE;
		lookAtInfoTool = Boolean.TRUE;
		lookAtInfoHarvest = Boolean.TRUE;
		lookAtInfoHealth = Boolean.TRUE;
		lookAtInfoArmor = Boolean.TRUE;
		lookAtInfoEffects = Boolean.TRUE;
		lookAtInfoTextShadow = HudTextShadow.AUTO.name();
		if (hudCustomLayout != null) {
			hudCustomLayout.remove(net.emutils.client.EMUtilsHudElements.LOOK_AT_INFO.configKey());
		}
		save();
	}

	public void resetFoodHudDefaults() {
		foodHud = Boolean.TRUE;
		foodHudSaturationOverlay = Boolean.TRUE;
		foodHudHeldFoodOverlay = Boolean.TRUE;
		foodHudOffhandOverlay = Boolean.TRUE;
		foodHudExhaustionUnderlay = Boolean.TRUE;
		foodHudTooltips = Boolean.TRUE;
		foodHudTooltipAlways = Boolean.TRUE;
		foodHudVanillaAnimations = Boolean.TRUE;
		save();
	}

	public void resetZoomDefaults() {
		zoomEnabled = Boolean.TRUE;
		zoomAmount = 4;
		zoomTransitionSpeed = 24;
		zoomCinematicCamera = Boolean.TRUE;
		zoomHideHand = Boolean.FALSE;
		zoomSmoothTransition = Boolean.TRUE;
		zoomHideHud = Boolean.FALSE;
		zoomScaleSensitivity = Boolean.TRUE;
		save();
	}

	public void resetTweaksDefaults() {
		tweakFullbright = Boolean.FALSE;
		tweakFullbrightStrength = FULLBRIGHT_STRENGTH_MAX;
		tweakNoFog = Boolean.FALSE;
		tweakClearUnderwater = Boolean.TRUE;
		tweakClearLava = Boolean.TRUE;
		tweakNoEnvironmentFog = Boolean.TRUE;
		tweakNoNetherParticles = Boolean.FALSE;
		tweakNoFallingLeafParticles = Boolean.FALSE;
		tweakNoHurtCam = Boolean.FALSE;
		tweakFreelook = Boolean.FALSE;
		freelookKeepPerspective = Boolean.FALSE;
		beaconRadiusOutline = Boolean.FALSE;
		beaconRadiusRange = BEACON_RADIUS_RANGE_MAX;
		beaconRadiusActiveOnly = Boolean.FALSE;
		beaconRadiusGridSpacing = BEACON_RADIUS_GRID_SPACING_DEFAULT;
		beaconRadiusLineWidth = BEACON_RADIUS_LINE_WIDTH_MIN;
		beaconRadiusXaero = Boolean.TRUE;
		lightLevelOverlay = Boolean.FALSE;
		lightLevelRange = LIGHT_LEVEL_RANGE_DEFAULT;
		lightLevelSpawnableOnly = Boolean.FALSE;
		tweakShulkerTooltipPreview = Boolean.TRUE;
		shulkerPreviewColored = Boolean.TRUE;
		tweakBundleTooltipPreview = Boolean.TRUE;
		tweakClearWeather = Boolean.FALSE;
		tweakClearWeatherHideRain = Boolean.TRUE;
		tweakClearWeatherHideSnow = Boolean.TRUE;
		tweakClearWeatherHideRainEffects = Boolean.TRUE;
		tweakClearWeatherHideThunderFlash = Boolean.TRUE;
		tweakClearWeatherHideLightningBolts = Boolean.FALSE;
		tweakNoFireOverlay = Boolean.FALSE;
		tweakLowFireOverlay = Boolean.FALSE;
		tweakLowShield = Boolean.FALSE;
		lowShieldAmount = LOW_SHIELD_AMOUNT_DEFAULT;
		tweakLowTotem = Boolean.FALSE;
		lowTotemAmount = LOW_TOTEM_AMOUNT_DEFAULT;
		tweakSmallTotem = Boolean.FALSE;
		smallTotemSize = SMALL_TOTEM_SIZE_DEFAULT;
		tweakNoNausea = Boolean.FALSE;
		tweakNoSpyglassOverlay = Boolean.FALSE;
		tweakNoPumpkinOverlay = Boolean.FALSE;
		tweakHideEffects = Boolean.FALSE;
		tweakHideEffectsHud = Boolean.TRUE;
		tweakHideEffectsInventory = Boolean.TRUE;
		tweakFastPlace = Boolean.FALSE;
		tweakFastUse = Boolean.FALSE;
		setAntiDurabilityBreakDefaults();
		tweakSafeWalk = Boolean.FALSE;
		tweakPlaceBelow = Boolean.FALSE;
		tweakLockedYPlacement = Boolean.FALSE;
		tweakFreeCamera = Boolean.FALSE;
		freeCameraHudMode = FreeCameraHudMode.SPECTATOR.name();
		freeCameraBoostMultiplier = 3;
		freeCameraHorizontalSpeed = FREE_CAMERA_SPEED_DEFAULT;
		freeCameraVerticalSpeed = FREE_CAMERA_SPEED_DEFAULT;
		freeCameraCollision = Boolean.FALSE;
		freeCameraDoubleTap = Boolean.FALSE;
		freeCameraCustomFov = Boolean.FALSE;
		freeCameraFov = FREE_CAMERA_FOV_DEFAULT;
		autoFlightGearEnabled = Boolean.FALSE;
		tweakAutoSwitchElytra = Boolean.FALSE;
		tweakAutoSwitchRockets = Boolean.FALSE;
		autoFlightDoubleJump = Boolean.FALSE;
		autoFlightIgnoreShortFalls = Boolean.TRUE;
		autoSwitchRocketsHotbarSlot = HOTBAR_SLOT_MAX;
		autoToolEnabled = Boolean.FALSE;
		autoToolMode = AutoToolMode.LEGIT.name();
		autoToolReturnToPreviousItem = Boolean.FALSE;
		setAutoToolSelectionDefaults();
		tweakOwnNametag = Boolean.FALSE;
		save();
	}

	public void resetFullbrightDefaults() {
		tweakFullbright = Boolean.FALSE;
		tweakFullbrightStrength = FULLBRIGHT_STRENGTH_MAX;
		save();
	}

	public void resetAutoToolDefaults() {
		autoToolEnabled = Boolean.FALSE;
		autoToolMode = AutoToolMode.LEGIT.name();
		autoToolReturnToPreviousItem = Boolean.FALSE;
		setAutoToolSelectionDefaults();
		save();
	}

	public void resetAutoFlightDefaults() {
		autoFlightGearEnabled = Boolean.FALSE;
		tweakAutoSwitchElytra = Boolean.FALSE;
		tweakAutoSwitchRockets = Boolean.FALSE;
		autoFlightDoubleJump = Boolean.FALSE;
		autoFlightIgnoreShortFalls = Boolean.TRUE;
		autoSwitchRocketsHotbarSlot = HOTBAR_SLOT_MAX;
		save();
	}

	public void resetClearWeatherDefaults() {
		tweakClearWeather = Boolean.FALSE;
		tweakClearWeatherHideRain = Boolean.TRUE;
		tweakClearWeatherHideSnow = Boolean.TRUE;
		tweakClearWeatherHideRainEffects = Boolean.TRUE;
		tweakClearWeatherHideThunderFlash = Boolean.TRUE;
		tweakClearWeatherHideLightningBolts = Boolean.FALSE;
		save();
	}

	public void resetPackManagerDefaults() {
		packManagerEnabled = Boolean.TRUE;
		packManagerShowShadersWithoutIris = Boolean.TRUE;
		packManagerReplaceResourcePacksButton = Boolean.FALSE;
		packManagerSearchLimit = 20;
		save();
	}

	public void resetCapesDefaults() {
		customCapes = Boolean.TRUE;
		capeOptifine = Boolean.TRUE;
		capeLabyMod = Boolean.TRUE;
		capeMinecraftCapes = Boolean.TRUE;
		capeCosmetica = Boolean.TRUE;
		capeCloaksPlus = Boolean.TRUE;
		capeMinecraft = Boolean.TRUE;
		capePreferredProvider = null;
		capeOrder = null;
		save();
		CustomCapeManager.reload();
	}

	public void resetSpotifyPlayerDefaults() {
		spotifyEnabled = Boolean.FALSE;
		spotifyPlayerEnabled = Boolean.FALSE;
		spotifyHudOverlay = Boolean.FALSE;
		spotifyPlayerScrollTitles = Boolean.TRUE;
		spotifyHudScrollTitles = Boolean.TRUE;
		spotifyHudBackgroundOpacity = 100;
		spotifyHudScale = 100;
		save();
	}

	public boolean inventorySearch() {
		return inventorySearch == null || inventorySearch;
	}

	public void setInventorySearch(boolean enabled) {
		inventorySearch = enabled;
		save();
	}

	public boolean inventorySearchDim() {
		return inventorySearchDim == null || inventorySearchDim;
	}

	public void setInventorySearchDim(boolean enabled) {
		inventorySearchDim = enabled;
		save();
	}

	public boolean inventorySearchShulkers() {
		return inventorySearchShulkers == null || inventorySearchShulkers;
	}

	public void setInventorySearchShulkers(boolean enabled) {
		inventorySearchShulkers = enabled;
		save();
	}

	public boolean inventorySearchCreative() {
		return inventorySearchCreative != null && inventorySearchCreative;
	}

	public void setInventorySearchCreative(boolean enabled) {
		inventorySearchCreative = enabled;
		save();
	}

	public boolean inventorySearchRemember() {
		return inventorySearchRemember == null || inventorySearchRemember;
	}

	public void setInventorySearchRemember(boolean enabled) {
		inventorySearchRemember = enabled;
		save();
	}

	public void resetInventoryToolsDefaults() {
		inventoryToolsEnabled = Boolean.TRUE;
		inventorySearch = Boolean.TRUE;
		inventorySearchDim = Boolean.TRUE;
		inventorySearchShulkers = Boolean.TRUE;
		inventorySearchRemember = Boolean.TRUE;
		inventorySearchCreative = Boolean.FALSE;
		slotLockingEnabled = Boolean.TRUE;
		slotBindingEnabled = Boolean.TRUE;
		slotBindingShowIcons = Boolean.TRUE;
		slotBindingLockBoundSlots = Boolean.TRUE;
		hoverTransferEnabled = Boolean.TRUE;
		hoverTransferGlobal = Boolean.FALSE;
		sortButtonsEnabled = Boolean.TRUE;
		sortMode = InventorySortMode.NAME.name();
		sortSpeed = InventorySortSpeed.NORMAL.name();
		hideButtonsInMenus = Boolean.TRUE;
		quickStackEnabled = Boolean.TRUE;
		quickStackSpeed = InventorySortSpeed.NORMAL.name();
		autoRefillEnabled = Boolean.FALSE;
		inventoryPreviewEnabled = Boolean.FALSE;
		preserveContainerCursor = Boolean.TRUE;
		slotLockStyle = SlotLockStyle.TINT.name();
		slotLockColor = SlotLockColor.RED.name();
		boundSlotColor = BoundSlotColor.GRAY.name();
		slotLockArgb = null;
		boundSlotArgb = null;
		inventoryPreviewOpacity = 75;
		save();
	}

	/**
	 * Marks the config as changed. It's written about a second after the last change (see
	 * {@link #flushIfDue()}), so dragging a slider doesn't write the file on every mouse move, and when
	 * leaving a world or closing the game ({@link #flush()}).
	 */
	public void save() {
		lastChangeMillis = System.currentTimeMillis();
		dirty = true;
	}

	/** Writes the config if it changed and has been left alone for a moment; call every client tick. */
	public void flushIfDue() {
		if (dirty && System.currentTimeMillis() - lastChangeMillis >= SAVE_DELAY_MILLIS) {
			flush();
		}
	}

	/** Writes the config now if it changed; returns false if that failed. */
	public boolean flush() {
		if (!dirty) {
			return true;
		}
		try {
			AtomicFiles.writeString(file(), GSON.toJson(this));
			dirty = false;
			return true;
		} catch (IOException exception) {
			// Stays pending and is tried again after the save delay, for example if the file was locked.
			lastChangeMillis = System.currentTimeMillis();
			EMUtilsClient.LOGGER.warn("Failed to save the EMUtils config {}; trying again shortly.", file(), exception);
			return false;
		}
	}

	public String toJson() {
		return GSON.toJson(this);
	}

	/** Settings from exported text, to be saved to {@code file}; null if the text isn't an EMUtils config. */
	@Nullable
	public static EMUtilsConfig fromJson(String json, Path file) {
		if (json == null || json.isBlank()) {
			return null;
		}

		try {
			// Any JSON object would parse as a config of defaults; only accept one with EMUtils settings in it.
			JsonElement parsed = JsonParser.parseString(json);
			if (!parsed.isJsonObject() || parsed.getAsJsonObject().keySet().stream().noneMatch(SETTING_NAMES::contains)) {
				return null;
			}
			EMUtilsConfig config = GSON.fromJson(parsed, EMUtilsConfig.class);
			if (config == null) {
				return null;
			}

			config.file = file;
			config.applyDefaults();
			config.save();
			return config;
		} catch (JsonParseException | IllegalStateException ignored) {
			return null;
		}
	}

	/**
	 * Re-runs the runtime refreshes that the individual setters perform, so replacing the whole
	 * config (config import) behaves like changing each setting by hand.
	 */
	public void applyRuntimeState() {
		ChatFeaturesRefresher.onTimestampSettingsChanged();
		CustomCapeManager.reload();
		if (!tweakLockedYPlacement() && net.emutils.client.EMUtilsClient.tweaks() != null) {
			net.emutils.client.EMUtilsClient.tweaks().lockedYPlacement().reset();
		}
	}

	private void applyDefaults() {
		if (autoReconnect == null) {
			autoReconnect = Boolean.TRUE;
		}
		if (autoReconnectUnlimitedTries == null) {
			autoReconnectUnlimitedTries = Boolean.FALSE;
		}
		if (screenshotHelper == null) {
			screenshotHelper = Boolean.TRUE;
		}
		if (screenshotAutoCopy == null) {
			screenshotAutoCopy = Boolean.FALSE;
		}
		if (screenshotMetadataSaver == null) {
			screenshotMetadataSaver = Boolean.TRUE;
		}
		if (screenshotGalleryDeleteConfirmation == null) {
			screenshotGalleryDeleteConfirmation = Boolean.TRUE;
		}
		screenshotGallerySort = screenshotGallerySort().name();
		if (copyChat == null) {
			copyChat = Boolean.TRUE;
		}
		if (copyChatFormatting == null) {
			copyChatFormatting = Boolean.FALSE;
		}
		if (copyChatFeedback == null) {
			copyChatFeedback = Boolean.TRUE;
		}
		if (chatTimestamps == null) {
			chatTimestamps = Boolean.FALSE;
		}
		if (chatTimestamp24Hour == null) {
			chatTimestamp24Hour = Boolean.TRUE;
		}
		if (smartChatFilters == null) {
			smartChatFilters = Boolean.FALSE;
		}
		if (duplicateMessageTimeWindow == null) {
			duplicateMessageTimeWindow = Boolean.FALSE;
		}
		if (chatMentionAlerts == null) {
			chatMentionAlerts = Boolean.FALSE;
		}
		if (chatMentionHighlight == null) {
			chatMentionHighlight = Boolean.FALSE;
		}
		if (commandShortcutsEnabled == null) {
			commandShortcutsEnabled = Boolean.TRUE;
		}
		if (chatMentionHighlightColor == null) {
			chatMentionHighlightColor = 0xFF7289DA;
		}
		if (hudOverlay == null) {
			hudOverlay = Boolean.FALSE;
		}
		hudOverlayAnchor = hudOverlayAnchor().name();
		hudLayoutMode = hudLayoutMode().name();
		if (hudCustomLayout == null) {
			hudCustomLayout = new LinkedHashMap<>();
		}
		if (hudShowCoordinates == null) {
			hudShowCoordinates = Boolean.TRUE;
		}
		if (hudShowNetherCoordinates == null) {
			hudShowNetherCoordinates = Boolean.FALSE;
		}
		if (hudShowChunkRegion == null) {
			hudShowChunkRegion = Boolean.TRUE;
		}
		if (hudShowBiome == null) {
			hudShowBiome = Boolean.TRUE;
		}
		if (hudShowPing == null) {
			hudShowPing = Boolean.TRUE;
		}
		if (hudShowFps == null) {
			hudShowFps = Boolean.TRUE;
		}
		if (hudShowMemory == null) {
			hudShowMemory = Boolean.TRUE;
		}
		if (hudShowServerTime == null) {
			hudShowServerTime = Boolean.TRUE;
		}
		if (hudShowRealTime == null) {
			hudShowRealTime = Boolean.TRUE;
		}
		if (hudShowIcons == null) {
			hudShowIcons = Boolean.TRUE;
		}
		if (hudHideWithDebug == null) {
			hudHideWithDebug = Boolean.TRUE;
		}
		if (hudShowFacing == null) {
			hudShowFacing = Boolean.TRUE;
		}
		if (hudShowSpeed == null) {
			hudShowSpeed = Boolean.FALSE;
		}
		if (foodHud == null) {
			foodHud = Boolean.TRUE;
		}
		if (foodHudSaturationOverlay == null) {
			foodHudSaturationOverlay = Boolean.TRUE;
		}
		if (foodHudHeldFoodOverlay == null) {
			foodHudHeldFoodOverlay = Boolean.TRUE;
		}
		if (foodHudOffhandOverlay == null) {
			foodHudOffhandOverlay = Boolean.TRUE;
		}
		if (foodHudExhaustionUnderlay == null) {
			foodHudExhaustionUnderlay = Boolean.TRUE;
		}
		if (foodHudTooltips == null) {
			foodHudTooltips = Boolean.TRUE;
		}
		if (foodHudTooltipAlways == null) {
			foodHudTooltipAlways = Boolean.TRUE;
		}
		if (foodHudVanillaAnimations == null) {
			foodHudVanillaAnimations = Boolean.TRUE;
		}
		if (deathWaypoint == null) {
			deathWaypoint = Boolean.TRUE;
		}
		if (deathWaypointAutoCopyCoords == null) {
			deathWaypointAutoCopyCoords = Boolean.FALSE;
		}
		deathWaypointCoordinateFormat = deathWaypointCoordinateFormat().name();
		if (copyCoordinatesFeedback == null) {
			copyCoordinatesFeedback = Boolean.TRUE;
		}
		reconnectDelaySeconds = reconnectDelaySeconds();
		autoReconnectMaxTries = autoReconnectMaxTries();
		screenshotGalleryMaxCount = screenshotGalleryMaxCount();
		duplicateMessageWindowSeconds = duplicateMessageWindowSeconds();
		chatHistoryLength = chatHistoryLength();
		if (itemPickupLog == null) {
			itemPickupLog = Boolean.FALSE;
		}
		itemPickupLogDuration = itemPickupLogDuration();
		itemPickupLogLines = itemPickupLogLines();
		if (itemPickupLogShowTotal == null) {
			itemPickupLogShowTotal = Boolean.FALSE;
		}
		if (blockOutline == null) {
			blockOutline = Boolean.FALSE;
		}
		blockOutlineColor = blockOutlineColor();
		blockOutlineOpacity = blockOutlineOpacity();
		blockOutlineThickness = blockOutlineThickness();
		if (blockOutlineFill == null) {
			blockOutlineFill = Boolean.FALSE;
		}
		blockOutlineFillColor = blockOutlineFillColor();
		blockOutlineFillOpacity = blockOutlineFillOpacity();
		if (keepChatAcrossServers == null) {
			keepChatAcrossServers = Boolean.TRUE;
		}
		if (chatSearch == null) {
			chatSearch = Boolean.TRUE;
		}
		deathWaypointOpacity = deathWaypointOpacity();
		deathWaypointSize = migrateDeathWaypointSize(deathWaypointSize);
		deathWaypointSize = deathWaypointSize();
		if (waypointDefaultDeathColor == null) {
			waypointDefaultDeathColor = 0xFFFF5555;
		}
		if (waypointDefaultCustomColor == null) {
			waypointDefaultCustomColor = 0xFF55FF55;
		}
		hudBackgroundOpacity = hudBackgroundOpacity();
		if (hudScale == null) {
			hudScale = 100;
		}
		if (zoomEnabled == null) {
			zoomEnabled = Boolean.TRUE;
		}
		if (zoomCinematicCamera == null) {
			zoomCinematicCamera = Boolean.TRUE;
		}
		if (zoomHideHand == null) {
			zoomHideHand = Boolean.FALSE;
		}
		if (zoomSmoothTransition == null) {
			zoomSmoothTransition = Boolean.TRUE;
		}
		if (zoomHideHud == null) {
		zoomHideHud = Boolean.FALSE;
		zoomOutSpeedMultiplier = 18;
		}
		if (tweakFullbright == null) {
			tweakFullbright = Boolean.FALSE;
		}
		if (tweakFullbrightStrength == null) {
			tweakFullbrightStrength = FULLBRIGHT_STRENGTH_MAX;
		} else {
			tweakFullbrightStrength = clamp(tweakFullbrightStrength, FULLBRIGHT_STRENGTH_MIN, FULLBRIGHT_STRENGTH_MAX);
		}
		if (tweakNoFog == null) {
			tweakNoFog = Boolean.FALSE;
		}
		migrateFogTweaks();
		if (tweakClearUnderwater == null) {
			tweakClearUnderwater = Boolean.TRUE;
		}
		if (tweakClearLava == null) {
			tweakClearLava = Boolean.TRUE;
		}
		if (tweakNoEnvironmentFog == null) {
			tweakNoEnvironmentFog = Boolean.TRUE;
		}
		if (tweakNoNetherParticles == null) {
			tweakNoNetherParticles = Boolean.FALSE;
		}
		if (tweakNoFallingLeafParticles == null) {
			tweakNoFallingLeafParticles = Boolean.FALSE;
		}
		if (tweakNoHurtCam == null) {
			tweakNoHurtCam = Boolean.FALSE;
		}
		if (tweakFreelook == null) {
			tweakFreelook = Boolean.FALSE;
		}
		if (beaconRadiusOutline == null) {
			beaconRadiusOutline = Boolean.FALSE;
		}
		if (lightLevelOverlay == null) {
			lightLevelOverlay = Boolean.FALSE;
		}
		beaconRadiusRange = beaconRadiusRange();
		if (beaconRadiusActiveOnly == null) {
			beaconRadiusActiveOnly = Boolean.FALSE;
		}
		beaconRadiusGridSpacing = beaconRadiusGridSpacing();
		beaconRadiusLineWidth = beaconRadiusLineWidth();
		lightLevelRange = lightLevelRange();
		if (lightLevelSpawnableOnly == null) {
			lightLevelSpawnableOnly = Boolean.FALSE;
		}
		if (tweakShulkerTooltipPreview == null) {
			tweakShulkerTooltipPreview = Boolean.TRUE;
		}
		if (shulkerPreviewColored == null) {
			shulkerPreviewColored = Boolean.TRUE;
		}
		if (tweakBundleTooltipPreview == null) {
			tweakBundleTooltipPreview = Boolean.TRUE;
		}
		if (tweakClearWeather == null) {
			tweakClearWeather = Boolean.FALSE;
		}
		if (tweakClearWeatherHideRain == null) {
			tweakClearWeatherHideRain = Boolean.TRUE;
		}
		if (tweakClearWeatherHideSnow == null) {
			tweakClearWeatherHideSnow = Boolean.TRUE;
		}
		if (tweakClearWeatherHideRainEffects == null) {
			tweakClearWeatherHideRainEffects = Boolean.TRUE;
		}
		if (tweakClearWeatherHideThunderFlash == null) {
			tweakClearWeatherHideThunderFlash = Boolean.TRUE;
		}
		if (tweakClearWeatherHideLightningBolts == null) {
			tweakClearWeatherHideLightningBolts = Boolean.FALSE;
		}
		if (tweakNoFireOverlay == null) {
			tweakNoFireOverlay = Boolean.FALSE;
		}
		if (tweakLowFireOverlay == null) {
			tweakLowFireOverlay = Boolean.FALSE;
		}
		if (tweakLowShield == null) {
			tweakLowShield = Boolean.FALSE;
		}
		if (lowShieldAmount == null) {
			lowShieldAmount = LOW_SHIELD_AMOUNT_DEFAULT;
		}
		if (tweakLowTotem == null) {
			tweakLowTotem = Boolean.FALSE;
		}
		if (lowTotemAmount == null) {
			lowTotemAmount = LOW_TOTEM_AMOUNT_DEFAULT;
		}
		if (tweakSmallTotem == null) {
			tweakSmallTotem = Boolean.FALSE;
		}
		if (smallTotemSize == null) {
			smallTotemSize = SMALL_TOTEM_SIZE_DEFAULT;
		}
		if (tweakNoNausea == null) {
			tweakNoNausea = Boolean.FALSE;
		}
		if (tweakNoSpyglassOverlay == null) {
			tweakNoSpyglassOverlay = Boolean.FALSE;
		}
		if (tweakNoPumpkinOverlay == null) {
			tweakNoPumpkinOverlay = Boolean.FALSE;
		}
		if (tweakFastPlace == null) {
			tweakFastPlace = Boolean.FALSE;
		}
		if (tweakFastUse == null) {
			tweakFastUse = Boolean.FALSE;
		}
		if (tweakAntiDurabilityBreak == null) {
			tweakAntiDurabilityBreak = Boolean.FALSE;
		}
		antiDurabilityUnit = antiDurabilityUnit().name();
		antiDurabilityProtectAt = antiDurabilityProtectAt();
		if (antiDurabilityWarning == null) {
			antiDurabilityWarning = Boolean.FALSE;
		}
		antiDurabilityWarnAt = antiDurabilityWarnAt();
		if (tweakSafeWalk == null) {
			tweakSafeWalk = Boolean.FALSE;
		}
		if (tweakPlaceBelow == null) {
			tweakPlaceBelow = Boolean.FALSE;
		}
		if (tweakLockedYPlacement == null) {
			tweakLockedYPlacement = Boolean.FALSE;
		}
		if (tweakFreeCamera == null) {
			tweakFreeCamera = Boolean.FALSE;
		}
		freeCameraHudMode = freeCameraHudMode().name();
		freeCameraBoostMultiplier = freeCameraBoostMultiplier();
		if (tweakAutoSwitchElytra == null) {
			tweakAutoSwitchElytra = Boolean.FALSE;
		}
		if (tweakAutoSwitchRockets == null) {
			tweakAutoSwitchRockets = Boolean.FALSE;
		}
		if (autoFlightGearEnabled == null) {
			autoFlightGearEnabled = tweakAutoSwitchElytra() || tweakAutoSwitchRockets();
		}
		if (autoFlightIgnoreShortFalls == null) {
			autoFlightIgnoreShortFalls = Boolean.TRUE;
		}
		if (autoFlightDoubleJump == null) {
			autoFlightDoubleJump = Boolean.FALSE;
		}
		autoSwitchRocketsHotbarSlot = autoSwitchRocketsHotbarSlot();
		if (autoToolEnabled == null) {
			autoToolEnabled = Boolean.FALSE;
		}
		if (autoToolMode == null) {
			autoToolMode = AutoToolMode.LEGIT.name();
		}
		if (autoToolReturnToPreviousItem == null) {
			autoToolReturnToPreviousItem = Boolean.FALSE;
		}
		if (tweakOwnNametag == null) {
			tweakOwnNametag = Boolean.FALSE;
		}
		if (packManagerEnabled == null) {
			packManagerEnabled = Boolean.TRUE;
		}
		if (settingsUiDark == null) {
			settingsUiDark = Boolean.TRUE;
		}
		if (uiAccent == null) {
			uiAccent = UI_ACCENT_DEFAULT;
		}
		if (uiAccentFromProfile == null) {
			uiAccentFromProfile = Boolean.FALSE;
		}
		if (uiFont == null) {
			uiFont = UiFontFamily.NUNITO.name();
		}
		if (uiCodeFont == null) {
			uiCodeFont = UiCodeFont.JETBRAINS_MONO.name();
		}
		if (uiCodeSize == null) {
			uiCodeSize = 100;
		}
		if (uiTextSize == null) {
			uiTextSize = 100;
		}
		if (uiMotion == null) {
			uiMotion = UiMotion.NORMAL.name();
		}
		if (uiBackgroundBlur == null) {
			uiBackgroundBlur = 100;
		}
		if (uiBackgroundDim == null) {
			uiBackgroundDim = 100;
		}
		if (uiPanelOpacity == null) {
			uiPanelOpacity = 100;
		}
		if (uiCornerRoundness == null) {
			uiCornerRoundness = 100;
		}
		if (uiCompactCards == null) {
			uiCompactCards = Boolean.FALSE;
		}
		if (uiCategoryColors == null) {
			uiCategoryColors = Boolean.TRUE;
		}
		if (uiHighContrast == null) {
			uiHighContrast = Boolean.FALSE;
		}
		if (packManagerShowShadersWithoutIris == null) {
			packManagerShowShadersWithoutIris = Boolean.TRUE;
		}
		if (packManagerReplaceResourcePacksButton == null) {
			packManagerReplaceResourcePacksButton = Boolean.FALSE;
		}
		if (customCapes == null) {
			customCapes = Boolean.TRUE;
		}
		if (capeOptifine == null) {
			capeOptifine = Boolean.TRUE;
		}
		if (capeLabyMod == null) {
			capeLabyMod = Boolean.TRUE;
		}
		if (capeMinecraftCapes == null) {
			capeMinecraftCapes = Boolean.TRUE;
		}
		if (capeCosmetica == null) {
			capeCosmetica = Boolean.TRUE;
		}
		if (capeCloaksPlus == null) {
			capeCloaksPlus = Boolean.TRUE;
		}
		if (spotifyPlayerEnabled == null) {
			spotifyPlayerEnabled = Boolean.FALSE;
		}
		if (spotifyHudOverlay == null) {
			spotifyHudOverlay = Boolean.FALSE;
		}
		if (spotifyEnabled == null) {
			// Configs from before the main toggle: on when either player was on, so nothing changes.
			spotifyEnabled = spotifyPlayerEnabled || spotifyHudOverlay;
		}
		if (chatFeaturesEnabled == null) {
			chatFeaturesEnabled = copyChat() || chatTimestamps() || smartChatFilters() || chatMentionAlerts() || chatMentionHighlight();
		}
		spotifyHudAnchor = spotifyHudAnchor().name();
		spotifyHudBackgroundOpacity = spotifyHudBackgroundOpacity();
		if (spotifyHudScale == null) {
			spotifyHudScale = 100;
		}
		if (inventoryToolsEnabled == null) {
			inventoryToolsEnabled = Boolean.TRUE;
		}
		if (slotLockingEnabled == null) {
			slotLockingEnabled = Boolean.TRUE;
		}
		if (slotBindingEnabled == null) {
			slotBindingEnabled = Boolean.TRUE;
		}
		if (slotBindingShowIcons == null) {
			slotBindingShowIcons = Boolean.TRUE;
		}
		if (slotBindingLockBoundSlots == null) {
			slotBindingLockBoundSlots = Boolean.TRUE;
		}
		if (hoverTransferEnabled == null) {
			hoverTransferEnabled = Boolean.TRUE;
		}
		if (hoverTransferGlobal == null) {
			hoverTransferGlobal = Boolean.FALSE;
		}
		if (sortButtonsEnabled == null) {
			sortButtonsEnabled = Boolean.TRUE;
		}
		if (sortMode == null) {
			sortMode = InventorySortMode.NAME.name();
		}
		if (hideButtonsInMenus == null) {
			hideButtonsInMenus = Boolean.TRUE;
		}
		if (sortSpeed == null) {
			sortSpeed = InventorySortSpeed.NORMAL.name();
		}
		if (quickStackEnabled == null) {
			quickStackEnabled = Boolean.TRUE;
		}
		if (quickStackSpeed == null) {
			quickStackSpeed = InventorySortSpeed.NORMAL.name();
		}
		if (autoRefillEnabled == null) {
			autoRefillEnabled = Boolean.FALSE;
		}
		if (inventoryPreviewEnabled == null) {
			inventoryPreviewEnabled = Boolean.FALSE;
		}
		if (preserveContainerCursor == null) {
			preserveContainerCursor = Boolean.TRUE;
		}
		slotLockStyle = slotLockStyle().name();
		slotLockColor = slotLockColor().name();
		boundSlotColor = boundSlotColor().name();
		inventoryPreviewOpacity = inventoryPreviewOpacity();
		zoomAmount = zoomAmount();
		zoomTransitionSpeed = zoomTransitionSpeed();
		packManagerSearchLimit = packManagerSearchLimit();
	}

	private void migrateFogTweaks() {
		if (tweakClearUnderwater != null && tweakClearLava != null && tweakNoEnvironmentFog != null) {
			return;
		}

		boolean legacyWaterFog = tweakNoWaterFog == null || tweakNoWaterFog;
		boolean legacyFluidOverlay = tweakClearFluidOverlay != null && tweakClearFluidOverlay;
		if (tweakClearUnderwater == null) {
			tweakClearUnderwater = legacyWaterFog || legacyFluidOverlay;
		}
		if (tweakClearLava == null) {
			tweakClearLava = tweakNoLavaFog == null || tweakNoLavaFog;
		}
		if (tweakNoEnvironmentFog == null) {
			boolean legacyCave = tweakNoCaveFog == null || tweakNoCaveFog;
			boolean legacyNether = tweakNoNetherFog == null || tweakNoNetherFog;
			boolean legacyEnd = tweakNoEndFog == null || tweakNoEndFog;
			boolean legacyRain = tweakNoRainFog == null || tweakNoRainFog;
			tweakNoEnvironmentFog = legacyCave || legacyNether || legacyEnd || legacyRain;
		}
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	private static int clampDelay(int seconds) {
		return Math.max(RECONNECT_DELAY_MIN, Math.min(RECONNECT_DELAY_MAX, seconds));
	}

	private static int clampReconnectMaxTries(int tries) {
		return Math.max(RECONNECT_MAX_TRIES_MIN, Math.min(RECONNECT_MAX_TRIES_MAX, tries));
	}

	private static int clampScreenshotMaxCount(int maxCount) {
		return Math.max(SCREENSHOT_MAX_COUNT_MIN, Math.min(SCREENSHOT_MAX_COUNT_MAX, maxCount));
	}

	private static int clampDuplicateMessageWindow(int seconds) {
		return Math.max(DUPLICATE_MESSAGE_WINDOW_MIN, Math.min(DUPLICATE_MESSAGE_WINDOW_MAX, seconds));
	}

	private static int clampOpacity(int opacity) {
		return Math.max(DEATH_WAYPOINT_OPACITY_MIN, Math.min(DEATH_WAYPOINT_OPACITY_MAX, opacity));
	}

	private static int clampSize(int sizePercent) {
		return Math.max(DEATH_WAYPOINT_SIZE_MIN, Math.min(DEATH_WAYPOINT_SIZE_MAX, sizePercent));
	}

	private static int clampHudBackgroundOpacity(int opacity) {
		return Math.max(HUD_BACKGROUND_OPACITY_MIN, Math.min(HUD_BACKGROUND_OPACITY_MAX, opacity));
	}

	private static int clampInventoryPreviewOpacity(int opacity) {
		return Math.max(INVENTORY_PREVIEW_OPACITY_MIN, Math.min(INVENTORY_PREVIEW_OPACITY_MAX, opacity));
	}

	private static int clampZoomAmount(int amount) {
		return Math.max(ZOOM_AMOUNT_MIN, Math.min(ZOOM_AMOUNT_MAX, amount));
	}

	private static int clampZoomTransitionSpeed(int speed) {
		return Math.max(ZOOM_TRANSITION_SPEED_MIN, Math.min(ZOOM_TRANSITION_SPEED_MAX, speed));
	}

	private static int clampZoomOutSpeed(int value) {
		return Math.max(ZOOM_OUT_SPEED_MIN, Math.min(ZOOM_OUT_SPEED_MAX, value));
	}

	private static int clampPackManagerSearchLimit(int limit) {
		return Math.max(PACK_MANAGER_SEARCH_LIMIT_MIN, Math.min(PACK_MANAGER_SEARCH_LIMIT_MAX, limit));
	}

	private static Integer migrateDeathWaypointSize(Integer sizePercent) {
		if (sizePercent == null) {
			return DEFAULT_DEATH_WAYPOINT_SIZE;
		}

		if (sizePercent >= DEATH_WAYPOINT_SIZE_MIN && sizePercent <= DEATH_WAYPOINT_SIZE_MAX) {
			return sizePercent;
		}

		return clampSize((int) Math.round(sizePercent * (DEFAULT_DEATH_WAYPOINT_SIZE / LEGACY_SIZE_REFERENCE_PERCENT)));
	}
}
