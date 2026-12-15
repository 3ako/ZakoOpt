package zako.opt.entity;

import lombok.experimental.UtilityClass;
import net.minecraft.world.entity.Entity;

@UtilityClass
public class LightProbe {
	// true: the class probes light at the eyes, as Entity does (26.x is unobfuscated, works on Fabric and NeoForge)
	private final ClassValue<Boolean> PLAIN = new ClassValue<>() {
		@Override
		protected Boolean computeValue(Class<?> type) {
			try {
				return type.getMethod("getLightProbePosition", float.class).getDeclaringClass() == Entity.class;
			} catch (NoSuchMethodException e) {
				return false;
			}
		}
	};

	public boolean plain(Entity entity) {
		return PLAIN.get(entity.getClass());
	}
}
