// Ported from Minecraft 26.3: net.minecraft.data.worldgen.features.VegetationFeatures (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.data.worldgen.features;

import com.futureold.worldgen.core.CompositeDirection;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.FlowerBedBlock;
import com.futureold.worldgen.world.level.block.LeafLitterBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.levelgen.blockpredicates.BlockPredicate;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;
import com.futureold.worldgen.world.level.levelgen.placement.BlockPredicateFilter;
import com.futureold.worldgen.world.level.material.Fluids;

public class VegetationFeatures {
   public static final ResourceKey<Feature> BAMBOO_NO_PODZOL = FeatureUtils.createKey("bamboo_no_podzol");
   public static final ResourceKey<Feature> BAMBOO_SOME_PODZOL = FeatureUtils.createKey("bamboo_some_podzol");
   public static final ResourceKey<Feature> VINES = FeatureUtils.createKey("vines");
   public static final ResourceKey<Feature> BROWN_MUSHROOM = FeatureUtils.createKey("brown_mushroom");
   public static final ResourceKey<Feature> RED_MUSHROOM = FeatureUtils.createKey("red_mushroom");
   public static final ResourceKey<Feature> SUNFLOWER = FeatureUtils.createKey("sunflower");
   public static final ResourceKey<Feature> PUMPKIN = FeatureUtils.createKey("pumpkin");
   public static final ResourceKey<Feature> BERRY_BUSH = FeatureUtils.createKey("berry_bush");
   public static final ResourceKey<Feature> TAIGA_GRASS = FeatureUtils.createKey("taiga_grass");
   public static final ResourceKey<Feature> GRASS = FeatureUtils.createKey("grass");
   public static final ResourceKey<Feature> GRASS_JUNGLE = FeatureUtils.createKey("grass_jungle");
   public static final ResourceKey<Feature> DEAD_BUSH = FeatureUtils.createKey("dead_bush");
   public static final ResourceKey<Feature> DRY_GRASS = FeatureUtils.createKey("dry_grass");
   public static final ResourceKey<Feature> MELON = FeatureUtils.createKey("melon");
   public static final ResourceKey<Feature> WATERLILY = FeatureUtils.createKey("waterlily");
   public static final ResourceKey<Feature> TALL_GRASS = FeatureUtils.createKey("tall_grass");
   public static final ResourceKey<Feature> LARGE_FERN = FeatureUtils.createKey("large_fern");
   public static final ResourceKey<Feature> BUSH = FeatureUtils.createKey("bush");
   public static final ResourceKey<Feature> RED_SHRUB = FeatureUtils.createKey("red_shrub");
   public static final ResourceKey<Feature> LEAF_LITTER = FeatureUtils.createKey("leaf_litter");
   public static final ResourceKey<Feature> FIREFLY_BUSH = FeatureUtils.createKey("firefly_bush");
   public static final ResourceKey<Feature> CACTUS = FeatureUtils.createKey("cactus");
   public static final ResourceKey<Feature> SUGAR_CANE = FeatureUtils.createKey("sugar_cane");
   public static final ResourceKey<Feature> FLOWER_DEFAULT = FeatureUtils.createKey("flower_default");
   public static final ResourceKey<Feature> FLOWER_FLOWER_FOREST = FeatureUtils.createKey("flower_flower_forest");
   public static final ResourceKey<Feature> FLOWER_SWAMP = FeatureUtils.createKey("flower_swamp");
   public static final ResourceKey<Feature> FLOWER_PLAIN = FeatureUtils.createKey("flower_plain");
   public static final ResourceKey<Feature> FLOWER_MEADOW = FeatureUtils.createKey("flower_meadow");
   public static final ResourceKey<Feature> FLOWER_CHERRY = FeatureUtils.createKey("flower_cherry");
   public static final ResourceKey<Feature> FLOWER_PALE_GARDEN = FeatureUtils.createKey("flower_pale_garden");
   public static final ResourceKey<Feature> WILDFLOWER = FeatureUtils.createKey("wildflower");
   public static final ResourceKey<Feature> FOREST_FLOWERS = FeatureUtils.createKey("forest_flowers");
   public static final ResourceKey<Feature> PALE_FOREST_FLOWER = FeatureUtils.createKey("pale_forest_flower");
   public static final ResourceKey<Feature> DARK_FOREST_VEGETATION = FeatureUtils.createKey("dark_forest_vegetation");
   public static final ResourceKey<Feature> PALE_GARDEN_VEGETATION = FeatureUtils.createKey("pale_garden_vegetation");
   public static final ResourceKey<Feature> PALE_MOSS_VEGETATION = FeatureUtils.createKey("pale_moss_vegetation");
   public static final ResourceKey<Feature> PALE_MOSS_PATCH = FeatureUtils.createKey("pale_moss_patch");
   public static final ResourceKey<Feature> PALE_MOSS_PATCH_BONEMEAL = FeatureUtils.createKey("pale_moss_patch_bonemeal");
   public static final ResourceKey<Feature> TREES_FLOWER_FOREST = FeatureUtils.createKey("trees_flower_forest");
   public static final ResourceKey<Feature> MEADOW_TREES = FeatureUtils.createKey("meadow_trees");
   public static final ResourceKey<Feature> TREES_TAIGA = FeatureUtils.createKey("trees_taiga");
   public static final ResourceKey<Feature> TREES_BADLANDS = FeatureUtils.createKey("trees_badlands");
   public static final ResourceKey<Feature> TREES_GROVE = FeatureUtils.createKey("trees_grove");
   public static final ResourceKey<Feature> TREES_SAVANNA = FeatureUtils.createKey("trees_savanna");
   public static final ResourceKey<Feature> TREES_SNOWY = FeatureUtils.createKey("trees_snowy");
   public static final ResourceKey<Feature> TREES_BIRCH = FeatureUtils.createKey("trees_birch");
   public static final ResourceKey<Feature> BIRCH_TALL = FeatureUtils.createKey("birch_tall");
   public static final ResourceKey<Feature> TREES_WINDSWEPT_HILLS = FeatureUtils.createKey("trees_windswept_hills");
   public static final ResourceKey<Feature> TREES_WATER = FeatureUtils.createKey("trees_water");
   public static final ResourceKey<Feature> TREES_BIRCH_AND_OAK_LEAF_LITTER = FeatureUtils.createKey("trees_birch_and_oak_leaf_litter");
   public static final ResourceKey<Feature> TREES_PLAINS = FeatureUtils.createKey("trees_plains");
   public static final ResourceKey<Feature> TREES_SPARSE_JUNGLE = FeatureUtils.createKey("trees_sparse_jungle");
   public static final ResourceKey<Feature> TREES_OLD_GROWTH_SPRUCE_TAIGA = FeatureUtils.createKey("trees_old_growth_spruce_taiga");
   public static final ResourceKey<Feature> TREES_OLD_GROWTH_PINE_TAIGA = FeatureUtils.createKey("trees_old_growth_pine_taiga");
   public static final ResourceKey<Feature> TREES_JUNGLE = FeatureUtils.createKey("trees_jungle");
   public static final ResourceKey<Feature> TREES_DAPPLED_FOREST = FeatureUtils.createKey("trees_dappled_forest");
   public static final ResourceKey<Feature> BAMBOO_VEGETATION = FeatureUtils.createKey("bamboo_vegetation");
   public static final ResourceKey<Feature> MUSHROOM_ISLAND_VEGETATION = FeatureUtils.createKey("mushroom_island_vegetation");
   public static final ResourceKey<Feature> MANGROVE_VEGETATION = FeatureUtils.createKey("mangrove_vegetation");
   private static final float FALLEN_TREE_ONE_IN_CHANCE = 80.0F;

