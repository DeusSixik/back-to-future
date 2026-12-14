// Ported from Minecraft 26.4: net.minecraft.world.level.block.DirectionalBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;

public abstract class DirectionalBlock extends Block {
   public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

   protected DirectionalBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }
}
