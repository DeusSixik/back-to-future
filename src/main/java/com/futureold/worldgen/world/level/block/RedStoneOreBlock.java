// Ported from Minecraft 26.4: net.minecraft.world.level.block.RedStoneOreBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;

public class RedStoneOreBlock extends DropExperienceBlock {
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

   public RedStoneOreBlock(final IntProvider xpRange, final BlockBehaviour.Properties properties) {
      super(xpRange, properties);
      this.registerDefaultState(this.defaultBlockState().setValue(LIT, false));
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return state.getValue(LIT);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(LIT);
   }
}
