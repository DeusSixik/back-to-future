// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.rootplacers;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record MangroveRootPlacement(
   HolderSet<Block> canGrowThrough,
   HolderSet<Block> muddyRootsIn,
   Holder<BlockStateProvider> muddyRootsProvider,
   int maxRootWidth,
   int maxRootLength,
   float randomSkewChance
) {
   public static final Codec<MangroveRootPlacement> CODEC = RecordCodecBuilder.create(
      i -> i.group(
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("can_grow_through").forGetter(c -> c.canGrowThrough),
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("muddy_roots_in").forGetter(c -> c.muddyRootsIn),
            BlockStateProvider.CODEC.fieldOf("muddy_roots_provider").forGetter(c -> c.muddyRootsProvider),
            Codec.intRange(1, 12).fieldOf("max_root_width").forGetter(p -> p.maxRootWidth),
            Codec.intRange(1, 64).fieldOf("max_root_length").forGetter(p -> p.maxRootLength),
            Codec.floatRange(0.0F, 1.0F).fieldOf("random_skew_chance").forGetter(p -> p.randomSkewChance)
         )
         .apply(i, MangroveRootPlacement::new)
   );
}
