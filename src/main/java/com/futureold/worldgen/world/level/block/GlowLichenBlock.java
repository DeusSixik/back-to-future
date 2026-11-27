// Ported from Minecraft 26.3: net.minecraft.world.level.block.GlowLichenBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.function.ToIntFunction;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class GlowLichenBlock extends MultifaceSpreadeableBlock implements BonemealableBlock {
   private final MultifaceSpreader spreader = new MultifaceSpreader(this);

   public GlowLichenBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   public static ToIntFunction<BlockState> emission(final int lightEmission) {
      return state -> MultifaceBlock.hasAnyFace(state) ? lightEmission : 0;
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return Direction.stream().anyMatch(face -> this.spreader.canSpreadInAnyDirection(state, level, pos, face.getOpposite()));
   }

   @Override
   protected boolean propagatesSkylightDown(final BlockState state) {
      return state.getFluidState().isEmpty();
   }

   @Override
   public MultifaceSpreader getSpreader() {
      return this.spreader;
   }
}
