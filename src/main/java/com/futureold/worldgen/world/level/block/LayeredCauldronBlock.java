// Ported from Minecraft 26.3: net.minecraft.world.level.block.LayeredCauldronBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class LayeredCauldronBlock extends AbstractCauldronBlock {
   public static final int MIN_FILL_LEVEL = 1;
   public static final int MAX_FILL_LEVEL = 3;
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;
   private static final int BASE_CONTENT_HEIGHT = 6;
   private static final double HEIGHT_PER_LEVEL = 3.0;
   private static final VoxelShape[] FILLED_SHAPES = Util.make(
      () -> Block.boxes(2, level -> Shapes.or(AbstractCauldronBlock.SHAPE, Block.column(12.0, 4.0, getPixelContentHeight(level + 1))))
   );
   private final Biome.Precipitation precipitationType;

   public LayeredCauldronBlock(final Biome.Precipitation precipitationType, final BlockBehaviour.Properties properties) {
      super(properties);
      this.precipitationType = precipitationType;
      this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 1));
   }

   @Override
   public boolean isFull(final BlockState state) {
      return state.getValue(LEVEL) == 3;
   }

   @Override
   protected boolean canReceiveStalactiteDrip(final Fluid fluid) {
      return fluid == Fluids.WATER && this.precipitationType == Biome.Precipitation.RAIN;
   }

   @Override
   protected double getContentHeight(final BlockState state) {
      return getPixelContentHeight(state.getValue(LEVEL)) / 16.0;
   }

   private static double getPixelContentHeight(final int level) {
      return 6.0 + level * 3.0;
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(LEVEL);
   }
}
