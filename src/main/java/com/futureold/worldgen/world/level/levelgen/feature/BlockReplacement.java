// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.BlockReplacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.RuleTest;

public record BlockReplacement(RuleTest target, BlockState state) {
   public static final Codec<BlockReplacement> CODEC = RecordCodecBuilder.create(
      i -> i.group(RuleTest.CODEC.fieldOf("target").forGetter(c -> c.target), BlockState.CODEC.fieldOf("state").forGetter(c -> c.state))
         .apply(i, BlockReplacement::new)
   );

   public static BlockReplacement replace(final RuleTest rule, final BlockState state) {
      return new BlockReplacement(rule, state);
   }
}
