// Ported from Minecraft 26.3: net.minecraft.world.level.material.FluidIds (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;

public class FluidIds {
   public static final ResourceKey<Fluid> EMPTY = create("empty");
   public static final ResourceKey<Fluid> FLOWING_WATER = create("flowing_water");
   public static final ResourceKey<Fluid> WATER = create("water");
   public static final ResourceKey<Fluid> FLOWING_LAVA = create("flowing_lava");
   public static final ResourceKey<Fluid> LAVA = create("lava");

   private static ResourceKey<Fluid> create(final String name) {
      return ResourceKey.create(Registries.FLUID, Identifier.withDefaultNamespace(name));
   }
}
