package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code BarrelBlockEntity} at generation: its loot table. */
public class BarrelBlockEntity extends RandomizableContainerBlockEntity {

    public BarrelBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
