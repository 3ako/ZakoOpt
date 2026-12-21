package zako.opt.block;

import com.mojang.blaze3d.vertex.PoseStack;
import lombok.experimental.UtilityClass;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.ChunkModelBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.parameters.AlphaCutoffParameter;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.joml.Vector3f;
import zako.opt.mixin.block.ChestRendererInvoker;

@UtilityClass
public class ChestMesh {
	private final Material CUTOUT = new Material(DefaultTerrainRenderPasses.CUTOUT, AlphaCutoffParameter.HALF, false);

	private record Models(Object owner, boolean xmas, ModelPart single, ModelPart left, ModelPart right) {
	}

	private volatile Models models;

	public boolean bake(BlockEntity blockEntity, Object renderer, ChunkBuildBuffers buffers, LevelSlice level) {
		Models m = models;
		if (m == null || m.owner != renderer) {
			models = m = new Models(renderer, ChestRenderer.xmasTextures(), layer(ModelLayers.CHEST), layer(ModelLayers.DOUBLE_CHEST_LEFT), layer(ModelLayers.DOUBLE_CHEST_RIGHT));
		}
		BlockState state = blockEntity.getBlockState();
		ChestType chest = state.hasProperty(ChestBlock.TYPE) ? state.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
		TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
		TextureAtlasSprite sprite = atlas.getSprite(Sheets.chooseSprite(ChestRendererInvoker.zakoopt$material(blockEntity, m.xmas), chest).texture());
		if (sprite == atlas.missingSprite()) {
			return false;
		}

		BlockPos pos = blockEntity.getBlockPos();
		int light = LightCoordsUtil.pack(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos));
		PoseStack poseStack = new PoseStack();
		poseStack.translate(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
		poseStack.mulPose(ChestRenderer.modelTransformation(state.getValue(ChestBlock.FACING)));
		ChunkModelBuilder out = buffers.get(CUTOUT);
		out.addSprite(sprite);
		ChunkVertexEncoder.Vertex[] quad = ChunkVertexEncoder.Vertex.uninitializedQuad();
		Vector3f normal = new Vector3f();
		Vector3f p = new Vector3f();
		(chest == ChestType.LEFT ? m.left : chest == ChestType.RIGHT ? m.right : m.single).visit(poseStack, (pose, name, index, cube) -> {
			for (ModelPart.Polygon polygon : cube.polygons) {
				pose.transformNormal(polygon.normal(), normal);
				float shade = Math.min(normal.x * normal.x * 0.6F + normal.z * normal.z * 0.8F + normal.y * normal.y * (normal.y > 0 ? 1.0F : 0.5F), 1.0F);
				int color = ARGB.colorFromFloat(1.0F, shade, shade, shade);
				ModelPart.Vertex[] vertices = polygon.vertices();
				for (int i = 0; i < 4; i++) {
					ModelPart.Vertex v = vertices[i];
					pose.pose().transformPosition(v.worldX(), v.worldY(), v.worldZ(), p);
					ChunkVertexEncoder.Vertex.writeVertex(quad[i], p.x, p.y, p.z, color, 1.0F, sprite.getU(v.u()), sprite.getV(v.v()), light);
				}
				out.getVertexBuffer(ModelQuadFacing.fromNormal(normal.x, normal.y, normal.z)).push(quad, CUTOUT);
			}
		});
		return true;
	}

	public void dirty(BlockPos pos) {
		int x = SectionPos.blockToSectionCoord(pos.getX()), y = SectionPos.blockToSectionCoord(pos.getY()), z = SectionPos.blockToSectionCoord(pos.getZ());
		Minecraft.getInstance().level.setSectionRangeDirty(x, y, z, x, y, z);
	}

	private ModelPart layer(ModelLayerLocation layer) {
		return Minecraft.getInstance().getEntityModels().bakeLayer(layer);
	}
}
