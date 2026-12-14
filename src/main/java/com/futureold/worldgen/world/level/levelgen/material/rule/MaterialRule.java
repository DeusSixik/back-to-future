// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.rule.MaterialRule (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.rule;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Function;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public interface MaterialRule {
   Codec<MaterialRule> DIRECT_CODEC = BuiltInRegistries.MATERIAL_RULE_TYPE.byNameCodec().dispatch(MaterialRule::codec, Function.identity());
   Codec<Holder<MaterialRule>> HOLDER_CODEC = RegistryCodecs.holder(Registries.MATERIAL_RULE, DIRECT_CODEC);
   Codec<MaterialRule> CODEC = HOLDER_CODEC.xmap(holder -> {
      return switch (holder) {
         case Holder.Direct<MaterialRule> direct -> (MaterialRule)direct.value();
         case Holder.Reference<MaterialRule> reference -> new MaterialRule.HolderHolder(reference);
         default -> throw new MatchException(null, null);
      };
   }, value -> {
      return switch (value) {
         case MaterialRule.HolderHolder(Holder<MaterialRule> holder) -> holder;
         default -> Holder.direct(value);
      };
   });

   RuleEvaluator compile(MaterialRuleContext context);

   MapCodec<? extends MaterialRule> codec();

   record HolderHolder(Holder<MaterialRule> holder) implements MaterialRule {
      @Override
      public RuleEvaluator compile(final MaterialRuleContext context) {
         return this.holder.value().compile(context);
      }

      @Override
      public MapCodec<MaterialRule.HolderHolder> codec() {
         throw new UnsupportedOperationException("HolderHolder cannot be serialized");
      }
   }
}
