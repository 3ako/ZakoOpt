package zako.opt.mixin.gl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import zako.opt.gl.GlTextureId;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlTexture")
public abstract class GlTextureIdMixin implements GlTextureId {
	@Shadow
	public abstract int glId();

	@Override
	public int zakoopt$glId() {
		return glId();
	}
}
