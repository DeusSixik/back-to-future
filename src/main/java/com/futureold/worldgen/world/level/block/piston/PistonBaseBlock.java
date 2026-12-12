// Ported from Minecraft 26.3: net.minecraft.world.level.block.piston.PistonBaseBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.piston;

import java.util.Map;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.DirectionalBlock;
import com.futureold.worldgen.world.level.block.Mirror;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class PistonBaseBlock extends DirectionalBlock {
   public static final BooleanProperty EXTENDED = BlockStateProperties.EXTENDED;
   public static final int TRIGGER_EXTEND = 0;
   public static final int TRIGGER_CONTRACT = 1;
   public static final int TRIGGER_DROP = 2;
   public static final int PLATFORM_THICKNESS = 4;
   private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateAll(Block.boxZ(16.0, 4.0, 16.0));
   private final boolean isSticky;

   public PistonBaseBlock(final boolean isSticky, final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENDED, false));
      this.isSticky = isSticky;
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return state.getValue(EXTENDED) ? SHAPES.get(state.getValue(FACING)) : Shapes.block();
   }

   @Override
   protected BlockState rotate(final BlockState state, final Rotation rotation) {
      return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
   }

   @Override
   protected BlockState mirror(final BlockState state, final Mirror mirror) {
      return state.rotate(mirror.getRotation(state.getValue(FACING)));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING, EXTENDED);
   }

   @Override
   protected boolean useShapeForLightOcclusion(final BlockState state) {
      return state.getValue(EXTENDED);
   }
}
