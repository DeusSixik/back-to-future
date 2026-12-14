// Ported from Minecraft 26.4: net.minecraft.data.worldgen.features.CaveFeatures (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.data.worldgen.features;

import java.util.List;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.data.worldgen.placement.PlacementUtils;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.util.valueproviders.ConstantInt;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.UniformInt;
import com.futureold.worldgen.util.valueproviders.WeightedListInt;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.SmallDripleafBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.levelgen.blockpredicates.BlockPredicate;
import com.futureold.worldgen.world.level.levelgen.feature.BlockColumnFeature;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;
import com.futureold.worldgen.world.level.levelgen.feature.SimpleBlockFeature;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

public class CaveFeatures {
   public static final ResourceKey<Feature> MONSTER_ROOM = FeatureUtils.createKey("monster_room");
   public static final ResourceKey<Feature> FOSSIL_COAL = FeatureUtils.createKey("fossil_coal");
   public static final ResourceKey<Feature> FOSSIL_DIAMONDS = FeatureUtils.createKey("fossil_diamonds");
   public static final ResourceKey<Feature> DRIPSTONE_CLUSTER = FeatureUtils.createKey("dripstone_cluster");
   public static final ResourceKey<Feature> SULFUR_SPIKE_CLUSTER = FeatureUtils.createKey("sulfur_spike_cluster");
   public static final ResourceKey<Feature> ICICLE_CLUSTER = FeatureUtils.createKey("icicle_cluster");
   public static final ResourceKey<Feature> LARGE_DRIPSTONE = FeatureUtils.createKey("large_dripstone");
   public static final ResourceKey<Feature> LARGE_ICICLE = FeatureUtils.createKey("large_icicle");
   public static final ResourceKey<Feature> POINTED_DRIPSTONE = FeatureUtils.createKey("pointed_dripstone");
   public static final ResourceKey<Feature> SULFUR_SPIKE = FeatureUtils.createKey("sulfur_spike");
   public static final ResourceKey<Feature> UNDERWATER_MAGMA = FeatureUtils.createKey("underwater_magma");
   public static final ResourceKey<Feature> GLOW_LICHEN = FeatureUtils.createKey("glow_lichen");
   public static final ResourceKey<Feature> ROOTED_AZALEA_TREE = FeatureUtils.createKey("rooted_azalea_tree");
   public static final ResourceKey<Feature> ROOTED_SULFUR_SPRING = FeatureUtils.createKey("rooted_sulfur_spring");
   public static final ResourceKey<Feature> CAVE_VINE = FeatureUtils.createKey("cave_vine");
   public static final ResourceKey<Feature> CAVE_VINE_IN_MOSS = FeatureUtils.createKey("cave_vine_in_moss");
   public static final ResourceKey<Feature> MOSS_VEGETATION = FeatureUtils.createKey("moss_vegetation");
   public static final ResourceKey<Feature> MOSS_PATCH = FeatureUtils.createKey("moss_patch");
   public static final ResourceKey<Feature> MOSS_PATCH_BONEMEAL = FeatureUtils.createKey("moss_patch_bonemeal");
   public static final ResourceKey<Feature> SNOW_LAYER = FeatureUtils.createKey("snow_layer");
   public static final ResourceKey<Feature> ICE_CRYSTAL = FeatureUtils.createKey("ice_crystal");
   public static final ResourceKey<Feature> ICE_CREVASSE = FeatureUtils.createKey("ice_crevasse");
   public static final ResourceKey<Feature> DRIPLEAF = FeatureUtils.createKey("dripleaf");
   public static final ResourceKey<Feature> CLAY_WITH_DRIPLEAVES = FeatureUtils.createKey("clay_with_dripleaves");
   public static final ResourceKey<Feature> CLAY_POOL_WITH_DRIPLEAVES = FeatureUtils.createKey("clay_pool_with_dripleaves");
   public static final ResourceKey<Feature> LUSH_CAVES_CLAY = FeatureUtils.createKey("lush_caves_clay");
   public static final ResourceKey<Feature> MOSS_PATCH_CEILING = FeatureUtils.createKey("moss_patch_ceiling");
   public static final ResourceKey<Feature> SPORE_BLOSSOM = FeatureUtils.createKey("spore_blossom");
   public static final ResourceKey<Feature> AMETHYST_GEODE = FeatureUtils.createKey("amethyst_geode");
   public static final ResourceKey<Feature> SCULK_PATCH_DEEP_DARK = FeatureUtils.createKey("sculk_patch_deep_dark");
   public static final ResourceKey<Feature> SCULK_PATCH_ANCIENT_CITY = FeatureUtils.createKey("sculk_patch_ancient_city");
   public static final ResourceKey<Feature> SCULK_VEIN = FeatureUtils.createKey("sculk_vein");

   private static Holder<PlacedFeature> makeDripleaf(final Direction direction) {
      return PlacementUtils.inlinePlaced(
         new BlockColumnFeature(
            List.of(
               BlockColumnFeature.layer(
                  new WeightedListInt(WeightedList.<IntProvider>builder().add(UniformInt.of(0, 4), 2).add(ConstantInt.of(0), 1).build()),
                  BlockStateProvider.of(Blocks.BIG_DRIPLEAF_STEM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction))
               ),
               BlockColumnFeature.layer(
                  ConstantInt.of(1), BlockStateProvider.of(Blocks.BIG_DRIPLEAF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction))
               )
            ),
            Direction.UP,
            BlockPredicate.ONLY_IN_AIR_OR_WATER_PREDICATE,
            true
         )
      );
   }

   private static Holder<PlacedFeature> makeSmallDripleaf() {
      return PlacementUtils.inlinePlaced(
         new SimpleBlockFeature(
            new WeightedStateProvider(
               WeightedList.<BlockState>builder()
                  .add(Blocks.SMALL_DRIPLEAF.defaultBlockState().setValue(SmallDripleafBlock.FACING, Direction.EAST), 1)
                  .add(Blocks.SMALL_DRIPLEAF.defaultBlockState().setValue(SmallDripleafBlock.FACING, Direction.WEST), 1)
                  .add(Blocks.SMALL_DRIPLEAF.defaultBlockState().setValue(SmallDripleafBlock.FACING, Direction.NORTH), 1)
                  .add(Blocks.SMALL_DRIPLEAF.defaultBlockState().setValue(SmallDripleafBlock.FACING, Direction.SOUTH), 1)
            )
         )
      );
   }
}
