package zako.opt.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import lombok.experimental.UtilityClass;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import zako.opt.feature.Features;
import zako.opt.mixin.hud.TrackingItemStateAccessor;

import java.util.ArrayList;
import java.util.List;

// GUI item states live until the GUI is drawn in the same frame; only their model identity is kept longer, as an atlas key,
// so a reused state gets a new identity list
@UtilityClass
public class ItemStatePool {
	private final int LIMIT = 1024;
	private final List<TrackingItemStackRenderState> STATES = new ArrayList<>();
	private int used;

	public boolean pooling() {
		return Features.FEWER_ALLOCATIONS.on && used < LIMIT && RenderSystem.isOnRenderThread();
	}

	public void reset() {
		used = 0;
	}

	public TrackingItemStackRenderState next() {
		if (used == STATES.size()) {
			STATES.add(new TrackingItemStackRenderState());
			return STATES.get(used++);
		}
		TrackingItemStackRenderState state = STATES.get(used++);
		state.clear();
		((TrackingItemStateAccessor) state).zakoopt$identity(new ArrayList<>());
		return state;
	}
}
