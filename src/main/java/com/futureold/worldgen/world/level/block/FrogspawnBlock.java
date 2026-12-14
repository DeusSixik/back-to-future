// Ported from Minecraft 26.4: net.minecraft.world.level.block.FrogspawnBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.tags.FluidTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class FrogspawnBlock extends Block {
   private static final int MIN_TADPOLES_SPAWN = 2;
   private static final int MAX_TADPOLES_SPAWN = 5;
   private static final int DEFAULT_MIN_HATCH_TICK_DELAY = 3600;
   private static final int DEFAULT_MAX_HATCH_TICK_DELAY = 12000;
   private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 1.5);
   private static int minHatchTickDelay = 3600;
   private static int maxHatchTickDelay = 12000;

   public FrogspawnBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return mayPlaceOn(level, pos.below());
   }

   private static int getFrogspawnHatchDelay(final RandomSource random) {
      return random.nextInt(minHatchTickDelay, maxHatchTickDelay);
   }

   @Override
   protected BlockState updateShape(
      final BlockState state,
      final LevelReader level,
      final ScheduledTickAccess ticks,
      final BlockPos pos,
      final Direction directionToNeighbour,
      final BlockPos neighbourPos,
      final BlockState neighbourState,
      final RandomSource random
   ) {
      return !this.canSurvive(state, level, pos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   private static boolean mayPlaceOn(final BlockGetter level, final BlockPos pos) {
      FluidState fluidAbove = level.getFluidState(pos.above());
      return supportsFrogSpawn(level, pos) && fluidAbove.is(Fluids.EMPTY);
   }

   public static boolean supportsFrogSpawn(final BlockGetter level, final BlockPos pos) {
      return level.getFluidState(pos).isSourceOfType(FluidTags.SUPPORTS_FROGSPAWN) || level.getBlockState(pos).is(BlockTags.SUPPORTS_FROGSPAWN);
   }

   private double getRandomTadpolePositionOffset(final RandomSource random) {
      double tadpoleHitboxCenter = 0.2F;
      return Math.clamp(random.nextDouble(), 0.2F, 0.7999999970197678);
   }

   @VisibleForTesting
   public static void setHatchDelay(final int minDelay, final int maxDelay) {
      minHatchTickDelay = minDelay;
      maxHatchTickDelay = maxDelay;
   }

   @VisibleForTesting
   public static void setDefaultHatchDelay() {
      minHatchTickDelay = 3600;
      maxHatchTickDelay = 12000;
   }
}
