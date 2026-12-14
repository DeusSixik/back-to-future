// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.SculkPatchFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.SculkBehaviour;
import com.futureold.worldgen.world.level.block.SculkSpreader;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public record SculkPatchFeature(int chargeCount, int amountPerCharge, int spreadAttempts, int growthRounds, int spreadRounds) implements Feature {
   public static final MapCodec<SculkPatchFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.intRange(1, 32).fieldOf("charge_count").forGetter(SculkPatchFeature::chargeCount),
            Codec.intRange(1, 500).fieldOf("amount_per_charge").forGetter(SculkPatchFeature::amountPerCharge),
            Codec.intRange(1, 64).fieldOf("spread_attempts").forGetter(SculkPatchFeature::spreadAttempts),
            Codec.intRange(0, 8).fieldOf("growth_rounds").forGetter(SculkPatchFeature::growthRounds),
            Codec.intRange(0, 8).fieldOf("spread_rounds").forGetter(SculkPatchFeature::spreadRounds)
         )
         .apply(i, SculkPatchFeature::new)
   );

   @Override
   public MapCodec<SculkPatchFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      if (!this.canSpreadFrom(level, origin)) {
         return false;
      }

      SculkSpreader spreader = SculkSpreader.createWorldGenSpreader();
      int totalRounds = this.spreadRounds + this.growthRounds;

      for (int round = 0; round < totalRounds; round++) {
         for (int i = 0; i < this.chargeCount; i++) {
            spreader.addCursors(origin, this.amountPerCharge);
         }

         boolean spreadVeins = round < this.spreadRounds;

         for (int i = 0; i < this.spreadAttempts; i++) {
            spreader.updateCursors(level, origin, random, spreadVeins);
         }

         spreader.clear();
      }

      return true;
   }

   private boolean canSpreadFrom(final LevelAccessor level, final BlockPos origin) {
      BlockState start = level.getBlockState(origin);
      if (start.getBlock() instanceof SculkBehaviour) {
         return true;
      } else {
         return !start.isAir() && (!start.is(Blocks.WATER) || !start.getFluidState().isSource())
            ? false
            : Direction.stream().map(origin::relative).anyMatch(pos -> level.getBlockState(pos).isCollisionShapeFullBlock(level, pos));
      }
   }
}
