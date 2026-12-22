package net.emutils.client.versioned;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.function.Supplier;

/** Textures EMUtils draws at runtime. */
public final class VersionedTextures {
	private VersionedTextures() {
	}

	/** A dynamic texture with the default sampler. */
	public static VersionedTexture texture(Supplier<String> label, NativeImage image) {
		return new VersionedTexture(label, image, null);
	}

	/**
	 * A dynamic texture sampled with linear filtering and clamped edges, for UI shapes that are baked at
	 * the physical pixel density and then drawn at GUI coordinates. The default sampler uses nearest
	 * filtering when minifying, which turns their anti-aliased edges jagged.
	 */
	public static VersionedTexture smoothTexture(Supplier<String> label, NativeImage image) {
		return new VersionedTexture(label, image, FilterMode.LINEAR);
	}

	/**
	 * A dynamic texture for map tiles: linear filtering while shrinking, so a tile drawn smaller than its
	 * pixels doesn't shimmer as the map moves, and nearest while enlarging, so block textures stay crisp.
	 */
	public static VersionedTexture mapTexture(Supplier<String> label, NativeImage image) {
		return new VersionedTexture(label, image, FilterMode.NEAREST);
	}
}
