// Ported from Minecraft 26.4: net.minecraft.world.level.block.IceBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class IceBlock extends HalfTransparentBlock {
   public IceBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   public BlockState meltsInto() {
      return Blocks.WATER.defaultBlockState();
   }

   @Override
   protected boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
      return neighborState.is(BlockTags.FACE_OCCLUDING_ICE_BLOCKS) ? true : super.skipRendering(state, neighborState, direction);
   }
}
