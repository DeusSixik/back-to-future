// Ported from Minecraft 26.3: net.minecraft.world.level.block.CauldronBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;

public class CauldronBlock extends AbstractCauldronBlock {
   private static final float RAIN_FILL_CHANCE = 0.05F;
   private static final float POWDER_SNOW_FILL_CHANCE = 0.1F;

   public CauldronBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   public boolean isFull(final BlockState state) {
      return false;
   }

   @Override
   protected boolean canReceiveStalactiteDrip(final Fluid fluid) {
      return true;
   }
}
