// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.SpringFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.material.FluidState;

public record SpringFeature(FluidState state, boolean requiresBlockBelow, int rockCount, int holeCount, HolderSet<Block> validBlocks) implements Feature {
   public static final MapCodec<SpringFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            FluidState.CODEC.fieldOf("state").forGetter(SpringFeature::state),
            Codec.BOOL.optionalFieldOf("requires_block_below", true).forGetter(SpringFeature::requiresBlockBelow),
            Codec.INT.optionalFieldOf("rock_count", 4).forGetter(SpringFeature::rockCount),
            Codec.INT.optionalFieldOf("hole_count", 1).forGetter(SpringFeature::holeCount),
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("valid_blocks").forGetter(SpringFeature::validBlocks)
         )
         .apply(i, SpringFeature::new)
   );

   @Override
   public MapCodec<SpringFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      if (!level.getBlockState(origin.above()).is(this.validBlocks)) {
         return false;
      }

      if (this.requiresBlockBelow && !level.getBlockState(origin.below()).is(this.validBlocks)) {
         return false;
      }

      BlockState currentState = level.getBlockState(origin);
      if (!currentState.isAir() && !currentState.is(this.validBlocks)) {
         return false;
      }

      int placed = 0;
      int rockCount = 0;
      if (level.getBlockState(origin.west()).is(this.validBlocks)) {
         rockCount++;
      }

      if (level.getBlockState(origin.east()).is(this.validBlocks)) {
         rockCount++;
      }

      if (level.getBlockState(origin.north()).is(this.validBlocks)) {
         rockCount++;
      }

      if (level.getBlockState(origin.south()).is(this.validBlocks)) {
         rockCount++;
      }

      if (level.getBlockState(origin.below()).is(this.validBlocks)) {
         rockCount++;
      }

      int holeCount = 0;
      if (level.isEmptyBlock(origin.west())) {
         holeCount++;
      }

      if (level.isEmptyBlock(origin.east())) {
         holeCount++;
      }

      if (level.isEmptyBlock(origin.north())) {
         holeCount++;
      }

      if (level.isEmptyBlock(origin.south())) {
         holeCount++;
      }

      if (level.isEmptyBlock(origin.below())) {
         holeCount++;
      }

      if (rockCount == this.rockCount && holeCount == this.holeCount) {
         level.setBlock(origin, this.state.createLegacyBlock(), 2);
         level.scheduleTick(origin, this.state.getType(), 0);
         placed++;
      }

      return placed > 0;
   }
}
