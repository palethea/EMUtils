package net.emutils.client.versioned;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.nio.file.Path;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;

/** A texture whose pixels EMUtils draws and uploads itself. 26.4 has no dynamic textures, so this keeps its own image. */
public final class VersionedTexture implements TextureHandle, AutoCloseable {
	private final TextureResources resources;
	private @Nullable NativeImage pixels;
	/** The id was released, or its texture is being recreated by a resource reload, which releases it first. */
	private boolean released;

	/** @param magnify the filter while enlarging, with linear filtering while shrinking; null for the default sampler */
	VersionedTexture(Supplier<String> label, NativeImage image, @Nullable FilterMode magnify) {
		pixels = image;
		resources = magnify == null
			? TextureResources.from2dImage(label, image)
			: TextureResources.from2dImage(label, image, RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, magnify, false));
	}

	public @Nullable NativeImage getPixels() {
		return pixels;
	}

	/** Sends the image's pixels to the texture. */
	public void upload() {
		if (pixels != null) {
			pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), resources.texture());
		}
	}

	/** Makes the texture available as {@code id}; releasing the id closes it. */
	public void register(Identifier id) {
		Minecraft.getInstance().getTextureManager().registerProvider(id, new Provider(this));
		released = false;
	}

	@Override
	public GpuTextureView textureView() {
		return resources.textureView();
	}

	@Override
	public GpuSampler sampler() {
		return resources.sampler();
	}

	@Override
	public void close() {
		if (pixels != null) {
			pixels.close();
			pixels = null;
			resources.close();
		}
	}

	private record Provider(VersionedTexture texture) implements TextureProvider<Loaded, VersionedTexture> {
		@Override
		public Loaded prepareState(ResourceManager resources, Identifier id) {
			return new Loaded();
		}

		@Override
		public Loaded missingState() {
			return new Loaded();
		}

		@Override
		public VersionedTexture createTexture(Loaded state, Identifier id) {
			texture.released = false;
			return texture;
		}

		/**
		 * Called when the id is released, and also by a resource reload right before it asks for the texture again.
		 * So it's closed a moment later, unless it was asked for by then.
		 */
		@Override
		public void releaseTexture(VersionedTexture old) {
			old.released = true;
			Minecraft.getInstance().schedule(() -> {
				if (old.released) {
					old.close();
				}
			});
		}

		@Override
		public void dumpContents(Identifier id, Path directory, VersionedTexture dumped) {
			dumped.resources.dumpContents(id, directory);
		}
	}

	private record Loaded() implements TextureProvider.IntermediaryResources {
		@Override
		public void close() {
		}
	}
}
