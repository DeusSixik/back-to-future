// Ported from Minecraft 26.4: net.minecraft.world.level.block.BaseFireBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public abstract class BaseFireBlock extends Block {
   private static final int SECONDS_ON_FIRE = 8;
   private static final int MIN_FIRE_TICKS_TO_ADD = 1;
   private static final int MAX_FIRE_TICKS_TO_ADD = 3;
   private final float fireDamage;
   protected static final VoxelShape SHAPE = Block.column(16.0, 0.0, 1.0);

   public BaseFireBlock(final BlockBehaviour.Properties properties, final float fireDamage) {
      super(properties);
      this.fireDamage = fireDamage;
   }

   public static BlockState getState(final BlockGetter level, final BlockPos pos) {
      BlockPos below = pos.below();
      BlockState belowState = level.getBlockState(below);
      return SoulFireBlock.canSurviveOnBlock(belowState) ? Blocks.SOUL_FIRE.defaultBlockState() : ((FireBlock)Blocks.FIRE).getStateForPlacement(level, pos);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE;
   }

   protected abstract boolean canBurn(final BlockState state);
}
