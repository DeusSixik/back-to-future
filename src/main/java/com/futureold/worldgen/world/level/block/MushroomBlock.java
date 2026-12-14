// Ported from Minecraft 26.4: net.minecraft.world.level.block.MushroomBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class MushroomBlock extends VegetationBlock implements BonemealableBlock {
   private static final int SEARCH_RADIUS = 4;
   private static final int MAX_NEIGHBORS_TO_GROW = 4;
   private static final VoxelShape SHAPE = Block.column(6.0, 0.0, 6.0);
   private final ResourceKey<Feature> feature;

   public MushroomBlock(final ResourceKey<Feature> feature, final BlockBehaviour.Properties properties) {
      super(properties);
      this.feature = feature;
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return canSupportCenter(level, pos);
   }

   @VisibleForTesting
   public static boolean canSpreadTo(final LevelReader level, final BlockPos pos) {
      if (!level.isEmptyBlock(pos)) {
         return false;
      } else {
         BlockPos belowPos = pos.below();
         BlockState below = level.getBlockState(belowPos);
         if (below.is(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT)) {
            return true;
         } else {
            return level.getRawBrightness(pos, 0) >= 13 ? false : canSupportCenter(level, pos);
         }
      }
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {{
         return false;
      }
   }

   protected static boolean canSupportCenter(final LevelReader level, final BlockPos pos) {
      return canSupportCenter(level, pos.below(), Direction.UP);
   }
}
