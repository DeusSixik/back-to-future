// Ported from Minecraft 26.4: net.minecraft.world.level.block.NetherrackBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class NetherrackBlock extends Block implements BonemealableBlock {
   public NetherrackBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return !level.getBlockState(pos.above()).propagatesSkylightDown()
         ? false
         : level.findBlocksIn(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)).filterState(blockState -> blockState.is(BlockTags.NYLIUM)).anyMatched();
   }

   @Override
   public BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.NEIGHBOR_SPREADER;
   }
}
