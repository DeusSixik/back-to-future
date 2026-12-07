package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code SpawnerBlockEntity} at generation: the mob it spawns. */
public class SpawnerBlockEntity extends BlockEntity {

    private @Nullable EntityType<?> entityType;

    public SpawnerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }

    /** 26.3's: the spawner's next spawn data is a mob of the type (the random is its spawner's own, unused here). */
    public void setEntityId(final EntityType<?> type, final RandomSource random) {
        this.entityType = type;
    }

    public @Nullable EntityType<?> getEntityType() {
        return this.entityType;
    }
}
