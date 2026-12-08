package zako.opt.feature.blocks;

import zako.opt.feature.Feature;
import zako.opt.feature.FeatureData;
import zako.opt.feature.FeatureGroup;

@FeatureData(
	key = "block_display_cache",
	group = FeatureGroup.BLOCKS,
	mixins = {"block.BlockSubmitCacheMixin"}
)
public class BlockDisplayCacheFeature extends Feature {
}
