// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools;

import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.CornerConstraint;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.LiquidSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.futureold.worldgen.annotations.Nullable;

public abstract class StructurePoolElement {
   public static final Codec<StructurePoolElement> CODEC = BuiltInRegistries.STRUCTURE_POOL_ELEMENT
      .byNameCodec()
      .dispatch("element_type", StructurePoolElement::getType, StructurePoolElementType::codec);
   private static final Holder<StructureProcessorList> EMPTY = Holder.direct(new StructureProcessorList(List.of()));
   private volatile StructureTemplatePool.@Nullable Projection projection;
   private volatile Optional<CornerConstraint> cornerConstraint;

   protected static <E extends StructurePoolElement> RecordCodecBuilder<E, StructureTemplatePool.Projection> projectionCodec() {
      return StructureTemplatePool.Projection.CODEC.fieldOf("projection").forGetter(StructurePoolElement::getProjection);
   }

   protected static <E extends StructurePoolElement> RecordCodecBuilder<E, Optional<CornerConstraint>> cornerConstraintCodec() {
      return CornerConstraint.CODEC.optionalFieldOf("corner_constraint").forGetter(StructurePoolElement::getCornerConstraint);
   }

   protected StructurePoolElement(final StructureTemplatePool.Projection projection, final Optional<CornerConstraint> cornerConstraint) {
      this.projection = projection;
      this.cornerConstraint = cornerConstraint;
   }

   public abstract Vec3i getSize(StructureTemplateManager structureTemplateManager, Rotation rotation);

   public abstract List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(
      StructureTemplateManager structureTemplateManager, BlockPos position, Rotation rotation, RandomSource random
   );

   public abstract BoundingBox getBoundingBox(StructureTemplateManager structureTemplateManager, BlockPos position, Rotation rotation);

   public abstract boolean place(
      final StructureTemplateManager structureTemplateManager,
      final WorldGenLevel level,
      final StructureManager structureManager,
      final ChunkGenerator generator,
      final BlockPos position,
      final BlockPos referencePos,
      final Rotation rotation,
      final BoundingBox chunkBB,
      final RandomSource random,
      final LiquidSettings liquidSettings,
      final boolean keepJigsaws
   );

   public abstract StructurePoolElementType<?> getType();

   public void handleDataMarker(
      final LevelAccessor level,
      final StructureTemplate.StructureBlockInfo dataMarker,
      final BlockPos position,
      final Rotation rotation,
      final RandomSource random,
      final BoundingBox chunkBB
   ) {
   }

   public StructurePoolElement setProjection(final StructureTemplatePool.Projection projection) {
      this.projection = projection;
      return this;
   }

   public StructureTemplatePool.Projection getProjection() {
      StructureTemplatePool.Projection projection = this.projection;
      if (projection == null) {
         throw new IllegalStateException();
      } else {
         return projection;
      }
   }

   public Optional<CornerConstraint> getCornerConstraint() {
      return this.cornerConstraint;
   }

   public int getGroundLevelDelta() {
      return 1;
   }

   public static Function<StructureTemplatePool.Projection, EmptyPoolElement> empty() {
      return p -> EmptyPoolElement.INSTANCE;
   }

   public static Function<StructureTemplatePool.Projection, LegacySinglePoolElement> legacy(final String location) {
      return p -> new LegacySinglePoolElement(Either.left(Identifier.parse(location)), EMPTY, p, Optional.empty(), Optional.empty());
   }

   public static Function<StructureTemplatePool.Projection, LegacySinglePoolElement> legacy(
      final String location, final Holder<StructureProcessorList> processors
   ) {
      return p -> new LegacySinglePoolElement(Either.left(Identifier.parse(location)), processors, p, Optional.empty(), Optional.empty());
   }

   public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String location) {
      return p -> new SinglePoolElement(Either.left(Identifier.parse(location)), EMPTY, p, Optional.empty(), Optional.empty());
   }

   public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String location, final Holder<StructureProcessorList> processors) {
      return p -> new SinglePoolElement(Either.left(Identifier.parse(location)), processors, p, Optional.empty(), Optional.empty());
   }

   public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String location, final LiquidSettings overrideLiquidSettings) {
      return p -> new SinglePoolElement(Either.left(Identifier.parse(location)), EMPTY, p, Optional.of(overrideLiquidSettings), Optional.empty());
   }

   public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(
      final String location, final Holder<StructureProcessorList> processors, final LiquidSettings overrideLiquidSettings
   ) {
      return p -> new SinglePoolElement(Either.left(Identifier.parse(location)), processors, p, Optional.of(overrideLiquidSettings), Optional.empty());
   }

   public static Function<StructureTemplatePool.Projection, FeaturePoolElement> feature(final Holder<PlacedFeature> feature) {
      return p -> new FeaturePoolElement(feature, p, Optional.empty());
   }

   public static Function<StructureTemplatePool.Projection, ListPoolElement> list(
      final List<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>> elements
   ) {
      return p -> new ListPoolElement(elements.stream().map(e -> e.apply(p)).collect(Collectors.toList()), p, Optional.empty());
   }
}
