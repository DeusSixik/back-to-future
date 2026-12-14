// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorTypes (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.WritableRegistry;

public class StructureProcessorTypes {
   public static void bootstrap(final WritableRegistry<MapCodec<? extends StructureProcessor>> registry) {
      Registry.register(registry, "blackstone_replace", BlackstoneReplaceProcessor.MAP_CODEC);
      Registry.register(registry, "block_age", BlockAgeProcessor.MAP_CODEC);
      Registry.register(registry, "block_ignore", BlockIgnoreProcessor.MAP_CODEC);
      Registry.register(registry, "block_rot", BlockRotProcessor.MAP_CODEC);
      Registry.register(registry, "capped", CappedProcessor.MAP_CODEC);
      Registry.register(registry, "gravity", GravityProcessor.MAP_CODEC);
      Registry.register(registry, "jigsaw_replacement", JigsawReplacementProcessor.MAP_CODEC);
      Registry.register(registry, "lava_submerged_block", LavaSubmergedBlockProcessor.MAP_CODEC);
      Registry.register(registry, "nop", NopProcessor.MAP_CODEC);
      Registry.register(registry, "protected_blocks", ProtectedBlockProcessor.MAP_CODEC);
      Registry.register(registry, "rule", RuleProcessor.MAP_CODEC);
   }
}
