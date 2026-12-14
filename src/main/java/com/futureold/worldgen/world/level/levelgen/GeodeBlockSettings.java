// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.GeodeBlockSettings (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record GeodeBlockSettings(
   Holder<BlockStateProvider> fillingProvider,
   Holder<BlockStateProvider> innerLayerProvider,
   Holder<BlockStateProvider> alternateInnerLayerProvider,
   Holder<BlockStateProvider> middleLayerProvider,
   Holder<BlockStateProvider> outerLayerProvider,
   List<BlockState> innerPlacements,
   HolderSet<Block> cannotReplace,
   HolderSet<Block> invalidBlocks
) {
   public static final Codec<GeodeBlockSettings> CODEC = RecordCodecBuilder.create(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("filling_provider").forGetter(GeodeBlockSettings::fillingProvider),
            BlockStateProvider.CODEC.fieldOf("inner_layer_provider").forGetter(GeodeBlockSettings::innerLayerProvider),
            BlockStateProvider.CODEC.fieldOf("alternate_inner_layer_provider").forGetter(GeodeBlockSettings::alternateInnerLayerProvider),
            BlockStateProvider.CODEC.fieldOf("middle_layer_provider").forGetter(GeodeBlockSettings::middleLayerProvider),
            BlockStateProvider.CODEC.fieldOf("outer_layer_provider").forGetter(GeodeBlockSettings::outerLayerProvider),
            ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("inner_placements").forGetter(GeodeBlockSettings::innerPlacements),
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("cannot_replace").forGetter(GeodeBlockSettings::cannotReplace),
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("invalid_blocks").forGetter(GeodeBlockSettings::invalidBlocks)
         )
         .apply(i, GeodeBlockSettings::new)
   );
}
