// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.heightproviders.VeryBiasedToBottomHeight (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.heightproviders;

import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.WorldGenerationContext;
import com.futureold.worldgen.logging.Logger;

public class VeryBiasedToBottomHeight extends HeightProvider {
   public static final MapCodec<VeryBiasedToBottomHeight> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(u -> u.minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(u -> u.maxInclusive),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("inner", 1).forGetter(u -> u.inner)
         )
         .apply(i, VeryBiasedToBottomHeight::new)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final VerticalAnchor minInclusive;
   private final VerticalAnchor maxInclusive;
   private final int inner;

   private VeryBiasedToBottomHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int inner) {
      this.minInclusive = minInclusive;
      this.maxInclusive = maxInclusive;
      this.inner = inner;
   }

   public static VeryBiasedToBottomHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int offset) {
      return new VeryBiasedToBottomHeight(minInclusive, maxInclusive, offset);
   }

   @Override
   public int sample(final RandomSource random, final WorldGenerationContext context) {
      int min = this.minInclusive.resolveY(context);
      int max = this.maxInclusive.resolveY(context);
      if (max - min - this.inner + 1 <= 0) {
         LOGGER.warn("Empty height range: {}", this);
         return min;
      } else {
         int upperInclusive = Mth.nextInt(random, min + this.inner, max);
         int biasedUpperInclusive = Mth.nextInt(random, min, upperInclusive - 1);
         return Mth.nextInt(random, min, biasedUpperInclusive - 1 + this.inner);
      }
   }

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.VERY_BIASED_TO_BOTTOM;
   }

   @Override
   public String toString() {
      return "biased[" + this.minInclusive + "-" + this.maxInclusive + " inner: " + this.inner + "]";
   }
}
