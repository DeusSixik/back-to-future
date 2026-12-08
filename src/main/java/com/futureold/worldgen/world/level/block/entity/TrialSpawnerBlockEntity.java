package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * Shim of 26.3's {@code TrialSpawnerBlockEntity} at generation: a template's data ({@link #data}: its normal and ominous
 * configs by name, as data/minecraft/trial_spawner has them), read by the game's (block/TrialSpawner).
 */
public class TrialSpawnerBlockEntity extends BlockEntity {

    public TrialSpawnerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
