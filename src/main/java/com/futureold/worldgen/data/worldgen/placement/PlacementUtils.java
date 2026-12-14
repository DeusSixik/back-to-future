// Ported from Minecraft 26.4: net.minecraft.data.worldgen.placement.PlacementUtils (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.data.worldgen.placement;

import java.util.List;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.util.valueproviders.ConstantInt;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.WeightedListInt;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.blockpredicates.BlockPredicate;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;
import com.futureold.worldgen.world.level.levelgen.placement.BlockPredicateFilter;
import com.futureold.worldgen.world.level.levelgen.placement.CountPlacement;
import com.futureold.worldgen.world.level.levelgen.placement.HeightRangePlacement;
import com.futureold.worldgen.world.level.levelgen.placement.HeightmapPlacement;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;
import com.futureold.worldgen.world.level.levelgen.placement.PlacementFilter;
import com.futureold.worldgen.world.level.levelgen.placement.PlacementModifier;

public class PlacementUtils {
   public static final PlacementModifier HEIGHTMAP = HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING);
   public static final PlacementModifier HEIGHTMAP_NO_LEAVES = HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES);
   public static final PlacementModifier HEIGHTMAP_TOP_SOLID = HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG);
   public static final PlacementModifier HEIGHTMAP_WORLD_SURFACE = HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG);
   public static final PlacementModifier HEIGHTMAP_OCEAN_FLOOR = HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR);
   public static final PlacementModifier FULL_RANGE = HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.top());
   public static final PlacementModifier RANGE_10_10 = HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(10), VerticalAnchor.belowTop(10));
   public static final PlacementModifier RANGE_8_8 = HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(8), VerticalAnchor.belowTop(8));
   public static final PlacementModifier RANGE_4_4 = HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(4), VerticalAnchor.belowTop(4));
   public static final PlacementModifier RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT = HeightRangePlacement.uniform(
      VerticalAnchor.bottom(), VerticalAnchor.absolute(256)
   );

   public static ResourceKey<PlacedFeature> createKey(final String name) {
      return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.withDefaultNamespace(name));
   }

   public static PlacementModifier countExtra(final int count, final float chance, final int extra) {
      float weight = 1.0F / chance;
      if (Math.abs(weight - (int)weight) > 1.0E-5F) {
         throw new IllegalStateException("Chance data cannot be represented as list weight");
      }

      WeightedList<IntProvider> distribution = WeightedList.<IntProvider>builder()
         .add(ConstantInt.of(count), (int)weight - 1)
         .add(ConstantInt.of(count + extra), 1)
         .build();
      return CountPlacement.of(new WeightedListInt(distribution));
   }

   public static PlacementFilter isEmpty() {
      return BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE);
   }

   public static BlockPredicateFilter filteredByBlockSurvival(final Block block) {
      return BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(block));
   }

   public static Holder<PlacedFeature> inlinePlaced(final Holder<Feature> feature, final List<PlacementModifier> placementModifiers) {
      return Holder.direct(new PlacedFeature(feature, placementModifiers));
   }

   public static Holder<PlacedFeature> inlinePlaced(final Holder<Feature> feature, final PlacementModifier... placementModifiers) {
      return inlinePlaced(feature, List.of(placementModifiers));
   }

   public static Holder<PlacedFeature> inlinePlaced(final Feature feature, final PlacementModifier... placementModifiers) {
      return inlinePlaced(Holder.direct(feature), placementModifiers);
   }

   public static Holder<PlacedFeature> inlinePlaced(final Feature feature, final List<PlacementModifier> placementModifiers) {
      return inlinePlaced(Holder.direct(feature), placementModifiers);
   }
}
