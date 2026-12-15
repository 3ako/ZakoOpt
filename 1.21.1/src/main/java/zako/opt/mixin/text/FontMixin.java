package zako.opt.mixin.text;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zako.opt.text.TextMeshCache;

@Mixin(Font.class)
public class FontMixin implements TextMeshCache.Drawer {
	@Shadow
	private int drawInternal(FormattedCharSequence text, float x, float y, int color, boolean shadow, Matrix4f pose,
							 MultiBufferSource buffers, Font.DisplayMode mode, int background, int light) {
		throw new AssertionError();
	}

	@Override
	public int zakoopt$drawInternal(FormattedCharSequence text, float x, float y, int color, boolean shadow, Matrix4f pose,
									MultiBufferSource buffers, Font.DisplayMode mode, int background, int light) {
		return drawInternal(text, x, y, color, shadow, pose, buffers, mode, background, light);
	}

	@Inject(method = "drawInternal(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
			at = @At("HEAD"), cancellable = true)
	private void zakoopt$cachedMesh(FormattedCharSequence text, float x, float y, int color, boolean shadow, Matrix4f pose, MultiBufferSource buffers,
									Font.DisplayMode mode, int background, int light, CallbackInfoReturnable<Integer> cir) {
		if (!TextMeshCache.applies(text)) {
			return;
		}
		int width = TextMeshCache.draw(this, text, x, y, color, shadow, mode, background, pose, buffers, light);
		if (width != TextMeshCache.MISS) {
			cir.setReturnValue(width);
		}
	}
}
