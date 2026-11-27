// Ported from Minecraft 26.3: net.minecraft.world.level.block.AbstractCandleBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.phys.Vec3;

public abstract class AbstractCandleBlock extends Block {
   public static final int LIGHT_PER_CANDLE = 3;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;

   protected AbstractCandleBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   protected abstract Iterable<Vec3> getParticleOffsets(final BlockState state);

   public static boolean isLit(final BlockState state) {
      return state.hasProperty(LIT) && (state.is(BlockTags.CANDLES) || state.is(BlockTags.CANDLE_CAKES)) && state.getValue(LIT);
   }

   protected boolean canBeLit(final BlockState state) {
      return !state.getValue(LIT);
   }

   private static void setLit(final LevelAccessor level, final BlockState state, final BlockPos pos, final boolean lit) {
      level.setBlock(pos, state.setValue(LIT, lit), 11);
   }
}
