// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.MatchingBlocksPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class MatchingBlocksPredicate extends StateTestingPredicate {
   public static final MapCodec<MatchingBlocksPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> stateTestingCodec(i)
         .and(RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("blocks").forGetter(c -> c.blocks))
         .apply(i, MatchingBlocksPredicate::new)
   );
   private final HolderSet<Block> blocks;

   public MatchingBlocksPredicate(final Vec3i offset, final HolderSet<Block> blocks) {
      super(offset);
      this.blocks = blocks;
   }

   @Override
   protected boolean test(final BlockState state) {
      return state.is(this.blocks);
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.MATCHING_BLOCKS;
   }
}
