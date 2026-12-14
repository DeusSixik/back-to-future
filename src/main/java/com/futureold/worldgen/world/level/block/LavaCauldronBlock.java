// Ported from Minecraft 26.4: net.minecraft.world.level.block.LavaCauldronBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class LavaCauldronBlock extends AbstractCauldronBlock {
   private static final VoxelShape SHAPE_INSIDE = Block.column(12.0, 4.0, 15.0);
   private static final VoxelShape FILLED_SHAPE = Shapes.or(AbstractCauldronBlock.SHAPE, SHAPE_INSIDE);

   public LavaCauldronBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected double getContentHeight(final BlockState state) {
      return 0.9375;
   }

   @Override
   public boolean isFull(final BlockState state) {
      return true;
   }
}
