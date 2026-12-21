package zako.opt.mixin.gl;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import org.lwjgl.opengl.GL33C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.feature.Features;

@Mixin(GlStateManager.class)
public class GlStateManagerMixin {
	@Shadow
	private int readFbo;
	@Shadow
	private int writeFbo;

	// vanilla rebinds GL_FRAMEBUFFER as two calls (read, then draw); one call sets both
	@Inject(method = "_glBindFramebuffer", at = @At("HEAD"), cancellable = true)
	private void zakoopt$singleBind(int target, int fbo, CallbackInfo ci) {
		if (target == GL33C.GL_FRAMEBUFFER && readFbo != fbo && writeFbo != fbo && Features.MICRO_OPTS.on) {
			GL33C.glBindFramebuffer(GL33C.GL_FRAMEBUFFER, fbo);
			readFbo = fbo;
			writeFbo = fbo;
			ci.cancel();
		}
	}
}
