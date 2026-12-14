// Ported from Minecraft 26.4: net.minecraft.world.level.block.SculkBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.Mth;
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

   @Override
   public int attemptUseCharge(
      final SculkSpreader.ChargeCursor cursor,
      final LevelAccessor level,
      final BlockPos originPos,
      final RandomSource random,
      final SculkSpreader spreader,
      final boolean spreadVein
   ) {
      int charge = cursor.getCharge();
      if (charge != 0 && random.nextInt(spreader.chargeDecayRate()) == 0) {
         BlockPos chargePos = cursor.getPos();
         boolean isCloseToCatalyst = chargePos.closerThan(originPos, spreader.noGrowthRadius());
         if (!isCloseToCatalyst && canPlaceGrowth(level, chargePos)) {
            int xpPerGrowthSpawn = spreader.growthSpawnCost();
            if (random.nextInt(xpPerGrowthSpawn) < charge) {
               BlockPos growthPlacement = chargePos.above();
               BlockState growthState = this.getRandomGrowthState(level, growthPlacement, random, spreader);
               level.setBlockAndUpdate(growthPlacement, growthState);
               /* futureold: no sounds in generation */
            }

            return Math.max(0, charge - xpPerGrowthSpawn);
         } else {
            return random.nextInt(spreader.additionalDecayRate()) != 0
               ? charge
               : charge - (isCloseToCatalyst ? 1 : getDecayPenalty(spreader, chargePos, originPos, charge));
         }
      } else {
         return charge;
      }
   }

   private static int getDecayPenalty(final SculkSpreader spreader, final BlockPos pos, final BlockPos originPos, final int charge) {
      int noGrowthRadius = spreader.noGrowthRadius();
      float outerDistanceSquared = Mth.square((float)Math.sqrt(pos.distSqr(originPos)) - noGrowthRadius);
      int maxReachSquared = Mth.square(24 - noGrowthRadius);
      float distanceFactor = Math.min(1.0F, outerDistanceSquared / maxReachSquared);
      return Math.max(1, (int)(charge * distanceFactor * 0.5F));
   }

   private BlockState getRandomGrowthState(final LevelAccessor level, final BlockPos pos, final RandomSource random, final SculkSpreader spreader) {
      BlockState state;
      if (spreader.canPlaceShriekers() && random.nextInt(11) == 0) {
         state = Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, spreader.isWorldGeneration());
      } else {
         state = Blocks.SCULK_SENSOR.defaultBlockState();
      }

      return state.hasProperty(BlockStateProperties.WATERLOGGED) && !level.getFluidState(pos).isEmpty()
         ? state.setValue(BlockStateProperties.WATERLOGGED, true)
         : state;
   }

   private static boolean canPlaceGrowth(final LevelAccessor level, final BlockPos pos) {
      BlockState stateAbove = level.getBlockState(pos.above());
      return stateAbove.isAir() || stateAbove.is(Blocks.WATER) && stateAbove.getFluidState().isSourceOfType(Fluids.WATER)
         ? level.findBlocksIn(pos.offset(-4, 0, -4), pos.offset(4, 2, 4)).filterState(state -> state.is(BlockTags.SCULK_GROWTH_INHIBITORS)).atMostMatched(2)
         : false;
   }

   @Override
   public boolean canChangeBlockStateOnSpread() {
      return false;
   }
}
