// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.Codec;
import java.util.List;
import java.util.function.BiPredicate;
import com.futureold.worldgen.advancements.predicates.StatePropertiesPredicate;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Directional;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.material.FlowingFluid;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.Fluids;

public interface BlockPredicate extends BiPredicate<LevelAccessor, BlockPos> {
   Codec<BlockPredicate> CODEC = BuiltInRegistries.BLOCK_PREDICATE_TYPE.byNameCodec().dispatch(BlockPredicate::type, BlockPredicateType::codec);
   BlockPredicate ONLY_IN_AIR_PREDICATE = matchesTag(BlockTags.AIR);
   BlockPredicate ONLY_IN_AIR_OR_WATER_PREDICATE = anyOf(ONLY_IN_AIR_PREDICATE, matchesBlocks(Blocks.WATER));
   StatePropertiesPredicate FLUID_SOURCE_BLOCK = StatePropertiesPredicate.Builder.properties().hasProperty(FlowingFluid.SOURCE, true).build();
   StatePropertiesPredicate ANY_FLUID_STATE = StatePropertiesPredicate.EMPTY;

   BlockPredicateType<?> type();

   static BlockPredicate allOf(final List<BlockPredicate> predicates) {
      return new AllOfPredicate(predicates);
   }

   static BlockPredicate allOf(final BlockPredicate... predicates) {
      return allOf(List.of(predicates));
   }

   static BlockPredicate allOf(final BlockPredicate a, final BlockPredicate b) {
      return allOf(List.of(a, b));
   }

   static BlockPredicate anyOf(final List<BlockPredicate> predicates) {
      return new AnyOfPredicate(predicates);
   }

   static BlockPredicate anyOf(final BlockPredicate... predicates) {
      return anyOf(List.of(predicates));
   }

   static BlockPredicate anyOf(final BlockPredicate a, final BlockPredicate b) {
      return anyOf(List.of(a, b));
   }

   static BlockPredicate matchesBlocks(final Vec3i offset, final List<Block> blocks) {
      return new MatchingBlocksPredicate(offset, HolderSet.direct(Block::builtInRegistryHolder, blocks));
   }

   static BlockPredicate matchesBlocks(final Directional directional, final Block... blocks) {
      return matchesBlocks(directional.getStep(), List.of(blocks));
   }

   static BlockPredicate matchesBlocks(final Block... blocks) {
      return matchesBlocks(Vec3i.ZERO, List.of(blocks));
   }

   static BlockPredicate matchesTag(final Vec3i offset, final TagKey<Block> tag) {
      return new MatchingBlockTagPredicate(offset, tag);
   }

   static BlockPredicate matchesTag(final Directional directional, final TagKey<Block> tag) {
      return matchesTag(directional.getStep(), tag);
   }

   static BlockPredicate matchesTag(final TagKey<Block> tag) {
      return matchesTag(Vec3i.ZERO, tag);
   }

   static BlockPredicate matchesFluids(final Directional directional, final Fluid... fluids) {
      return matchesFluids(directional.getStep(), List.of(fluids), ANY_FLUID_STATE);
   }

   static BlockPredicate matchesSourceFluids(final Directional directional, final Fluid... fluids) {
      return matchesFluids(directional.getStep(), List.of(fluids), FLUID_SOURCE_BLOCK);
   }

   static BlockPredicate matchesFluids(final Vec3i offset, final List<Fluid> fluids, final StatePropertiesPredicate stateProperties) {
      return new MatchingFluidsPredicate(offset, HolderSet.direct(Fluid::builtInRegistryHolder, fluids), stateProperties);
   }

   static BlockPredicate matchesFluids(final Fluid... fluids) {
      return matchesFluids(Vec3i.ZERO, List.of(fluids), ANY_FLUID_STATE);
   }

   static BlockPredicate matchesSourceFluids(final Fluid... fluids) {
      return matchesFluids(Vec3i.ZERO, List.of(fluids), FLUID_SOURCE_BLOCK);
   }

   static BlockPredicate not(final BlockPredicate predicate) {
      return new NotPredicate(predicate);
   }

   static BlockPredicate replaceable() {
      return new ReplaceablePredicate(Vec3i.ZERO);
   }

   static BlockPredicate wouldSurvive(final Block block) {
      return new WouldSurvivePredicate(Vec3i.ZERO, block.defaultBlockState());
   }

   static BlockPredicate hasSturdyFace(final Direction direction) {
      return new HasSturdyFacePredicate(Vec3i.ZERO, direction);
   }

   static BlockPredicate hasSturdyFace(final Directional offset, final Direction direction) {
      return new HasSturdyFacePredicate(offset.getStep(), direction);
   }

   static BlockPredicate solid(final Directional directional) {
      return new SolidPredicate(directional.getStep());
   }

   static BlockPredicate solid() {
      return new SolidPredicate(Vec3i.ZERO);
   }

   static BlockPredicate noFluid() {
      return matchesFluids(Vec3i.ZERO, List.of(Fluids.EMPTY), ANY_FLUID_STATE);
   }

   static BlockPredicate insideWorld(final Vec3i offset) {
      return new InsideWorldBoundsPredicate(offset);
   }

   static BlockPredicate alwaysTrue() {
      return TrueBlockPredicate.INSTANCE;
   }

   static BlockPredicate unobstructed() {
      return new UnobstructedPredicate(Vec3i.ZERO);
   }

   static BlockPredicate heightRange(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
      return new HeightRangePredicate(minInclusive, maxInclusive);
   }

   static BlockPredicate volumeMatch(final Vec3i min, final Vec3i max, final BlockPredicate match) {
      return new VolumeMatchPredicate(min, max, match);
   }

   static BlockPredicate belowHeightmap(final Heightmap.Types heightmap) {
      return new BelowHeightmapPredicate(heightmap);
   }
}
