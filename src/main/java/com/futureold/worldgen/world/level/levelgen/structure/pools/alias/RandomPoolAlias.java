// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.alias.RandomPoolAlias (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools.alias;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.random.Weighted;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructureTemplatePool;

public record RandomPoolAlias(ResourceKey<StructureTemplatePool> alias, WeightedList<ResourceKey<StructureTemplatePool>> targets) implements PoolAliasBinding {
   public static final MapCodec<RandomPoolAlias> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            ResourceKey.codec(Registries.TEMPLATE_POOL).fieldOf("alias").forGetter(RandomPoolAlias::alias),
            WeightedList.nonEmptyCodec(ResourceKey.codec(Registries.TEMPLATE_POOL)).fieldOf("targets").forGetter(RandomPoolAlias::targets)
         )
         .apply(i, RandomPoolAlias::new)
   );

   @Override
   public void forEachResolved(
      final RandomSource random, final BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> aliasAndTargetConsumer
   ) {
      aliasAndTargetConsumer.accept(this.alias, this.targets.getRandomOrThrow(random));
   }

   @Override
   public Stream<ResourceKey<StructureTemplatePool>> allTargets() {
      return this.targets.unwrap().stream().map(Weighted::value);
   }

   @Override
   public MapCodec<RandomPoolAlias> codec() {
      return CODEC;
   }
}
