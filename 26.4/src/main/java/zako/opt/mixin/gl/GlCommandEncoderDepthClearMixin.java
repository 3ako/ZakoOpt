package zako.opt.mixin.gl;

import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.feature.Features;
import zako.opt.gl.GlTextureId;
import zako.opt.gl.SharedDepthFbos;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public class GlCommandEncoderDepthClearMixin {
	@Shadow
	@Final
	private GlStateManager stateManager;

	@Inject(method = "clearDepthTexture", at = @At("HEAD"), cancellable = true)
	private void zakoopt$clearInPlace(GpuTexture depth, double value, CallbackInfo ci) {
		if (Features.FBO_SHARE.on && depth instanceof GlTextureId gl && !depth.isClosed() && SharedDepthFbos.clear(gl.zakoopt$glId(), value, stateManager)) {
			ci.cancel();
		}
	}
}
