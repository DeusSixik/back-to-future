// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBinding (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools.alias;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.data.worldgen.Pools;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructureTemplatePool;

public interface PoolAliasBinding {
   Codec<PoolAliasBinding> CODEC = BuiltInRegistries.POOL_ALIAS_BINDING_TYPE.byNameCodec().dispatch(PoolAliasBinding::codec, Function.identity());

   void forEachResolved(
      final RandomSource random, final BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> aliasAndTargetConsumer
   );

   Stream<ResourceKey<StructureTemplatePool>> allTargets();

   static DirectPoolAlias direct(final String id, final String target) {
      return direct(Pools.createKey(id), Pools.createKey(target));
   }

   static DirectPoolAlias direct(final ResourceKey<StructureTemplatePool> alias, final ResourceKey<StructureTemplatePool> target) {
      return new DirectPoolAlias(alias, target);
   }

   static RandomPoolAlias random(final String id, final WeightedList<String> targets) {
      WeightedList.Builder<ResourceKey<StructureTemplatePool>> targetPools = WeightedList.builder();
      targets.unwrap().forEach(wrapper -> targetPools.add(Pools.createKey(wrapper.value()), wrapper.weight()));
      return random(Pools.createKey(id), targetPools.build());
   }

   static RandomPoolAlias random(final ResourceKey<StructureTemplatePool> id, final WeightedList<ResourceKey<StructureTemplatePool>> targets) {
      return new RandomPoolAlias(id, targets);
   }

   static RandomGroupPoolAlias randomGroup(final WeightedList<List<PoolAliasBinding>> combinations) {
      return new RandomGroupPoolAlias(combinations);
   }

   MapCodec<? extends PoolAliasBinding> codec();
}
