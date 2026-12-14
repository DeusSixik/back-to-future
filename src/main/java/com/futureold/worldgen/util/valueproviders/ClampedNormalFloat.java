// Ported from Minecraft 26.4: net.minecraft.util.valueproviders.ClampedNormalFloat (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;

public record ClampedNormalFloat(float mean, float deviation, float min, float max) implements FloatProvider {
   public static final MapCodec<ClampedNormalFloat> MAP_CODEC = RecordCodecBuilder.<ClampedNormalFloat>mapCodec(
         i -> i.group(
               Codec.FLOAT.fieldOf("mean").forGetter(ClampedNormalFloat::mean),
               Codec.FLOAT.fieldOf("deviation").forGetter(ClampedNormalFloat::deviation),
               Codec.FLOAT.fieldOf("min").forGetter(ClampedNormalFloat::min),
               Codec.FLOAT.fieldOf("max").forGetter(ClampedNormalFloat::max)
            )
            .apply(i, ClampedNormalFloat::new)
      )
      .validate(c -> c.max < c.min ? DataResult.error(() -> "Max must be larger than min: [" + c.min + ", " + c.max + "]") : DataResult.success(c));

   public static ClampedNormalFloat of(final float mean, final float deviation, final float min, final float max) {
      return new ClampedNormalFloat(mean, deviation, min, max);
   }

   @Override
   public float sample(final RandomSource random) {
      return sample(random, this.mean, this.deviation, this.min, this.max);
   }

   public static float sample(final RandomSource random, final float mean, final float deviation, final float min, final float max) {
      return Math.clamp(Mth.normal(random, mean, deviation), min, max);
   }

   @Override
   public MapCodec<ClampedNormalFloat> codec() {
      return MAP_CODEC;
   }

   @Override
   public String toString() {
      return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.min + "-" + this.max + "]";
   }
}
