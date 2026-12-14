// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.foliageplacers;

import com.futureold.worldgen.datafixers.Products.P3;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Instance;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Mu;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.levelgen.feature.TreeFeature;

public class BlobFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<BlobFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> blobParts(i).apply(i, BlobFoliagePlacer::new));
   protected final int height;

   protected static <P extends BlobFoliagePlacer> P3<Mu<P>, IntProvider, IntProvider, Integer> blobParts(final Instance<P> instance) {
      return foliagePlacerParts(instance).and(Codec.intRange(0, 16).fieldOf("height").forGetter(p -> p.height));
   }

   public BlobFoliagePlacer(final IntProvider radius, final IntProvider offset, final int height) {
      super(radius, offset);
      this.height = height;
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.BLOB_FOLIAGE_PLACER;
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
      int foliageHeightWithOffset = foliageHeight + foliageAttachment.foliageHeightOffset();

      for (int yo = offset; yo >= offset - foliageHeightWithOffset; yo--) {
         int currentRadius = Math.max(leafRadius + foliageAttachment.radiusOffsetXZ() - 1 - yo / 2, 0);
         this.placeLeavesRow(level, foliageSetter, random, tree, foliageAttachment.pos(), currentRadius, yo, foliageAttachment.doubleTrunk());
      }
   }

   @Override
   public int foliageHeight(final RandomSource random, final int treeHeight, final TreeFeature tree) {
      return this.height;
   }

   @Override
   protected boolean shouldSkipLocation(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk) {
      return dx == currentRadius && dz == currentRadius && (random.nextInt(2) == 0 || y == 0);
   }
}
