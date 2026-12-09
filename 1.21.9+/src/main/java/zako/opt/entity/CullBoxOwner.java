package zako.opt.entity;

import net.minecraft.world.phys.AABB;

public interface CullBoxOwner {
	AABB zakoopt$cullBox(AABB source);

	void zakoopt$cullBox(AABB source, AABB inflated);
}
