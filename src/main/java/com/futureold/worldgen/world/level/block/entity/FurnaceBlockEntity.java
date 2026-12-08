package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * Shim of 26.3's {@code FurnaceBlockEntity} at generation: a structure template's furnace keeps its data ({@link #data}:
 * its {@code Items}, an ancient city's shovel and deepslate), which platform/BlockEntities26 gives its tile.
 */
public class FurnaceBlockEntity extends BlockEntity {

    public FurnaceBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
