// Ported from Minecraft 26.3: net.minecraft.world.level.block.AbstractSkullBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;

public abstract class AbstractSkullBlock extends BaseEntityBlock {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private final SkullBlock.Type type;

   public AbstractSkullBlock(final SkullBlock.Type type, final BlockBehaviour.Properties properties) {
      super(properties);
      this.type = type;
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
   }

   public SkullBlock.Type getType() {
      return this.type;
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(POWERED);
   }
}
