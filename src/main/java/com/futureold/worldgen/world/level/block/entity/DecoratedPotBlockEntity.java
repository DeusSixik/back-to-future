package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * Shim of 26.3's {@code DecoratedPotBlockEntity} at generation: a container of one stack (RandomizableContainer: its
 * loot table and seed), its sherds and item a template's data ({@link #data}).
 */
public class DecoratedPotBlockEntity extends RandomizableContainerBlockEntity {

    public DecoratedPotBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
