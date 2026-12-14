// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools;

import com.google.common.annotations.VisibleForTesting;
import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.DynamicOps;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.block.state.properties.StructureMode;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.CornerConstraint;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.LiquidSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class SinglePoolElement extends StructurePoolElement {
   private static final Comparator<StructureTemplate.JigsawBlockInfo> HIGHEST_SELECTION_PRIORITY_FIRST = Comparator.comparingInt(
         StructureTemplate.JigsawBlockInfo::selectionPriority
      )
      .reversed();
   private static final Codec<Either<Identifier, StructureTemplate>> TEMPLATE_CODEC = Codec.of(
      SinglePoolElement::encodeTemplate, Identifier.CODEC.map(Either::left)
   );
   public static final MapCodec<SinglePoolElement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(templateCodec(), processorsCodec(), projectionCodec(), overrideLiquidSettingsCodec(), cornerConstraintCodec())
         .apply(i, SinglePoolElement::new)
   );
   protected final Either<Identifier, StructureTemplate> template;
   protected final Holder<StructureProcessorList> processors;
   protected final Optional<LiquidSettings> overrideLiquidSettings;

   private static <T> DataResult<T> encodeTemplate(final Either<Identifier, StructureTemplate> template, final DynamicOps<T> ops, final T prefix) {
      Optional<Identifier> location = template.left();
      return location.isEmpty() ? DataResult.error(() -> "Can not serialize a runtime pool element") : Identifier.CODEC.encode(location.get(), ops, prefix);
   }

   protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Holder<StructureProcessorList>> processorsCodec() {
      return StructureProcessorType.LIST_CODEC.fieldOf("processors").forGetter(t -> t.processors);
   }

   protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Optional<LiquidSettings>> overrideLiquidSettingsCodec() {
      return LiquidSettings.CODEC.optionalFieldOf("override_liquid_settings").forGetter(t -> t.overrideLiquidSettings);
   }

   protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Either<Identifier, StructureTemplate>> templateCodec() {
      return TEMPLATE_CODEC.fieldOf("location").forGetter(t -> t.template);
   }

   protected SinglePoolElement(
      final Either<Identifier, StructureTemplate> template,
      final Holder<StructureProcessorList> processors,
      final StructureTemplatePool.Projection projection,
      final Optional<LiquidSettings> overrideLiquidSettings,
      final Optional<CornerConstraint> cornerConstraint
   ) {
      super(projection, cornerConstraint);
      this.template = template;
      this.processors = processors;
      this.overrideLiquidSettings = overrideLiquidSettings;
   }

   @Override
   public Vec3i getSize(final StructureTemplateManager structureTemplateManager, final Rotation rotation) {
      StructureTemplate template = this.getTemplate(structureTemplateManager);
      return template.getSize(rotation);
   }

   private StructureTemplate getTemplate(final StructureTemplateManager structureTemplateManager) {
      return (StructureTemplate)this.template.map(structureTemplateManager::getOrEmpty, Function.identity());
   }

   public List<StructureTemplate.StructureBlockInfo> getDataMarkers(
      final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation, final boolean absolute
   ) {
      StructureTemplate template = this.getTemplate(structureTemplateManager);
      List<StructureTemplate.StructureBlockInfo> structureBlocks = template.filterBlocks(
         position, new StructurePlaceSettings().setRotation(rotation), Blocks.STRUCTURE_BLOCK, absolute
      );
      List<StructureTemplate.StructureBlockInfo> dataMarkers = new ArrayList<>();

      for (StructureTemplate.StructureBlockInfo info : structureBlocks) {
         CompoundTag nbt = info.nbt();
         if (nbt != null) {
            StructureMode mode = nbt.<StructureMode>read("mode", StructureMode.LEGACY_CODEC).orElseThrow();
            if (mode == StructureMode.DATA) {
               dataMarkers.add(info);
            }
         }
      }

      return dataMarkers;
   }

   @Override
   public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(
      final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation, final RandomSource random
   ) {
      List<StructureTemplate.JigsawBlockInfo> jigsaws = this.getTemplate(structureTemplateManager).getJigsaws(position, rotation);
      Util.shuffle(jigsaws, random);
      sortBySelectionPriority(jigsaws);
      return jigsaws;
   }

   @VisibleForTesting
   static void sortBySelectionPriority(final List<StructureTemplate.JigsawBlockInfo> blocks) {
      blocks.sort(HIGHEST_SELECTION_PRIORITY_FIRST);
   }

   @Override
   public BoundingBox getBoundingBox(final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation) {
      StructureTemplate template = this.getTemplate(structureTemplateManager);
      return template.getBoundingBox(new StructurePlaceSettings().setRotation(rotation), position);
   }

   @Override
   public boolean place(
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
   ) {
      StructureTemplate template = this.getTemplate(structureTemplateManager);
      StructurePlaceSettings settings = this.getSettings(rotation, chunkBB, liquidSettings, keepJigsaws);
      if (!template.placeInWorld(level, position, referencePos, settings, random, 18)) {
         return false;
      }

      for (StructureTemplate.StructureBlockInfo dataMarker : StructureTemplate.processBlockInfos(
         level, position, referencePos, settings, this.getDataMarkers(structureTemplateManager, position, rotation, false)
      )) {
         this.handleDataMarker(level, dataMarker, position, rotation, random, chunkBB);
      }

      return true;
   }

   protected StructurePlaceSettings getSettings(
      final Rotation rotation, final BoundingBox chunkBB, final LiquidSettings liquidSettings, final boolean keepJigsaws
   ) {
      StructurePlaceSettings settings = new StructurePlaceSettings();
      settings.setBoundingBox(chunkBB);
      settings.setRotation(rotation);
      settings.setKnownShape(true);
      settings.setIgnoreEntities(false);
      settings.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
      settings.setFinalizeEntities(true);
      settings.setLiquidSettings(this.overrideLiquidSettings.orElse(liquidSettings));
      if (!keepJigsaws) {
         settings.addProcessor(JigsawReplacementProcessor.INSTANCE);
      }

      this.processors.value().list().forEach(settings::addProcessor);
      this.getProjection().getProcessors().forEach(settings::addProcessor);
      return settings;
   }

   @Override
   public StructurePoolElementType<?> getType() {
      return StructurePoolElementType.SINGLE;
   }

   @Override
   public String toString() {
      return "Single[" + this.template + "]";
   }

   @VisibleForTesting
   public Identifier getTemplateLocation() {
      return (Identifier)this.template.orThrow();
   }
}
