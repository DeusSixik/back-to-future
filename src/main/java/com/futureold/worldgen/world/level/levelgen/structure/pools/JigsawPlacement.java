// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools;

import com.futureold.worldgen.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderGetter;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.data.worldgen.Pools;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.SequencedPriorityIterator;
import com.futureold.worldgen.world.level.LevelHeightAccessor;
import com.futureold.worldgen.world.level.block.JigsawBlock;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.RandomState;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.PoolElementStructurePiece;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import com.futureold.worldgen.world.level.levelgen.structure.structures.JigsawStructure;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.LiquidSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.futureold.worldgen.world.phys.AABB;
import com.futureold.worldgen.world.phys.shapes.BooleanOp;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.commons.MutableObject;
import com.futureold.worldgen.logging.Logger;

public class JigsawPlacement {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int UNSET_HEIGHT = Integer.MIN_VALUE;

   public static Optional<Structure.GenerationStub> addPieces(
      final Structure.GenerationContext context,
      final Holder<StructureTemplatePool> startPool,
      final Optional<Identifier> startJigsaw,
      final int maxDepth,
      final BlockPos position,
      final boolean doExpansionHack,
      final Optional<Heightmap.Types> projectStartToHeightmap,
      final JigsawStructure.MaxDistance maxDistanceFromCenter,
      final PoolAliasLookup poolAliasLookup,
      final DimensionPadding dimensionPadding,
      final LiquidSettings liquidSettings
   ) {
      ChunkGenerator chunkGenerator = context.chunkGenerator();
      StructureTemplateManager structureTemplateManager = StructureTemplateManager.INSTANCE /* futureold: the mod's templates */;
      LevelHeightAccessor heightAccessor = context.heightAccessor();
      WorldgenRandom random = context.random();
      HolderGetter<StructureTemplatePool> pools = com.futureold.worldgen.platform.WorldgenRegistries.registry(Registries.TEMPLATE_POOL) /* futureold: the data registry */;
      Rotation centerRotation = Rotation.getRandom(random);
      StructureTemplatePool centerPool = startPool.unwrapKey()
         .flatMap(key -> pools.get(poolAliasLookup.lookup((ResourceKey<StructureTemplatePool>)key)))
         .map(Holder::value)
         .orElse(startPool.value());
      StructurePoolElement centerElement = centerPool.getRandomTemplate(random);
      if (centerElement == EmptyPoolElement.INSTANCE) {
         return Optional.empty();
      }

      BlockPos anchoredPosition;
      if (startJigsaw.isPresent()) {
         Identifier targetJigsawId = startJigsaw.get();
         Optional<BlockPos> anchor = getRandomNamedJigsaw(centerElement, targetJigsawId, position, centerRotation, structureTemplateManager, random);
         if (anchor.isEmpty()) {
            LOGGER.error(
               "No starting jigsaw {} found in start pool {}",
               targetJigsawId,
               startPool.unwrapKey().map(key -> key.identifier().toString()).orElse("<unregistered>")
            );
            return Optional.empty();
         }

         anchoredPosition = anchor.get();
      } else {
         anchoredPosition = position;
      }

      Vec3i localAnchorPosition = anchoredPosition.subtract(position);
      BlockPos adjustedPosition = position.subtract(localAnchorPosition);
      PoolElementStructurePiece centerPiece = new PoolElementStructurePiece(
         structureTemplateManager,
         centerElement,
         adjustedPosition,
         centerElement.getGroundLevelDelta(),
         centerRotation,
         centerElement.getBoundingBox(structureTemplateManager, adjustedPosition, centerRotation),
         liquidSettings
      );
      BoundingBox box = centerPiece.getBoundingBox();
      int centerX = (box.maxX() + box.minX()) / 2;
      int centerZ = (box.maxZ() + box.minZ()) / 2;
      int bottomY;
      if (projectStartToHeightmap.isEmpty()) {
         bottomY = adjustedPosition.getY();
      } else {
         if (!context.couldStructureExistInColumn(centerX, centerZ, heightAccessor.getMinY(), heightAccessor.getMaxY())) {
            return Optional.empty();
         }

         bottomY = position.getY() + chunkGenerator.getFirstFreeHeight(centerX, centerZ, projectStartToHeightmap.get(), heightAccessor, context.randomState());
      }

      int oldAbsoluteGroundY = box.minY() + centerPiece.getGroundLevelDelta();
      centerPiece.move(0, bottomY - oldAbsoluteGroundY, 0);
      if (isStartTooCloseToWorldHeightLimits(heightAccessor, dimensionPadding, centerPiece.getBoundingBox())) {
         LOGGER.debug(
            "Center piece {} with bounding box {} does not fit dimension padding {}",
            new Object[]{centerElement, centerPiece.getBoundingBox(), dimensionPadding}
         );
         return Optional.empty();
      } else {
         int centerY = bottomY + localAnchorPosition.getY();
         return centerElement.getCornerConstraint().isPresent()
               && !centerElement.getCornerConstraint().get().test(centerPiece.getBoundingBox(), context.randomState())
            ? Optional.empty()
            : Optional.of(
               new Structure.GenerationStub(
                  new BlockPos(centerX, centerY, centerZ),
                  builder -> {
                     List<PoolElementStructurePiece> pieces = new ArrayList<>();
                     pieces.add(centerPiece);
                     if (maxDepth > 0) {
                        AABB aabb = new AABB(
                           centerX - maxDistanceFromCenter.horizontal(),
                           Math.max(centerY - maxDistanceFromCenter.vertical(), heightAccessor.getMinY() + dimensionPadding.bottom()),
                           centerZ - maxDistanceFromCenter.horizontal(),
                           centerX + maxDistanceFromCenter.horizontal() + 1,
                           Math.min(centerY + maxDistanceFromCenter.vertical() + 1, heightAccessor.getMaxY() + 1 - dimensionPadding.top()),
                           centerZ + maxDistanceFromCenter.horizontal() + 1
                        );
                        VoxelShape shape = Shapes.join(Shapes.create(aabb), Shapes.create(AABB.of(box)), BooleanOp.ONLY_FIRST);
                        addPieces(
                           context.randomState(),
                           maxDepth,
                           doExpansionHack,
                           chunkGenerator,
                           structureTemplateManager,
                           heightAccessor,
                           random,
                           pools,
                           centerPiece,
                           pieces,
                           shape,
                           poolAliasLookup,
                           liquidSettings
                        );
                        pieces.forEach(builder::addPiece);
                     }
                  }
               )
            );
      }
   }

