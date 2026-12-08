package zako.opt.mixin.text;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GlyphRenderState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.feature.Features;

@Mixin(GlyphRenderState.class)
public class GlyphRenderStateMixin {
	@Unique
	private static final Matrix4f ZAKOOPT$POSE = new Matrix4f();
	@Unique
	private static TextureSetup zakoopt$lastSetup;

	@WrapOperation(method = "buildVertices(Lcom/mojang/blaze3d/vertex/VertexConsumer;)V", at = @At(value = "NEW", target = "()Lorg/joml/Matrix4f;"))
	private Matrix4f zakoopt$sharedPose(Operation<Matrix4f> original) {
		return zakoopt$saving() ? ZAKOOPT$POSE.identity() : original.call();
	}

	@WrapOperation(method = "textureSetup()Lnet/minecraft/client/gui/render/TextureSetup;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/TextureSetup;singleTextureWithLightmap(Lcom/mojang/blaze3d/textures/GpuTextureView;Lcom/mojang/blaze3d/textures/GpuSampler;)Lnet/minecraft/client/gui/render/TextureSetup;"))
	private TextureSetup zakoopt$lastSetup(GpuTextureView texture, GpuSampler sampler, Operation<TextureSetup> original) {
		if (!zakoopt$saving()) {
			return original.call(texture, sampler);
		}
		TextureSetup last = zakoopt$lastSetup;
		if (last == null || last.texure0() != texture || last.sampler0() != sampler
				|| last.texure2() != Minecraft.getInstance().gameRenderer.lightTexture().getTextureView()) {
			zakoopt$lastSetup = last = original.call(texture, sampler);
		}
		return last;
	}

	@Unique
	private static boolean zakoopt$saving() {
		return Features.FEWER_ALLOCATIONS.on && RenderSystem.isOnRenderThread();
	}
}
