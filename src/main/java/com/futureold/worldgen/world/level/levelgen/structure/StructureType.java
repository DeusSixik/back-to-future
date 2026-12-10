// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.StructureType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.world.level.levelgen.structure.structures.JigsawStructure;
import com.futureold.worldgen.world.level.levelgen.structure.structures.MineshaftStructure;
import com.futureold.worldgen.world.level.levelgen.structure.structures.RuinedPortalStructure;
import com.futureold.worldgen.world.level.levelgen.structure.structures.StrongholdStructure;

public interface StructureType<S extends Structure> {
   StructureType<JigsawStructure> JIGSAW = register("jigsaw", JigsawStructure.CODEC);
   StructureType<MineshaftStructure> MINESHAFT = register("mineshaft", MineshaftStructure.CODEC);
   StructureType<RuinedPortalStructure> RUINED_PORTAL = register("ruined_portal", RuinedPortalStructure.CODEC);
   StructureType<StrongholdStructure> STRONGHOLD = register("stronghold", StrongholdStructure.CODEC);

   MapCodec<S> codec();

   private static <S extends Structure> StructureType<S> register(final String id, final MapCodec<S> codec) {
      return Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id, () -> codec);
   }
}
