// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Locale;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePieceType;
import com.futureold.worldgen.world.level.levelgen.structure.pools.JigsawJunction;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructurePoolElement;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.LiquidSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class PoolElementStructurePiece extends StructurePiece {
   protected final StructurePoolElement element;
   protected BlockPos position;
   private final int groundLevelDelta;
   protected final Rotation rotation;
   private final List<JigsawJunction> junctions = Lists.newArrayList();
   private final StructureTemplateManager structureTemplateManager;
   private final LiquidSettings liquidSettings;

   public PoolElementStructurePiece(
      final StructureTemplateManager structureTemplateManager,
      final StructurePoolElement element,
      final BlockPos position,
      final int groundLevelDelta,
      final Rotation rotation,
      final BoundingBox boundingBox,
      final LiquidSettings liquidSettings
   ) {
      super(StructurePieceType.JIGSAW, 0, boundingBox);
      this.structureTemplateManager = structureTemplateManager;
      this.element = element;
      this.position = position;
      this.groundLevelDelta = groundLevelDelta;
      this.rotation = rotation;
      this.liquidSettings = liquidSettings;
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
      this.place(level, structureManager, generator, random, chunkBB, referencePos, false);
   }

   public void place(
      final WorldGenLevel level,
      final StructureManager structureManager,
      final ChunkGenerator generator,
      final RandomSource random,
      final BoundingBox chunkBB,
      final BlockPos referencePos,
      final boolean keepJigsaws
   ) {
      this.element
         .place(
            this.structureTemplateManager,
            level,
            structureManager,
            generator,
            this.position,
            referencePos,
            this.rotation,
            chunkBB,
            random,
            this.liquidSettings,
            keepJigsaws
         );
   }

   @Override
   public void move(final int dx, final int dy, final int dz) {
      super.move(dx, dy, dz);
      this.position = this.position.offset(dx, dy, dz);
   }

   @Override
   public Rotation getRotation() {
      return this.rotation;
   }

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "<%s | %s | %s | %s>", this.getClass().getSimpleName(), this.position, this.rotation, this.element);
   }

   public StructurePoolElement getElement() {
      return this.element;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public int getGroundLevelDelta() {
      return this.groundLevelDelta;
   }

   public void addJunction(final JigsawJunction junction) {
      this.junctions.add(junction);
   }

   public List<JigsawJunction> getJunctions() {
      return this.junctions;
   }
}
