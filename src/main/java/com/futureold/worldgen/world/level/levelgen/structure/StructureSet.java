// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.StructureSet (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.world.level.levelgen.structure.placement.StructurePlacement;

public record StructureSet(List<StructureSet.StructureSelectionEntry> structures, StructurePlacement placement) {
   public static final Codec<StructureSet> DIRECT_CODEC = RecordCodecBuilder.create(
      i -> i.group(
            StructureSet.StructureSelectionEntry.CODEC.listOf().fieldOf("structures").forGetter(StructureSet::structures),
            StructurePlacement.CODEC.fieldOf("placement").forGetter(StructureSet::placement)
         )
         .apply(i, StructureSet::new)
   );
   public static final Codec<Holder<StructureSet>> CODEC = RegistryCodecs.holder(Registries.STRUCTURE_SET, DIRECT_CODEC);

   public StructureSet(final Holder<Structure> singleEntry, final StructurePlacement placement) {
      this(List.of(new StructureSet.StructureSelectionEntry(singleEntry, 1)), placement);
   }

   public static StructureSet.StructureSelectionEntry entry(final Holder<Structure> structure, final int weight) {
      return new StructureSet.StructureSelectionEntry(structure, weight);
   }

   public static StructureSet.StructureSelectionEntry entry(final Holder<Structure> structure) {
      return new StructureSet.StructureSelectionEntry(structure, 1);
   }

   public record StructureSelectionEntry(Holder<Structure> structure, int weight) {
      public static final Codec<StructureSet.StructureSelectionEntry> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Structure.CODEC.fieldOf("structure").forGetter(StructureSet.StructureSelectionEntry::structure),
               ExtraCodecs.POSITIVE_INT.fieldOf("weight").forGetter(StructureSet.StructureSelectionEntry::weight)
            )
            .apply(i, StructureSet.StructureSelectionEntry::new)
      );
   }
}
