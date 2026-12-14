// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.structures.JungleTempleStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.levelgen.structure.SinglePieceStructure;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;

public class JungleTempleStructure extends SinglePieceStructure {
   public static final MapCodec<JungleTempleStructure> CODEC = simpleCodec(JungleTempleStructure::new);

   public JungleTempleStructure(final Structure.StructureSettings settings) {
      super(JungleTemplePiece::new, 12, 15, settings);
   }

   @Override
   public StructureType<?> type() {
      return StructureType.JUNGLE_TEMPLE;
   }
}
