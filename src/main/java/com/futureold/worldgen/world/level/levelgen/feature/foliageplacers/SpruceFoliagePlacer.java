// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.foliageplacers;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.levelgen.feature.TreeFeature;

public class SpruceFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<SpruceFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      i -> foliagePlacerParts(i).and(IntProviders.codec(0, 24).fieldOf("trunk_height").forGetter(p -> p.trunkHeight)).apply(i, SpruceFoliagePlacer::new)
   );
   private final IntProvider trunkHeight;

   public SpruceFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider trunkHeight) {
      super(radius, offset);
      this.trunkHeight = trunkHeight;
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.SPRUCE_FOLIAGE_PLACER;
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
      BlockPos foliagePos = foliageAttachment.pos();
      int currentRadius = random.nextInt(2);
      int maxRadius = 1;
      int minRadius = 0;
      int foliageHeightWithOffset = foliageHeight + foliageAttachment.foliageHeightOffset();

      for (int yo = offset; yo >= -foliageHeightWithOffset; yo--) {
         this.placeLeavesRow(level, foliageSetter, random, tree, foliagePos, currentRadius, yo, foliageAttachment.doubleTrunk());
         if (currentRadius >= maxRadius) {
            currentRadius = minRadius;
            minRadius = 1;
            maxRadius = Math.min(maxRadius + 1, leafRadius + foliageAttachment.radiusOffsetXZ());
         } else {
            currentRadius++;
         }
      }
   }

   @Override
   public int foliageHeight(final RandomSource random, final int treeHeight, final TreeFeature tree) {
      return Math.max(4, treeHeight - this.trunkHeight.sample(random));
   }

   @Override
   protected boolean shouldSkipLocation(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk) {
      return dx == currentRadius && dz == currentRadius && currentRadius > 0;
   }
}
