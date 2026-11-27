// Ported from Minecraft 26.3: net.minecraft.world.level.block.CropBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class CropBlock extends VegetationBlock implements BonemealableBlock {
   public static final int MAX_AGE = 7;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
   private static final VoxelShape[] SHAPES = Block.boxes(7, age -> Block.column(16.0, 0.0, 2 + age * 2));

   protected CropBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(this.getAgeProperty(), 0));
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPES[this.getAge(state)];
   }

   @Override
   protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return state.is(BlockTags.SUPPORTS_CROPS);
   }

   protected IntegerProperty getAgeProperty() {
      return AGE;
   }

   public int getMaxAge() {
      return 7;
   }

   public int getAge(final BlockState state) {
      return state.getValue(this.getAgeProperty());
   }

   public BlockState getStateForAge(final int age) {
      return this.defaultBlockState().setValue(this.getAgeProperty(), age);
   }

   public final boolean isMaxAge(final BlockState state) {
      return this.getAge(state) >= this.getMaxAge();
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return !this.isMaxAge(state);
   }

   protected static float getGrowthSpeed(final Block type, final BlockGetter level, final BlockPos pos) {
      float speed = 1.0F;
      BlockPos below = pos.below();

      for (int xx = -1; xx <= 1; xx++) {
         for (int zz = -1; zz <= 1; zz++) {
            float blockSpeed = 0.0F;
            BlockState blockState = level.getBlockState(below.offset(xx, 0, zz));
            if (blockState.is(BlockTags.GROWS_CROPS)) {
               blockSpeed = 1.0F;
               if (blockState.getValueOrElse(FarmlandBlock.MOISTURE, 0) > 0) {
                  blockSpeed = 3.0F;
               }
            }

            if (xx != 0 || zz != 0) {
               blockSpeed /= 4.0F;
            }

            speed += blockSpeed;
         }
      }

      BlockPos north = pos.north();
      BlockPos south = pos.south();
      BlockPos west = pos.west();
      BlockPos east = pos.east();
      boolean horizontal = level.getBlockState(west).is(type) || level.getBlockState(east).is(type);
      boolean vertical = level.getBlockState(north).is(type) || level.getBlockState(south).is(type);
      if (horizontal && vertical) {
         speed /= 2.0F;
      } else {
         boolean diagonal = level.getBlockState(west.north()).is(type)
            || level.getBlockState(east.north()).is(type)
            || level.getBlockState(east.south()).is(type)
            || level.getBlockState(west.south()).is(type);
         if (diagonal) {
            speed /= 2.0F;
         }
      }

      return speed;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return hasSufficientLight(level, pos) && super.canSurvive(state, level, pos);
   }

   protected static boolean hasSufficientLight(final LevelReader level, final BlockPos pos) {
      return level.getRawBrightness(pos, 0) >= 8;
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return !this.isMaxAge(state);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(AGE);
   }
}
