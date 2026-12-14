// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.structures.ShipwreckPieces (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import java.util.Map;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.RandomizableContainer;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.ServerLevelAccessor;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Mirror;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.TemplateStructurePiece;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePieceType;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.futureold.worldgen.world.level.storage.loot.BuiltInLootTables;
import com.futureold.worldgen.world.level.storage.loot.LootTable;

public class ShipwreckPieces {
   private static final int NUMBER_OF_BLOCKS_ALLOWED_IN_WORLD_GEN_REGION = 32;
   private static final BlockPos PIVOT = new BlockPos(4, 0, 15);
   private static final Identifier[] STRUCTURE_LOCATION_BEACHED = new Identifier[]{
      Identifier.withDefaultNamespace("shipwreck/with_mast"),
      Identifier.withDefaultNamespace("shipwreck/sideways_full"),
      Identifier.withDefaultNamespace("shipwreck/sideways_fronthalf"),
      Identifier.withDefaultNamespace("shipwreck/sideways_backhalf"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_full"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf"),
      Identifier.withDefaultNamespace("shipwreck/with_mast_degraded"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_full_degraded"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf_degraded"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf_degraded")
   };
   private static final Identifier[] STRUCTURE_LOCATION_OCEAN = new Identifier[]{
      Identifier.withDefaultNamespace("shipwreck/with_mast"),
      Identifier.withDefaultNamespace("shipwreck/upsidedown_full"),
      Identifier.withDefaultNamespace("shipwreck/upsidedown_fronthalf"),
      Identifier.withDefaultNamespace("shipwreck/upsidedown_backhalf"),
      Identifier.withDefaultNamespace("shipwreck/sideways_full"),
      Identifier.withDefaultNamespace("shipwreck/sideways_fronthalf"),
      Identifier.withDefaultNamespace("shipwreck/sideways_backhalf"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_full"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf"),
      Identifier.withDefaultNamespace("shipwreck/with_mast_degraded"),
      Identifier.withDefaultNamespace("shipwreck/upsidedown_full_degraded"),
      Identifier.withDefaultNamespace("shipwreck/upsidedown_fronthalf_degraded"),
      Identifier.withDefaultNamespace("shipwreck/upsidedown_backhalf_degraded"),
      Identifier.withDefaultNamespace("shipwreck/sideways_full_degraded"),
      Identifier.withDefaultNamespace("shipwreck/sideways_fronthalf_degraded"),
      Identifier.withDefaultNamespace("shipwreck/sideways_backhalf_degraded"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_full_degraded"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf_degraded"),
      Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf_degraded")
   };
   private static final Map<String, ResourceKey<LootTable>> MARKERS_TO_LOOT = Map.of(
      "map_chest", BuiltInLootTables.SHIPWRECK_MAP, "treasure_chest", BuiltInLootTables.SHIPWRECK_TREASURE, "supply_chest", BuiltInLootTables.SHIPWRECK_SUPPLY
   );

   public static ShipwreckPieces.ShipwreckPiece addRandomPiece(
      final StructureTemplateManager structureTemplateManager,
      final BlockPos position,
      final Rotation rotation,
      final StructurePiecesBuilder builder,
      final RandomSource random,
      final boolean isBeached
   ) {
      Identifier identifier = Util.getRandom(isBeached ? STRUCTURE_LOCATION_BEACHED : STRUCTURE_LOCATION_OCEAN, random);
      ShipwreckPieces.ShipwreckPiece piece = new ShipwreckPieces.ShipwreckPiece(structureTemplateManager, identifier, position, rotation, isBeached);
      builder.addPiece(piece);
      return piece;
   }

   public static class ShipwreckPiece extends TemplateStructurePiece {
      private final boolean isBeached;
      private boolean heightAdjusted;

      public ShipwreckPiece(
         final StructureTemplateManager structureTemplateManager,
         final Identifier templateLocation,
         final BlockPos position,
         final Rotation rotation,
         final boolean isBeached
      ) {
         super(StructurePieceType.SHIPWRECK_PIECE, 0, structureTemplateManager, templateLocation, templateLocation.toString(), makeSettings(rotation), position);
         this.isBeached = isBeached;
      }

      private static StructurePlaceSettings makeSettings(final Rotation rotation) {
         return new StructurePlaceSettings()
            .setRotation(rotation)
            .setMirror(Mirror.NONE)
            .setRotationPivot(ShipwreckPieces.PIVOT)
            .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
      }

      @Override
      protected void handleDataMarker(
         final String markerId, final BlockPos position, final ServerLevelAccessor level, final RandomSource random, final BoundingBox chunkBB
      ) {
         ResourceKey<LootTable> lootTable = ShipwreckPieces.MARKERS_TO_LOOT.get(markerId);
         if (lootTable != null) {
            RandomizableContainer.setBlockEntityLootTable(level, random, position.below(), lootTable);
         }
      }

      @Override
      public void postProcess(
         final WorldGenLevel level,
         final StructureManager structureManager,
         final ChunkGenerator generator,
         final RandomSource random,
         final BoundingBox chunkBB,
         final ChunkPos chunkPos,
         final BlockPos referencePos
      ) {
         if (!this.heightAdjusted && !this.isTooBigToFitInWorldGenRegion()) {
            int minY = level.getMaxY() + 1;
            int mean = 0;
            Vec3i templateSize = this.template.getSize();
            Heightmap.Types heightmapType = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
            int baseSize = templateSize.getX() * templateSize.getZ();
            if (baseSize == 0) {
               mean = level.getHeight(heightmapType, this.templatePosition.getX(), this.templatePosition.getZ());
            } else {
               BlockPos corner = this.templatePosition.offset(templateSize.getX() - 1, 0, templateSize.getZ() - 1);

               for (BlockPos p : BlockPos.betweenClosed(this.templatePosition, corner)) {
                  int heightmap = level.getHeight(heightmapType, p.getX(), p.getZ());
                  mean += heightmap;
                  minY = Math.min(minY, heightmap);
               }

               mean /= baseSize;
            }

            this.adjustPositionHeight(this.isBeached ? this.calculateBeachedPosition(minY, random) : mean);
            super.postProcess(level, structureManager, generator, random, chunkBB, chunkPos, referencePos);
         } else {
            super.postProcess(level, structureManager, generator, random, chunkBB, chunkPos, referencePos);
         }
      }

      public boolean isTooBigToFitInWorldGenRegion() {
         Vec3i size = this.template.getSize();
         return size.getX() > 32 || size.getY() > 32;
      }

      public int calculateBeachedPosition(final int minY, final RandomSource random) {
         return minY - this.template.getSize().getY() / 2 - random.nextInt(3);
      }

      public void adjustPositionHeight(final int newHeight) {
         this.heightAdjusted = true;
         this.templatePosition = new BlockPos(this.templatePosition.getX(), newHeight, this.templatePosition.getZ());
      }
   }
}
