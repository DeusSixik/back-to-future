// Ported from Minecraft 26.3: net.minecraft.util.random.Weighted (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.random;

import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.futureold.worldgen.SharedConstants;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.logging.Logger;

public record Weighted<T>(T value, int weight) {
   private static final Logger LOGGER = LogUtils.getLogger();

   public Weighted {
      if (weight < 0) {
         throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("Weight should be >= 0"));
      }

      if (weight == 0 && SharedConstants.IS_RUNNING_IN_IDE) {
         LOGGER.warn("Found 0 weight, make sure this is intentional!");
      }
   }

   public static <E> Codec<Weighted<E>> codec(final Codec<E> elementCodec) {
      return codec(elementCodec.fieldOf("data"));
   }

   public static <E> Codec<Weighted<E>> codec(final MapCodec<E> elementCodec) {
      return RecordCodecBuilder.create(
         i -> i.group(elementCodec.forGetter(Weighted::value), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(Weighted::weight))
            .apply(i, Weighted::new)
      );
   }

   public <U> Weighted<U> map(final Function<T, U> function) {
      return new Weighted<>(function.apply(this.value()), this.weight);
   }
}
