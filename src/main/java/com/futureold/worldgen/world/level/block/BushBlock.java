// Ported from Minecraft 26.3: net.minecraft.world.level.block.BushBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class BushBlock extends VegetationBlock implements BonemealableBlock {
   public static final int DEFAULT_SHAPE_HEIGHT = 13;
   private final VoxelShape shape;
   private final int shapeHeight;

   protected BushBlock(final BlockBehaviour.Properties properties) {
      this(properties, 13);
   }

   protected BushBlock(final BlockBehaviour.Properties properties, final int shapeHeight) {
      super(properties);
      this.shapeHeight = shapeHeight;
      this.shape = Block.column(16.0, 0.0, shapeHeight);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.shape;
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return BonemealableBlock.hasSpreadableNeighbourPos(level, pos, state);
   }
}
