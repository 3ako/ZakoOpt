package zako.opt.block;

import lombok.experimental.UtilityClass;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// kept apart from SignBoard: loading SignBoard needs Sodium, and the break hooks run without it
@UtilityClass
public class BreakingSigns {
	public final Set<Long> POSITIONS = ConcurrentHashMap.newKeySet();
}
