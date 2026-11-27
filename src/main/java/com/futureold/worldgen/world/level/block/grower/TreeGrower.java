// Ported from Minecraft 26.3: net.minecraft.world.level.block.grower.TreeGrower (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.grower;

import com.futureold.worldgen.datafixers.util.Pair;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.data.worldgen.features.TreeFeatures;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.random.Weighted;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;
import com.futureold.worldgen.annotations.Nullable;

public final class TreeGrower {
   private static final Map<String, TreeGrower> GROWERS = new Object2ObjectArrayMap();
   public static final Codec<TreeGrower> CODEC = Codec.stringResolver(g -> g.name, GROWERS::get);
   public static final TreeGrower OAK = new TreeGrower(
      "oak",
      WeightedList.of(new Weighted<>(TreeFeatures.OAK, 9), new Weighted<>(TreeFeatures.FANCY_OAK, 1)),
      WeightedList.of(),
      WeightedList.of(new Weighted<>(TreeFeatures.OAK_BEES_005, 9), new Weighted<>(TreeFeatures.FANCY_OAK_BEES_005, 1)),
      TreeFeatures.OAK
   );
   public static final TreeGrower SPRUCE = new TreeGrower(
      "spruce",
      WeightedList.of(TreeFeatures.SPRUCE),
      WeightedList.of(new Weighted<>(TreeFeatures.MEGA_SPRUCE, 1), new Weighted<>(TreeFeatures.MEGA_PINE, 1)),
      WeightedList.of(),
      TreeFeatures.SPRUCE
   );
   public static final TreeGrower MANGROVE = new TreeGrower(
      "mangrove",
      WeightedList.of(new Weighted<>(TreeFeatures.MANGROVE, 15), new Weighted<>(TreeFeatures.TALL_MANGROVE, 85)),
      WeightedList.of(),
      WeightedList.of(),
      TreeFeatures.MANGROVE
   );
   public static final TreeGrower AZALEA = new TreeGrower(
      "azalea", WeightedList.of(TreeFeatures.AZALEA_TREE), WeightedList.of(), WeightedList.of(), TreeFeatures.AZALEA_TREE
   );
   public static final TreeGrower BIRCH = new TreeGrower(
      "birch", WeightedList.of(TreeFeatures.BIRCH), WeightedList.of(), WeightedList.of(TreeFeatures.BIRCH_BEES_005), TreeFeatures.BIRCH
   );
   public static final TreeGrower JUNGLE = new TreeGrower(
      "jungle",
      WeightedList.of(TreeFeatures.JUNGLE_TREE_NO_VINE),
      WeightedList.of(TreeFeatures.MEGA_JUNGLE_TREE),
      WeightedList.of(),
      TreeFeatures.JUNGLE_TREE_NO_VINE
   );
   public static final TreeGrower ACACIA = new TreeGrower(
      "acacia", WeightedList.of(TreeFeatures.ACACIA), WeightedList.of(), WeightedList.of(), TreeFeatures.ACACIA
   );
   public static final TreeGrower CHERRY = new TreeGrower(
      "cherry", WeightedList.of(TreeFeatures.CHERRY), WeightedList.of(), WeightedList.of(TreeFeatures.CHERRY_BEES_005), TreeFeatures.CHERRY
   );
   public static final TreeGrower DARK_OAK = new TreeGrower("dark_oak", WeightedList.of(), WeightedList.of(TreeFeatures.DARK_OAK), WeightedList.of(), null);
   public static final TreeGrower PALE_OAK = new TreeGrower(
      "pale_oak", WeightedList.of(), WeightedList.of(TreeFeatures.PALE_OAK_BONEMEAL), WeightedList.of(), null
   );
   public static final TreeGrower POPLAR = new TreeGrower(
      "poplar",
      WeightedList.of(new Weighted<>(TreeFeatures.RED_POPLAR, 1), new Weighted<>(TreeFeatures.ORANGE_POPLAR, 1), new Weighted<>(TreeFeatures.YELLOW_POPLAR, 1)),
      WeightedList.of(),
      WeightedList.of(),
      TreeFeatures.RED_POPLAR
   );
   private final String name;
   private final WeightedList<ResourceKey<Feature>> trees;
   private final WeightedList<ResourceKey<Feature>> megaTrees;
   private final WeightedList<ResourceKey<Feature>> flowerTrees;
   private final @Nullable ResourceKey<Feature> shortestTreeType;

   public TreeGrower(
      final String name,
      final WeightedList<ResourceKey<Feature>> trees,
      final WeightedList<ResourceKey<Feature>> megaTrees,
      final WeightedList<ResourceKey<Feature>> flowerTrees,
      final @Nullable ResourceKey<Feature> shortestTreeType
   ) {
      this.name = name;
      this.trees = trees;
      this.megaTrees = megaTrees;
      this.flowerTrees = flowerTrees;
      this.shortestTreeType = shortestTreeType;
      GROWERS.put(name, this);
   }

   private @Nullable ResourceKey<Feature> getConfiguredFeature(final RandomSource random, final boolean hasFlowers) {
      return hasFlowers && !this.flowerTrees.isEmpty() ? this.flowerTrees.getRandom(random).orElse(null) : this.trees.getRandom(random).orElse(null);
   }

   private @Nullable ResourceKey<Feature> getConfiguredMegaFeature(final RandomSource random) {
      return this.megaTrees.getRandom(random).orElse(null);
   }

   private static boolean isTwoByTwoSapling(final BlockState state, final List<Pair<BlockState, BlockPos>> surroundingBlocks) {
      Block block = state.getBlock();

      for (Pair<BlockState, BlockPos> surroundingBlock : surroundingBlocks) {
         BlockState surroundingBlockState = (BlockState)surroundingBlock.getFirst();
         if (!surroundingBlockState.is(block)) {
            return false;
         }
      }

      return true;
   }

   private boolean hasFlowers(final LevelAccessor level, final BlockPos pos) {
      return level.findBlocksIn(pos.offset(-2, -1, -2), pos.offset(2, 1, 2)).filterState(state -> state.is(BlockTags.FLOWERS)).anyMatched();
   }

   private record TwoByTwoSaplingPos(int offsetX, int offsetZ, List<Pair<BlockState, BlockPos>> groundLevelSurroundingBlocks) {
   }
}
