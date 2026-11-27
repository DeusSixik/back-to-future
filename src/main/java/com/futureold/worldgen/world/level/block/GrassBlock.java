// Ported from Minecraft 26.3: net.minecraft.world.level.block.GrassBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.references.BlockItemIds;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class GrassBlock extends SpreadingSnowyBlock implements BonemealableBlock {
   private static final int ATTEMPT_COUNT = 128;
   private static final float GROW_TALL_GRASS_CHANCE = 0.1F;
   private static final float PLACE_FLOWER_CHANCE = 0.125F;

   public GrassBlock(final BlockBehaviour.Properties properties) {
      super(properties, BlockItemIds.DIRT.block());
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return level.getBlockState(pos.above()).isAir() && level.isInsideBuildHeight(pos.above());
   }

   @Override
   public BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.NEIGHBOR_SPREADER;
   }
}
