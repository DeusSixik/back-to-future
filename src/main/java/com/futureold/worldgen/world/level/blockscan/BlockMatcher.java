// Ported from Minecraft 26.3: net.minecraft.world.level.blockscan.BlockMatcher (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.blockscan;

import java.util.function.BiConsumer;
import java.util.function.Predicate;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockState;

public abstract class BlockMatcher {
   private static final Predicate<BlockState> NO_PREDICATE = var0 -> true;
   protected final LevelReader level;
   protected Predicate<BlockState> statePredicate = NO_PREDICATE;

   public BlockMatcher(final LevelReader levelReader) {
      this.level = levelReader;
   }

   public BlockMatcher filterState(final Predicate<BlockState> predicate) {
      this.statePredicate = this.statePredicate == NO_PREDICATE ? predicate : this.statePredicate.and(predicate);
      return this;
   }

   public abstract boolean atLeastMatched(final int n);

   public boolean atMostMatched(final int n) {
      return !this.atLeastMatched(n + 1);
   }

   public boolean anyMatched() {
      return this.anyMatched(this.statePredicate);
   }

   protected abstract boolean anyMatched(final Predicate<BlockState> statePredicate);

   public boolean noneMatched() {
      return !this.anyMatched();
   }

   public boolean allMatched() {
      return !this.anyMatched(state -> !this.statePredicate.test(state));
   }

   public abstract void forEach(final BiConsumer<BlockPos, BlockState> consumer);

   public abstract boolean forEachUntil(final BlockStateConsumer consumer);
}
