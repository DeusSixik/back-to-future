// Ported from Minecraft 26.3: net.minecraft.world.level.block.FlowerBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class FlowerBlock extends VegetationBlock implements SuspiciousEffectHolder {
   private static final VoxelShape SHAPE = Block.column(6.0, 0.0, 10.0);

   public FlowerBlock(final float effectSeconds, final BlockBehaviour.Properties properties) {
      this(properties);
   }

   public FlowerBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }



   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE.move(state.getOffset(pos));
   }
}
