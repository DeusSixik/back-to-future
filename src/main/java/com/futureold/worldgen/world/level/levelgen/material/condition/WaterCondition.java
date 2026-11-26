// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.material.condition.WaterCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public record WaterCondition(int offset, int surfaceDepthMultiplier, boolean addStoneDepth) implements MaterialCondition {
   public static final MapCodec<WaterCondition> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.INT.fieldOf("offset").forGetter(WaterCondition::offset),
            Codec.intRange(-20, 20).fieldOf("surface_depth_multiplier").forGetter(WaterCondition::surfaceDepthMultiplier),
            Codec.BOOL.fieldOf("add_stone_depth").forGetter(WaterCondition::addStoneDepth)
         )
         .apply(i, WaterCondition::new)
   );

   @Override
   public MapCodec<WaterCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext ruleContext) {
      return new MaterialRuleContext.LazyYCondition(ruleContext) {
         @Override
         protected boolean compute() {
            return this.context.waterHeight() == Integer.MIN_VALUE
               || this.context.blockY() + (WaterCondition.this.addStoneDepth ? this.context.stoneDepthAbove() : 0)
                  >= this.context.waterHeight() + WaterCondition.this.offset + this.context.surfaceDepth() * WaterCondition.this.surfaceDepthMultiplier;
         }
      };
   }
}
