// Ported from Minecraft 26.4: net.minecraft.world.level.block.GrowingPlantBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public abstract class GrowingPlantBlock extends Block {
   protected final Direction growthDirection;
   protected final boolean scheduleFluidTicks;
   protected final VoxelShape shape;

   protected GrowingPlantBlock(
      final BlockBehaviour.Properties properties, final Direction growthDirection, final VoxelShape shape, final boolean scheduleFluidTicks
   ) {
      super(properties);
      this.growthDirection = growthDirection;
      this.shape = shape;
      this.scheduleFluidTicks = scheduleFluidTicks;
   }

   public BlockState getStateForPlacement(final RandomSource random) {
      return this.defaultBlockState();
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos attachedToPos = pos.relative(this.growthDirection.getOpposite());
      BlockState attachedToState = level.getBlockState(attachedToPos);
      return !this.canAttachTo(attachedToState)
         ? false
         : attachedToState.is(this.getHeadBlock())
            || attachedToState.is(this.getBodyBlock())
            || attachedToState.isFaceSturdy(level, attachedToPos, this.growthDirection);
   }

   protected boolean canAttachTo(final BlockState state) {
      return true;
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.shape;
   }

   protected abstract GrowingPlantHeadBlock getHeadBlock();

   protected abstract Block getBodyBlock();
}
