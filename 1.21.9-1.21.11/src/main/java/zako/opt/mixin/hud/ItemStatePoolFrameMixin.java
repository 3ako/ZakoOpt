package zako.opt.mixin.hud;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.gui.ItemStatePool;

@Mixin(Minecraft.class)
public class ItemStatePoolFrameMixin {
	@Inject(method = "runTick", at = @At("HEAD"))
	private void zakoopt$resetItemStatePool(boolean advanceGameTime, CallbackInfo ci) {
		ItemStatePool.reset();
	}
}
