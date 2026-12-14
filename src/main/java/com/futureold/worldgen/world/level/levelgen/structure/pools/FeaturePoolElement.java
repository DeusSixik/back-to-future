// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.FeaturePoolElement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.FrontAndTop;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.data.worldgen.Pools;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.JigsawBlock;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.block.entity.JigsawBlockEntity;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.CornerConstraint;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.LiquidSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class FeaturePoolElement extends StructurePoolElement {
   public static final MapCodec<FeaturePoolElement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(PlacedFeature.CODEC.fieldOf("feature").forGetter(e -> e.feature), projectionCodec(), cornerConstraintCodec())
         .apply(i, FeaturePoolElement::new)
   );
   private final Holder<PlacedFeature> feature;

   protected FeaturePoolElement(
      final Holder<PlacedFeature> feature, final StructureTemplatePool.Projection projection, final Optional<CornerConstraint> cornerConstraint
   ) {
      super(projection, cornerConstraint);
      this.feature = feature;
   }

   @Override
   public Vec3i getSize(final StructureTemplateManager structureTemplateManager, final Rotation rotation) {
      return Vec3i.ZERO;
   }

   @Override
   public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(
      final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation, final RandomSource random
   ) {
      return List.of(
         new StructureTemplate.JigsawBlockInfo(
            position,
            Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(Direction.DOWN, Direction.SOUTH)),
            JigsawBlockEntity.JointType.ROLLABLE,
            null,
            Pools.EMPTY,
            JigsawBlockEntity.EMPTY_ID,
            0,
            0
         )
      );
   }

   @Override
   public BoundingBox getBoundingBox(final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation) {
      Vec3i size = this.getSize(structureTemplateManager, rotation);
      return new BoundingBox(
         position.getX(), position.getY(), position.getZ(), position.getX() + size.getX(), position.getY() + size.getY(), position.getZ() + size.getZ()
      );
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
      return this.feature.value().place(level, generator, random, position);
   }

   @Override
   public StructurePoolElementType<?> getType() {
      return StructurePoolElementType.FEATURE;
   }

   @Override
   public String toString() {
      return "Feature[" + this.feature + "]";
   }
}
