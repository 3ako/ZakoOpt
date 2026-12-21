package zako.opt.mixin.gl;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.feature.Features;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public class GlCommandEncoderClearMixin {
	// the next render pass binds its own target anyway; GlStateManager's cache then skips the redundant bind
	@WrapOperation(method = "clearColorAndDepthTextures", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_glBindFramebuffer(II)V"))
	private void zakoopt$keepBound(GlStateManager stateManager, int target, int framebuffer, Operation<Void> original) {
		if (framebuffer != 0 || !Features.LAZY_CLEAR.on) {
			original.call(stateManager, target, framebuffer);
		}
	}
}
