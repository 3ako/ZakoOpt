package zako.opt.block;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import lombok.experimental.UtilityClass;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import zako.opt.Guard;
import zako.opt.feature.Features;
import zako.opt.gl.RawVertices;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// blocks drawn as a single model (block displays, minecart contents): tesselate each BlockState once at the origin, then per
// frame only move positions and normals and set light and overlay
@UtilityClass
public class BlockSubmitCache {
	// the probe light is one no vertex keeps by itself, the checked one is zero so any light emission of a quad shows
	private final int PROBE_LIGHT = 0x00500030, CHECK_LIGHT = 0, CHECK_OVERLAY = OverlayTexture.pack(3, 7);
	private final String MIXIN = "zako.opt.mixin.block.BlockSubmitCacheMixin";
	private final float POSITION_SLACK = 1e-3f;
	private final int NORMAL_SLACK = 2;

	private final Map<BlockState, Entry> CACHE = new LinkedHashMap<>(64, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<BlockState, BlockSubmitCache.Entry> eldest) {
			if (size() <= 1024) {
				return false;
			}
			free(eldest.getValue().layers);
			return true;
		}
	};

	// recorded under a shader pack, the vertices are in Iris's extended format: never replayed into a vanilla buffer
	private record Layer(RenderType type, VertexFormat format, ByteBuffer vertices, int count) {
	}

	// layers is null for a state whose vertices depend on more than pose, light and overlay: it goes the usual way
	private record Entry(BlockStateModel model, Layer[] layers) {
	}

	private final Vector3f TMP = new Vector3f();

	public boolean render(BlockRenderDispatcher dispatcher, BlockState state, PoseStack.Pose pose, MultiBufferSource buffers, int light, int overlay) {
		if (!Features.BLOCK_DISPLAY_CACHE.on || state.getRenderShape() == RenderShape.INVISIBLE) {
			return false;
		}
		BlockStateModel model = dispatcher.getBlockModel(state);
		Entry entry = CACHE.get(state);
		if (entry == null || entry.model != model) {
			if (entry != null) {
				free(entry.layers);
			}
			entry = new Entry(model, capture(dispatcher, state));
			CACHE.put(state, entry);
		}
		Layer[] layers = entry.layers;
		if (layers == null) {
			return false;
		}
		for (Layer layer : layers) {
			if (layer.format != layer.type.format() || !RawVertices.accepts(buffers.getBuffer(layer.type), layer.format)) {
				return false;
			}
		}
		for (Layer layer : layers) {
			int size = layer.count * layer.format.getVertexSize();
			long dst = RawVertices.scratch(size);
			place(layer, pose, light, overlay, dst);
			try (MemoryStack stack = MemoryStack.stackPush()) {
				RawVertices.push(buffers.getBuffer(layer.type), stack, dst, layer.count, layer.format);
			}
		}
		return true;
	}

	private void free(Layer[] layers) {
		if (layers != null) {
			for (Layer layer : layers) {
				MemoryUtil.memFree(layer.vertices);
			}
		}
	}

	// the renderer under us may be Sodium, Iris or a mod's own: the cache is kept only if placing the origin mesh under another
	// pose, light and overlay gives the vertices the renderer itself makes there
	// a throwing renderer turns the feature off and leaves the state to the usual path
	private Layer[] capture(BlockRenderDispatcher dispatcher, BlockState state) {
		Layer[] origin = null, expected = null;
		try {
			origin = record(dispatcher, state, new PoseStack(), PROBE_LIGHT, OverlayTexture.NO_OVERLAY);
			PoseStack moved = new PoseStack();
			moved.translate(3, -2, 5);
			moved.mulPose(new Quaternionf().rotationXYZ(0.4f, 1.1f, -0.7f));
			// non-uniform and mirrored, as block displays may be: the normals then need renormalizing
			moved.scale(1.5f, 0.7f, -1.2f);
			expected = record(dispatcher, state, moved, CHECK_LIGHT, CHECK_OVERLAY);
			boolean same = origin.length == expected.length;
			for (int i = 0; same && i < origin.length; i++) {
				Layer a = origin[i], b = expected[i];
				same = a.type == b.type && a.format == b.format && a.count == b.count && matches(a, b, moved.last());
			}
			if (same) {
				Layer[] kept = origin;
				origin = null;
				return kept;
			}
			return null;
		} catch (Throwable t) {
			Guard.fail(t, MIXIN, "capture");
			return null;
		} finally {
			free(origin);
			free(expected);
		}
	}

	private boolean matches(Layer origin, Layer expected, PoseStack.Pose pose) {
		VertexFormat format = origin.format;
		int stride = format.getVertexSize(), size = origin.count * stride;
		int pos = format.getOffset(VertexFormatElement.POSITION);
		int normal = format.contains(VertexFormatElement.NORMAL) ? format.getOffset(VertexFormatElement.NORMAL) : -1;
		long placed = RawVertices.scratch(size), want = MemoryUtil.memAddress(expected.vertices);
		place(origin, pose, CHECK_LIGHT, CHECK_OVERLAY, placed);
		for (int v = 0; v < size; v += stride) {
			for (int i = 0; i < stride; i++) {
				long a = placed + v + i, b = want + v + i;
				if (i >= pos && i < pos + 12) {
					if ((i - pos) % 4 == 0 && Math.abs(MemoryUtil.memGetFloat(a) - MemoryUtil.memGetFloat(b)) > POSITION_SLACK) {
						return false;
					}
				} else if (normal >= 0 && i >= normal && i < normal + 3) {
					if (Math.abs(MemoryUtil.memGetByte(a) - MemoryUtil.memGetByte(b)) > NORMAL_SLACK) {
						return false;
					}
				} else if (MemoryUtil.memGetByte(a) != MemoryUtil.memGetByte(b)) {
					return false;
				}
			}
		}
		return true;
	}

	private Layer[] record(BlockRenderDispatcher dispatcher, BlockState state, PoseStack pose, int light, int overlay) {
		Map<RenderType, ByteBufferBuilder> bytes = new LinkedHashMap<>();
		Map<RenderType, BufferBuilder> builders = new LinkedHashMap<>();
		MultiBufferSource source = type -> builders.computeIfAbsent(type, t -> {
			ByteBufferBuilder b = new ByteBufferBuilder(1024);
			bytes.put(t, b);
			return new BufferBuilder(b, t.mode(), t.format());
		});
		List<Layer> layers = new ArrayList<>();
		try {
			dispatcher.renderSingleBlock(state, pose, source, light, overlay);
			builders.forEach((type, builder) -> {
				try (MeshData mesh = builder.build()) {
					if (mesh != null) {
						ByteBuffer src = mesh.vertexBuffer();
						ByteBuffer copy = MemoryUtil.memAlloc(src.remaining());
						MemoryUtil.memCopy(src, copy);
						layers.add(new Layer(type, mesh.drawState().format(), copy, mesh.drawState().vertexCount()));
					}
				}
			});
			return layers.toArray(new Layer[0]);
		} catch (Throwable t) {
			free(layers.toArray(new Layer[0]));
			throw t;
		} finally {
			bytes.values().forEach(ByteBufferBuilder::close);
		}
	}

	private void place(Layer layer, PoseStack.Pose pose, int light, int overlay, long dst) {
		VertexFormat format = layer.format;
		int stride = format.getVertexSize();
		int pos = format.getOffset(VertexFormatElement.POSITION);
		int normal = format.contains(VertexFormatElement.NORMAL) ? format.getOffset(VertexFormatElement.NORMAL) : -1;
		int uv1 = format.contains(VertexFormatElement.UV1) ? format.getOffset(VertexFormatElement.UV1) : -1;
		int uv2 = format.contains(VertexFormatElement.UV2) ? format.getOffset(VertexFormatElement.UV2) : -1;
		int size = layer.count * stride;
		Vector3f tmp = TMP;
		MemoryUtil.memCopy(MemoryUtil.memAddress(layer.vertices), dst, size);
		// the vertices of a face share its normal: transformed once per run of equal ones
		int lastNormal = 0, lastPlaced = 0;
		boolean hasLast = false;
		for (long v = dst, end = dst + size; v < end; v += stride) {
			pose.pose().transformPosition(MemoryUtil.memGetFloat(v + pos), MemoryUtil.memGetFloat(v + pos + 4), MemoryUtil.memGetFloat(v + pos + 8), tmp);
			MemoryUtil.memPutFloat(v + pos, tmp.x);
			MemoryUtil.memPutFloat(v + pos + 4, tmp.y);
			MemoryUtil.memPutFloat(v + pos + 8, tmp.z);
			if (normal >= 0) {
				int packed = MemoryUtil.memGetInt(v + normal);
				if (!hasLast || (packed & 0xFFFFFF) != lastNormal) {
					lastNormal = packed & 0xFFFFFF;
					pose.transformNormal((byte) packed / 127f, (byte) (packed >> 8) / 127f, (byte) (packed >> 16) / 127f, tmp);
					lastPlaced = pack(tmp.x) | pack(tmp.y) << 8 | pack(tmp.z) << 16;
					hasLast = true;
				}
				MemoryUtil.memPutInt(v + normal, packed & 0xFF000000 | lastPlaced);
			}
			if (uv1 >= 0) {
				MemoryUtil.memPutInt(v + uv1, overlay);
			}
			if (uv2 >= 0) {
				MemoryUtil.memPutInt(v + uv2, light);
			}
		}
	}

	private int pack(float component) {
		return (int) (Math.max(-1, Math.min(1, component)) * 127) & 0xFF;
	}
}
