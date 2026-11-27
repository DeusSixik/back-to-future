// Ported from Minecraft 26.3: net.minecraft.util.valueproviders.ConstantInt (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.RandomSource;

public record ConstantInt(int value) implements IntProvider {
   public static final ConstantInt ZERO = new ConstantInt(0);
   public static final MapCodec<ConstantInt> MAP_CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Codec.INT.fieldOf("value").forGetter(ConstantInt::value)).apply(i, ConstantInt::of)
   );

   public static ConstantInt of(final int value) {
      return value == 0 ? ZERO : new ConstantInt(value);
   }

   @Override
   public int sample(final RandomSource random) {
      return this.value;
   }

   @Override
   public int minInclusive() {
      return this.value;
   }

   @Override
   public int maxInclusive() {
      return this.value;
   }

   @Override
   public MapCodec<ConstantInt> codec() {
      return MAP_CODEC;
   }

   @Override
   public String toString() {
      return Integer.toString(this.value);
   }
}
