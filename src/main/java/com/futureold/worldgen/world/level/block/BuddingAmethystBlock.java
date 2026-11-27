// Ported from Minecraft 26.3: net.minecraft.world.level.block.BuddingAmethystBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class BuddingAmethystBlock extends AmethystBlock {
   public static final int GROWTH_CHANCE = 5;
   private static final Direction[] DIRECTIONS = Direction.values();

   public BuddingAmethystBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   public static boolean canClusterGrowAtState(final BlockState state) {
      return state.isAir() || state.is(Blocks.WATER) && state.getFluidState().isFull();
   }
}
