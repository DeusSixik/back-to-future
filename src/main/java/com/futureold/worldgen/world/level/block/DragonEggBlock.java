// Ported from Minecraft 26.4: net.minecraft.world.level.block.DragonEggBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class DragonEggBlock extends FallingBlock {
   public static final int HORIZONTAL_TELEPORT_RADIUS = 16;
   public static final int VERTICAL_TELEPORT_RADIUS = 8;
   private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

   public DragonEggBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected int getDelayAfterPlace() {
      return 5;
   }
}
