// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import java.util.List;

public class StructureProcessorList {
   private final List<StructureProcessor> list;

   public StructureProcessorList(final List<StructureProcessor> list) {
      this.list = list;
   }

   public List<StructureProcessor> list() {
      return this.list;
   }

   @Override
   public String toString() {
      return "ProcessorList[" + this.list + "]";
   }
}
