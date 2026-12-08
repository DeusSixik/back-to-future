// Ported from Minecraft 26.3: net.minecraft.world.level.block.JigsawBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.FrontAndTop;
import com.futureold.worldgen.world.level.block.entity.JigsawBlockEntity;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class JigsawBlock extends Block implements GameMasterBlock {
   public static final EnumProperty<FrontAndTop> ORIENTATION = BlockStateProperties.ORIENTATION;

   protected JigsawBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(ORIENTATION, FrontAndTop.NORTH_UP));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(ORIENTATION);
   }

   @Override
   protected BlockState rotate(final BlockState state, final Rotation rotation) {
      return state.setValue(ORIENTATION, rotation.rotation().rotate(state.getValue(ORIENTATION)));
   }

   @Override
   protected BlockState mirror(final BlockState state, final Mirror mirror) {
      return state.setValue(ORIENTATION, mirror.rotation().rotate(state.getValue(ORIENTATION)));
   }

   public static boolean canAttach(final StructureTemplate.JigsawBlockInfo source, final StructureTemplate.JigsawBlockInfo target) {
      Direction sourceFront = getFrontFacing(source.state());
      Direction targetFront = getFrontFacing(target.state());
      Direction sourceTop = getTopFacing(source.state());
      Direction targetTop = getTopFacing(target.state());
      JigsawBlockEntity.JointType jointType = source.jointType();
      boolean rollable = jointType == JigsawBlockEntity.JointType.ROLLABLE;
      return sourceFront == targetFront.getOpposite()
         && (rollable || sourceTop == targetTop)
         && (target.name() == null || source.target().equals(target.name()));
   }

   public static Direction getFrontFacing(final BlockState state) {
      return state.getValue(ORIENTATION).front();
   }

   public static Direction getTopFacing(final BlockState state) {
      return state.getValue(ORIENTATION).top();
   }
}
