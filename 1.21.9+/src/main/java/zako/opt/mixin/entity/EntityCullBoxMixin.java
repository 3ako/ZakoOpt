package zako.opt.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.entity.CullBoxOwner;

@Mixin(Entity.class)
public class EntityCullBoxMixin implements CullBoxOwner {
	@Unique
	private AABB zakoopt$cullSource;
	@Unique
	private AABB zakoopt$cullBox;

	@Override
	public AABB zakoopt$cullBox(AABB source) {
		return source == zakoopt$cullSource ? zakoopt$cullBox : null;
	}

	@Override
	public void zakoopt$cullBox(AABB source, AABB inflated) {
		zakoopt$cullSource = source;
		zakoopt$cullBox = inflated;
	}
}
