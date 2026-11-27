// Ported from Minecraft 26.3: net.minecraft.util.valueproviders.ClampedInt (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;

public record ClampedInt(IntProvider source, int minInclusive, int maxInclusive) implements IntProvider {
   public static final MapCodec<ClampedInt> MAP_CODEC = RecordCodecBuilder.<ClampedInt>mapCodec(
         i -> i.group(
               IntProviders.CODEC.fieldOf("source").forGetter(ClampedInt::source),
               Codec.INT.fieldOf("min_inclusive").forGetter(ClampedInt::minInclusive),
               Codec.INT.fieldOf("max_inclusive").forGetter(ClampedInt::maxInclusive)
            )
            .apply(i, ClampedInt::new)
      )
      .validate(
         u -> u.maxInclusive < u.minInclusive
            ? DataResult.error(() -> "Max must be at least min, min_inclusive: " + u.minInclusive + ", max_inclusive: " + u.maxInclusive)
            : DataResult.success(u)
      );

   public static ClampedInt of(final IntProvider source, final int minInclusive, final int maxInclusive) {
      return new ClampedInt(source, minInclusive, maxInclusive);
   }

   @Override
   public int sample(final RandomSource random) {
      return Mth.clamp(this.source.sample(random), this.minInclusive, this.maxInclusive);
   }

   @Override
   public int minInclusive() {
      return Math.max(this.minInclusive, this.source.minInclusive());
   }

   @Override
   public int maxInclusive() {
      return Math.min(this.maxInclusive, this.source.maxInclusive());
   }

   @Override
   public MapCodec<ClampedInt> codec() {
      return MAP_CODEC;
   }
}
