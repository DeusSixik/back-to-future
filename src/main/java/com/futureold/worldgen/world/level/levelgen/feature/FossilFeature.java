// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.FossilFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.Mirror;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.futureold.worldgen.commons.MutableInt;

public record FossilFeature(
   List<Identifier> fossilStructures,
   List<Identifier> overlayStructures,
   Holder<StructureProcessorList> fossilProcessors,
   Holder<StructureProcessorList> overlayProcessors,
   int maxEmptyCornersAllowed
) implements Feature {
   public static final MapCodec<FossilFeature> CODEC = RecordCodecBuilder.<FossilFeature>mapCodec(
         i -> i.group(
               ExtraCodecs.nonEmptyList(Identifier.CODEC.listOf()).fieldOf("fossil_structures").forGetter(FossilFeature::fossilStructures),
               ExtraCodecs.nonEmptyList(Identifier.CODEC.listOf()).fieldOf("overlay_structures").forGetter(FossilFeature::overlayStructures),
               StructureProcessorType.LIST_CODEC.fieldOf("fossil_processors").forGetter(FossilFeature::fossilProcessors),
               StructureProcessorType.LIST_CODEC.fieldOf("overlay_processors").forGetter(FossilFeature::overlayProcessors),
               Codec.intRange(0, 7).fieldOf("max_empty_corners_allowed").forGetter(FossilFeature::maxEmptyCornersAllowed)
            )
            .apply(i, FossilFeature::new)
      )
      .validate(
         fossil -> fossil.fossilStructures.size() == fossil.overlayStructures.size()
            ? DataResult.success(fossil)
            : DataResult.error(() -> "Fossil structure lists must be equal lengths")
      );

   @Override
   public MapCodec<FossilFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      Rotation rotation = Rotation.getRandom(random);
      int fossilIndex = random.nextInt(this.fossilStructures().size());
      StructureTemplateManager structureTemplateManager = level.getLevel().getServer().getStructureTemplateManager();
      StructureTemplate fossilBase = structureTemplateManager.getOrCreate(this.fossilStructures().get(fossilIndex));
      StructureTemplate fossilOverlay = structureTemplateManager.getOrCreate(this.overlayStructures().get(fossilIndex));
      ChunkPos chunkPos = ChunkPos.containing(origin);
      BoundingBox boundingBox = new BoundingBox(
         chunkPos.getMinBlockX() - 16,
         level.getMinY(),
         chunkPos.getMinBlockZ() - 16,
         chunkPos.getMaxBlockX() + 16,
         level.getMaxY(),
         chunkPos.getMaxBlockZ() + 16
      );
      StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation).setBoundingBox(boundingBox).setRandom(random);
      Vec3i size = fossilBase.getSize(rotation);
      BlockPos lowCorner = origin.offset(-size.getX() / 2, 0, -size.getZ() / 2);
      int lowestSurfaceY = origin.getY();

      for (int xscan = 0; xscan < size.getX(); xscan++) {
         for (int zscan = 0; zscan < size.getZ(); zscan++) {
            lowestSurfaceY = Math.min(lowestSurfaceY, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lowCorner.getX() + xscan, lowCorner.getZ() + zscan));
         }
      }

      int targetY = Math.max(lowestSurfaceY - 15 - random.nextInt(10), level.getMinY() + 10);
      BlockPos targetPos = fossilBase.getZeroPositionWithTransform(lowCorner.atY(targetY), Mirror.NONE, rotation);
      if (countEmptyCorners(level, fossilBase.getBoundingBox(settings, targetPos)) > this.maxEmptyCornersAllowed()) {
         return false;
      }

      settings.clearProcessors();
      this.fossilProcessors().value().list().forEach(settings::addProcessor);
      fossilBase.placeInWorld(level, targetPos, targetPos, settings, random, 260);
      settings.clearProcessors();
      this.overlayProcessors().value().list().forEach(settings::addProcessor);
      fossilOverlay.placeInWorld(level, targetPos, targetPos, settings, random, 260);
      return true;
   }

   private static int countEmptyCorners(final WorldGenLevel level, final BoundingBox structureBounds) {
      MutableInt count = new MutableInt(0);
      structureBounds.forAllCorners(pos -> {
         BlockState state = level.getBlockState(pos);
         if (state.isAir() || state.is(Blocks.LAVA) || state.is(Blocks.WATER)) {
            count.add(1);
         }
      });
      return count.intValue();
   }
}
