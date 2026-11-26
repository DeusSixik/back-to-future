// Ported from Minecraft 26.3: net.minecraft.util.context.ContextKey (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.context;

import com.futureold.worldgen.resources.Identifier;

public class ContextKey<T> {
   private final Identifier name;

   public ContextKey(final Identifier name) {
      this.name = name;
   }

   public static <T> ContextKey<T> vanilla(final String name) {
      return new ContextKey<>(Identifier.withDefaultNamespace(name));
   }

   public Identifier name() {
      return this.name;
   }

   @Override
   public String toString() {
      return "<parameter " + this.name + ">";
   }
}
