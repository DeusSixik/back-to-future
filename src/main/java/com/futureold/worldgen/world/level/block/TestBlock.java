// Ported from Minecraft 26.4: net.minecraft.world.level.block.TestBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.block.state.properties.TestBlockMode;

public class TestBlock extends BaseEntityBlock implements GameMasterBlock {
   public static final EnumProperty<TestBlockMode> MODE = BlockStateProperties.TEST_BLOCK_MODE;

   public TestBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(MODE);
   }

   @Override
   public int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
      if (state.getValue(MODE) != TestBlockMode.START) {
         return 0;
      } else {
         return 0;
      }
   }
}
