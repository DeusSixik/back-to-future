// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.rootplacers;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.registries.BuiltInRegistries;

public class RootPlacerType<P extends RootPlacer> {
   public static final RootPlacerType<MangroveRootPlacer> MANGROVE_ROOT_PLACER = register("mangrove_root_placer", MangroveRootPlacer.CODEC);
   private final MapCodec<P> codec;

   private static <P extends RootPlacer> RootPlacerType<P> register(final String name, final MapCodec<P> codec) {
      return Registry.register(BuiltInRegistries.ROOT_PLACER_TYPE, name, new RootPlacerType<>(codec));
   }

   private RootPlacerType(final MapCodec<P> codec) {
      this.codec = codec;
   }

   public MapCodec<P> codec() {
      return this.codec;
   }
}
