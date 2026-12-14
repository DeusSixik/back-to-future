// Ported from Minecraft 26.4: net.minecraft.world.level.block.AbstractCauldronBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.phys.shapes.BooleanOp;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public abstract class AbstractCauldronBlock extends Block {
   protected static final int FLOOR_LEVEL = 4;
   private static final VoxelShape SHAPE_INSIDE = Block.column(12.0, 4.0, 16.0);
   protected static final VoxelShape SHAPE = Util.make(
      () -> {
         int legWidth = 4;
         int legHeight = 3;
         int legThickness = 2;
         return Shapes.join(
            Shapes.block(),
            Shapes.or(Block.column(16.0, 8.0, 0.0, 3.0), Block.column(8.0, 16.0, 0.0, 3.0), Block.column(12.0, 0.0, 3.0), SHAPE_INSIDE),
            BooleanOp.ONLY_FIRST
         );
      }
   );

   public AbstractCauldronBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   protected double getContentHeight(final BlockState state) {
      return 0.0;
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return SHAPE_INSIDE;
   }

   @Override
   protected boolean hasAnalogOutputSignal(final BlockState state) {
      return true;
   }

   public abstract boolean isFull(final BlockState state);

   protected boolean canReceiveStalactiteDrip(final Fluid fluid) {
      return false;
   }
}
