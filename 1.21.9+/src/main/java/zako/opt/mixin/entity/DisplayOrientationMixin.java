package zako.opt.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.entity.PosePool;

@Mixin(DisplayRenderer.class)
public class DisplayOrientationMixin {
	@WrapOperation(method = "submit(Lnet/minecraft/client/renderer/entity/state/DisplayEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
			at = @At(value = "NEW", target = "()Lorg/joml/Quaternionf;"))
	private Quaternionf zakoopt$sharedOrientation(Operation<Quaternionf> original) {
		return PosePool.pooling() ? PosePool.orientation() : original.call();
	}
}
