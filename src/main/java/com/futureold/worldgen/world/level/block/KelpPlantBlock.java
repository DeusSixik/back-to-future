// Ported from Minecraft 26.3: net.minecraft.world.level.block.KelpPlantBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.annotations.Nullable;

public class KelpPlantBlock extends GrowingPlantBodyBlock implements LiquidBlockContainer {
   protected KelpPlantBlock(final BlockBehaviour.Properties properties) {
      super(properties, Direction.UP, Shapes.block(), true);
   }

   @Override
   protected GrowingPlantHeadBlock getHeadBlock() {
      return (GrowingPlantHeadBlock)Blocks.KELP;
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      return Fluids.WATER.getSource(false);
   }

   @Override
   protected boolean canAttachTo(final BlockState state) {
      return this.getHeadBlock().canAttachTo(state);
   }

   @Override
   public boolean canPlaceLiquid(final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid type) {
      return false;
   }

   @Override
   public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
      return false;
   }
}
