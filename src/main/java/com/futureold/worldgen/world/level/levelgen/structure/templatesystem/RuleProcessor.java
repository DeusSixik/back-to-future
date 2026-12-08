// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.annotations.Nullable;

public class RuleProcessor implements StructureProcessor {
   public static final MapCodec<RuleProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(ProcessorRule.CODEC.listOf().fieldOf("rules").forGetter(p -> p.rules)).apply(i, RuleProcessor::new)
   );
   private final ImmutableList<ProcessorRule> rules;

   public RuleProcessor(final List<? extends ProcessorRule> rules) {
      this.rules = ImmutableList.copyOf(rules);
   }

   @Override
   public StructureTemplate.@Nullable StructureBlockInfo processBlock(
      final LevelReader level,
      final BlockPos targetPosition,
      final BlockPos referencePos,
      final BlockPos templateRelativePos,
      final StructureTemplate.StructureBlockInfo processedBlockInfo,
      final StructurePlaceSettings settings
   ) {
      RandomSource random = RandomSource.create(Mth.getSeed(processedBlockInfo.pos()));
      UnmodifiableIterator var8 = this.rules.iterator();

      while (var8.hasNext()) {
         ProcessorRule rule = (ProcessorRule)var8.next();
         if (rule.test(level, processedBlockInfo.state(), templateRelativePos, processedBlockInfo.pos(), referencePos, random)) {
            return new StructureTemplate.StructureBlockInfo(
               processedBlockInfo.pos(), rule.getOutputState(), rule.getOutputTag(random, processedBlockInfo.nbt())
            );
         }
      }

      return processedBlockInfo;
   }

   @Override
   public MapCodec<RuleProcessor> codec() {
      return MAP_CODEC;
   }
}
