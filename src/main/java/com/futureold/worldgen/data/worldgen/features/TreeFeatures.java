// Ported from Minecraft 26.4: net.minecraft.data.worldgen.features.TreeFeatures (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.data.worldgen.features;

import java.util.List;
import java.util.OptionalInt;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.util.valueproviders.ConstantInt;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.UniformInt;
import com.futureold.worldgen.util.valueproviders.WeightedListInt;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.feature.FallenTreeFeature;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;
import com.futureold.worldgen.world.level.levelgen.feature.TreeFeature;
import com.futureold.worldgen.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import com.futureold.worldgen.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import com.futureold.worldgen.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import com.futureold.worldgen.world.level.levelgen.feature.foliageplacers.CherryFoliagePlacer;
import com.futureold.worldgen.world.level.levelgen.feature.foliageplacers.DarkOakFoliagePlacer;
import com.futureold.worldgen.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import com.futureold.worldgen.world.level.levelgen.feature.foliageplacers.PoplarFoliagePlacer;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import com.futureold.worldgen.world.level.levelgen.feature.treedecorators.AttachedToLogsDecorator;
import com.futureold.worldgen.world.level.levelgen.feature.treedecorators.ShelfMushroomDecorator;
import com.futureold.worldgen.world.level.levelgen.feature.treedecorators.TrunkVineDecorator;
import com.futureold.worldgen.world.level.levelgen.feature.trunkplacers.CherryTrunkPlacer;
import com.futureold.worldgen.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer;
import com.futureold.worldgen.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import com.futureold.worldgen.world.level.levelgen.feature.trunkplacers.PoplarTrunkPlacer;
import com.futureold.worldgen.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;

