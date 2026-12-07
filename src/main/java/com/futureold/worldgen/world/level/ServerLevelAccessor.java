package com.futureold.worldgen.world.level;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.entity.BlockEntity;

/** Shim of 26.3's {@code ServerLevelAccessor}: in generation, the region (WorldGenLevel). */
public interface ServerLevelAccessor extends LevelAccessor {

    /**
     * 26.3's BlockGetter.getBlockEntity: the entity of the block at a position (made for a block that has one: a chest,
     * a spawner, a dispenser), or null.
     */
    @Nullable
    BlockEntity getBlockEntity(BlockPos pos);
}
