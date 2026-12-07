package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code DispenserBlockEntity} at generation: its loot table. */
public class DispenserBlockEntity extends RandomizableContainerBlockEntity {

    public DispenserBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
