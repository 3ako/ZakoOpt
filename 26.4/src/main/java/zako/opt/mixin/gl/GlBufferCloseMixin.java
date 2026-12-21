package zako.opt.mixin.gl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.gl.TexBufferCache;

// only Direct deletes its GL handle; transient buffers are slices of a shared one
@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlBuffer$Direct")
public class GlBufferCloseMixin {
	@Inject(method = "close", at = @At("HEAD"))
	private void zakoopt$forget(CallbackInfo ci) {
		TexBufferCache.forget();
	}
}
