// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.InSquarePlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;

public class InSquarePlacement implements PlacementModifier {
   private static final InSquarePlacement INSTANCE = new InSquarePlacement();
   public static final MapCodec<InSquarePlacement> CODEC = MapCodec.unit(() -> INSTANCE);

   public static InSquarePlacement spread() {
      return INSTANCE;
   }

   @Override
   public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      int x = random.nextInt(16) + origin.getX();
      int z = random.nextInt(16) + origin.getZ();
      output.accept(new BlockPos(x, origin.getY(), z));
   }

   @Override
   public InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      return new InclusiveRange<>(inputDomain.minInclusive(), inputDomain.maxInclusive() + 16 - 1);
   }

   @Override
   public MapCodec<InSquarePlacement> codec() {
      return CODEC;
   }
}
