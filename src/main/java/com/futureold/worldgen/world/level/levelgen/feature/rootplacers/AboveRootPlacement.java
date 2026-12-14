// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.rootplacers.AboveRootPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.rootplacers;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record AboveRootPlacement(Holder<BlockStateProvider> aboveRootProvider, float aboveRootPlacementChance) {
   public static final Codec<AboveRootPlacement> CODEC = RecordCodecBuilder.create(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("above_root_provider").forGetter(c -> c.aboveRootProvider),
            Codec.floatRange(0.0F, 1.0F).fieldOf("above_root_placement_chance").forGetter(p -> p.aboveRootPlacementChance)
         )
         .apply(i, AboveRootPlacement::new)
   );
}