public class TreeFeatures {
   public static final ResourceKey<Feature> CRIMSON_FUNGUS = FeatureUtils.createKey("crimson_fungus");
   public static final ResourceKey<Feature> CRIMSON_FUNGUS_PLANTED = FeatureUtils.createKey("crimson_fungus_planted");
   public static final ResourceKey<Feature> WARPED_FUNGUS = FeatureUtils.createKey("warped_fungus");
   public static final ResourceKey<Feature> WARPED_FUNGUS_PLANTED = FeatureUtils.createKey("warped_fungus_planted");
   public static final ResourceKey<Feature> HUGE_BROWN_MUSHROOM = FeatureUtils.createKey("huge_brown_mushroom");
   public static final ResourceKey<Feature> HUGE_RED_MUSHROOM = FeatureUtils.createKey("huge_red_mushroom");
   public static final ResourceKey<Feature> OAK = FeatureUtils.createKey("oak");
   public static final ResourceKey<Feature> DARK_OAK = FeatureUtils.createKey("dark_oak");
   public static final ResourceKey<Feature> PALE_OAK = FeatureUtils.createKey("pale_oak");
   public static final ResourceKey<Feature> PALE_OAK_BONEMEAL = FeatureUtils.createKey("pale_oak_bonemeal");
   public static final ResourceKey<Feature> PALE_OAK_CREAKING = FeatureUtils.createKey("pale_oak_creaking");
   public static final ResourceKey<Feature> BIRCH = FeatureUtils.createKey("birch");
   public static final ResourceKey<Feature> ACACIA = FeatureUtils.createKey("acacia");
   public static final ResourceKey<Feature> SPRUCE = FeatureUtils.createKey("spruce");
   public static final ResourceKey<Feature> PINE = FeatureUtils.createKey("pine");
   public static final ResourceKey<Feature> JUNGLE_TREE = FeatureUtils.createKey("jungle_tree");
   public static final ResourceKey<Feature> FANCY_OAK = FeatureUtils.createKey("fancy_oak");
   public static final ResourceKey<Feature> JUNGLE_TREE_NO_VINE = FeatureUtils.createKey("jungle_tree_no_vine");
   public static final ResourceKey<Feature> MEGA_JUNGLE_TREE = FeatureUtils.createKey("mega_jungle_tree");
   public static final ResourceKey<Feature> MEGA_SPRUCE = FeatureUtils.createKey("mega_spruce");
   public static final ResourceKey<Feature> MEGA_PINE = FeatureUtils.createKey("mega_pine");
   public static final ResourceKey<Feature> SUPER_BIRCH_BEES_0002 = FeatureUtils.createKey("super_birch_bees_0002");
   public static final ResourceKey<Feature> SUPER_BIRCH_BEES = FeatureUtils.createKey("super_birch_bees");
   public static final ResourceKey<Feature> SWAMP_OAK = FeatureUtils.createKey("swamp_oak");
   public static final ResourceKey<Feature> JUNGLE_BUSH = FeatureUtils.createKey("jungle_bush");
   public static final ResourceKey<Feature> AZALEA_TREE = FeatureUtils.createKey("azalea_tree");
   public static final ResourceKey<Feature> MANGROVE = FeatureUtils.createKey("mangrove");
   public static final ResourceKey<Feature> TALL_MANGROVE = FeatureUtils.createKey("tall_mangrove");
   public static final ResourceKey<Feature> CHERRY = FeatureUtils.createKey("cherry");
   public static final ResourceKey<Feature> OAK_BEES_0002_LEAF_LITTER = FeatureUtils.createKey("oak_bees_0002_leaf_litter");
   public static final ResourceKey<Feature> OAK_BEES_002 = FeatureUtils.createKey("oak_bees_002");
   public static final ResourceKey<Feature> OAK_BEES_005 = FeatureUtils.createKey("oak_bees_005");
   public static final ResourceKey<Feature> BIRCH_BEES_0002 = FeatureUtils.createKey("birch_bees_0002");
   public static final ResourceKey<Feature> BIRCH_BEES_0002_LEAF_LITTER = FeatureUtils.createKey("birch_bees_0002_leaf_litter");
   public static final ResourceKey<Feature> BIRCH_BEES_002 = FeatureUtils.createKey("birch_bees_002");
   public static final ResourceKey<Feature> BIRCH_BEES_005 = FeatureUtils.createKey("birch_bees_005");
   public static final ResourceKey<Feature> FANCY_OAK_BEES_0002_LEAF_LITTER = FeatureUtils.createKey("fancy_oak_bees_0002_leaf_litter");
   public static final ResourceKey<Feature> FANCY_OAK_BEES_002 = FeatureUtils.createKey("fancy_oak_bees_002");
   public static final ResourceKey<Feature> FANCY_OAK_BEES_005 = FeatureUtils.createKey("fancy_oak_bees_005");
   public static final ResourceKey<Feature> FANCY_OAK_BEES = FeatureUtils.createKey("fancy_oak_bees");
   public static final ResourceKey<Feature> CHERRY_BEES_005 = FeatureUtils.createKey("cherry_bees_005");
   public static final ResourceKey<Feature> OAK_LEAF_LITTER = FeatureUtils.createKey("oak_leaf_litter");
   public static final ResourceKey<Feature> DARK_OAK_LEAF_LITTER = FeatureUtils.createKey("dark_oak_leaf_litter");
   public static final ResourceKey<Feature> BIRCH_LEAF_LITTER = FeatureUtils.createKey("birch_leaf_litter");
   public static final ResourceKey<Feature> FANCY_OAK_LEAF_LITTER = FeatureUtils.createKey("fancy_oak_leaf_litter");
   public static final ResourceKey<Feature> RED_POPLAR = FeatureUtils.createKey("red_poplar");
   public static final ResourceKey<Feature> ORANGE_POPLAR = FeatureUtils.createKey("orange_poplar");
   public static final ResourceKey<Feature> YELLOW_POPLAR = FeatureUtils.createKey("yellow_poplar");
   public static final ResourceKey<Feature> RED_POPLAR_LEAF_LITTER = FeatureUtils.createKey("red_poplar_leaf_litter");
   public static final ResourceKey<Feature> ORANGE_POPLAR_LEAF_LITTER = FeatureUtils.createKey("orange_poplar_leaf_litter");
   public static final ResourceKey<Feature> YELLOW_POPLAR_LEAF_LITTER = FeatureUtils.createKey("yellow_poplar_leaf_litter");
   public static final ResourceKey<Feature> FALLEN_OAK_TREE = FeatureUtils.createKey("fallen_oak_tree");
   public static final ResourceKey<Feature> FALLEN_JUNGLE_TREE = FeatureUtils.createKey("fallen_jungle_tree");
   public static final ResourceKey<Feature> FALLEN_SPRUCE_TREE = FeatureUtils.createKey("fallen_spruce_tree");
   public static final ResourceKey<Feature> FALLEN_BIRCH_TREE = FeatureUtils.createKey("fallen_birch_tree");
   public static final ResourceKey<Feature> FALLEN_SUPER_BIRCH_TREE = FeatureUtils.createKey("fallen_super_birch_tree");
   public static final ResourceKey<Feature> FALLEN_POPLAR_TREE = FeatureUtils.createKey("fallen_poplar_tree");

   private static TreeFeature.Builder createStraightBlobTree(
      final Block oakLog,
      final Block oakLeaves,
      final int baseHeight,
      final int heightRandA,
      final int heightRandB,
      final int blobRadius,
      final Holder<BlockStateProvider> belowTrunkProvider
   ) {
      return new TreeFeature.Builder(
         BlockStateProvider.of(oakLog),
         new StraightTrunkPlacer(baseHeight, heightRandA, heightRandB),
         BlockStateProvider.of(oakLeaves),
         new BlobFoliagePlacer(ConstantInt.of(blobRadius), ConstantInt.of(0), 3),
         new TwoLayersFeatureSize(1, 0, 1),
         belowTrunkProvider
      );
   }

   private static TreeFeature.Builder createOak(final Holder<BlockStateProvider> belowTrunkProvider) {
      return createStraightBlobTree(Blocks.OAK_LOG, Blocks.OAK_LEAVES, 4, 2, 0, 2, belowTrunkProvider).ignoreVines();
   }

