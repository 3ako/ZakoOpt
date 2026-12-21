package zako.opt.mixin;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(DebugScreenEntryList.class)
public abstract class DebugScreenEntryListMixin {
	@Shadow
	private Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> allStatuses;

	@Shadow
	public abstract void rebuildCurrentList();

	@Inject(method = {"load", "loadProfile"}, at = @At("RETURN"))
	private void zakoopt$showByDefault(CallbackInfo ci) {
		ResourceKey<DebugScreenEntry> key = ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, Identifier.fromNamespaceAndPath("zakoopt", "status"));
		if (allStatuses.putIfAbsent(key, DebugScreenEntryStatus.IN_OVERLAY) == null) {
			rebuildCurrentList();
		}
	}
}
