// Ported from Minecraft 26.4: net.minecraft.util.valueproviders.MultipliedFloats (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import java.util.Arrays;
import com.futureold.worldgen.util.RandomSource;

public class MultipliedFloats implements SampledFloat {
   private final SampledFloat[] values;

   public MultipliedFloats(final SampledFloat... values) {
      this.values = values;
   }

   @Override
   public float sample(final RandomSource random) {
      float result = 1.0F;

      for (SampledFloat value : this.values) {
         result *= value.sample(random);
      }

      return result;
   }

   @Override
   public String toString() {
      return "MultipliedFloats" + Arrays.toString(this.values);
   }
}
