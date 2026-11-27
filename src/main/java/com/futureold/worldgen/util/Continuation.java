// Ported from Minecraft 26.3: net.minecraft.util.Continuation (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util;

public enum Continuation {
   CONTINUE,
   ABORT;

   public boolean shouldAbort() {
      return this == ABORT;
   }

   public static Continuation abortIf(final boolean abortIf) {
      return abortIf ? ABORT : CONTINUE;
   }

   public static Continuation continueIf(final boolean continueIf) {
      return abortIf(!continueIf);
   }
}
