// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.alias.RandomGroupPoolAlias (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools.alias;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructureTemplatePool;

public record RandomGroupPoolAlias(WeightedList<List<PoolAliasBinding>> groups) implements PoolAliasBinding {
   public static final MapCodec<RandomGroupPoolAlias> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(WeightedList.nonEmptyCodec(Codec.list(PoolAliasBinding.CODEC)).fieldOf("groups").forGetter(RandomGroupPoolAlias::groups))
         .apply(i, RandomGroupPoolAlias::new)
   );

   @Override
   public void forEachResolved(
      final RandomSource random, final BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> aliasAndTargetConsumer
   ) {
      this.groups.getRandomOrThrow(random).forEach(binding -> binding.forEachResolved(random, aliasAndTargetConsumer));
   }

   @Override
   public Stream<ResourceKey<StructureTemplatePool>> allTargets() {
      return this.groups.unwrap().stream().flatMap(weightedEntry -> weightedEntry.value().stream()).flatMap(PoolAliasBinding::allTargets);
   }

   @Override
   public MapCodec<RandomGroupPoolAlias> codec() {
      return CODEC;
   }
}
