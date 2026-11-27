package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.DiscreteVoxelShape;

/** Shim of 26.3's {@code StructureTemplate}: only the shape update at a placed shape's edge (26.3's code), for trees. */
public final class StructureTemplate {

    private StructureTemplate() {}

    public static void updateShapeAtEdge(final LevelAccessor level, final int updateMode, final DiscreteVoxelShape shape, final BlockPos pos) {
        updateShapeAtEdge(level, updateMode, shape, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void updateShapeAtEdge(
        final LevelAccessor level, final int updateMode, final DiscreteVoxelShape shape, final int startX, final int startY, final int startZ
    ) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        shape.forAllFaces((direction, x, y, z) -> {
            pos.set(startX + x, startY + y, startZ + z);
            neighborPos.setWithOffset(pos, direction);
            BlockState state = level.getBlockState(pos);
            BlockState neighborState = level.getBlockState(neighborPos);
            BlockState newState = state.updateShape(level, level, pos, direction, neighborPos, neighborState, level.getRandom());
            if (state != newState) {
                level.setBlock(pos, newState, updateMode & -2);
            }

            BlockState newNeighborState = neighborState.updateShape(level, level, neighborPos, direction.getOpposite(), pos, newState, level.getRandom());
            if (neighborState != newNeighborState) {
                level.setBlock(neighborPos, newNeighborState, updateMode & -2);
            }
        });
    }
}
