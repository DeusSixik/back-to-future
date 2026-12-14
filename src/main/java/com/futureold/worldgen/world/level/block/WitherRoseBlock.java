// Ported from Minecraft 26.4: net.minecraft.world.level.block.WitherRoseBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class WitherRoseBlock extends FlowerBlock {
   public WitherRoseBlock(final float effectSeconds, final BlockBehaviour.Properties properties) {
      this(properties);
   }

   public WitherRoseBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return state.is(BlockTags.SUPPORTS_WITHER_ROSE);
   }
}
