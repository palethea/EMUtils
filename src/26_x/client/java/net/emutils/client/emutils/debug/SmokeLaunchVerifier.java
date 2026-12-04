package net.emutils.client.emutils.debug;

import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.compat.MinecraftClientCompat;
import net.emutils.client.mixin.CreateWorldScreenInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;


public final class SmokeLaunchVerifier {
	private static final String ENABLED_PROPERTY = "emutils.smokeLaunch";
	private static final String LAUNCH_TEST_WORLD_PROPERTY = "emutils.launchTestWorld";
	private static final String TEST_WORLD_NAME = "EMUtils Debug World";
	/**
	 * A world kept between launches, by its folder name, such as the big pre-generated one the map's speed is
	 * measured in (#239): opened when it's there, else made once with a fixed seed. Without it each launch
	 * makes a new small world.
	 */
	private static final String KEPT_WORLD_PROPERTY = "emutils.testWorld";
	private static final String KEPT_WORLD_SEED = "emutils";
	private static final int MIN_WORLD_TICKS = 80;
	private static final int MAX_TICKS = 2400;

	private static boolean enabled;
	private static boolean launchTestWorld;
	private static boolean registered;
	private static int ticks;
	private static int worldTicks;
	private static boolean requestedWorldCreation;
	private static boolean clickedCreateWorld;

	private SmokeLaunchVerifier() {
	}

	/** Stops going back into the test world, so UI snapshots can check screens outside a world. */
	public static void stopEnteringTestWorld() {
		launchTestWorld = false;
	}

	/**
	 * Goes into a test world again after {@link #stopEnteringTestWorld()}: the kept world when there is one,
	 * else a new one, as at launch. UI snapshots use it after their outside-a-world steps (#252).
	 */
	public static void enterTestWorldAgain() {
		launchTestWorld = true;
		registered = true;
		enabled = false;
		ticks = 0;
		worldTicks = 0;
		requestedWorldCreation = false;
		clickedCreateWorld = false;
	}

	/** The kept world launches open, or null when they make a new one each time. */
	public static String keptWorld() {
		String name = System.getProperty(KEPT_WORLD_PROPERTY);
		return name == null || name.isBlank() ? null : name.trim();
	}

	public static void registerIfEnabled() {
		enabled = Boolean.getBoolean(ENABLED_PROPERTY);
		launchTestWorld = Boolean.getBoolean(LAUNCH_TEST_WORLD_PROPERTY);
		registered = enabled || launchTestWorld;
		ticks = 0;
		worldTicks = 0;
		requestedWorldCreation = false;
		clickedCreateWorld = false;
		if (enabled) {
			EMUtilsClient.LOGGER.info("EMUtils smoke launch verifier enabled.");
		}
		if (launchTestWorld) {
			EMUtilsClient.LOGGER.info("EMUtils debug launch will enter a singleplayer test world.");
		}
	}

	public static void tick(Minecraft client) {
		if (!registered) {
			return;
		}

		ticks++;
		if (launchTestWorld && client.level == null) {
			launchOrContinueTestWorld(client);
		}

		if (client.level != null && client.player != null) {
			worldTicks++;
			if (worldTicks == 1) {
				EMUtilsClient.LOGGER.info("EMUtils debug launch reached a singleplayer world.");
			}
			if (enabled && worldTicks >= MIN_WORLD_TICKS) {
				if (CarryOverCheck.enabled()) {
					CarryOverCheck.run(client);
				}
				if (Boolean.getBoolean("emutils.mixinAudit")) {
					auditMixins();
				}
				EMUtilsClient.LOGGER.info("EMUtils smoke launch verifier reached singleplayer world; stopping Minecraft.");
				client.stop();
				registered = false;
			} else if (!enabled) {
				registered = false;
			}
			return;
		}

		if (ticks > MAX_TICKS) {
			registered = false;
			throw new IllegalStateException("EMUtils debug launch timed out before reaching a singleplayer world");
		}
	}

	private static void launchOrContinueTestWorld(Minecraft client) {
		String kept = keptWorld();
		if (!requestedWorldCreation && client.isGameLoadFinished() && kept != null
			&& java.nio.file.Files.isRegularFile(client.gameDirectory.toPath().resolve("saves").resolve(kept).resolve("level.dat"))) {
			requestedWorldCreation = true;
			clickedCreateWorld = true;
			EMUtilsClient.LOGGER.info("EMUtils debug launch is opening the kept test world {}.", kept);
			client.createWorldOpenFlows().openWorld(kept, () -> {
			});
			return;
		}
		if (!requestedWorldCreation && client.isGameLoadFinished()) {
			requestedWorldCreation = true;
			EMUtilsClient.LOGGER.info("EMUtils debug launch is preparing a singleplayer test world.");
			CreateWorldScreen.openFresh(client, () -> {
			});
			return;
		}

		if (!requestedWorldCreation) {
			return;
		}

		if (!clickedCreateWorld) {
			Screen screen = currentScreen(client);
			if (screen instanceof CreateWorldScreen createWorldScreen) {
				clickedCreateWorld = true;
				createWorldScreen.getUiState().setName(kept != null ? kept : TEST_WORLD_NAME);
				// Compatibility runs (#246) are compared with the baseline's, so they all get the same world.
				if (kept != null || System.getProperty("emutils.compat") != null) {
					createWorldScreen.getUiState().setSeed(KEPT_WORLD_SEED);
				}
				// UI snapshots set up their checks with commands, such as building a beacon.
				createWorldScreen.getUiState().setAllowCommands(true);
				invokeCreateWorld(createWorldScreen);
			}
		}
	}

	private static Screen currentScreen(Minecraft client) {
		return MinecraftClientCompat.screen(client);
	}

	private static void invokeCreateWorld(CreateWorldScreen createWorldScreen) {
		((CreateWorldScreenInvoker) createWorldScreen).emutils$onCreate();
	}

	/**
	 * Loads every class a mixin targets, so each mixin is applied and checked, not only those whose classes the
	 * launch happened to load (#279). Run in the real-game launch of obfuscated versions, where a target that
	 * didn't remap only fails once its class loads, such as a screen that's never opened in the test.
	 */
	private static void auditMixins() {
		try {
			org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
			EMUtilsClient.LOGGER.info("EMUtils mixin audit passed.");
		} catch (Throwable throwable) {
			EMUtilsClient.LOGGER.error("EMUtils mixin audit FAILED.", throwable);
		}
	}
}
