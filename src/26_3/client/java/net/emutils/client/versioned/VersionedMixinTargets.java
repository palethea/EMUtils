package net.emutils.client.versioned;

/**
 * Names that shared mixins target and that differ between versions, as compile-time constants so annotations
 * can use them. Every supported version provides this class with the same fields.
 */
public final class VersionedMixinTargets {
	/** The Camera method that turns the camera to its entity's rotation (Freelook). */
	public static final String CAMERA_ALIGN = "alignWithEntity";
	/** The Screenshot lambda that saves the image and reports it in chat. */
	public static final String SCREENSHOT_SAVE_LAMBDA = "lambda$grab$3";
	/** The field renderItemInHand checks to skip the hand while the HUD is hidden. */
	public static final String HAND_HIDDEN_FIELD = "Lnet/minecraft/client/renderer/state/gui/GuiRenderState;isHudHidden:Z";
	/** The class that picks the entities to draw each frame. */
	public static final String ENTITY_EXTRACTOR = "net.minecraft.client.renderer.extract.LevelExtractor";
	/**
	 * The tooltip call in AbstractContainerScreen.extractTooltip, with its descriptor so it remaps on obfuscated
	 * versions; 26.3 adds a trailing boolean.
	 */
	public static final String CONTAINER_TOOLTIP_CALL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;Z)V";

	private VersionedMixinTargets() {
	}
}
