// Ported from Minecraft 26.3: net.minecraft.world.level.block.FireflyBushBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class FireflyBushBlock extends VegetationBlock implements BonemealableBlock {
   private static final double FIREFLY_CHANCE_PER_TICK = 0.7;
   private static final double FIREFLY_HORIZONTAL_RANGE = 10.0;
   private static final double FIREFLY_VERTICAL_RANGE = 5.0;
   private static final int FIREFLY_SPAWN_MAX_BRIGHTNESS_LEVEL = 13;
   private static final int FIREFLY_AMBIENT_SOUND_CHANCE_ONE_IN = 30;

   public FireflyBushBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return BonemealableBlock.hasSpreadableNeighbourPos(level, pos, state);
   }
}
