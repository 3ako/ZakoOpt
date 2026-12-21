package zako.opt.gl;

import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.experimental.UtilityClass;
import org.lwjgl.opengl.ARBDirectStateAccess;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;

@UtilityClass
public class DepthFbos {
	private record Owner(GpuTexture color, int fbo) {
	}

	private final Int2ObjectOpenHashMap<Owner> OWNERS = new Int2ObjectOpenHashMap<>();
	private final float[] VALUE = new float[1];
	private Boolean dsa;

	public void remember(GpuTexture color, int depthId, int fbo) {
		OWNERS.put(depthId, new Owner(color, fbo));
	}

	public boolean clear(int depthId, double depth, GlStateManager stateManager) {
		if (dsa == null) {
			dsa = GL.getCapabilities().OpenGL45 || GL.getCapabilities().GL_ARB_direct_state_access;
		}
		Owner owner = OWNERS.get(depthId);
		if (!dsa || owner == null || owner.color.isClosed()) {
			return false;
		}
		stateManager._depthMask(true);
		stateManager._disableScissorTest();
		VALUE[0] = (float) depth;
		ARBDirectStateAccess.glClearNamedFramebufferfv(owner.fbo, GL11C.GL_DEPTH, 0, VALUE);
		return true;
	}
}
