// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderTypes (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.WritableRegistry;

public interface BlockStateProviderTypes {
   static void bootstrap(final WritableRegistry<MapCodec<? extends BlockStateProvider>> registry) {
      Registry.register(registry, "copy_properties", CopyPropertiesProvider.CODEC);
      Registry.register(registry, "dual_noise", DualNoiseProvider.CODEC);
      Registry.register(registry, "noise", NoiseProvider.CODEC);
      Registry.register(registry, "noise_threshold", NoiseThresholdProvider.CODEC);
      Registry.register(registry, "random_block", RandomBlockProvider.CODEC);
      Registry.register(registry, "randomized_int", RandomizedIntStateProvider.CODEC);
      Registry.register(registry, "rotated", RotatedBlockProvider.CODEC);
      Registry.register(registry, "rule_based", RuleBasedStateProvider.CODEC);
      Registry.register(registry, "simple", SimpleStateProvider.CODEC);
      Registry.register(registry, "weighted", WeightedStateProvider.CODEC);
   }
}
