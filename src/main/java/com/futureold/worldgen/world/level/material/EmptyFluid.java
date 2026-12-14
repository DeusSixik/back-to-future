// Ported from Minecraft 26.4: net.minecraft.world.level.material.EmptyFluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.Vec3;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class EmptyFluid extends Fluid {
   protected EmptyFluid(final Fluid.Properties properties) {
      super(properties);
   }

   @Override
   public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
      return true;
   }

   @Override
   public Vec3 getFlow(final BlockGetter level, final BlockPos pos, final FluidState fluidState) {
      return Vec3.ZERO;
   }

   @Override
   public int getTickDelay(final LevelReader level) {
      return 0;
   }

   @Override
   protected boolean isEmpty() {
      return true;
   }

   @Override
   public float getHeight(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
      return 0.0F;
   }

   @Override
   public float getOwnHeight(final FluidState fluidState) {
      return 0.0F;
   }

   @Override
   protected BlockState createLegacyBlock(final FluidState fluidState) {
      return Blocks.AIR.defaultBlockState();
   }

   @Override
   public boolean isSource(final FluidState fluidState) {
      return false;
   }

   @Override
   public boolean isFalling(final FluidState fluidState) {
      return false;
   }

   @Override
   public int getAmount(final FluidState fluidState) {
      return 0;
   }

   @Override
   public VoxelShape getShape(final FluidState state, final BlockGetter level, final BlockPos pos) {
      return Shapes.empty();
   }
}
