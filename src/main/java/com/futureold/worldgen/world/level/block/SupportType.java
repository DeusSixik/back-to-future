// Ported from Minecraft 26.4: net.minecraft.world.level.block.SupportType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.BooleanOp;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public enum SupportType {
   FULL {
      @Override
      public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
         return Block.isFaceFull(state.getBlockSupportShape(level, pos), direction);
      }
   },
   CENTER {
      private final VoxelShape CENTER_SUPPORT_SHAPE = Block.column(2.0, 0.0, 10.0);

      @Override
      public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
         return !Shapes.joinIsNotEmpty(state.getBlockSupportShape(level, pos).getFaceShape(direction), this.CENTER_SUPPORT_SHAPE, BooleanOp.ONLY_SECOND);
      }
   },
   RIGID {
      private final VoxelShape RIGID_SUPPORT_SHAPE = Shapes.join(Shapes.block(), Block.column(12.0, 0.0, 16.0), BooleanOp.ONLY_FIRST);

      @Override
      public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
         return !Shapes.joinIsNotEmpty(state.getBlockSupportShape(level, pos).getFaceShape(direction), this.RIGID_SUPPORT_SHAPE, BooleanOp.ONLY_SECOND);
      }
   };

   public abstract boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction);
}
