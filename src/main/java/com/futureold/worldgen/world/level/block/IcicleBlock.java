// Ported from Minecraft 26.4: net.minecraft.world.level.block.IcicleBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.LightLayer;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;

public class IcicleBlock extends SpeleothemBlock {
   private static final int MAX_GROWING_LENGTH = 4;
   private static final int BREAKS_IF_ABOVE_LIGHT_LEVEL = 4;
   private static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
   private static final List<Direction> ONLY_GROW_STALACTITES = List.of(Direction.DOWN);
   private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK = 0.02F;

   public IcicleBlock(final BlockState blockToGrowOn, final BlockBehaviour.Properties properties) {
      super(blockToGrowOn, properties);
      this.registerDefaultState(this.defaultBlockState().setValue(ATTACHED, false));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(ATTACHED);
   }

   @Override
   protected @LevelEvent.Value int getStalactiteLandingSound() {
      return 1055;
   }

   @Override
   protected int getMaxGrowthLength() {
      return 4;
   }

   @Override
   protected boolean shouldMergeTips() {
      return false;
   }

   @Override
   protected List<Direction> getNaturalGrowthDirections() {
      return ONLY_GROW_STALACTITES;
   }

   private boolean isStartPos(final BlockState state, final LevelReader level, final BlockPos pos) {
      return isStalactiteStartPos(state, level, pos) || isStalagmiteStartPos(state, level, pos);
   }

   private boolean isAboveMeltingBlock(final LevelReader level, final BlockPos pos) {
      return level.getBlockState(pos.below()).is(BlockTags.MELTS_ICICLE_ABOVE) || level.getBlockState(pos.below(2)).is(BlockTags.MELTS_ICICLE_ABOVE);
   }

   private boolean isTooBright(final LevelReader level, final BlockPos pos) {
      return level.getBrightness(LightLayer.BLOCK, pos) > 4;
   }
}