   private static boolean isStartTooCloseToWorldHeightLimits(
      final LevelHeightAccessor heightAccessor, final DimensionPadding dimensionPadding, final BoundingBox centerPieceBb
   ) {
      if (dimensionPadding == DimensionPadding.ZERO) {
         return false;
      }

      int minYWithPadding = heightAccessor.getMinY() + dimensionPadding.bottom();
      int maxYWithPadding = heightAccessor.getMaxY() - dimensionPadding.top();
      return centerPieceBb.minY() < minYWithPadding || centerPieceBb.maxY() > maxYWithPadding;
   }

   private static Optional<BlockPos> getRandomNamedJigsaw(
      final StructurePoolElement element,
      final Identifier targetJigsawId,
      final BlockPos position,
      final Rotation rotation,
      final StructureTemplateManager structureTemplateManager,
      final WorldgenRandom random
   ) {
      for (StructureTemplate.JigsawBlockInfo jigsaw : element.getShuffledJigsawBlocks(structureTemplateManager, position, rotation, random)) {
         if (targetJigsawId.equals(jigsaw.name())) {
            return Optional.of(jigsaw.pos());
         }
      }

      return Optional.empty();
   }

   private static void addPieces(
      final RandomState randomState,
      final int maxDepth,
      final boolean doExpansionHack,
      final ChunkGenerator chunkGenerator,
      final StructureTemplateManager structureTemplateManager,
      final LevelHeightAccessor heightAccessor,
      final RandomSource random,
      final HolderGetter<StructureTemplatePool> pools,
      final PoolElementStructurePiece centerPiece,
      final List<PoolElementStructurePiece> pieces,
      final VoxelShape shape,
      final PoolAliasLookup poolAliasLookup,
      final LiquidSettings liquidSettings
   ) {
      JigsawPlacement.Placer placer = new JigsawPlacement.Placer(pools, maxDepth, chunkGenerator, structureTemplateManager, pieces, random);
      placer.tryPlacingChildren(centerPiece, new MutableObject(shape), 0, doExpansionHack, heightAccessor, randomState, poolAliasLookup, liquidSettings);

      while (placer.placing.hasNext()) {
         JigsawPlacement.PieceState state = (JigsawPlacement.PieceState)placer.placing.next();
         placer.tryPlacingChildren(state.piece, state.free, state.depth, doExpansionHack, heightAccessor, randomState, poolAliasLookup, liquidSettings);
      }
   }

