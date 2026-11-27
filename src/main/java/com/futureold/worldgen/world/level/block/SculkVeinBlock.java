// Ported from Minecraft 26.3: net.minecraft.world.level.block.SculkVeinBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Collection;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.level.material.FluidState;

public class SculkVeinBlock extends MultifaceSpreadeableBlock implements SculkBehaviour {
   private final MultifaceSpreader veinSpreader = new MultifaceSpreader(new SculkVeinBlock.SculkVeinSpreaderConfig(MultifaceSpreader.DEFAULT_SPREAD_ORDER));
   private final MultifaceSpreader sameSpaceSpreader = new MultifaceSpreader(
      new SculkVeinBlock.SculkVeinSpreaderConfig(MultifaceSpreader.SpreadType.SAME_POSITION)
   );

   public SculkVeinBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   public MultifaceSpreader getSpreader() {
      return this.veinSpreader;
   }

   public MultifaceSpreader getSameSpaceSpreader() {
      return this.sameSpaceSpreader;
   }

   public static boolean regrow(final LevelAccessor level, final BlockPos pos, final BlockState existing, final Collection<Direction> faces) {
      boolean hasAtLeastOneFace = false;
      BlockState newState = Blocks.SCULK_VEIN.defaultBlockState();

      for (Direction face : faces) {
         if (canAttachTo(level, pos, face)) {
            newState = newState.setValue(getFaceProperty(face), true);
            hasAtLeastOneFace = true;
         }
      }

      if (!hasAtLeastOneFace) {
         return false;
      }

      if (!existing.getFluidState().isEmpty()) {
         newState = newState.setValue(MultifaceBlock.WATERLOGGED, true);
      }

      level.setBlockAndUpdate(pos, newState);
      return true;
   }

   @Override
   public void onDischarged(final LevelAccessor level, BlockState state, final BlockPos pos, final RandomSource random) {
      if (state.is(this)) {
         for (Direction dir : DIRECTIONS) {
            BooleanProperty sideProperty = getFaceProperty(dir);
            if (state.getValue(sideProperty) && level.getBlockState(pos.relative(dir)).is(Blocks.SCULK)) {
               state = state.setValue(sideProperty, false);
            }
         }

         if (!hasAnyFace(state)) {
            FluidState fluidState = level.getFluidState(pos);
            state = (fluidState.isEmpty() ? Blocks.AIR : Blocks.WATER).defaultBlockState();
         }

         level.setBlockAndUpdate(pos, state);
         SculkBehaviour.super.onDischarged(level, state, pos, random);
      }
   }

   public static boolean hasSubstrateAccess(final LevelAccessor level, final BlockState state, final BlockPos pos) {
      if (!state.is(Blocks.SCULK_VEIN)) {
         return false;
      }

      for (Direction direction : DIRECTIONS) {
         if (hasFace(state, direction) && level.getBlockState(pos.relative(direction)).is(BlockTags.SCULK_REPLACEABLE)) {
            return true;
         }
      }

      return false;
   }

   private class SculkVeinSpreaderConfig extends MultifaceSpreader.DefaultSpreaderConfig {
      private final MultifaceSpreader.SpreadType[] spreadTypes;

      public SculkVeinSpreaderConfig(final MultifaceSpreader.SpreadType... spreadTypes) {
         super(SculkVeinBlock.this);
         this.spreadTypes = spreadTypes;
      }

      @Override
      public boolean stateCanBeReplaced(
         final BlockGetter level, final BlockPos sourcePos, final BlockPos placementPos, final Direction placementDirection, final BlockState existingState
      ) {
         BlockState againstState = level.getBlockState(placementPos.relative(placementDirection));{
            return false;
         }
      }

      @Override
      public MultifaceSpreader.SpreadType[] getSpreadTypes() {
         return this.spreadTypes;
      }

      @Override
      public boolean isOtherBlockValidAsSource(final BlockState state) {
         return !state.is(Blocks.SCULK_VEIN);
      }
   }
}
