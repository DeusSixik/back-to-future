// Ported from Minecraft 26.3: net.minecraft.world.level.block.NyliumBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.lighting.LightEngine;

public class NyliumBlock extends Block implements BonemealableBlock {
   protected NyliumBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   private static boolean canBeNylium(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos above = pos.above();
      BlockState aboveState = level.getBlockState(above);
      int lightDampeningTopFace = LightEngine.getLightDampeningInto(state, aboveState, Direction.UP, aboveState.getLightDampening());
      return lightDampeningTopFace < 15;
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return level.getBlockState(pos.above()).isAir() && level.isInsideBuildHeight(pos.above());
   }

   @Override
   public BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.NEIGHBOR_SPREADER;
   }
}
