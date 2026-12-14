// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools;

import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.CornerConstraint;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.LiquidSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class LegacySinglePoolElement extends SinglePoolElement {
   public static final MapCodec<LegacySinglePoolElement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(templateCodec(), processorsCodec(), projectionCodec(), overrideLiquidSettingsCodec(), cornerConstraintCodec())
         .apply(i, LegacySinglePoolElement::new)
   );

   protected LegacySinglePoolElement(
      final Either<Identifier, StructureTemplate> template,
      final Holder<StructureProcessorList> processors,
      final StructureTemplatePool.Projection projection,
      final Optional<LiquidSettings> liquidSettings,
      final Optional<CornerConstraint> cornerConstraint
   ) {
      super(template, processors, projection, liquidSettings, cornerConstraint);
   }

   @Override
   protected StructurePlaceSettings getSettings(
      final Rotation rotation, final BoundingBox chunkBB, final LiquidSettings liquidSettings, final boolean keepJigsaws
   ) {
      StructurePlaceSettings settings = super.getSettings(rotation, chunkBB, liquidSettings, keepJigsaws);
      settings.popProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
      settings.addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
      return settings;
   }

   @Override
   public StructurePoolElementType<?> getType() {
      return StructurePoolElementType.LEGACY;
   }

   @Override
   public String toString() {
      return "LegacySingle[" + this.template + "]";
   }
}
