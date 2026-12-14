// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.foliageplacers.RandomSpreadFoliagePlacer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.foliageplacers;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.levelgen.feature.TreeFeature;

public class RandomSpreadFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<RandomSpreadFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      i -> foliagePlacerParts(i)
         .and(
            i.group(
               IntProviders.codec(1, 512).fieldOf("foliage_height").forGetter(c -> c.foliageHeight),
               Codec.intRange(0, 256).fieldOf("leaf_placement_attempts").forGetter(c -> c.leafPlacementAttempts)
            )
         )
         .apply(i, RandomSpreadFoliagePlacer::new)
   );
   private final IntProvider foliageHeight;
   private final int leafPlacementAttempts;

   public RandomSpreadFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider foliageHeight, final int leafPlacementAttempts) {
      super(radius, offset);
      this.foliageHeight = foliageHeight;
      this.leafPlacementAttempts = leafPlacementAttempts;
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.RANDOM_SPREAD_FOLIAGE_PLACER;
   }

   @Override
   protected void createFoliage(
      final WorldGenLevel level,
      final FoliagePlacer.FoliageSetter foliageSetter,
      final RandomSource random,
      final TreeFeature tree,
      final int treeHeight,
      final FoliagePlacer.FoliageAttachment foliageAttachment,
      final int foliageHeight,
      final int leafRadius,
      final int offset
   ) {
      BlockPos origin = foliageAttachment.pos();
      BlockPos.MutableBlockPos pos = origin.mutable();

      for (int i = 0; i < this.leafPlacementAttempts; i++) {
         pos.setWithOffset(
            origin,
            random.nextInt(leafRadius) - random.nextInt(leafRadius),
            random.nextInt(foliageHeight) - random.nextInt(foliageHeight),
            random.nextInt(leafRadius) - random.nextInt(leafRadius)
         );
         tryPlaceLeaf(level, foliageSetter, random, tree, pos);
      }
   }

   @Override
   public int foliageHeight(final RandomSource random, final int treeHeight, final TreeFeature tree) {
      return this.foliageHeight.sample(random);
   }

   @Override
   protected boolean shouldSkipLocation(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk) {
      return false;
   }
}
