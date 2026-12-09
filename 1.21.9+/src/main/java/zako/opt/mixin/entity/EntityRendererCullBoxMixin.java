package zako.opt.mixin.entity;

import zako.opt.feature.Features;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.entity.CullBoxOwner;

@Mixin(EntityRenderer.class)
public class EntityRendererCullBoxMixin {
	@WrapOperation(method = "shouldRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(D)Lnet/minecraft/world/phys/AABB;"))
	private AABB zakoopt$cachedCullBox(AABB box, double amount, Operation<AABB> original, Entity entity) {
		if (!Features.FEWER_ALLOCATIONS.on || !RenderSystem.isOnRenderThread()) {
			return original.call(box, amount);
		}
		CullBoxOwner owner = (CullBoxOwner) entity;
		AABB inflated = owner.zakoopt$cullBox(box);
		if (inflated == null) {
			inflated = original.call(box, amount);
			owner.zakoopt$cullBox(box, inflated);
		}
		return inflated;
	}
}
