// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.CombiningPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;

public abstract class CombiningPredicate implements BlockPredicate {
   protected final List<BlockPredicate> predicates;

   protected CombiningPredicate(final List<BlockPredicate> predicates) {
      this.predicates = predicates;
   }

   public static <T extends CombiningPredicate> MapCodec<T> codec(final Function<List<BlockPredicate>, T> constructor) {
      return RecordCodecBuilder.mapCodec(i -> i.group(BlockPredicate.CODEC.listOf().fieldOf("predicates").forGetter(p -> p.predicates)).apply(i, constructor));
   }
}
