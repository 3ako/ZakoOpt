package zako.opt.mixin;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.DebugInfo;

@Mixin(DebugScreenEntries.class)
public class DebugScreenEntriesMixin {
	@Inject(method = "bootstrap", at = @At("RETURN"))
	private static void zakoopt$register(WritableRegistry<DebugScreenEntry> registry, CallbackInfo ci) {
		Registry.register(registry, ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, Identifier.fromNamespaceAndPath("zakoopt", "status")),
				(displayer, level, clientChunk, serverChunk) -> displayer.addToGroup(DebugGroups.PERFORMANCE_IMPACTORS, DebugInfo.lines()));
	}
}
