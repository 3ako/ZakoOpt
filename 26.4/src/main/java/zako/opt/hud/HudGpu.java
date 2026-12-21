package zako.opt.hud;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import lombok.experimental.UtilityClass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;

import java.util.Optional;
import java.util.OptionalDouble;

// the GPU side of the HUD cache, which changes with nearly every version
@UtilityClass
public class HudGpu {
	// the HUD texture holds premultiplied colour: GUI blending onto transparent black leaves colour * alpha; write mask 7 = RGB only
	private final RenderPipeline COMPOSITE = RenderPipeline.builder()
			.withBindGroupLayout(BindGroupLayouts.GLOBALS)
			.withLocation(Identifier.fromNamespaceAndPath("zakoopt", "pipeline/hud_composite"))
			.withVertexShader("core/screentriangle")
			.withFragmentShader("core/blit_screen")
			.withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
			.withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA), ColorTargetState.WRITE_COLOR))
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.build();
	private final Vector4f CLEAR = new Vector4f(0, 0, 0, 0);

	public boolean noScreen(Minecraft mc) {
		return mc.gui.screen() == null && mc.gui.overlay() == null;
	}

	public RenderTarget mainTarget(Minecraft mc) {
		return mc.gameRenderer.mainRenderTarget();
	}

	public TextureTarget createTarget(int w, int h) {
		return new TextureTarget("zakoopt hud", w, h, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
	}

	// depth is cleared to 0: 26.x renders with reversed depth
	public void clear(TextureTarget target) {
		RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), CLEAR, target.getDepthTexture(), 0.0);
	}

	// the whole HUD texture blended over the main target
	public void composite(TextureTarget hud, RenderTarget main) {
		var encoder = RenderSystem.getDevice().createCommandEncoder();
		try (RenderPass pass = main.hasDepth()
				? encoder.createRenderPass(() -> "zakoopt hud composite", RenderPassLayouts.COLOR_DEPTH, main.getColorTextureView(), Optional.empty(), main.getDepthTextureView(), OptionalDouble.empty())
				: encoder.createRenderPass(() -> "zakoopt hud composite", RenderPassLayouts.COLOR_ONLY, main.getColorTextureView(), Optional.empty())) {
			pass.setPipeline(RenderSystem.getCompiledPipeline(COMPOSITE, pass.activeSubpass()));
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("InSampler", hud.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			pass.draw(3, 1, 0, 0);
		}
	}
}
