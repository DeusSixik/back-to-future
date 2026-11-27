// Ported from Minecraft 26.3: net.minecraft.util.valueproviders.UniformFloat (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;

public record UniformFloat(float min, float max) implements FloatProvider {
   public static final MapCodec<UniformFloat> MAP_CODEC = RecordCodecBuilder.<UniformFloat>mapCodec(
         i -> i.group(Codec.FLOAT.fieldOf("min_inclusive").forGetter(UniformFloat::min), Codec.FLOAT.fieldOf("max_exclusive").forGetter(UniformFloat::max))
            .apply(i, UniformFloat::new)
      )
      .validate(u -> u.max <= u.min ? DataResult.error(() -> "Max must be larger than min, min: " + u.min + ", max: " + u.max) : DataResult.success(u));

   public static UniformFloat of(final float min, final float max) {
      if (max <= min) {
         throw new IllegalArgumentException("Max must exceed min");
      } else {
         return new UniformFloat(min, max);
      }
   }

   @Override
   public float sample(final RandomSource random) {
      return Mth.randomBetween(random, this.min, this.max);
   }

   @Override
   public MapCodec<UniformFloat> codec() {
      return MAP_CODEC;
   }

   @Override
   public String toString() {
      return "[" + this.min + "-" + this.max + "]";
   }
}
