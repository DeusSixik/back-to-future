// Ported from Minecraft 26.3: com.mojang.math.SymmetricGroup3 (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.math;

import java.util.Arrays;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.joml.Vector3i;

public enum SymmetricGroup3 {
   P123(0, 1, 2),
   P213(1, 0, 2),
   P132(0, 2, 1),
   P312(2, 0, 1),
   P231(1, 2, 0),
   P321(2, 1, 0);

   private final int p0;
   private final int p1;
   private final int p2;
   private static final SymmetricGroup3[][] CAYLEY_TABLE = (SymmetricGroup3[][])Util.make(() -> {
      SymmetricGroup3[] values = values();
      SymmetricGroup3[][] table = new SymmetricGroup3[values.length][values.length];

      for (SymmetricGroup3 first : values) {
         for (SymmetricGroup3 second : values) {
            int p0 = first.permute(second.p0);
            int p1 = first.permute(second.p1);
            int p2 = first.permute(second.p2);
            SymmetricGroup3 result = Arrays.stream(values).filter(p -> p.p0 == p0 && p.p1 == p1 && p.p2 == p2).findFirst().get();
            table[first.ordinal()][second.ordinal()] = result;
         }
      }

      return table;
   });
   private static final SymmetricGroup3[] INVERSE_TABLE = (SymmetricGroup3[])Util.make(() -> {
      SymmetricGroup3[] values = values();
      return Arrays.stream(values).map(f -> Arrays.stream(values()).filter(s -> f.compose(s) == P123).findAny().get()).toArray(SymmetricGroup3[]::new);
   });

   SymmetricGroup3(final int p0, final int p1, final int p2) {
      this.p0 = p0;
      this.p1 = p1;
      this.p2 = p2;
   }

   public SymmetricGroup3 compose(final SymmetricGroup3 that) {
      return CAYLEY_TABLE[this.ordinal()][that.ordinal()];
   }

   public SymmetricGroup3 inverse() {
      return INVERSE_TABLE[this.ordinal()];
   }

   public int permute(final int i) {
      return switch (i) {
         case 0 -> this.p0;
         case 1 -> this.p1;
         case 2 -> this.p2;
         default -> throw new IllegalArgumentException("Must be 0, 1 or 2, but got " + i);
      };
   }

   public com.futureold.worldgen.core.Direction.Axis permuteAxis(final com.futureold.worldgen.core.Direction.Axis axis) {
      return com.futureold.worldgen.core.Direction.Axis.VALUES[this.permute(axis.ordinal())];
   }

   public Vector3i permuteVector(final Vector3i v) {
      int v0 = v.get(this.p0);
      int v1 = v.get(this.p1);
      int v2 = v.get(this.p2);
      return v.set(v0, v1, v2);
   }
}