   private static WeightedList.Builder<BlockState> flowerBedPatchBuilder(final Block flowerBedBlock) {
      return segmentedBlockPatchBuilder(flowerBedBlock, 1, 4, FlowerBedBlock.AMOUNT, FlowerBedBlock.FACING);
   }

   public static WeightedList.Builder<BlockState> leafLitterPatchBuilder(final int minState, final int maxState) {
      return segmentedBlockPatchBuilder(Blocks.LEAF_LITTER, minState, maxState, LeafLitterBlock.AMOUNT, LeafLitterBlock.FACING);
   }

   private static WeightedList.Builder<BlockState> segmentedBlockPatchBuilder(
      final Block block, final int minState, final int maxState, final IntegerProperty amountProperty, final EnumProperty<Direction> directionProperty
   ) {
      WeightedList.Builder<BlockState> segmentedBlockBuild = WeightedList.builder();

      for (int amount = minState; amount <= maxState; amount++) {
         for (Direction direction : Direction.Plane.HORIZONTAL) {
            segmentedBlockBuild.add(block.defaultBlockState().setValue(amountProperty, amount).setValue(directionProperty, direction), 1);
         }
      }

      return segmentedBlockBuild;
   }

   public static BlockPredicateFilter nearWaterPredicate(final Block block) {
      return BlockPredicateFilter.forPredicate(
         BlockPredicate.allOf(
            BlockPredicate.ONLY_IN_AIR_PREDICATE,
            BlockPredicate.wouldSurvive(block),
            BlockPredicate.anyOf(
               BlockPredicate.matchesFluids(CompositeDirection.EAST_DOWN, Fluids.WATER, Fluids.FLOWING_WATER),
               BlockPredicate.matchesFluids(CompositeDirection.WEST_DOWN, Fluids.WATER, Fluids.FLOWING_WATER),
               BlockPredicate.matchesFluids(CompositeDirection.SOUTH_DOWN, Fluids.WATER, Fluids.FLOWING_WATER),
               BlockPredicate.matchesFluids(CompositeDirection.NORTH_DOWN, Fluids.WATER, Fluids.FLOWING_WATER)
            )
         )
      );
   }
}
