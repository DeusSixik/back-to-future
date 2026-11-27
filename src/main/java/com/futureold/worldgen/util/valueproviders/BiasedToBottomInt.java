// Ported from Minecraft 26.3: net.minecraft.util.valueproviders.BiasedToBottomInt (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.RandomSource;

public record BiasedToBottomInt(int minInclusive, int maxInclusive) implements IntProvider {
   public static final MapCodec<BiasedToBottomInt> MAP_CODEC = RecordCodecBuilder.<BiasedToBottomInt>mapCodec(
         i -> i.group(
               Codec.INT.fieldOf("min_inclusive").forGetter(BiasedToBottomInt::minInclusive),
               Codec.INT.fieldOf("max_inclusive").forGetter(BiasedToBottomInt::maxInclusive)
            )
            .apply(i, BiasedToBottomInt::new)
      )
      .validate(
         u -> u.maxInclusive < u.minInclusive
            ? DataResult.error(() -> "Max must be at least min, min_inclusive: " + u.minInclusive + ", max_inclusive: " + u.maxInclusive)
            : DataResult.success(u)
      );

   public static BiasedToBottomInt of(final int minInclusive, final int maxInclusive) {
      return new BiasedToBottomInt(minInclusive, maxInclusive);
   }

   @Override
   public int sample(final RandomSource random) {
      return this.minInclusive + random.nextInt(random.nextInt(this.maxInclusive - this.minInclusive + 1) + 1);
   }

   @Override
   public MapCodec<BiasedToBottomInt> codec() {
      return MAP_CODEC;
   }

   @Override
   public String toString() {
      return "[" + this.minInclusive + "-" + this.maxInclusive + "]";
   }
}
