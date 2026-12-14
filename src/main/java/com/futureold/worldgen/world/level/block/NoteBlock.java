// Ported from Minecraft 26.4: net.minecraft.world.level.block.NoteBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.block.state.properties.NoteBlockInstrument;

public class NoteBlock extends Block {
   public static final NoteBlockInstrument DEFAULT_INSTRUMENT = NoteBlockInstrument.HARP;
   public static final EnumProperty<NoteBlockInstrument> INSTRUMENT = BlockStateProperties.NOTEBLOCK_INSTRUMENT;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final IntegerProperty NOTE = BlockStateProperties.NOTE;
   public static final int NOTE_VOLUME = 3;

   public NoteBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(INSTRUMENT, DEFAULT_INSTRUMENT).setValue(NOTE, 0).setValue(POWERED, false));
   }

   private BlockState setInstrument(final LevelReader level, final BlockPos position, final BlockState state) {
      NoteBlockInstrument instrumentAbove = level.getBlockState(position.above()).instrument();
      if (instrumentAbove.worksAboveNoteBlock()) {
         return state.setValue(INSTRUMENT, instrumentAbove);
      }

      NoteBlockInstrument instrumentBelow = level.getBlockState(position.below()).instrument();
      NoteBlockInstrument newBelow = instrumentBelow.worksAboveNoteBlock() ? DEFAULT_INSTRUMENT : instrumentBelow;
      return state.setValue(INSTRUMENT, newBelow);
   }

   @Override
   protected BlockState updateShape(
      final BlockState state,
      final LevelReader level,
      final ScheduledTickAccess ticks,
      final BlockPos pos,
      final Direction directionToNeighbour,
      final BlockPos neighbourPos,
      final BlockState neighbourState,
      final RandomSource random
   ) {
      boolean neighborDirectionSetsInstrument = directionToNeighbour.getAxis() == Direction.Axis.Y;
      return neighborDirectionSetsInstrument
         ? this.setInstrument(level, pos, state)
         : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   public static float getPitchFromNote(final int twoOctaveRangeNote) {
      return (float)Math.pow(2.0, (twoOctaveRangeNote - 12) / 12.0);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(INSTRUMENT, POWERED, NOTE);
   }
}
