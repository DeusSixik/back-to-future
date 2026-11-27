// Ported from Minecraft 26.3: net.minecraft.world.level.block.SculkBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.ConstantInt;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.material.Fluids;

public class SculkBlock extends DropExperienceBlock implements SculkBehaviour {
   public static final int GROWTH_INHIBITOR_RANGE = 4;

   public SculkBlock(final BlockBehaviour.Properties properties) {
      super(ConstantInt.of(1), properties);
   }

   private BlockState getRandomGrowthState(final LevelAccessor level, final BlockPos pos, final RandomSource random, final boolean isWorldGen) {
      BlockState state;
      if (random.nextInt(11) == 0) {
         state = Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, isWorldGen);
      } else {
         state = Blocks.SCULK_SENSOR.defaultBlockState();
      }

      return state.hasProperty(BlockStateProperties.WATERLOGGED) && !level.getFluidState(pos).isEmpty()
         ? state.setValue(BlockStateProperties.WATERLOGGED, true)
         : state;
   }

   private static boolean canPlaceGrowth(final LevelAccessor level, final BlockPos pos) {
      BlockState stateAbove = level.getBlockState(pos.above());
      return stateAbove.isAir() || stateAbove.is(Blocks.WATER) && stateAbove.getFluidState().is(Fluids.WATER)
         ? level.findBlocksIn(pos.offset(-4, 0, -4), pos.offset(4, 2, 4)).filterState(state -> state.is(BlockTags.SCULK_GROWTH_INHIBITORS)).atMostMatched(2)
         : false;
   }

   @Override
   public boolean canChangeBlockStateOnSpread() {
      return false;
   }
}
