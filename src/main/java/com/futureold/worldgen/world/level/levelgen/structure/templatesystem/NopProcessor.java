// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.NopProcessor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;

public class NopProcessor implements StructureProcessor {
   public static final MapCodec<NopProcessor> MAP_CODEC = MapCodec.unit(() -> NopProcessor.INSTANCE);
   public static final NopProcessor INSTANCE = new NopProcessor();

   private NopProcessor() {
   }

   @Override
   public MapCodec<NopProcessor> codec() {
      return MAP_CODEC;
   }
}
