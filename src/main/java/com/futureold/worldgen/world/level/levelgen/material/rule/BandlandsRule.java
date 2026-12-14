// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.rule.BandlandsRule (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.rule;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public enum BandlandsRule implements MaterialRule {
   INSTANCE;

   public static final MapCodec<BandlandsRule> CODEC = MapCodec.unit(INSTANCE);

   @Override
   public MapCodec<BandlandsRule> codec() {
      return CODEC;
   }

   @Override
   public RuleEvaluator compile(final MaterialRuleContext context) {
      return context::getBand;
   }
}
