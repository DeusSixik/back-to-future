// Ported from Minecraft 26.3: net.minecraft.world.level.block.InfestedRotatedPillarBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;

public class InfestedRotatedPillarBlock extends InfestedBlock {
   public InfestedRotatedPillarBlock(final Block hostBlock, final BlockBehaviour.Properties properties) {
      super(hostBlock, properties);
      this.registerDefaultState(this.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
   }

   @Override
   protected BlockState rotate(final BlockState state, final Rotation rotation) {
      return RotatedPillarBlock.rotatePillar(state, rotation);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(RotatedPillarBlock.AXIS);
   }
}
