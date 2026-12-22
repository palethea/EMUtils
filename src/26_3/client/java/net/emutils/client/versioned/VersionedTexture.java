package net.emutils.client.versioned;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** A texture whose pixels EMUtils draws and uploads itself. */
public final class VersionedTexture extends DynamicTexture {
	/** @param magnify the filter while enlarging, with linear filtering while shrinking; null for the default sampler */
	VersionedTexture(Supplier<String> label, NativeImage image, @Nullable FilterMode magnify) {
		super(label, image);
		if (magnify != null) {
			sampler = RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, magnify, false);
		}
	}

	/** Makes the texture available as {@code id}; releasing the id closes it. */
	public void register(Identifier id) {
		Minecraft.getInstance().getTextureManager().register(id, this);
	}
}
