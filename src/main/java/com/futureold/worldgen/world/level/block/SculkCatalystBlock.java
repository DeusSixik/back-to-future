// Ported from Minecraft 26.4: net.minecraft.world.level.block.SculkCatalystBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;

public class SculkCatalystBlock extends DropExperienceEntityBlock {
   public static final BooleanProperty PULSE = BlockStateProperties.BLOOM;

   public SculkCatalystBlock(final IntProvider xpRange, final BlockBehaviour.Properties properties) {
      super(xpRange, properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(PULSE, false));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(PULSE);
   }
}