   private record PieceState(PoolElementStructurePiece piece, MutableObject<VoxelShape> free, int depth) {
   }

   private static final class Placer {
      private final HolderGetter<StructureTemplatePool> pools;
      private final int maxDepth;
      private final ChunkGenerator chunkGenerator;
      private final StructureTemplateManager structureTemplateManager;
      private final List<? super PoolElementStructurePiece> pieces;
      private final RandomSource random;
      private final SequencedPriorityIterator<JigsawPlacement.PieceState> placing = new SequencedPriorityIterator<>();

      private Placer(
         final HolderGetter<StructureTemplatePool> pools,
         final int maxDepth,
         final ChunkGenerator chunkGenerator,
         final StructureTemplateManager structureTemplateManager,
         final List<? super PoolElementStructurePiece> pieces,
         final RandomSource random
      ) {
         this.pools = pools;
         this.maxDepth = maxDepth;
         this.chunkGenerator = chunkGenerator;
         this.structureTemplateManager = structureTemplateManager;
         this.pieces = pieces;
         this.random = random;
      }

      private void tryPlacingChildren(
         final PoolElementStructurePiece sourcePiece,
         final MutableObject<VoxelShape> contextFree,
         final int depth,
         final boolean doExpansionHack,
         final LevelHeightAccessor heightAccessor,
         final RandomState randomState,
         final PoolAliasLookup poolAliasLookup,
         final LiquidSettings liquidSettings
      ) {
         StructurePoolElement sourceElement = sourcePiece.getElement();
         BlockPos sourceBoxPosition = sourcePiece.getPosition();
         Rotation sourceRotation = sourcePiece.getRotation();
         StructureTemplatePool.Projection sourceProjection = sourceElement.getProjection();
         boolean sourceRigid = sourceProjection == StructureTemplatePool.Projection.RIGID;
         MutableObject<VoxelShape> sourceFree = new MutableObject();
         BoundingBox sourceBB = sourcePiece.getBoundingBox();
         int sourceBoxY = sourceBB.minY();

         label136:
         for (StructureTemplate.JigsawBlockInfo sourceJigsaw : sourceElement.getShuffledJigsawBlocks(
            this.structureTemplateManager, sourceBoxPosition, sourceRotation, this.random
         )) {
            Direction sourceDirection = JigsawBlock.getFrontFacing(sourceJigsaw.state());
            BlockPos sourceJigsawPos = sourceJigsaw.pos();
            BlockPos targetJigsawPos = sourceJigsawPos.relative(sourceDirection);
            int sourceJigsawLocalY = sourceJigsawPos.getY() - sourceBoxY;
            int sourceJigsawBaseHeight = Integer.MIN_VALUE;
            ResourceKey<StructureTemplatePool> poolName = poolAliasLookup.lookup(sourceJigsaw.pool());
            Optional<? extends Holder<StructureTemplatePool>> maybeTargetPool = this.pools.get(poolName);
            if (maybeTargetPool.isEmpty()) {
               JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", poolName.identifier());
            } else {
               Holder<StructureTemplatePool> targetPool = (Holder<StructureTemplatePool>)maybeTargetPool.get();
               if (targetPool.value().size() == 0 && !targetPool.is(Pools.EMPTY)) {
                  JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", poolName.identifier());
               } else {
                  Holder<StructureTemplatePool> fallback = targetPool.value().getFallback();
                  if (fallback.value().size() == 0 && !fallback.is(Pools.EMPTY)) {
                     JigsawPlacement.LOGGER
                        .warn("Empty or non-existent fallback pool: {}", fallback.unwrapKey().map(e -> e.identifier().toString()).orElse("<unregistered>"));
                  } else {
                     boolean attachInsideSource = sourceBB.isInside(targetJigsawPos);
                     MutableObject<VoxelShape> childrenFree;
                     if (attachInsideSource) {
                        childrenFree = sourceFree;
                        if (sourceFree.get() == null) {
                           sourceFree.setValue(Shapes.create(AABB.of(sourceBB)));
                        }
                     } else {
                        childrenFree = contextFree;
                     }

                     List<StructurePoolElement> targetPieces = new ArrayList<>();
                     if (depth != this.maxDepth) {
                        targetPieces.addAll(targetPool.value().getShuffledTemplates(this.random));
                     }

                     targetPieces.addAll(fallback.value().getShuffledTemplates(this.random));
                     int placementPriority = sourceJigsaw.placementPriority();

                     for (StructurePoolElement targetElement : targetPieces) {
                        if (targetElement == EmptyPoolElement.INSTANCE) {
                           break;
                        }

                        for (Rotation targetRotation : Rotation.getShuffled(this.random)) {
                           List<StructureTemplate.JigsawBlockInfo> targetJigsaws = targetElement.getShuffledJigsawBlocks(
                              this.structureTemplateManager, BlockPos.ZERO, targetRotation, this.random
                           );
                           BoundingBox hackBox = targetElement.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, targetRotation);
                           int expandTo;
                           if (doExpansionHack && hackBox.getYSpan() <= 16) {
                              expandTo = targetJigsaws.stream().mapToInt(targetJigsawx -> {
                                 if (!hackBox.isInside(targetJigsawx.pos().relative(JigsawBlock.getFrontFacing(targetJigsawx.state())))) {
                                    return 0;
                                 }

                                 ResourceKey<StructureTemplatePool> childPoolName = poolAliasLookup.lookup(targetJigsawx.pool());
                                 Optional<? extends Holder<StructureTemplatePool>> childPool = this.pools.get(childPoolName);
                                 Optional<Holder<StructureTemplatePool>> childFallbackPool = childPool.map(p -> p.value().getFallback());
                                 int childPoolSize = childPool.<Integer>map(p -> p.value().getMaxSize(this.structureTemplateManager)).orElse(0);
                                 int childFallbackSize = childFallbackPool.<Integer>map(p -> p.value().getMaxSize(this.structureTemplateManager)).orElse(0);
                                 return Math.max(childPoolSize, childFallbackSize);
                              }).max().orElse(0);
                           } else {
                              expandTo = 0;
                           }

                           for (StructureTemplate.JigsawBlockInfo targetJigsaw : targetJigsaws) {
                              if (JigsawBlock.canAttach(sourceJigsaw, targetJigsaw)) {
                                 BlockPos targetJigsawLocalPos = targetJigsaw.pos();
                                 BlockPos rawTargetBoxPos = targetJigsawPos.subtract(targetJigsawLocalPos);
                                 BoundingBox rawTargetBB = targetElement.getBoundingBox(this.structureTemplateManager, rawTargetBoxPos, targetRotation);
                                 int rawTargetY = rawTargetBB.minY();
                                 StructureTemplatePool.Projection targetProjection = targetElement.getProjection();
                                 boolean targetRigid = targetProjection == StructureTemplatePool.Projection.RIGID;
                                 int targetJigsawLocalY = targetJigsawLocalPos.getY();
                                 int deltaY = sourceJigsawLocalY - targetJigsawLocalY + JigsawBlock.getFrontFacing(sourceJigsaw.state()).getStepY();
                                 int targetBoxY;
                                 if (sourceRigid && targetRigid) {
                                    targetBoxY = sourceBoxY + deltaY;
                                 } else {
                                    if (sourceJigsawBaseHeight == Integer.MIN_VALUE) {
                                       sourceJigsawBaseHeight = this.chunkGenerator
                                          .getFirstFreeHeight(
                                             sourceJigsawPos.getX(), sourceJigsawPos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState
                                          );
                                    }

                                    targetBoxY = sourceJigsawBaseHeight - targetJigsawLocalY;
                                 }

                                 int yOffset = targetBoxY - rawTargetY;
                                 BoundingBox targetBB = rawTargetBB.moved(0, yOffset, 0);
                                 BlockPos targetBoxPosition = rawTargetBoxPos.offset(0, yOffset, 0);
                                 if (expandTo > 0) {
                                    int newSize = Math.max(expandTo + 1, targetBB.maxY() - targetBB.minY());
                                    targetBB.encapsulate(new BlockPos(targetBB.minX(), targetBB.minY() + newSize, targetBB.minZ()));
                                 }

                                 if (!Shapes.joinIsNotEmpty(
                                    (VoxelShape)childrenFree.get(), Shapes.create(AABB.of(targetBB).deflate(0.25)), BooleanOp.ONLY_SECOND
                                 )) {
                                    int sourceGroundLevelDelta = sourcePiece.getGroundLevelDelta();
                                    int targetGroundLevelDelta;
                                    if (targetRigid) {
                                       targetGroundLevelDelta = sourceGroundLevelDelta - deltaY;
                                    } else {
                                       targetGroundLevelDelta = targetElement.getGroundLevelDelta();
                                    }

                                    if (!targetElement.getCornerConstraint().isPresent()
                                       || targetElement.getCornerConstraint().get().test(targetBB, randomState)) {
                                       childrenFree.setValue(
                                          Shapes.joinUnoptimized((VoxelShape)childrenFree.get(), Shapes.create(AABB.of(targetBB)), BooleanOp.ONLY_FIRST)
                                       );
                                       PoolElementStructurePiece targetPiece = new PoolElementStructurePiece(
                                          this.structureTemplateManager,
                                          targetElement,
                                          targetBoxPosition,
                                          targetGroundLevelDelta,
                                          targetRotation,
                                          targetBB,
                                          liquidSettings
                                       );
                                       int junctionY;
                                       if (sourceRigid) {
                                          junctionY = sourceBoxY + sourceJigsawLocalY;
                                       } else if (targetRigid) {
                                          junctionY = targetBoxY + targetJigsawLocalY;
                                       } else {
                                          if (sourceJigsawBaseHeight == Integer.MIN_VALUE) {
                                             sourceJigsawBaseHeight = this.chunkGenerator
                                                .getFirstFreeHeight(
                                                   sourceJigsawPos.getX(),
                                                   sourceJigsawPos.getZ(),
                                                   Heightmap.Types.WORLD_SURFACE_WG,
                                                   heightAccessor,
                                                   randomState
                                                );
                                          }

                                          junctionY = sourceJigsawBaseHeight + deltaY / 2;
                                       }

                                       sourcePiece.addJunction(
                                          new JigsawJunction(
                                             targetJigsawPos.getX(),
                                             junctionY - sourceJigsawLocalY + sourceGroundLevelDelta,
                                             targetJigsawPos.getZ(),
                                             deltaY,
                                             targetProjection
                                          )
                                       );
                                       targetPiece.addJunction(
                                          new JigsawJunction(
                                             sourceJigsawPos.getX(),
                                             junctionY - targetJigsawLocalY + targetGroundLevelDelta,
                                             sourceJigsawPos.getZ(),
                                             -deltaY,
                                             sourceProjection
                                          )
                                       );
                                       this.pieces.add(targetPiece);
                                       if (depth + 1 <= this.maxDepth) {
                                          JigsawPlacement.PieceState state = new JigsawPlacement.PieceState(targetPiece, childrenFree, depth + 1);
                                          this.placing.add(state, placementPriority);
                                       }
                                       continue label136;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
