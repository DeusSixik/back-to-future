// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.alias.DirectPoolAlias (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools.alias;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructureTemplatePool;

public record DirectPoolAlias(ResourceKey<StructureTemplatePool> alias, ResourceKey<StructureTemplatePool> target) implements PoolAliasBinding {
   public static final MapCodec<DirectPoolAlias> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            ResourceKey.codec(Registries.TEMPLATE_POOL).fieldOf("alias").forGetter(DirectPoolAlias::alias),
            ResourceKey.codec(Registries.TEMPLATE_POOL).fieldOf("target").forGetter(DirectPoolAlias::target)
         )
         .apply(i, DirectPoolAlias::new)
   );

   @Override
   public void forEachResolved(
      final RandomSource random, final BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> aliasAndTargetConsumer
   ) {
      aliasAndTargetConsumer.accept(this.alias, this.target);
   }

   @Override
   public Stream<ResourceKey<StructureTemplatePool>> allTargets() {
      return Stream.of(this.target);
   }

   @Override
   public MapCodec<DirectPoolAlias> codec() {
      return CODEC;
   }
}
