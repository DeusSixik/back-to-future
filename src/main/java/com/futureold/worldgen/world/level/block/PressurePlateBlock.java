// Ported from Minecraft 26.3: net.minecraft.world.level.block.PressurePlateBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockSetType;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;

public class PressurePlateBlock extends BasePressurePlateBlock {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   protected PressurePlateBlock(final BlockSetType type, final BlockBehaviour.Properties properties) {
      super(properties, type);
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
   }

   @Override
   protected int getSignalForState(final BlockState state) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected BlockState setSignalForState(final BlockState state, final int signal) {
      return state.setValue(POWERED, signal > 0);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(POWERED);
   }
}
