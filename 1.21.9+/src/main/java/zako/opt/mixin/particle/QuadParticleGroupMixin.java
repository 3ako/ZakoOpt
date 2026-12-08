package zako.opt.mixin.particle;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zako.opt.particle.ParallelParticles;
import zako.opt.particle.ParticleLod;

@Mixin(QuadParticleGroup.class)
public abstract class QuadParticleGroupMixin extends ParticleGroup<SingleQuadParticle> {
	@Shadow
	@Final
	QuadParticleRenderState particleTypeRenderState;

	private QuadParticleGroupMixin(ParticleEngine engine) {
		super(engine);
	}

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void zakoopt$parallel(Frustum frustum, Camera camera, float partialTick, CallbackInfoReturnable<ParticleGroupRenderState> cir) {
		if (ParallelParticles.extract(this.particles, particleTypeRenderState, frustum, camera, partialTick)) {
			cir.setReturnValue(particleTypeRenderState);
		}
	}

	@WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;extract(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lnet/minecraft/client/Camera;F)V"))
	private boolean zakoopt$lod(SingleQuadParticle particle, QuadParticleRenderState state, Camera camera, float partialTick) {
		ParticleAccessor pos = (ParticleAccessor) particle;
		return ParticleLod.keep(particle, pos.zakoopt$x(), pos.zakoopt$y(), pos.zakoopt$z(), camera.position());
	}
}
