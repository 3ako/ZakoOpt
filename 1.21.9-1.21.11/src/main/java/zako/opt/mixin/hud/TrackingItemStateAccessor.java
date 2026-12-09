package zako.opt.mixin.hud;

import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(TrackingItemStackRenderState.class)
public interface TrackingItemStateAccessor {
	@Mutable
	@Accessor("modelIdentityElements")
	void zakoopt$identity(List<Object> elements);
}
