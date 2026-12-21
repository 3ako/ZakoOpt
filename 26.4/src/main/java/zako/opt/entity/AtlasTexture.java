package zako.opt.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Vector4f;

import java.nio.file.Path;

public class AtlasTexture implements TextureHandle, TextureProvider.IntermediaryResources {
	private final GpuTexture texture;
	private final GpuTextureView textureView;
	private final GpuSampler sampler;

	public AtlasTexture(String label, int size) {
		GpuDevice device = RenderSystem.getDevice();
		texture = device.createTexture(() -> label, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT, GpuFormat.RGBA8_UNORM, size, size, 1, 1);
		textureView = device.createTextureView(texture);
		sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
		device.createCommandEncoder().clearColorTexture(texture, new Vector4f(0, 0, 0, 0));
	}

	public GpuTexture texture() {
		return texture;
	}

	@Override
	public GpuTextureView textureView() {
		return textureView;
	}

	@Override
	public GpuSampler sampler() {
		return sampler;
	}

	public TextureProvider<AtlasTexture, AtlasTexture> provider() {
		return new TextureProvider<>() {
			@Override
			public AtlasTexture prepareState(ResourceManager resourceManager, Identifier id) {
				return AtlasTexture.this;
			}

			@Override
			public AtlasTexture missingState() {
				return AtlasTexture.this;
			}

			@Override
			public AtlasTexture createTexture(AtlasTexture state, Identifier id) {
				return state;
			}

			@Override
			public void dumpContents(Identifier id, Path path, AtlasTexture handle) {
			}

			@Override
			public void releaseTexture(AtlasTexture handle) {
			}
		};
	}

	@Override
	public void close() {
	}
}
