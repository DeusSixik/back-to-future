package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * Shim of 26.3's {@code BannerBlockEntity} at generation: a structure template's banner keeps its data ({@link #data}:
 * its {@code patterns}, and the ominous banner's {@code components}), which platform/BlockEntities26 gives its tile.
 */
public class BannerBlockEntity extends BlockEntity {

    public BannerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
