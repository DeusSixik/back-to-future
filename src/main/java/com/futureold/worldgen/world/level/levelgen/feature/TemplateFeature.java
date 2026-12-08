// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.TemplateFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessor;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public record TemplateFeature(WeightedList<TemplateFeature.TemplateEntry> templates, Optional<Holder<StructureProcessorList>> processors) implements Feature {
   public static final MapCodec<TemplateFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            WeightedList.codec(TemplateFeature.TemplateEntry.CODEC).fieldOf("templates").forGetter(TemplateFeature::templates),
            StructureProcessorType.LIST_CODEC.optionalFieldOf("processors").forGetter(TemplateFeature::processors)
         )
         .apply(i, TemplateFeature::new)
   );

   public TemplateFeature(final WeightedList<TemplateFeature.TemplateEntry> templates) {
      this(templates, Optional.empty());
   }

   public static TemplateFeature simple(final Identifier id, final Holder<StructureProcessorList> processors) {
      return new TemplateFeature(WeightedList.of(TemplateFeature.TemplateEntry.of(id)), Optional.of(processors));
   }

   public static TemplateFeature simple(final Identifier id) {
      return new TemplateFeature(WeightedList.of(TemplateFeature.TemplateEntry.of(id)), Optional.empty());
   }

   @Override
   public MapCodec<TemplateFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      TemplateFeature.TemplateEntry templateEntry = this.templates.getRandomOrThrow(random);
      Rotation rotation = Util.getRandom(templateEntry.rotations(), random);
      StructureTemplateManager structureTemplateManager = level.getLevel().getServer().getStructureTemplateManager();
      StructureTemplate template = structureTemplateManager.getOrCreate(templateEntry.template());
      Vec3i offsetX = this.getRotatedOffset(rotation, Direction.Axis.X, template);
      Vec3i offsetZ = this.getRotatedOffset(rotation, Direction.Axis.Z, template);
      BlockPos pos = origin.offset(offsetX).offset(offsetZ);
      StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation).setRandom(random);
      if (this.processors.isPresent()) {
         for (StructureProcessor processor : this.processors.get().value().list()) {
            settings.addProcessor(processor);
         }
      }

      return template.placeInWorld(level, pos, pos, settings, random, 3);
   }

   private Vec3i getRotatedOffset(final Rotation rotation, final Direction.Axis axis, final StructureTemplate template) {
      return rotation.rotate(axis.getNegative()).getUnitVec3i().multiply(template.getSize().get(axis) / 2);
   }

   public record TemplateEntry(Identifier template, List<Rotation> rotations) {
      public static final Codec<TemplateFeature.TemplateEntry> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Identifier.CODEC.fieldOf("id").forGetter(TemplateFeature.TemplateEntry::template),
               Rotation.CODEC.listOf().optionalFieldOf("rotations", List.of(Rotation.values())).forGetter(TemplateFeature.TemplateEntry::rotations)
            )
            .apply(i, TemplateFeature.TemplateEntry::new)
      );

      public static TemplateFeature.TemplateEntry of(final Identifier template) {
         return new TemplateFeature.TemplateEntry(template, List.of(Rotation.values()));
      }
   }
}
