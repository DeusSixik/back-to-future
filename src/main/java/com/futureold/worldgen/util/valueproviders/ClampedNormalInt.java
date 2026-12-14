// Ported from Minecraft 26.4: net.minecraft.util.valueproviders.ClampedNormalInt (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;

public record ClampedNormalInt(float mean, float deviation, int minInclusive, int maxInclusive) implements IntProvider {
   public static final MapCodec<ClampedNormalInt> MAP_CODEC = RecordCodecBuilder.<ClampedNormalInt>mapCodec(
         i -> i.group(
               Codec.FLOAT.fieldOf("mean").forGetter(ClampedNormalInt::mean),
               Codec.FLOAT.fieldOf("deviation").forGetter(ClampedNormalInt::deviation),
               Codec.INT.fieldOf("min_inclusive").forGetter(ClampedNormalInt::minInclusive),
               Codec.INT.fieldOf("max_inclusive").forGetter(ClampedNormalInt::maxInclusive)
            )
            .apply(i, ClampedNormalInt::new)
      )
      .validate(
         c -> c.maxInclusive < c.minInclusive
            ? DataResult.error(() -> "Max must be larger than min: [" + c.minInclusive + ", " + c.maxInclusive + "]")
            : DataResult.success(c)
      );

   public static ClampedNormalInt of(final float mean, final float deviation, final int minInclusive, final int maxInclusive) {
      return new ClampedNormalInt(mean, deviation, minInclusive, maxInclusive);
   }

   @Override
   public int sample(final RandomSource random) {
      return sample(random, this.mean, this.deviation, this.minInclusive, this.maxInclusive);
   }

   public static int sample(final RandomSource random, final float mean, final float deviation, final float minInclusive, final float maxInclusive) {
      return (int)Math.clamp(Mth.normal(random, mean, deviation), minInclusive, maxInclusive);
   }

   @Override
   public MapCodec<ClampedNormalInt> codec() {
      return MAP_CODEC;
   }

   @Override
   public String toString() {
      return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.minInclusive + "-" + this.maxInclusive + "]";
   }
}