   private static TreeFeature.Builder createDarkOak(final Holder<BlockStateProvider> belowTrunkProvider) {
      return new TreeFeature.Builder(
         BlockStateProvider.of(Blocks.DARK_OAK_LOG),
         new DarkOakTrunkPlacer(6, 2, 1),
         BlockStateProvider.of(Blocks.DARK_OAK_LEAVES),
         new DarkOakFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0)),
         new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty()),
         belowTrunkProvider
      );
   }

   private static FallenTreeFeature.Builder createFallenOak() {
      return createFallenTrees(Blocks.OAK_LOG, 4, 7).stumpDecorator(TrunkVineDecorator.INSTANCE);
   }

   private static FallenTreeFeature.Builder createFallenBirch(final int maxHeight) {
      return createFallenTrees(Blocks.BIRCH_LOG, 5, maxHeight);
   }

   private static FallenTreeFeature.Builder createFallenJungle() {
      return createFallenTrees(Blocks.JUNGLE_LOG, 4, 11).stumpDecorator(TrunkVineDecorator.INSTANCE);
   }

   private static FallenTreeFeature.Builder createFallenSpruce() {
      return createFallenTrees(Blocks.SPRUCE_LOG, 6, 10);
   }

   private static FallenTreeFeature.Builder createFallenPoplar() {
      return FallenTreeFeature.builder(BlockStateProvider.of(Blocks.POPLAR_LOG), UniformInt.of(4, 7))
         .logDecorator(new AttachedToLogsDecorator(0.1F, BlockStateProvider.holderOf(Blocks.BROWN_MUSHROOM), List.of(Direction.UP)))
         .logDecorator(new ShelfMushroomDecorator(0.8F));
   }

   private static FallenTreeFeature.Builder createFallenTrees(final Block logBlock, final int minLength, final int maxLength) {
      return FallenTreeFeature.builder(BlockStateProvider.of(logBlock), UniformInt.of(minLength, maxLength))
         .logDecorator(
            new AttachedToLogsDecorator(
               0.1F,
               Holder.direct(
                  new WeightedStateProvider(
                     WeightedList.<BlockState>builder().add(Blocks.RED_MUSHROOM.defaultBlockState(), 2).add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 1)
                  )
               ),
               List.of(Direction.UP)
            )
         );
   }

   private static TreeFeature.Builder createBirch(final Holder<BlockStateProvider> belowTrunkProvider) {
      return createStraightBlobTree(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 5, 2, 0, 2, belowTrunkProvider).ignoreVines();
   }

   private static TreeFeature.Builder createSuperBirch(final Holder<BlockStateProvider> belowTrunkProvider) {
      return createStraightBlobTree(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 5, 2, 6, 2, belowTrunkProvider).ignoreVines();
   }

   private static TreeFeature.Builder createJungleTree(final Holder<BlockStateProvider> belowTrunkProvider) {
      return createStraightBlobTree(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 4, 8, 0, 2, belowTrunkProvider);
   }

   private static TreeFeature.Builder createFancyOak(final Holder<BlockStateProvider> belowTrunkProvider) {
      return new TreeFeature.Builder(
            BlockStateProvider.of(Blocks.OAK_LOG),
            new FancyTrunkPlacer(3, 11, 0),
            BlockStateProvider.of(Blocks.OAK_LEAVES),
            new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
            new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)),
            belowTrunkProvider
         )
         .ignoreVines();
   }

   private static TreeFeature.Builder cherry(final Holder<BlockStateProvider> belowTrunkProvider) {
      return new TreeFeature.Builder(
            BlockStateProvider.of(Blocks.CHERRY_LOG),
            new CherryTrunkPlacer(
               7,
               1,
               0,
               new WeightedListInt(WeightedList.<IntProvider>builder().add(ConstantInt.of(1), 1).add(ConstantInt.of(2), 1).add(ConstantInt.of(3), 1).build()),
               UniformInt.of(2, 4),
               UniformInt.of(-4, -3),
               UniformInt.of(-1, 0)
            ),
            BlockStateProvider.of(Blocks.CHERRY_LEAVES),
            new CherryFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), ConstantInt.of(5), 0.25F, 0.5F, 0.16666667F, 0.33333334F),
            new TwoLayersFeatureSize(1, 0, 2),
            belowTrunkProvider
         )
         .ignoreVines();
   }

   private static TreeFeature.Builder createPoplar(final Block leafBlock, final Holder<BlockStateProvider> belowTrunkProvider) {
      return new TreeFeature.Builder(
            BlockStateProvider.of(Blocks.POPLAR_LOG),
            new PoplarTrunkPlacer(7, 4, 0, ConstantInt.of(4), UniformInt.of(1, 4)),
            BlockStateProvider.of(leafBlock),
            new PoplarFoliagePlacer(
               new WeightedListInt(
                  WeightedList.<IntProvider>builder()
                     .add(ConstantInt.of(5), 5)
                     .add(ConstantInt.of(6), 5)
                     .add(ConstantInt.of(7), 1)
                     .add(ConstantInt.of(8), 1)
                     .build()
               ),
               ConstantInt.of(0),
               UniformInt.of(5, 6),
               0.15F
            ),
            new TwoLayersFeatureSize(1, 0, 2),
            belowTrunkProvider
         )
         .ignoreVines();
   }
}
