// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.MatchingBlockTagPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class MatchingBlockTagPredicate extends StateTestingPredicate {
   public static final MapCodec<MatchingBlockTagPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> stateTestingCodec(i).and(TagKey.codec(Registries.BLOCK).fieldOf("tag").forGetter(c -> c.tag)).apply(i, MatchingBlockTagPredicate::new)
   );
   private final TagKey<Block> tag;

   protected MatchingBlockTagPredicate(final Vec3i offset, final TagKey<Block> tag) {
      super(offset);
      this.tag = tag;
   }

   @Override
   protected boolean test(final BlockState state) {
      return state.is(this.tag);
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.MATCHING_BLOCK_TAG;
   }
}
