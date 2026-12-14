// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.condition.MaterialCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Function;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public interface MaterialCondition {
   Codec<MaterialCondition> DIRECT_CODEC = BuiltInRegistries.MATERIAL_CONDITION_TYPE.byNameCodec().dispatch(MaterialCondition::codec, Function.identity());
   Codec<MaterialCondition> CODEC = RegistryCodecs.holder(Registries.MATERIAL_CONDITION, DIRECT_CODEC).xmap(holder -> {
      return switch (holder) {
         case Holder.Direct<MaterialCondition> direct -> (MaterialCondition)direct.value();
         case Holder.Reference<MaterialCondition> reference -> new MaterialCondition.HolderHolder(reference);
         default -> throw new MatchException(null, null);
      };
   }, value -> {
      return switch (value) {
         case MaterialCondition.HolderHolder(Holder<MaterialCondition> holder) -> holder;
         default -> Holder.direct(value);
      };
   });

   ConditionEvaluator compile(MaterialRuleContext context);

   MapCodec<? extends MaterialCondition> codec();

   record HolderHolder(Holder<MaterialCondition> holder) implements MaterialCondition {
      @Override
      public ConditionEvaluator compile(final MaterialRuleContext context) {
         return this.holder.value().compile(context);
      }

      @Override
      public MapCodec<MaterialCondition.HolderHolder> codec() {
         throw new UnsupportedOperationException("HolderHolder cannot be serialized");
      }
   }
}
