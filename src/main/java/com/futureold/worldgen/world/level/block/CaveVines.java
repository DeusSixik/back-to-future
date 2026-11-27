// Ported from Minecraft 26.3: net.minecraft.world.level.block.CaveVines (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.function.ToIntFunction;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public interface CaveVines {
   VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);
   BooleanProperty BERRIES = BlockStateProperties.BERRIES;

   static boolean hasGlowBerries(final BlockState state) {
      return state.hasProperty(BERRIES) && state.getValue(BERRIES);
   }

   static ToIntFunction<BlockState> emission(final int lightEmission) {
      return state -> state.getValue(BlockStateProperties.BERRIES) ? lightEmission : 0;
   }
}
