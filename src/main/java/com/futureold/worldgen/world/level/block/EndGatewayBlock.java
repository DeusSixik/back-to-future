// Ported from Minecraft 26.4: net.minecraft.world.level.block.EndGatewayBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;

public class EndGatewayBlock extends BaseEntityBlock {
   protected EndGatewayBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
      return false;
   }
}
