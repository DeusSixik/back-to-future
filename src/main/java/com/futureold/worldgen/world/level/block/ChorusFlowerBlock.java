// Ported from Minecraft 26.3: net.minecraft.world.level.block.ChorusFlowerBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.annotations.Nullable;

public class ChorusFlowerBlock extends Block {
   public static final int DEAD_AGE = 5;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_5;
   private static final VoxelShape SHAPE_BLOCK_SUPPORT = Block.column(14.0, 0.0, 15.0);
   private final Block plant;

   protected ChorusFlowerBlock(final Block plant, final BlockBehaviour.Properties properties) {
      super(properties);
      this.plant = plant;
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return state.getValue(AGE) < 5;
   }

   @Override
   public VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return SHAPE_BLOCK_SUPPORT;
   }

   private static boolean allNeighborsEmpty(final LevelReader level, final BlockPos pos, final @Nullable Direction ignore) {
      for (Direction direction : Direction.Plane.HORIZONTAL) {
         if (direction != ignore && !level.isEmptyBlock(pos.relative(direction))) {
            return false;
         }
      }

      return true;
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
      if (directionToNeighbour != Direction.UP && !state.canSurvive(level, pos)) {
         ticks.scheduleTick(pos, this, 1);
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockState belowState = level.getBlockState(pos.below());
      if (!belowState.is(this.plant) && !belowState.is(BlockTags.SUPPORTS_CHORUS_FLOWER)) {
         if (!belowState.isAir()) {
            return false;
         }

         boolean oneNeighbor = false;

         for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (neighbor.is(this.plant)) {
               if (oneNeighbor) {
                  return false;
               }

               oneNeighbor = true;
            } else if (!neighbor.isAir()) {
               return false;
            }
         }

         return oneNeighbor;
      } else {
         return true;
      }
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(AGE);
   }

   public static void generatePlant(final LevelAccessor level, final BlockPos target, final RandomSource random, final int maxHorizontalSpread) {
      level.setBlock(target, ChorusPlantBlock.getStateWithConnections(level, target, Blocks.CHORUS_PLANT.defaultBlockState()), 2);
      growTreeRecursive(level, target, random, target, maxHorizontalSpread, 0);
   }

   private static void growTreeRecursive(
      final LevelAccessor level, final BlockPos current, final RandomSource random, final BlockPos startPos, final int maxHorizontalSpread, final int depth
   ) {
      Block chorus = Blocks.CHORUS_PLANT;
      int height = random.nextInt(4) + 1;
      if (depth == 0) {
         height++;
      }

      for (int i = 0; i < height; i++) {
         BlockPos target = current.above(i + 1);
         if (!allNeighborsEmpty(level, target, null)) {
            return;
         }

         level.setBlock(target, ChorusPlantBlock.getStateWithConnections(level, target, chorus.defaultBlockState()), 2);
         level.setBlock(target.below(), ChorusPlantBlock.getStateWithConnections(level, target.below(), chorus.defaultBlockState()), 2);
      }

      boolean placedStem = false;
      if (depth < 4) {
         int stems = random.nextInt(4);
         if (depth == 0) {
            stems++;
         }

         for (int i = 0; i < stems; i++) {
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos target = current.above(height).relative(direction);
            if (Math.abs(target.getX() - startPos.getX()) < maxHorizontalSpread
               && Math.abs(target.getZ() - startPos.getZ()) < maxHorizontalSpread
               && level.isEmptyBlock(target)
               && level.isEmptyBlock(target.below())
               && allNeighborsEmpty(level, target, direction.getOpposite())) {
               placedStem = true;
               level.setBlock(target, ChorusPlantBlock.getStateWithConnections(level, target, chorus.defaultBlockState()), 2);
               level.setBlock(
                  target.relative(direction.getOpposite()),
                  ChorusPlantBlock.getStateWithConnections(level, target.relative(direction.getOpposite()), chorus.defaultBlockState()),
                  2
               );
               growTreeRecursive(level, target, random, startPos, maxHorizontalSpread, depth + 1);
            }
         }
      }

      if (!placedStem) {
         level.setBlock(current.above(height), Blocks.CHORUS_FLOWER.defaultBlockState().setValue(AGE, 5), 2);
      }
   }
}
