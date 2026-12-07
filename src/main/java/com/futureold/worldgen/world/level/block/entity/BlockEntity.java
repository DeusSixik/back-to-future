package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * Shim of 26.3's {@code BlockEntity} at generation: what a feature or a structure piece writes into a block's entity
 * (a chest's loot table, a spawner's mob), kept in the chunk (ChunkAccess) until the game makes the tile entity of the
 * block (platform/BlockEntities26).
 */
public class BlockEntity {

    protected final BlockPos worldPosition;
    protected final BlockState blockState;

    public BlockEntity(final BlockPos pos, final BlockState blockState) {
        this.worldPosition = pos.immutable();
        this.blockState = blockState;
    }

    public BlockPos getBlockPos() {
        return this.worldPosition;
    }

    public BlockState getBlockState() {
        return this.blockState;
    }
}
