// Ported from Minecraft 26.3: net.minecraft.world.level.block.KelpBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class KelpBlock extends GrowingPlantHeadBlock implements LiquidBlockContainer {
   private static final double GROW_PER_TICK_PROBABILITY = 0.14;
   private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 9.0);

   protected KelpBlock(final BlockBehaviour.Properties properties) {
      super(properties, Direction.UP, SHAPE, true, 0.14);
   }

   @Override
   protected boolean canGrowInto(final BlockState state) {
      return state.is(Blocks.WATER);
   }

   @Override
   protected Block getBodyBlock() {
      return Blocks.KELP_PLANT;
   }

   @Override
   protected boolean canAttachTo(final BlockState state) {
      return !state.is(BlockTags.CANNOT_SUPPORT_KELP);
   }

   @Override
   public boolean canPlaceLiquid(final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid type) {
      return false;
   }

   @Override
   public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
      return false;
   }

   @Override
   protected int getBlocksToGrowWhenBonemealed(final RandomSource random) {
      return 1;
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      return Fluids.WATER.getSource(false);
   }
}
