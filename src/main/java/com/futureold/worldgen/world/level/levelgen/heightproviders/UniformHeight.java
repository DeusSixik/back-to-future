// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.heightproviders.UniformHeight (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.heightproviders;

import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.fastutil.longs.LongOpenHashSet;
import com.futureold.worldgen.fastutil.longs.LongSet;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.WorldGenerationContext;
import com.futureold.worldgen.logging.Logger;

public class UniformHeight extends HeightProvider {
   public static final MapCodec<UniformHeight> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(u -> u.minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(u -> u.maxInclusive)
         )
         .apply(i, UniformHeight::new)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final VerticalAnchor minInclusive;
   private final VerticalAnchor maxInclusive;
   private final LongSet warnedFor = new LongOpenHashSet();

   private UniformHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
      this.minInclusive = minInclusive;
      this.maxInclusive = maxInclusive;
   }

   public static UniformHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
      return new UniformHeight(minInclusive, maxInclusive);
   }

   @Override
   public int sample(final RandomSource random, final WorldGenerationContext context) {
      int min = this.minInclusive.resolveY(context);
      int max = this.maxInclusive.resolveY(context);
      if (min > max) {
         if (this.warnedFor.add((long)min << 32 | max)) {
            LOGGER.warn("Empty height range: {}", this);
         }

         return min;
      } else {
         return Mth.randomBetweenInclusive(random, min, max);
      }
   }

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.UNIFORM;
   }

   @Override
   public String toString() {
      return "[" + this.minInclusive + "-" + this.maxInclusive + "]";
   }
}
