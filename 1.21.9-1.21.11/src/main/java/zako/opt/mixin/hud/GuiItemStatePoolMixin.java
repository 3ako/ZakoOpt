package zako.opt.mixin.hud;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.gui.ItemStatePool;

@Mixin(GuiGraphics.class)
public class GuiItemStatePoolMixin {
	@WrapOperation(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
			at = @At(value = "NEW", target = "()Lnet/minecraft/client/renderer/item/TrackingItemStackRenderState;"))
	private TrackingItemStackRenderState zakoopt$pooledState(Operation<TrackingItemStackRenderState> original) {
		return ItemStatePool.pooling() ? ItemStatePool.next() : original.call();
	}
}
