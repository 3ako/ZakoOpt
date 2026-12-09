package zako.opt.mixin.entity;

import zako.opt.feature.Features;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// a display without a culling size is never frustum culled, so every hologram is laid out and drawn each frame even behind
// the camera; it is culled by a box around it instead
@Mixin(Display.class)
public abstract class DisplayCullMixin {
	@Shadow
	private boolean noCulling;
	@Unique
	private AABB zakoopt$cullBox;

	@ModifyReturnValue(method = "affectedByCulling", at = @At("RETURN"))
	private boolean zakoopt$cull(boolean culled) {
		return culled || noCulling && Features.DISPLAY_CULL.on;
	}

	// ponytail: a fixed 4-block box, text scaled past that can vanish at the screen edge; size it from the text if that shows up
	// 26.3 renamed the culling box getter, the other name simply does not match there
	@ModifyReturnValue(method = {"getBoundingBoxForCulling", "getInterpolatedBoundingBox"}, at = @At("RETURN"))
	private AABB zakoopt$box(AABB box) {
		if (!noCulling || !Features.DISPLAY_CULL.on) {
			return box;
		}
		Display self = (Display) (Object) this;
		double x = self.getX(), y = self.getY(), z = self.getZ();
		AABB cached = zakoopt$cullBox;
		if (cached == null || cached.minX != x - 4 || cached.minY != y - 4 || cached.minZ != z - 4) {
			zakoopt$cullBox = cached = new AABB(x - 4, y - 4, z - 4, x + 4, y + 4, z + 4);
		}
		return cached;
	}
}
