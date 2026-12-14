// Ported from Minecraft 26.4: net.minecraft.world.level.block.RailBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.block.state.properties.Property;
import com.futureold.worldgen.world.level.block.state.properties.RailShape;

public class RailBlock extends BaseRailBlock {
   public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE;

   protected RailBlock(final BlockBehaviour.Properties properties) {
      super(false, properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(SHAPE, RailShape.NORTH_SOUTH).setValue(WATERLOGGED, false));
   }

   @Override
   public Property<RailShape> getShapeProperty() {
      return SHAPE;
   }

   @Override
   protected BlockState rotate(final BlockState state, final Rotation rotation) {
      RailShape currentShape = state.getValue(SHAPE);
      RailShape newShape = this.rotate(currentShape, rotation);
      return state.setValue(SHAPE, newShape);
   }

   @Override
   protected BlockState mirror(final BlockState state, final Mirror mirror) {
      RailShape currentShape = state.getValue(SHAPE);
      RailShape newShape = this.mirror(currentShape, mirror);
      return state.setValue(SHAPE, newShape);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(SHAPE, WATERLOGGED);
   }
}
