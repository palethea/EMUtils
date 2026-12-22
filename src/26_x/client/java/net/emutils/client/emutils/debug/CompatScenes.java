package net.emutils.client.emutils.debug;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.compat.IrisCompat;
import net.emutils.client.emutils.compat.MinecraftClientCompat;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.emutils.food.FoodHudHelper;
import net.emutils.client.emutils.gui.hub.HubFeature;
import net.emutils.client.emutils.gui.hub.HubFeatureCatalog;
import net.emutils.client.emutils.gui.settings.SettingsScreen;
import net.emutils.client.emutils.render.BeaconRadiusRenderer;
import net.emutils.client.emutils.render.LightLevelOverlayRenderer;
import net.emutils.client.emutils.util.EMUtilsTexts;
import net.emutils.client.emutils.waypoint.Waypoint;
import net.emutils.client.versioned.VersionedScreens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The visual compatibility scenes (#246), UI snapshot steps 1000 and up, run with Sodium, Iris and Mod Menu, or
 * with the popular mods of #285 ({@code -PemutilsCompat}), and without them, for the baseline. Launching isn't enough: what breaks with those
 * mods is usually how EMUtils draws, so each scene shows one feature off, on, and off again on a fixed stage
 * high above the world, and compares the frames. The two frames with it off say how much the picture changes
 * by itself (clouds, shader animation); the feature has to change clearly more than that. Each run writes the
 * numbers to {@code compat-results.tsv}, which {@code scripts/test-compat.ps1} compares with the baseline's,
 * and the frames, with a picture of what changed, to {@code screenshots/compat}.
 *
 * <p>With Iris, the scenes run a second time with the test shader pack on.
 */
final class CompatScenes {
	static final int FIRST_STEP = 1000;
	static final String SHADER_PACK = "EMUtils Test Shaders.zip";

	enum Outcome { WAIT, NEXT, FINISH }

	/** A pixel counts as changed when one of its channels moved by more than this. */
	private static final int PIXEL_DELTA = 32;
	/** A feature has to change at least this share of the frame, and this many times what changes by itself. */
	private static final double MIN_SHARE = 0.0008;
	private static final int NOISE_FACTOR = 3;
	private static final int SETTLE_TICKS = 40;
	/** After the time changes, the sky takes a few seconds to fade to its new colors. */
	private static final int NEW_TIME_SETTLE_TICKS = 140;
	private static final int UNDERWATER_SETTLE_TICKS = 660;

	private record Scene(String id, String time, BiConsumer<Minecraft, Boolean> toggle, int onTicks) {
	}

	/** The night scenes first, then the day ones, so the sky only has to settle once in between. */
	private static final List<Scene> SCENES = List.of(
		new Scene("fullbright", "midnight", (client, on) -> EMUtilsClient.config().setTweakFullbright(on), 20),
		new Scene("beacon-radius-outline", "midnight", (client, on) -> EMUtilsClient.config().setBeaconRadiusOutline(on), 20),
		new Scene("light-level-overlay", "midnight", (client, on) -> EMUtilsClient.config().setLightLevelOverlay(on), 40),
		new Scene("waypoint-beam", "midnight", CompatScenes::showWaypoint, 20),
		new Scene("no-fog", "noon", (client, on) -> EMUtilsClient.config().setTweakNoFog(on), 20),
		// Underwater, where the fog sits on the terrain itself, which Sodium draws with its own copy of the fog: the
		// sky alone can't make this pass, as it could for No Fog (#279: 1.21.11 cleared only the sky's fog with Sodium).
		new Scene("clear-underwater", "noon", (client, on) -> EMUtilsClient.config().setTweakClearUnderwater(on), 20),
		new Scene("minimap", "noon", (client, on) -> EMUtilsClient.config().setMinimap(on), 40),
		// A stone block in front, outlined (#289): vanilla's thin outline, then a thick filled one.
		new Scene("block-outline", "noon", (client, on) -> EMUtilsClient.config().setBlockOutline(on), 20),
		new Scene("hud-overlay", "noon", (client, on) -> EMUtilsClient.config().setHudOverlay(on), 20),
		// The food bar, where AppleSkin draws its own overlays (#285). In survival, so the bar shows.
		new Scene("food-hud", "noon", (client, on) -> EMUtilsClient.config().setFoodHud(on), 20),
		// A shield in the off hand and a totem in the main hand, which Not Enough Animations also moves (#285).
		new Scene("held-items", "noon", CompatScenes::heldItems, 20),
		// A chest, with JEI's item list beside it (#285).
		new Scene("sort-buttons", "noon", (client, on) -> EMUtilsClient.config().setSortButtonsEnabled(on), 20),
		// Everything else that changes the view (#302): 26.4 drew Free Camera's view dark inside blocks, which only a
		// picture showed.
		new Scene("no-pumpkin-overlay", "noon", (client, on) -> EMUtilsClient.config().setTweakNoPumpkinOverlay(on), 20),
		new Scene("no-nausea-overlay", "noon", (client, on) -> EMUtilsClient.config().setTweakNoNausea(on), 20),
		new Scene("no-nausea-spin", "noon", (client, on) -> EMUtilsClient.config().setTweakNoNausea(on), 20),
		new Scene("no-hurt-cam", "noon", (client, on) -> EMUtilsClient.config().setTweakNoHurtCam(on), 20),
		new Scene("no-fire-overlay", "noon", (client, on) -> EMUtilsClient.config().setTweakNoFireOverlay(on), 40),
		new Scene("low-fire-overlay", "noon", (client, on) -> EMUtilsClient.config().setTweakLowFireOverlay(on), 40),
		new Scene("clear-lava", "noon", (client, on) -> EMUtilsClient.config().setTweakClearLava(on), 20),
		new Scene("zoom", "noon", (client, on) -> hold("key.emutils.zoom", on), 30),
		new Scene("freelook", "noon", (client, on) -> hold("key.emutils.freelook", on), 20),
		new Scene("own-nametag", "noon", (client, on) -> EMUtilsClient.config().setTweakOwnNametag(on), 20),
		// Overlays for what happens to the player don't belong over the free camera's view.
		new Scene("free-camera-player-in-block", "noon", (client, on) -> EMUtilsClient.config().setTweakFreeCamera(on), 20),
		new Scene("free-camera-player-on-fire", "noon", (client, on) -> EMUtilsClient.config().setTweakFreeCamera(on), 40)
	);
	/** Flames flicker too much to compare two frames; these add up the flames of several frames instead. */
	private static final Set<String> FLAMES = Set.of("no-fire-overlay", "low-fire-overlay", "free-camera-player-on-fire");
	/** Ticks over which the frames of a flame scene are added up. */
	private static final int FLAME_TICKS = 32;
	/** Nausea builds up over several seconds. */
	private static final int NAUSEA_SETTLE_TICKS = 260;

	private static final int SCENES_START = 1;
	private static final int MENUS = SCENES_START + SCENES.size();
	private static final int HOVER_TRANSFER = MENUS + 1;
	private static final int SHADERS_ON = HOVER_TRANSFER + 1;
	private static final int SHADER_SCENES_START = SHADERS_ON + 1;
	private static final int WRAP_UP = SHADER_SCENES_START + SCENES.size();

	private static BlockPos stage = BlockPos.ZERO;
	private static String time = "";
	private static int settle = SETTLE_TICKS;
	/** Whether the underwater scene's pool is on the platform. */
	private static boolean pool;
	private static @Nullable Waypoint waypoint;
	private static boolean shaders;
	private static @Nullable ChatVisiblity chatBefore;
	private static @Nullable CloudStatus cloudsBefore;
	private static boolean bobbingBefore;
	private static double fovEffectsBefore;
	private static double screenEffectsBefore;
	private static int renderDistanceBefore;
	private static final List<String> results = new ArrayList<>();
	/** The frames of the scene under way: off, on, off again; null until each comes back from the GPU. */
	private static final int[][] frames = new int[4][];
	private static int frameWidth;
	private static int frameHeight;

	private CompatScenes() {
	}

	static Outcome tick(Minecraft client, int index, int stepTicks) {
		if (index == 0) {
			return setUpStage(client, stepTicks);
		}
		if (index < MENUS) {
			return scene(client, SCENES.get(index - SCENES_START), stepTicks);
		}
		if (index == MENUS) {
			return menus(client, stepTicks);
		}
		if (index == HOVER_TRANSFER) {
			return hoverTransfer(client, stepTicks);
		}
		if (index == SHADERS_ON) {
			return turnShadersOn(client, stepTicks);
		}
		if (index < WRAP_UP) {
			if (!shaders) {
				return Outcome.NEXT;
			}
			Scene scene = SCENES.get(index - SHADER_SCENES_START);
			if (scene.id().equals("clear-underwater") || scene.id().equals("clear-lava")) {
				// A shader pack draws its own water and lava fog, as it does the world's; No Fog's note covers them all.
				return Outcome.NEXT;
			}
			return scene.id().equals("no-fog") ? fogNote(client, stepTicks) : scene(client, scene, stepTicks);
		}
		if (index == WRAP_UP) {
			wrapUp(client);
		}
		return Outcome.FINISH;
	}

	/**
	 * A stone platform high above spawn with a beacon on it, lit only by the sky: no terrain in sight but
	 * the platform, so every run sees the same thing. Time and weather stand still.
	 */
	private static Outcome setUpStage(Minecraft client, int stepTicks) {
		if (stepTicks == 1) {
			client.gui.setScreen(null);
			if (client.options.guiScale().get() != 2) {
				client.options.guiScale().set(2);
				client.resizeGui();
			}
			// Nothing on screen that the scenes don't show: no chat lines, no tutorial toasts, no clouds, and a
			// still camera. At a render distance of 2 the fog falls on the far side of the platform.
			chatBefore = client.options.chatVisibility().get();
			cloudsBefore = client.options.cloudStatus().get();
			bobbingBefore = client.options.bobView().get();
			fovEffectsBefore = client.options.fovEffectScale().get();
			screenEffectsBefore = client.options.screenEffectScale().get();
			renderDistanceBefore = client.options.renderDistance().get();
			client.options.chatVisibility().set(ChatVisiblity.HIDDEN);
			client.options.cloudStatus().set(CloudStatus.OFF);
			client.options.bobView().set(false);
			client.options.fovEffectScale().set(0.0);
			client.getTutorial().setStep(TutorialSteps.NONE);
			clearOldFrames(client);

			EMUtilsConfig config = EMUtilsClient.config();
			config.setMinimap(false);
			config.setWorldMap(false);
			config.setHudOverlay(false);
			config.setTweakFullbright(false);
			config.setTweakNoFog(false);
			config.setTweakClearUnderwater(false);
			config.setUnfairFeatures(true);
			config.setZoomEnabled(true);
			config.setTweakFreelook(true);
			config.setFreelookKeepPerspective(false);
			config.setFoodHud(false);
			config.setFoodHudSaturationOverlay(true);
			config.setFoodHudExhaustionUnderlay(true);
			config.setTweakLowShield(false);
			config.setLowShieldAmount(60);
			config.setTweakSmallTotem(false);
			config.setSmallTotemSize(50);
			config.setInventoryToolsEnabled(true);
			config.setSortButtonsEnabled(false);
			config.resetBeaconRadiusDefaults();
			// A dense grid of thick lines, so the cage covers enough of the frame to compare.
			config.setBeaconRadiusGridSpacing(4);
			config.setBeaconRadiusLineWidth(3);
			config.resetLightLevelDefaults();
			config.setLightLevelOverlay(false);
			// Thick, filled and bright, so the outline covers enough of the frame to compare.
			config.resetBlockOutlineDefaults();
			config.setBlockOutlineColor(0x55FFFF);
			config.setBlockOutlineOpacity(100);
			config.setBlockOutlineThickness(8);
			config.setBlockOutlineFill(true);
			config.setBlockOutlineFillColor(0x55FFFF);
			config.setBlockOutlineFillOpacity(40);
			// The beacon has to be found once before its scene: its outline shows when it's on.
			config.setBeaconRadiusOutline(true);

			BlockPos spawn = client.player.blockPosition();
			stage = new BlockPos(spawn.getX(), Math.min(client.level.getMaxY() - 40, 260), spawn.getZ());
			// Iris keeps shaders on between launches; the first round of scenes is without them.
			setShaders(false);
			command(client, "difficulty peaceful");
			command(client, "gamemode creative");
			// Building the beacon would pop this advancement's toast into the frames.
			command(client, "advancement grant @s only minecraft:nether/create_beacon");
			command(client, "gamerule advance_time false");
			command(client, "gamerule advance_weather false");
			command(client, "weather clear");
			command(client, "time set midnight");
			time = "midnight";
			command(client, "fill " + at(-40, 0, -40) + " " + at(40, 0, 40) + " minecraft:smooth_stone");
			command(client, "fill " + at(-1, 1, 8) + " " + at(1, 1, 10) + " minecraft:iron_block");
			command(client, "setblock " + at(0, 2, 9) + " minecraft:beacon");
			command(client, "tp @s " + at(0, 1, 0) + " 180 0");
			waypoint = EMUtilsClient.waypoint().addCustom(client, null, "Compat", stage.getX() + 12, stage.getY() + 1, stage.getZ(), 0xFFFF5555, true, "");
			if (waypoint != null && !waypoint.hidden()) {
				EMUtilsClient.waypoint().toggleHidden(waypoint.id());
			}
			results.clear();
			shaders = false;
			return Outcome.WAIT;
		}
		// A beacon only gets its levels when it updates, every 80 ticks.
		boolean found = BeaconRadiusRenderer.outlinedBeaconsForSnapshot() >= 1;
		// The toast of the advancement granted above is gone after five seconds.
		if (found && stepTicks >= 120 || stepTicks >= 400) {
			check(found, "the compatibility stage's beacon is outlined before its scene (" + stepTicks + " ticks)");
			EMUtilsClient.config().setBeaconRadiusOutline(false);
			// Only now, so the platform was built while its chunks were all loaded.
			client.options.renderDistance().set(2);
			return Outcome.NEXT;
		}
		return Outcome.WAIT;
	}

	private static Outcome scene(Minecraft client, Scene scene, int stepTicks) {
		if (stepTicks == 1) {
			settle = scene.time().equals(time) ? SETTLE_TICKS : NEW_TIME_SETTLE_TICKS;
			time = scene.time();
			if (scene.id().equals("clear-underwater")) {
				// Underwater you see further the longer you're under, for 30 seconds; the frames wait until then,
				// or the second off frame is clearer than the first by itself.
				settle = Math.max(settle, UNDERWATER_SETTLE_TICKS);
			} else if (pool) {
				// The pool drains for this scene; the minimap takes a few seconds to redraw where it was, which
				// would count as change by itself.
				settle = Math.max(settle, NEW_TIME_SETTLE_TICKS);
			}
		}
		if (stepTicks == 1 && scene.id().startsWith("no-nausea")) {
			settle = Math.max(settle, NAUSEA_SETTLE_TICKS);
		}
		boolean spins = scene.id().equals("no-nausea-spin");
		boolean flames = FLAMES.contains(scene.id());
		boolean opensChest = scene.id().equals("sort-buttons");
		boolean chestOpen = MinecraftClientCompat.screen(client) instanceof ContainerScreen;
		if (opensChest && stepTicks == settle - 10 && !chestOpen && settle < NEW_TIME_SETTLE_TICKS + 400) {
			// The chest can take a while to reach the client, as while a shader pack compiles.
			settle += 10;
		}
		if (scene.id().equals("no-hurt-cam")) {
			// Held at the point where a hit tilts the view the most; a real one is over in half a second.
			client.player.hurtDuration = 10000;
			client.player.hurtTime = 8409;
		}
		int on = settle + 1;
		int offAgain = on + scene.onTicks() + 1;
		int last = offAgain + (flames ? 40 : 20);
		if (flames && stepTicks % 4 == 0) {
			if (stepTicks > settle - FLAME_TICKS && stepTicks < settle) {
				grab(client, 0, scene, "off");
			} else if (stepTicks > on + scene.onTicks() - FLAME_TICKS && stepTicks < on + scene.onTicks()) {
				grab(client, 1, scene, "on");
			} else if (stepTicks > last - FLAME_TICKS && stepTicks < last) {
				grab(client, 2, scene, "off-again");
			}
		}
		if (scene.id().startsWith("free-camera") && stepTicks == on + 3) {
			// Away from the player, above the platform.
			EMUtilsClient.tweaks().freeCamera().placeForSnapshot(stage.getX() + 0.5, stage.getY() + 6, stage.getZ() + 0.5, 90.0F, 20.0F);
		}
		if (spins && stepTicks == on + scene.onTicks() - 10) {
			grab(client, 3, scene, "on-before");
		}
		if (stepTicks == 1) {
			client.gui.setScreen(null);
			scene.toggle().accept(client, false);
			command(client, "time set " + scene.time());
			place(client, scene.id());
			java.util.Arrays.fill(frames, null);
		} else if (opensChest && stepTicks >= 10 && stepTicks < settle && stepTicks % 10 == 0 && !chestOpen && client.level.getBlockState(stage.offset(2, 1, 0)).is(Blocks.CHEST)) {
			openChest(client);
		} else if (stepTicks == 10 && scene.id().equals("food-hud")) {
			// Full, with all of it saturated: the bar doesn't shake, and peaceful doesn't refill it.
			client.player.getFoodData().setFoodLevel(20);
			client.player.getFoodData().setSaturation(20.0F);
		} else if (stepTicks == settle) {
			grab(client, 0, scene, "off");
		} else if (stepTicks == on) {
			scene.toggle().accept(client, true);
		} else if (stepTicks == on + scene.onTicks()) {
			grab(client, 1, scene, "on");
		} else if (stepTicks == offAgain) {
			scene.toggle().accept(client, false);
		} else if (stepTicks == last) {
			grab(client, 2, scene, "off-again");
		} else if (stepTicks > last) {
			if (frames[0] != null && frames[1] != null && frames[2] != null) {
				compare(client, scene);
				return Outcome.NEXT;
			}
			if (stepTicks > last + 200) {
				check(false, name(scene) + ": the frames came back from the GPU");
				return Outcome.NEXT;
			}
		}
		return Outcome.WAIT;
	}

	/**
	 * With a shader pack on, No Fog can't remove the fog, which the pack draws itself (#264), so instead of
	 * changing the picture its card says so.
	 */
	private static Outcome fogNote(Minecraft client, int stepTicks) {
		if (stepTicks == 1) {
			SettingsScreen settings = new SettingsScreen(null);
			client.gui.setScreen(settings);
			settings.searchFor("No Fog");
		} else if (stepTicks == 25) {
			HubFeature noFog = HubFeatureCatalog.all().stream().filter(feature -> feature.id().equals("no_fog")).findFirst().orElse(null);
			check(noFog != null && noFog.underShaderPack() && noFog.descriptionKey().equals(EMUtilsTexts.HUB_FEATURE_NO_FOG_SHADERS_DESC),
				"with a shader pack on, No Fog's card says the pack draws its own fog");
			saveScreen(client, "no-fog-shaders-note");
		} else if (stepTicks >= 30) {
			client.gui.setScreen(null);
			return Outcome.NEXT;
		}
		return Outcome.WAIT;
	}

	/** Where on the platform each scene looks from. */
	private static void place(Minecraft client, String scene) {
		boolean burning = scene.contains("fire");
		command(client, "effect clear @s");
		if (scene.startsWith("no-nausea")) {
			command(client, "effect give @s minecraft:nausea infinite 0 true");
		}
		if (burning || scene.equals("clear-lava")) {
			command(client, "effect give @s minecraft:fire_resistance infinite 0 true");
		}
		// At 0 nausea is a green overlay, at 1 it spins the view.
		client.options.screenEffectScale().set(scene.equals("no-nausea-overlay") ? 0.0 : 1.0);
		client.options.setCameraType(scene.equals("own-nametag") ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
		client.player.hurtTime = 0;
		// Lava also sets the player on fire; only its fog is looked at.
		if (scene.equals("clear-lava")) {
			EMUtilsClient.config().setTweakNoFireOverlay(true);
		} else if (!scene.equals("no-fire-overlay")) {
			EMUtilsClient.config().setTweakNoFireOverlay(false);
		}
		command(client, "item replace entity @s armor.head with " + (scene.equals("no-pumpkin-overlay") ? "minecraft:carved_pumpkin" : "minecraft:air"));
		command(client, "setblock " + at(0, 0, 0) + " " + (burning ? "minecraft:netherrack" : "minecraft:smooth_stone"));
		command(client, "setblock " + at(0, 1, 0) + " " + (burning ? "minecraft:fire" : "minecraft:air"));
		// Dark behind the name: with a shader pack on, the sky and the platform are as white as the text.
		command(client, "fill " + at(-5, 1, -5) + " " + at(-5, 7, 5) + " " + (scene.equals("own-nametag") ? "minecraft:black_concrete" : "minecraft:air"));
		// Wide enough that the player isn't pushed out of the block, and from the floor up, so there's no room to crawl.
		boolean inBlock = scene.equals("free-camera-player-in-block");
		command(client, "fill " + at(-2, 1, -2) + " " + at(2, 2, 2) + (inBlock ? " minecraft:stone" : " minecraft:air replace minecraft:stone"));
		command(client, "fill " + at(-28, 1, -28) + " " + at(28, 10, 28) + " minecraft:air replace minecraft:lava");
		if (scene.equals("clear-lava")) {
			command(client, "fill " + at(-8, 1, -8) + " " + at(8, 5, 7) + " minecraft:lava replace minecraft:air");
		}
		// The food bar is small at the scenes' GUI scale; at 4 the saturation outlines change enough to compare.
		int guiScale = scene.equals("food-hud") ? 4 : 2;
		if (client.options.guiScale().get() != guiScale) {
			client.options.guiScale().set(guiScale);
			client.resizeGui();
		}
		command(client, "gamemode " + (scene.equals("food-hud") || burning ? "survival" : "creative"));
		command(client, "item replace entity @s weapon.mainhand with " + (scene.equals("held-items") ? "minecraft:totem_of_undying" : "minecraft:air"));
		command(client, "item replace entity @s weapon.offhand with " + (scene.equals("held-items") ? "minecraft:shield" : "minecraft:air"));
		command(client, "setblock " + at(2, 1, 0) + " " + (scene.equals("sort-buttons") ? CHEST : "minecraft:air"));
		command(client, "setblock " + at(0, 1, 2) + " " + (scene.equals("block-outline") ? "minecraft:stone" : "minecraft:air"));
		// A pool on the platform for the underwater scene, gone again for the others (flowing water included).
		command(client, "fill " + at(-28, 1, -28) + " " + at(28, 10, 28) + " minecraft:air replace minecraft:water");
		if (scene.equals("clear-underwater")) {
			// Only the air: the stage's beacon stands in the pool and has to be there for the shader round. Deep, so
			// the surface's moving texture is lost in the fog while the setting is off and doesn't count as change.
			command(client, "fill " + at(-20, 1, -20) + " " + at(20, 10, 20) + " minecraft:water replace minecraft:air");
		}
		pool = scene.equals("clear-underwater");
		String where = switch (scene) {
			// Under the water, level along the platform: the water's fog hides it a few blocks out. Level, so most of
			// the frame is far enough to be fogged the same way by vanilla and by Sodium, whose fog is lighter up close.
			case "clear-underwater" -> at(0, 1, 0) + " 90 0";
			// Up at the wall of the beacon's cage, 11 blocks to the north.
			case "beacon-radius-outline" -> at(0, 1, 0) + " 180 -25";
			// Down at the platform, where every spot is dark enough for the overlay.
			case "light-level-overlay" -> at(0, 1, 0) + " 180 60";
			// The waypoint stands 12 blocks to the east.
			case "waypoint-beam" -> at(0, 1, 0) + " -90 0";
			case "fullbright" -> at(0, 1, 0) + " 90 35";
			// Down at the stone block two blocks to the south.
			case "block-outline" -> at(0, 1, 0) + " 0 30";
			// Along the platform into the fog, which starts a few blocks before the render distance ends.
			case "no-fog" -> at(0, 1, 0) + " 90 8";
			// Up, so the burning block itself stays out of the frame.
			case "no-fire-overlay", "low-fire-overlay", "free-camera-player-on-fire" -> at(0, 1, 0) + " 90 -45";
			default -> at(0, 1, 0) + " 90 10";
		};
		command(client, "tp @s " + where);
	}

	/** A chest with a few stacks to sort, next to where the scenes stand. */
	private static final String CHEST = "minecraft:chest{Items:[{Slot:0b,id:\"minecraft:diamond\",count:5},"
		+ "{Slot:4b,id:\"minecraft:cobblestone\",count:32},{Slot:13b,id:\"minecraft:diamond\",count:7}]}";

	private static void openChest(Minecraft client) {
		BlockPos chest = stage.offset(2, 1, 0);
		client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(chest), Direction.UP, chest, false));
	}

	private static void hold(String key, boolean down) {
		KeyMapping.get(key).setDown(down);
	}

	private static void heldItems(Minecraft client, boolean on) {
		EMUtilsClient.config().setTweakLowShield(on);
		EMUtilsClient.config().setTweakSmallTotem(on);
	}

	/**
	 * Hover Transfer in a chest (#284, #285): in one Shift drag, diamonds go from the chest to the inventory, back,
	 * and out again. With JEI and Mouse Tweaks, which also handle clicks and drags in container screens.
	 */
	private static Outcome hoverTransfer(Minecraft client, int stepTicks) {
		if (stepTicks == 1) {
			client.gui.setScreen(null);
			EMUtilsClient.config().setHoverTransferEnabled(true);
			command(client, "clear @s");
			command(client, "setblock " + at(2, 1, 0) + " minecraft:chest{Items:[{Slot:0b,id:\"minecraft:diamond\",count:5}]}");
		} else if (stepTicks == 15) {
			openChest(client);
		} else if (stepTicks == 30 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
			UiSnapshotter.hoverDrag(screen, screen.getMenu().getSlot(0), true);
		} else if (stepTicks == 40) {
			ContainerScreen screen = MinecraftClientCompat.screen(client) instanceof ContainerScreen open ? open : null;
			check(screen != null, "the Hover Transfer chest opens (" + screenName(client) + ")");
			Slot moved = null;
			if (screen != null) {
				for (Slot slot : screen.getMenu().slots) {
					if (slot.container == client.player.getInventory() && slot.getItem().is(Items.DIAMOND)) {
						moved = slot;
					}
				}
			}
			check(moved != null && !screen.getMenu().getSlot(0).hasItem(), "Hover Transfer moves the chest's diamonds to the inventory");
			if (moved != null) {
				UiSnapshotter.hoverDrag(screen, moved, false);
			}
		} else if (stepTicks == 50 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
			check(screen.getMenu().getSlot(0).getItem().is(Items.DIAMOND), "Hover Transfer moves them back to the chest in the same drag");
			UiSnapshotter.hoverDrag(screen, screen.getMenu().getSlot(0), false);
		} else if (stepTicks == 60 && MinecraftClientCompat.screen(client) instanceof ContainerScreen screen) {
			check(!screen.getMenu().getSlot(0).hasItem(), "Hover Transfer moves them out again in the same drag");
			ScreenMouse.release(screen, new MouseButtonEvent(0, 0, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1)));
		} else if (stepTicks >= 65) {
			client.gui.setScreen(null);
			command(client, "setblock " + at(2, 1, 0) + " minecraft:air");
			command(client, "clear @s");
			return Outcome.NEXT;
		}
		return Outcome.WAIT;
	}

	private static String screenName(Minecraft client) {
		Screen screen = MinecraftClientCompat.screen(client);
		return screen == null ? "no screen" : screen.getClass().getSimpleName();
	}

	private static void showWaypoint(Minecraft client, boolean on) {
		if (waypoint != null && waypoint.hidden() == on) {
			EMUtilsClient.waypoint().toggleHidden(waypoint.id());
		}
	}

	/** Reads back the frame on screen; it arrives a frame or two later. */
	private static void grab(Minecraft client, int slot, Scene scene, String state) {
		Path file = folder(client).resolve(name(scene) + "-" + state + ".png");
		Screenshot.takeScreenshot(client.gameRenderer.mainRenderTarget(), image -> {
			try (image) {
				int width = image.getWidth();
				int height = image.getHeight();
				int[] pixels = new int[width * height];
				for (int y = 0; y < height; y++) {
					for (int x = 0; x < width; x++) {
						pixels[y * width + x] = image.getPixel(x, y);
					}
				}
				frameWidth = width;
				frameHeight = height;
				if (FLAMES.contains(scene.id()) && frames[slot] != null) {
					for (int i = 0; i < pixels.length; i++) {
						if (isFlame(frames[slot][i])) {
							pixels[i] = frames[slot][i];
							image.setPixel(i % width, i / width, pixels[i]);
						}
					}
				}
				frames[slot] = pixels;
				image.writeToFile(file);
			} catch (IOException exception) {
				EMUtilsClient.LOGGER.warn("Could not save the compatibility frame {}", file, exception);
			}
		});
	}

	/** The orange and yellow of the fire on screen; nothing else on the stage has it. */
	private static boolean isFlame(int pixel) {
		int red = pixel >> 16 & 0xFF;
		int blue = pixel & 0xFF;
		return red > 120 && red - blue > 90;
	}

	private static int flames(int[] frame) {
		int count = 0;
		for (int pixel : frame) {
			if (isFlame(pixel)) {
				count++;
			}
		}
		return count;
	}

	/** No Fire Overlay and Free Camera leave no flames on screen, Low Fire Overlay leaves 15 to 20%, give or take the flicker. */
	private static void compareFlames(Scene scene) {
		int total = frames[0].length;
		int off = Math.min(flames(frames[0]), flames(frames[2]));
		int on = flames(frames[1]);
		boolean low = scene.id().equals("low-fire-overlay");
		// The player's hand counts a little.
		boolean passed = off > total / 10 && (low ? on > off / 20 && on < off * 3 / 10 : on < off / 10);
		check(passed, name(scene) + (low ? " lowers" : " removes") + " the flames on screen: " + on + " flame pixels instead of " + off);
		results.add(name(scene) + "	" + Math.max(0, off - on) + "	0	" + total + "	" + (passed ? "pass" : "fail"));
	}

	private static void compare(Minecraft client, Scene scene) {
		if (FLAMES.contains(scene.id())) {
			compareFlames(scene);
			return;
		}
		if (scene.id().equals("no-nausea-spin")) {
			// The view turns all the time without the setting, so what counts is that it stands still with it.
			int total = frames[0].length;
			int spinning = changed(frames[0], frames[2], null);
			int still = frames[3] == null ? total : changed(frames[3], frames[1], null);
			boolean passed = spinning > total / 50 && still < spinning / 20;
			check(passed, name(scene) + " stops the view from turning: " + still + " pixels move instead of " + spinning);
			results.add(name(scene) + "	" + Math.max(0, spinning - still) + "	0	" + total + "	" + (passed ? "pass" : "fail"));
			return;
		}
		if (scene.id().equals("food-hud") && FoodHudHelper.APPLE_SKIN) {
			appleSkinNote(client, scene);
			return;
		}
		int[] off = frames[0];
		int[] on = frames[1];
		int[] offAgain = frames[2];
		int total = off.length;
		boolean[] noiseMask = new boolean[total];
		int noise = changed(off, offAgain, noiseMask);
		boolean[] mask = new boolean[total];
		int toOn = changed(off, on, mask);
		int back = changed(offAgain, on, null);
		int signal = Math.min(toOn, back);
		int needed = Math.max((int) (total * MIN_SHARE), noise * NOISE_FACTOR);
		if (scene.id().equals("free-camera-player-in-block")) {
			// From black to the platform: nearly all of it, not just the hotbar.
			needed = total / 2;
		}
		boolean passed = signal >= needed;
		String share = String.format(Locale.ROOT, "%.2f%%", 100.0 * signal / total);
		check(passed, name(scene) + " visibly changes the picture: " + signal + " pixels (" + share + "), "
			+ noise + " change by themselves, " + needed + " needed");
		results.add(name(scene) + "\t" + signal + "\t" + noise + "\t" + total + "\t" + (passed ? "pass" : "fail"));
		writeMask(client, name(scene) + "-changed", on, mask);
		if (noise > 0) {
			writeMask(client, name(scene) + "-changed-by-itself", offAgain, noiseMask);
		}
	}

	/**
	 * With AppleSkin, the Food HUD leaves the food bar to it (#285): turning it on changes nothing, and its card
	 * says AppleSkin draws the food values. Not in the results, as there's nothing to compare with the baseline.
	 */
	private static void appleSkinNote(Minecraft client, Scene scene) {
		int signal = Math.min(changed(frames[0], frames[1], null), changed(frames[2], frames[1], null));
		check(signal == 0, name(scene) + ": with AppleSkin, the Food HUD draws nothing on the food bar (" + signal + " pixels changed)");
		HubFeature foodHud = HubFeatureCatalog.all().stream().filter(feature -> feature.id().equals("food_hud")).findFirst().orElse(null);
		check(foodHud != null && "AppleSkin".equals(foodHud.handledByOtherMod())
				&& foodHud.descriptionKey().equals(EMUtilsTexts.HUB_FEATURE_FOOD_HUD_APPLESKIN_DESC),
			"with AppleSkin, the Food HUD's card says AppleSkin draws the food values");
		EMUtilsConfig config = EMUtilsClient.config();
		config.setFoodHud(true);
		config.setFoodHudTooltips(true);
		config.setFoodHudTooltipAlways(true);
		check(FoodHudHelper.tooltipData(new net.minecraft.world.item.ItemStack(Items.BREAD), client.player) == null,
			"with AppleSkin, the Food HUD adds no food values to tooltips");
		config.setFoodHud(false);
	}

	/** How many pixels differ between two frames; {@code mask}, when given, marks which. */
	private static int changed(int[] a, int[] b, boolean @Nullable [] mask) {
		int count = 0;
		for (int i = 0; i < a.length; i++) {
			int pa = a[i];
			int pb = b[i];
			int delta = Math.max(Math.abs((pa & 0xFF) - (pb & 0xFF)),
				Math.max(Math.abs((pa >> 8 & 0xFF) - (pb >> 8 & 0xFF)), Math.abs((pa >> 16 & 0xFF) - (pb >> 16 & 0xFF))));
			if (delta > PIXEL_DELTA) {
				count++;
				if (mask != null) {
					mask[i] = true;
				}
			}
		}
		return count;
	}

	/** The frame darkened, with the pixels that changed in magenta. */
	private static void writeMask(Minecraft client, String name, int[] frame, boolean[] mask) {
		Path file = folder(client).resolve(name + ".png");
		try (NativeImage image = new NativeImage(frameWidth, frameHeight, false)) {
			for (int y = 0; y < frameHeight; y++) {
				for (int x = 0; x < frameWidth; x++) {
					int i = y * frameWidth + x;
					int pixel = frame[i];
					int dimmed = 0xFF000000 | (pixel >> 2 & 0x3F3F3F);
					image.setPixel(x, y, mask[i] ? 0xFFFF00FF : dimmed);
				}
			}
			image.writeToFile(file);
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not save the compatibility difference {}", file, exception);
		}
	}

	/**
	 * The pause menu, where EMUtils adds its settings button to the row Mod Menu also adds to: no two buttons
	 * may overlap. With Mod Menu, EMUtils is listed and its config button opens the EMUtils settings.
	 */
	private static Outcome menus(Minecraft client, int stepTicks) {
		boolean modMenu = FabricLoader.getInstance().isModLoaded("modmenu");
		if (stepTicks == 1) {
			client.gui.setScreen(new PauseScreen(true));
		} else if (stepTicks == 15) {
			Screen screen = MinecraftClientCompat.screen(client);
			List<AbstractWidget> widgets = new ArrayList<>();
			if (screen != null) {
				for (GuiEventListener child : screen.children()) {
					if (child instanceof AbstractWidget widget && VersionedScreens.isVisible(widget)) {
						widgets.add(widget);
					}
				}
			}
			String overlaps = overlaps(widgets);
			check(screen instanceof PauseScreen && overlaps.isEmpty(), "no buttons overlap on the pause menu" + (overlaps.isEmpty() ? "" : ": " + overlaps));
			if (modMenu) {
				boolean modsButton = widgets.stream().anyMatch(widget -> widget.getMessage().getString().contains("Mods"));
				check(modsButton, "the pause menu keeps Mod Menu's Mods button next to EMUtils' settings button");
			}
			saveScreen(client, "pause-menu");
		} else if (stepTicks == 20 && modMenu) {
			ModMenuChecks.check(client);
		} else if (stepTicks == 40 && modMenu) {
			saveScreen(client, "mod-menu-list");
			client.gui.setScreen(ModMenuChecks.configScreen());
		} else if (stepTicks == 70 && modMenu) {
			check(MinecraftClientCompat.screen(client) instanceof SettingsScreen, "Mod Menu's config button for EMUtils opens the EMUtils settings");
			saveScreen(client, "mod-menu-config");
		} else if (stepTicks >= 80) {
			client.gui.setScreen(null);
			return Outcome.NEXT;
		}
		return Outcome.WAIT;
	}

	private static String overlaps(List<AbstractWidget> widgets) {
		List<String> found = new ArrayList<>();
		for (int i = 0; i < widgets.size(); i++) {
			for (int j = i + 1; j < widgets.size(); j++) {
				AbstractWidget a = widgets.get(i);
				AbstractWidget b = widgets.get(j);
				if (a.getX() < b.getRight() && b.getX() < a.getRight() && a.getY() < b.getBottom() && b.getY() < a.getBottom()) {
					found.add("'" + a.getMessage().getString() + "' and '" + b.getMessage().getString() + "'");
				}
			}
		}
		return String.join(", ", found);
	}

	private static void saveScreen(Minecraft client, String name) {
		Path file = folder(client).resolve(name + ".png");
		Screenshot.takeScreenshot(client.gameRenderer.mainRenderTarget(), image -> {
			try (image) {
				image.writeToFile(file);
			} catch (IOException exception) {
				EMUtilsClient.LOGGER.warn("Could not save the compatibility screen {}", file, exception);
			}
		});
	}

	/** With Iris, turns the test shader pack on for the second round of scenes. */
	private static Outcome turnShadersOn(Minecraft client, int stepTicks) {
		if (!IrisCompat.isIrisLoaded()) {
			return Outcome.NEXT;
		}
		if (stepTicks == 1) {
			shaders = setShaders(true) && IrisCompat.isActiveShaderPack(SHADER_PACK);
			check(shaders, "Iris turns the test shader pack on (" + IrisCompat.currentShaderPack().orElse("none") + ")");
		}
		// Shader packs build their buffers over the first frames.
		return stepTicks >= 60 ? Outcome.NEXT : Outcome.WAIT;
	}

	/** Turns the test shader pack on or off when Iris is installed; true when Iris did it. */
	private static boolean setShaders(boolean on) {
		if (!IrisCompat.isIrisLoaded() || !on && !IrisCompat.areShadersEnabled()) {
			return !on;
		}
		if (!(on ? IrisCompat.prepareShaderPack(SHADER_PACK) : IrisCompat.prepareDisableShaders())) {
			return false;
		}
		try {
			IrisCompat.reloadShaders();
			return true;
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Iris could not turn the test shader pack {}", on ? "on" : "off", exception);
			return false;
		}
	}

	/** Puts things back as they were and writes the numbers for the script. */
	private static void wrapUp(Minecraft client) {
		setShaders(false);
		for (Scene scene : SCENES) {
			scene.toggle().accept(client, false);
		}
		EMUtilsClient.config().resetBeaconRadiusDefaults();
		EMUtilsClient.config().resetBlockOutlineDefaults();
		EMUtilsClient.config().setSortButtonsEnabled(true);
		client.gui.setScreen(null);
		place(client, "");
		command(client, "clear @s");
		command(client, "setblock " + at(2, 1, 0) + " minecraft:air");
		if (waypoint != null) {
			EMUtilsClient.waypoint().clear(client, waypoint.id());
		}
		if (chatBefore != null) {
			client.options.chatVisibility().set(chatBefore);
		}
		if (cloudsBefore != null) {
			client.options.cloudStatus().set(cloudsBefore);
		}
		client.options.bobView().set(bobbingBefore);
		client.options.fovEffectScale().set(fovEffectsBefore);
		client.options.screenEffectScale().set(screenEffectsBefore);
		client.options.setCameraType(CameraType.FIRST_PERSON);
		client.options.renderDistance().set(renderDistanceBefore);
		Path file = client.gameDirectory.toPath().resolve("compat-results.tsv");
		try {
			Files.write(file, results);
		} catch (IOException exception) {
			check(false, "the compatibility results could be written to " + file + ": " + exception);
		}
		EMUtilsClient.LOGGER.info("EMUtils compatibility scenes done ({}): {} results in {}", System.getProperty("emutils.compat", "no compat mods"), results.size(), file);
	}

	private static String name(Scene scene) {
		return scene.id() + (shaders ? "-shaders" : "");
	}

	private static Path folder(Minecraft client) {
		Path folder = client.gameDirectory.toPath().resolve("screenshots").resolve("compat");
		try {
			Files.createDirectories(folder);
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not make {}", folder, exception);
		}
		return folder;
	}

	private static void clearOldFrames(Minecraft client) {
		Path folder = folder(client);
		try (Stream<Path> files = Files.list(folder)) {
			for (Path file : files.toList()) {
				Files.deleteIfExists(file);
			}
		} catch (IOException exception) {
			EMUtilsClient.LOGGER.warn("Could not clear {}", folder, exception);
		}
	}

	private static String at(int dx, int dy, int dz) {
		return (stage.getX() + dx) + " " + (stage.getY() + dy) + " " + (stage.getZ() + dz);
	}

	private static void command(Minecraft client, String command) {
		if (client.getConnection() != null) {
			client.getConnection().sendCommand(command);
		}
	}

	private static void check(boolean passed, String what) {
		if (passed) {
			EMUtilsClient.LOGGER.info("EMUtils UI snapshot check passed: {}", what);
		} else {
			EMUtilsClient.LOGGER.error("EMUtils UI snapshot check FAILED: {}", what);
		}
	}

	/** Mod Menu's classes, in their own class so they only load when Mod Menu is installed. */
	private static final class ModMenuChecks {
		private ModMenuChecks() {
		}

		static void check(Minecraft client) {
			CompatScenes.check(com.terraformersmc.modmenu.ModMenu.MODS.containsKey(EMUtilsClient.MOD_ID), "Mod Menu lists EMUtils");
			CompatScenes.check(com.terraformersmc.modmenu.ModMenu.hasConfigScreen(EMUtilsClient.MOD_ID), "Mod Menu knows EMUtils has a config screen");
			com.terraformersmc.modmenu.gui.ModsScreen mods = new com.terraformersmc.modmenu.gui.ModsScreen(null);
			client.gui.setScreen(mods);
			CompatScenes.check(!mods.modScreenErrors.containsKey(EMUtilsClient.MOD_ID), "Mod Menu had no error opening the EMUtils config screen");
		}

		static Screen configScreen() {
			return com.terraformersmc.modmenu.ModMenu.getConfigScreen(EMUtilsClient.MOD_ID, null);
		}
	}
}
