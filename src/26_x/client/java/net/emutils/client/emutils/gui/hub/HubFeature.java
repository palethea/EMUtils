package net.emutils.client.emutils.gui.hub;

import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.emutils.client.emutils.compat.IrisCompat;
import net.emutils.client.emutils.util.EMUtilsTexts;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class HubFeature {
	public enum Group {
		RENDER(EMUtilsTexts.HUB_GROUP_RENDER, HubIcons.SUN),
		HUD(EMUtilsTexts.HUB_GROUP_HUD, HubIcons.MONITOR),
		UTILITY(EMUtilsTexts.HUB_GROUP_UTILITY, HubIcons.WRENCH),
		MANAGEMENT(EMUtilsTexts.HUB_GROUP_MANAGEMENT, HubIcons.FOLDER_COG),
		QOL(EMUtilsTexts.HUB_GROUP_QOL, HubIcons.SPARKLES);

		private final String labelKey;
		private final Identifier icon;

		Group(String labelKey, Identifier icon) {
			this.labelKey = labelKey;
			this.icon = icon;
		}

		public String labelKey() {
			return labelKey;
		}

		public Identifier icon() {
			return icon;
		}
	}

	public enum Icon {
		CHAT(HubIcons.MESSAGE_SQUARE),
		PIN(HubIcons.MAP_PIN),
		MAP(HubIcons.MAP),
		RECONNECT(HubIcons.REFRESH_CW),
		IMAGE(HubIcons.IMAGE),
		TOOL(HubIcons.FOLDER_COG),
		HUD(HubIcons.MONITOR),
		CROSSHAIR(HubIcons.CROSSHAIR),
		MOUSE_CLICK(HubIcons.MOUSE_POINTER_CLICK),
		APPLE(HubIcons.APPLE),
		ZOOM(HubIcons.ZOOM_IN),
		CAPE(HubIcons.SHIRT),
		BAG(HubIcons.BACKPACK),
		MUSIC(HubIcons.MUSIC),
		SUN(HubIcons.SUN),
		CLOUD_SUN(HubIcons.CLOUD_SUN),
		CLOUD_OFF(HubIcons.CLOUD_OFF),
		DROPLETS(HubIcons.DROPLETS),
		FLAME(HubIcons.FLAME),
		SHIELD(HubIcons.SHIELD),
		EYE(HubIcons.EYE),
		TAG(HubIcons.TAG),
		BOX(HubIcons.BOX),
		SQUARE(HubIcons.SQUARE),
		PACKAGE(HubIcons.PACKAGE),
		PACKAGE_OPEN(HubIcons.PACKAGE_OPEN),
		SPARKLES(HubIcons.SPARKLES),
		SCRIPT(HubIcons.PACKAGE_OPEN),
		USERS(HubIcons.USERS),
		PALETTE(HubIcons.PALETTE),
		KEYBOARD(HubIcons.KEYBOARD),
		TROPHY(HubIcons.TROPHY),
		RADAR(HubIcons.RADAR),
		GLOBE(HubIcons.GLOBE),
		PICKAXE(HubIcons.PICKAXE),
		ZAP(HubIcons.ZAP),
		SCALE(HubIcons.SCALE);

		private final Identifier texture;

		Icon(Identifier texture) {
			this.texture = texture;
		}

		public Identifier texture() {
			return texture;
		}
	}

	public record Toggle(BooleanSupplier getter, Consumer<Boolean> setter) {
	}

	private final String id;
	private final @Nullable HubCategory category;
	private final Group group;
	private final String titleKey;
	private final String descriptionKey;
	private final Icon icon;
	private final @Nullable Toggle toggle;
	private final @Nullable List<HubSettingRow> rows;
	private final @Nullable Runnable primaryAction;
	private final boolean primaryActionEnabled;
	private final @Nullable Runnable resetAction;
	private List<String> keyNames = List.of();
	private @Nullable String missingMod;
	private @Nullable String shaderDescriptionKey;
	private @Nullable String otherModName;
	private @Nullable String otherModDescriptionKey;
	private boolean otherModInstalled;
	private boolean unfair;
	private boolean mapArea;

	public HubFeature(
		String id,
		@Nullable HubCategory category,
		Group group,
		String titleKey,
		String descriptionKey,
		Icon icon,
		@Nullable Toggle toggle,
		@Nullable List<HubSettingRow> rows,
		@Nullable Runnable primaryAction,
		boolean primaryActionEnabled,
		@Nullable Runnable resetAction
	) {
		this.id = id;
		this.category = category;
		this.group = group;
		this.titleKey = titleKey;
		this.descriptionKey = descriptionKey;
		this.icon = icon;
		this.toggle = toggle;
		this.rows = rows;
		this.primaryAction = primaryAction;
		this.primaryActionEnabled = primaryActionEnabled;
		this.resetAction = resetAction;
	}

	public String id() {
		return id;
	}

	public @Nullable HubCategory category() {
		return category;
	}

	public Group group() {
		return group;
	}

	public String titleKey() {
		return titleKey;
	}

	/**
	 * The description; the other mod's one when another mod does this feature's job (see {@code handledBy}), or the
	 * shader pack one while a shader pack is on, when the feature has one.
	 */
	public String descriptionKey() {
		if (handledByOtherMod() != null) {
			return otherModDescriptionKey;
		}
		return underShaderPack() ? shaderDescriptionKey : descriptionKey;
	}

	/** The name of the installed mod that does this feature's job instead, so it steps aside (#285), or null. */
	public @Nullable String handledByOtherMod() {
		return otherModInstalled ? otherModName : null;
	}

	/** Another mod, when installed, does this feature's job, and the feature steps aside; its card says so. */
	public HubFeature handledBy(String modId, String modName, String descriptionKey) {
		otherModName = modName;
		otherModDescriptionKey = descriptionKey;
		otherModInstalled = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId);
		return this;
	}

	/**
	 * A shader pack is on and changes what the feature can do, which its card says, with {@code
	 * shaderDescription(String)} in place of the usual description (#264).
	 */
	public boolean underShaderPack() {
		return shaderDescriptionKey != null && IrisCompat.isShaderPackInUse();
	}

	public HubFeature shaderDescription(String descriptionKey) {
		shaderDescriptionKey = descriptionKey;
		return this;
	}

	public Icon icon() {
		return icon;
	}

	public @Nullable Toggle toggle() {
		return toggle;
	}

	public @Nullable List<HubSettingRow> rows() {
		return rows;
	}

	public @Nullable Runnable primaryAction() {
		return primaryAction;
	}

	public boolean primaryActionEnabled() {
		return primaryActionEnabled;
	}

	public @Nullable Runnable resetAction() {
		return resetAction;
	}

	/** Names of the feature's key mappings, such as {@code key.emutils.zoom}, listed in its settings sheet. */
	public List<String> keyNames() {
		return keyNames;
	}

	public HubFeature keys(String... names) {
		keyNames = List.of(names);
		return this;
	}

	/** The display name of a mod the feature needs that isn't installed, or null. */
	public @Nullable String missingMod() {
		return missingMod;
	}

	/** The feature is one of the Unfair Features (#213), off while they're turned off. */
	public boolean unfair() {
		return unfair;
	}

	public HubFeature markUnfair() {
		unfair = true;
		return this;
	}

	/**
	 * The feature is an area of the Map settings (#243), so it has no card of its own: the Map card opens them
	 * all. It stays a feature, for search, /emutils and resetting.
	 */
	public boolean mapArea() {
		return mapArea;
	}

	public HubFeature inMapSettings() {
		mapArea = true;
		return this;
	}

	public HubFeature requiresMod(String modName, boolean loaded) {
		missingMod = loaded ? null : modName;
		return this;
	}

	public Component title() {
		return Component.translatable(titleKey);
	}

	public boolean matches(String query) {
		return HubFeatureCatalog.normalize(Component.translatable(titleKey).getString()).contains(query)
			|| HubFeatureCatalog.normalize(Component.translatable(descriptionKey).getString()).contains(query);
	}

	public static String normalize(String value) {
		return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
	}
}
