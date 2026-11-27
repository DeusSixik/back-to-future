// Ported from Minecraft 26.3: net.minecraft.world.level.block.SaplingBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.grower.TreeGrower;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class SaplingBlock extends VegetationBlock implements BonemealableBlock {
   public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
   public static final int BRIGHTNESS_FOR_SAPLING_GROWTH = 9;
   public static final int TICK_CHANCE_FOR_SAPLING_GROWTH = 7;
   private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 12.0);
   protected final TreeGrower treeGrower;

   protected SaplingBlock(final TreeGrower treeGrower, final BlockBehaviour.Properties properties) {
      super(properties);
      this.treeGrower = treeGrower;
      this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE;
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {{
         return false;
      }
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(STAGE);
   }
}
