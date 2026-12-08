package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code HopperBlockEntity} at generation: its loot table and a template's items. */
public class HopperBlockEntity extends RandomizableContainerBlockEntity {

    public HopperBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
