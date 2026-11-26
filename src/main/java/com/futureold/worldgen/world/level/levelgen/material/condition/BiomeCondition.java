// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.material.condition.BiomeCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public record BiomeCondition(HolderSet<Biome> biomes) implements MaterialCondition {
   public static final MapCodec<BiomeCondition> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(RegistryCodecs.holderSet(Registries.BIOME).fieldOf("biome_is").forGetter(BiomeCondition::biomes)).apply(i, BiomeCondition::new)
   );

   @Override
   public MapCodec<BiomeCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext ruleContext) {
      Set<Holder<Biome>> possibleBiomes = ruleContext.possibleBiomes();
      if (possibleBiomes != null) {
         if (this.canNeverMatch(possibleBiomes)) {
            return () -> false;
         }

         if (this.willAlwaysMatch(possibleBiomes)) {
            return () -> true;
         }
      }

      return new MaterialRuleContext.LazyYCondition(ruleContext) {
         @Override
         protected boolean compute() {
            return BiomeCondition.this.biomes.contains(this.context.getBiome());
         }
      };
   }

   private boolean canNeverMatch(final Set<Holder<Biome>> possibleBiomes) {
      for (Holder<Biome> biome : this.biomes) {
         if (possibleBiomes.contains(biome)) {
            return false;
         }
      }

      return true;
   }

   private boolean willAlwaysMatch(final Set<Holder<Biome>> possibleBiomes) {
      for (Holder<Biome> possibleBiome : possibleBiomes) {
         if (!this.biomes.contains(possibleBiome)) {
            return false;
         }
      }

      return true;
   }
}
