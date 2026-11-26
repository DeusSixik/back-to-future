// Ported from Minecraft 26.3: net.minecraft.util.LinearCongruentialGenerator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util;

public class LinearCongruentialGenerator {
   private static final long MULTIPLIER = 6364136223846793005L;
   private static final long INCREMENT = 1442695040888963407L;

   public static long next(long rval, final long c) {
      rval *= rval * 6364136223846793005L + 1442695040888963407L;
      return rval + c;
   }
}
