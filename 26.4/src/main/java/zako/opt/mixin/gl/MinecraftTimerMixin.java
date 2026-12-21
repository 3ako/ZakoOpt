package zako.opt.mixin.gl;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.TimerQuery;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.bench.ProgressScreen;
import zako.opt.gl.GpuTimers;

@Mixin(Minecraft.class)
public class MinecraftTimerMixin {
	@Shadow
	private double gpuUtilization;

	@WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/TimerQuery;beginProfile()V"))
	private void zakoopt$ownTimers(TimerQuery query, Operation<Void> original) {
		if (!GpuTimers.supported()) {
			original.call(query);
		}
	}

	@WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/TimerQuery;endProfile()V"), require = 0)
	private void zakoopt$ownTimersEnd(TimerQuery query, Operation<Void> original) {
		if (!GpuTimers.supported()) {
			original.call(query);
		}
	}

	@Inject(method = "renderFrame", at = @At("HEAD"))
	private void zakoopt$utilization(CallbackInfo ci) {
		if (GpuTimers.supported()) {
			gpuUtilization = GpuTimers.utilization();
		} else if (ProgressScreen.open()) {
			GpuTimers.vanilla(Math.min(100, gpuUtilization));
		}
	}

	@ModifyExpressionValue(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled(Lnet/minecraft/resources/ResourceKey;)Z"))
	private boolean zakoopt$benchGpu(boolean enabled) {
		return enabled || ProgressScreen.open();
	}
}
