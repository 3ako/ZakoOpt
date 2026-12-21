package zako.opt.gl;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.backend.opengl.GlTextureView;
import lombok.experimental.UtilityClass;

@UtilityClass
public class GlTargets {
	public final boolean SAMPLERS = true;

	public int depth(RenderTarget target) {
		return target.getDepthTextureView() instanceof GlTextureView t ? t.glId() : -1;
	}
}
