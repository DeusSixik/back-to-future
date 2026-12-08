package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * Shim of 26.3's {@code SkullBlockEntity} at generation: a structure template's head (an ancient city's skeleton
 * skulls). Its rotation is 26.3's block state, 1.7.10 keeps it in the tile: platform/BlockEntities26 gives the tile
 * the rotation and the kind ({@code Rot}, {@code SkullType}).
 */
public class SkullBlockEntity extends BlockEntity {

    public SkullBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }
}
