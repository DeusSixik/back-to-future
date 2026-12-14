// Ported from Minecraft 26.4: net.minecraft.world.level.block.state.BlockBehaviour (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.TypedInstance;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.flag.FeatureElement;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.EmptyBlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Mirror;
import com.futureold.worldgen.world.level.block.NoteBlock;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.block.SupportType;
import com.futureold.worldgen.world.level.block.state.properties.NoteBlockInstrument;
import com.futureold.worldgen.world.level.block.state.properties.Property;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.AABB;
import com.futureold.worldgen.world.phys.Vec3;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.annotations.Nullable;

public abstract class BlockBehaviour implements FeatureElement {
   protected static final Direction[] UPDATE_SHAPE_ORDER = new Direction[]{
      Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP
   };
   protected final boolean hasCollision;
   protected final float explosionResistance;
   protected final boolean isRandomlyTicking;
   protected final float friction;
   protected final float speedFactor;
   protected final float jumpFactor;
   protected final float bounceRestitution;
   protected final float fallDistanceReduction;
   protected final boolean dynamicShape;
   protected final BlockBehaviour.Properties properties;

   public BlockBehaviour(final BlockBehaviour.Properties properties) {
      this.hasCollision = properties.hasCollision;
      this.explosionResistance = properties.explosionResistance;
      this.isRandomlyTicking = properties.isRandomlyTicking;
      this.friction = properties.friction;
      this.speedFactor = properties.speedFactor;
      this.jumpFactor = properties.jumpFactor;
      this.bounceRestitution = properties.bounceRestitution;
      this.fallDistanceReduction = properties.fallDistanceReduction;
      this.dynamicShape = properties.dynamicShape;
      this.properties = properties;
   }

   public BlockBehaviour.Properties properties() {
      return this.properties;
   }

   protected void updateIndirectNeighbourShapes(
      final BlockState state, final LevelAccessor level, final BlockPos pos, final @Block.UpdateFlags int updateFlags, final int updateLimit
   ) {
   }

   protected BlockState updateShape(
      final BlockState state,
      final LevelReader level,
      final ScheduledTickAccess ticks,
      final BlockPos pos,
      final Direction directionToNeighbour,
      final BlockPos neighbourPos,
      final BlockState neighbourState,
      final RandomSource random
   ) {
      return state;
   }

   protected boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
      return false;
   }

   protected boolean useShapeForLightOcclusion(final BlockState state) {
      return false;
   }

   protected FluidState getFluidState(final BlockState state) {
      return Fluids.EMPTY.defaultFluidState();
   }

   protected boolean hasAnalogOutputSignal(final BlockState state) {
      return false;
   }

   protected float getMaxHorizontalOffset() {
      return 0.25F;
   }

   protected float getMaxVerticalOffset() {
      return 0.2F;
   }

   protected boolean shouldChangedStateKeepBlockEntity(final BlockState oldState) {
      return false;
   }

   protected BlockState rotate(final BlockState state, final Rotation rotation) {
      return state;
   }

   protected BlockState mirror(final BlockState state, final Mirror mirror) {
      return state;
   }

   protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
      return state.canBeReplaced() || !state.isSolid();
   }

   protected long getSeed(final BlockState state, final BlockPos pos) {
      return Mth.getSeed(pos);
   }

   protected VoxelShape getOcclusionShape(final BlockState state) {
      return state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return this.getCollisionShape(state, level, pos, CollisionContext.empty());
   }

   protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return Shapes.empty();
   }

   protected int getLightDampening(final BlockState state) {
      if (state.isSolidRender()) {
         return 15;
      } else {
         return state.propagatesSkylightDown() ? 0 : 1;
      }
   }

   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return true;
   }

   protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return state.isCollisionShapeFullBlock(level, pos) ? 0.2F : 1.0F;
   }

   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return Shapes.block();
   }

   protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.hasCollision ? state.getShape(level, pos) : Shapes.empty();
   }

   protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return Block.isShapeFullBlock(state.getCollisionShape(level, pos));
   }

   protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.getCollisionShape(state, level, pos, context);
   }

   protected boolean isSignalSource(final BlockState state) {
      return false;
   }

   protected boolean shouldRedstoneWireConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos, final @Nullable Direction direction) {
      return state.isSignalSource() && direction != null;
   }

   protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
      return this.ownSignal(state, level, pos);
   }

   protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return 0;
   }

   protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
      return 0;
   }

   protected boolean propagatesSkylightDown(final BlockState state) {
      return !Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) && state.getFluidState().isEmpty();
   }

   protected boolean isRandomlyTicking(final BlockState state) {
      return this.isRandomlyTicking;
   }

   protected abstract Block asBlock();

   public float defaultDestroyTime() {
      return this.properties.destroyTime;
   }

   public abstract static class BlockStateBase extends StateHolder<Block, BlockState> implements TypedInstance<Block> {
      private static final Direction[] DIRECTIONS = Direction.values();
      private static final VoxelShape[] EMPTY_OCCLUSION_SHAPES = Util.make(new VoxelShape[DIRECTIONS.length], s -> Arrays.fill(s, Shapes.empty()));
      private static final VoxelShape[] FULL_BLOCK_OCCLUSION_SHAPES = Util.make(new VoxelShape[DIRECTIONS.length], s -> Arrays.fill(s, Shapes.block()));
      private final int lightEmission;
      private final boolean useShapeForLightOcclusion;
      private final boolean isAir;
      private final boolean ignitedByLava;
      @Deprecated
      private final boolean liquid;
      @Deprecated
      private boolean legacySolid;
      private final float destroySpeed;
      private final boolean requiresCorrectToolForDrops;
      private final boolean canOcclude;
      private final BlockBehaviour.StatePredicate isRedstoneConductor;
      private final BlockBehaviour.StatePredicate isSuffocating;
      private final BlockBehaviour.StateArgumentPredicate<AABB> isViewBlocking;
      private final BlockBehaviour.PostProcess postProcess;
      private final Predicate<BlockState> emissiveRendering;
      private final BlockBehaviour.@Nullable OffsetFunction offsetFunction;
      private final boolean spawnTerrainParticles;
      private final NoteBlockInstrument instrument;
      private final boolean replaceable;
      private BlockBehaviour.BlockStateBase.@Nullable Cache cache;
      private FluidState fluidState = Fluids.EMPTY.defaultFluidState();
      private boolean isRandomlyTicking;
      private boolean solidRender;
      private VoxelShape occlusionShape;
      private VoxelShape[] occlusionShapesByFace;
      private boolean propagatesSkylightDown;
      private int lightDampening;

      protected BlockStateBase(final Block owner, final Property<?>[] propertyKeys, final Comparable<?>[] propertyValues) {
         super(owner, propertyKeys, propertyValues);
         BlockBehaviour.Properties properties = owner.properties;
         this.lightEmission = properties.lightEmission.applyAsInt(this.asState());
         this.useShapeForLightOcclusion = owner.useShapeForLightOcclusion(this.asState());
         this.isAir = properties.isAir;
         this.ignitedByLava = properties.ignitedByLava;
         this.liquid = properties.liquid;
         this.destroySpeed = properties.destroyTime;
         this.requiresCorrectToolForDrops = properties.requiresCorrectToolForDrops;
         this.canOcclude = properties.canOcclude;
         this.isRedstoneConductor = properties.isRedstoneConductor;
         this.isSuffocating = properties.isSuffocating;
         this.isViewBlocking = properties.isViewBlocking;
         this.postProcess = properties.postProcess;
         this.emissiveRendering = properties.emissiveRendering;
         this.offsetFunction = properties.offsetFunction;
         this.spawnTerrainParticles = properties.spawnTerrainParticles;
         this.instrument = properties.instrument;
         this.replaceable = properties.replaceable;
      }

      private boolean calculateSolid() {
         if (this.owner.properties.forceSolidOn) {
            return SolidDebugger.logAndGet(this.typeHolder(), SolidDebugger.Reason.FORCE_SOLID_ON);
         } else if (this.owner.properties.forceSolidOff) {
            return SolidDebugger.logAndGet(this.typeHolder(), SolidDebugger.Reason.FORCE_SOLID_OFF);
         } else if (this.cache == null) {
            return SolidDebugger.logAndGet(this.typeHolder(), SolidDebugger.Reason.NULL_CACHE);
         } else {
            VoxelShape shape = this.cache.collisionShape;
            if (shape.isEmpty()) {
               return SolidDebugger.logAndGet(this.typeHolder(), SolidDebugger.Reason.EMPTY_COLLISION_SHAPE);
            } else {
               AABB bounds = shape.bounds();
               if (bounds.getSize() >= 0.7291666666666666) {
                  return SolidDebugger.logAndGet(this.typeHolder(), SolidDebugger.Reason.LARGE_ENOUGH_COLLISION_SHAPE);
               } else {
                  return bounds.getYsize() >= 1.0
                     ? SolidDebugger.logAndGet(this.typeHolder(), SolidDebugger.Reason.HIGH_ENOUGH_COLLISION_SHAPE)
                     : SolidDebugger.logAndGet(this.typeHolder(), SolidDebugger.Reason.FALLTHROUGH);
               }
            }
         }
      }

      public void initCache() {
         this.fluidState = this.owner.getFluidState(this.asState());
         this.isRandomlyTicking = this.owner.isRandomlyTicking(this.asState());
         if (!this.getBlock().hasDynamicShape()) {
            this.cache = new BlockBehaviour.BlockStateBase.Cache(this.asState());
         }

         this.legacySolid = this.calculateSolid();
         this.occlusionShape = this.canOcclude ? this.owner.getOcclusionShape(this.asState()) : Shapes.empty();
         this.solidRender = Block.isShapeFullBlock(this.occlusionShape);
         if (this.occlusionShape.isEmpty()) {
            this.occlusionShapesByFace = EMPTY_OCCLUSION_SHAPES;
         } else if (this.solidRender) {
            this.occlusionShapesByFace = FULL_BLOCK_OCCLUSION_SHAPES;
         } else {
            this.occlusionShapesByFace = new VoxelShape[DIRECTIONS.length];

            for (Direction direction : DIRECTIONS) {
               this.occlusionShapesByFace[direction.ordinal()] = this.occlusionShape.getFaceShape(direction);
            }
         }

         this.propagatesSkylightDown = this.owner.propagatesSkylightDown(this.asState());
         this.lightDampening = this.owner.getLightDampening(this.asState());
      }

      public Block getBlock() {
         return this.owner;
      }

      @Override
      public Holder<Block> typeHolder() {
         return this.getBlock().builtInRegistryHolder();
      }

      @Deprecated
      public boolean isSolid() {
         return this.legacySolid;
      }

      public boolean propagatesSkylightDown() {
         return this.propagatesSkylightDown;
      }

      public int getLightDampening() {
         return this.lightDampening;
      }

      public VoxelShape getFaceOcclusionShape(final Direction direction) {
         return this.occlusionShapesByFace[direction.ordinal()];
      }

      public VoxelShape getOcclusionShape() {
         return this.occlusionShape;
      }

      public boolean hasLargeCollisionShape() {
         return this.cache == null || this.cache.largeCollisionShape;
      }

      public boolean useShapeForLightOcclusion() {
         return this.useShapeForLightOcclusion;
      }

      public int getLightEmission() {
         return this.lightEmission;
      }

      public boolean isAir() {
         return this.isAir;
      }

      public boolean ignitedByLava() {
         return this.ignitedByLava;
      }

      @Deprecated
      public boolean liquid() {
         return this.liquid;
      }

      public BlockState rotate(final Rotation rotation) {
         return this.getBlock().rotate(this.asState(), rotation);
      }

      public BlockState mirror(final Mirror mirror) {
         return this.getBlock().mirror(this.asState(), mirror);
      }

      public boolean emissiveRendering() {
         return this.emissiveRendering.test(this.asState());
      }

      public float getShadeBrightness(final BlockGetter level, final BlockPos pos) {
         return this.getBlock().getShadeBrightness(this.asState(), level, pos);
      }

      public boolean isRedstoneConductor(final BlockGetter level, final BlockPos pos) {
         return this.isRedstoneConductor.test(this.asState(), level, pos);
      }

      public boolean isSignalSource() {
         return this.getBlock().isSignalSource(this.asState());
      }

      public boolean shouldRedstoneWireConnectTo(final BlockGetter level, final BlockPos pos, final @Nullable Direction direction) {
         return this.getBlock().shouldRedstoneWireConnectTo(this.asState(), level, pos, direction);
      }

      public int getOwnSignal(final BlockGetter level, final BlockPos pos) {
         return this.getBlock().ownSignal(this.asState(), level, pos);
      }

      public int getSignal(final BlockGetter level, final BlockPos pos, final Direction direction) {
         return this.getBlock().getSignal(this.asState(), level, pos, direction);
      }

      public boolean hasAnalogOutputSignal() {
         return this.getBlock().hasAnalogOutputSignal(this.asState());
      }

      public float getDestroySpeed(final BlockGetter level, final BlockPos pos) {
         return this.destroySpeed;
      }

      public int getDirectSignal(final BlockGetter level, final BlockPos pos, final Direction direction) {
         return this.getBlock().getDirectSignal(this.asState(), level, pos, direction);
      }

      public boolean isSolidRender() {
         return this.solidRender;
      }

      public boolean canOcclude() {
         return this.canOcclude;
      }

      public boolean skipRendering(final BlockState neighborState, final Direction direction) {
         return this.getBlock().skipRendering(this.asState(), neighborState, direction);
      }

      public VoxelShape getShape(final BlockGetter level, final BlockPos pos) {
         return this.getShape(level, pos, CollisionContext.empty());
      }

      public VoxelShape getShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
         return this.getBlock().getShape(this.asState(), level, pos, context);
      }

      public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos) {
         return this.cache != null ? this.cache.collisionShape : this.getCollisionShape(level, pos, CollisionContext.empty());
      }

      public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
         return this.getBlock().getCollisionShape(this.asState(), level, pos, context);
      }

      public VoxelShape getBlockSupportShape(final BlockGetter level, final BlockPos pos) {
         return this.getBlock().getBlockSupportShape(this.asState(), level, pos);
      }

      public VoxelShape getVisualShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
         return this.getBlock().getVisualShape(this.asState(), level, pos, context);
      }

      public VoxelShape getInteractionShape(final BlockGetter level, final BlockPos pos) {
         return this.getBlock().getInteractionShape(this.asState(), level, pos);
      }

      public Vec3 getOffset(final BlockPos pos) {
         BlockBehaviour.OffsetFunction function = this.offsetFunction;
         return function != null ? function.evaluate(this.asState(), pos) : Vec3.ZERO;
      }

      public boolean hasOffsetFunction() {
         return this.offsetFunction != null;
      }

      public final void updateNeighbourShapes(final LevelAccessor level, final BlockPos pos, final @Block.UpdateFlags int updateFlags) {
         this.updateNeighbourShapes(level, pos, updateFlags, 512);
      }

      public final void updateNeighbourShapes(final LevelAccessor level, final BlockPos pos, final @Block.UpdateFlags int updateFlags, final int updateLimit) {
         BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();

         for (Direction direction : BlockBehaviour.UPDATE_SHAPE_ORDER) {
            blockPos.setWithOffset(pos, direction);
            level.neighborShapeChanged(direction.getOpposite(), blockPos, pos, this.asState(), updateFlags, updateLimit);
         }
      }

      public final void updateIndirectNeighbourShapes(final LevelAccessor level, final BlockPos pos, final @Block.UpdateFlags int updateFlags) {
         this.updateIndirectNeighbourShapes(level, pos, updateFlags, 512);
      }

      public void updateIndirectNeighbourShapes(final LevelAccessor level, final BlockPos pos, final @Block.UpdateFlags int updateFlags, final int updateLimit) {
         this.getBlock().updateIndirectNeighbourShapes(this.asState(), level, pos, updateFlags, updateLimit);
      }

      public boolean isSuffocating(final BlockGetter level, final BlockPos pos) {
         return this.isSuffocating.test(this.asState(), level, pos);
      }

      public boolean isLightPermeable() {
         return !this.solidRender || this.getLightDampening() == 0;
      }

      public boolean isViewBlocking(final BlockGetter level, final BlockPos blockPos, final AABB nearPlaneBox) {
         return this.isViewBlocking.test(this.asState(), level, blockPos, nearPlaneBox);
      }

      public BlockState updateShape(
         final LevelReader level,
         final ScheduledTickAccess ticks,
         final BlockPos pos,
         final Direction directionToNeighbour,
         final BlockPos neighbourPos,
         final BlockState neighbourState,
         final RandomSource random
      ) {
         return this.getBlock().updateShape(this.asState(), level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
      }

      public boolean canBeReplaced(final Fluid fluid) {
         return this.getBlock().canBeReplaced(this.asState(), fluid);
      }

      public boolean canBeReplaced() {
         return this.replaceable;
      }

      public boolean canSurvive(final LevelReader level, final BlockPos pos) {
         return this.getBlock().canSurvive(this.asState(), level, pos);
      }

      public @Nullable BlockPos getPostProcessPos(final BlockGetter level, final BlockPos pos) {
         return this.postProcess.getPostProcessPos(this.asState(), level, pos);
      }

      public boolean is(final TagKey<Block> tag, final Predicate<BlockBehaviour.BlockStateBase> predicate) {
         return this.is(tag) && predicate.test(this);
      }

      public boolean shouldChangedStateKeepBlockEntity(final BlockState oldState) {
         return this.getBlock().shouldChangedStateKeepBlockEntity(oldState);
      }

      public FluidState getFluidState() {
         return this.fluidState;
      }

      public boolean isRandomlyTicking() {
         return this.isRandomlyTicking;
      }

      public long getSeed(final BlockPos pos) {
         return this.getBlock().getSeed(this.asState(), pos);
      }

      public boolean isFaceSturdy(final BlockGetter level, final BlockPos pos, final Direction direction) {
         return this.isFaceSturdy(level, pos, direction, SupportType.FULL);
      }

      public boolean isFaceSturdy(final BlockGetter level, final BlockPos pos, final Direction direction, final SupportType supportType) {
         return this.cache != null ? this.cache.isFaceSturdy(direction, supportType) : supportType.isSupporting(this.asState(), level, pos, direction);
      }

      public boolean isCollisionShapeFullBlock(final BlockGetter level, final BlockPos pos) {
         return this.cache != null ? this.cache.isCollisionShapeFullBlock : this.getBlock().isCollisionShapeFullBlock(this.asState(), level, pos);
      }

      protected abstract BlockState asState();

      public boolean requiresCorrectToolForDrops() {
         return this.requiresCorrectToolForDrops;
      }

      public boolean shouldSpawnTerrainParticles() {
         return this.spawnTerrainParticles;
      }

      public BlockState withPropertiesOf(final BlockState source) {
         BlockState result = this.asState();

         for (Property<?> property : source.getBlock().getStateDefinition().getProperties()) {
            result = copyProperty(source, result, property);
         }

         return result;
      }

      public static <T extends Comparable<T>> BlockState copyProperty(final BlockState from, final BlockState to, final Property<T> property) {
         return to.trySetValue(property, from.getValue(property));
      }

      public NoteBlockInstrument instrument() {
         return this.instrument;
      }

      private static final class Cache {
         private static final Direction[] DIRECTIONS = Direction.values();
         private static final int SUPPORT_TYPE_COUNT = SupportType.values().length;
         public final VoxelShape collisionShape;
         public final boolean largeCollisionShape;
         private final boolean[] faceSturdy;
         public final boolean isCollisionShapeFullBlock;

         private Cache(final BlockState state) {
            Block block = state.getBlock();
            this.collisionShape = block.getCollisionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
            if (!this.collisionShape.isEmpty() && state.hasOffsetFunction()) {
               throw new IllegalStateException(
                  String.format(
                     Locale.ROOT,
                     "%s has a collision shape and an offset type, but is not marked as dynamicShape in its properties.",
                     BuiltInRegistries.BLOCK.getKey(block)
                  )
               );
            }

            this.largeCollisionShape = Arrays.stream(Direction.Axis.values())
               .anyMatch(axis -> this.collisionShape.min(axis) < 0.0 || this.collisionShape.max(axis) > 1.0);
            this.faceSturdy = new boolean[DIRECTIONS.length * SUPPORT_TYPE_COUNT];

            for (Direction direction : DIRECTIONS) {
               for (SupportType type : SupportType.values()) {
                  this.faceSturdy[getFaceSupportIndex(direction, type)] = type.isSupporting(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, direction);
               }
            }

            this.isCollisionShapeFullBlock = Block.isShapeFullBlock(state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
         }

         public boolean isFaceSturdy(final Direction direction, final SupportType supportType) {
            return this.faceSturdy[getFaceSupportIndex(direction, supportType)];
         }

         private static int getFaceSupportIndex(final Direction direction, final SupportType supportType) {
            return direction.ordinal() * SUPPORT_TYPE_COUNT + supportType.ordinal();
         }
      }
   }

   @FunctionalInterface
   public interface OffsetFunction {
      Vec3 evaluate(BlockState state, BlockPos pos);
   }

   public enum OffsetType {
      NONE,
      XZ,
      XYZ;
   }

   @FunctionalInterface
   public interface PostProcess {
      @Nullable BlockPos getPostProcessPos(BlockState state, BlockGetter level, BlockPos pos);
   }

   public static class Properties {
      private boolean hasCollision = true;
      private ToIntFunction<BlockState> lightEmission = var0 -> 0;
      private float explosionResistance;
      private float destroyTime;
      private boolean requiresCorrectToolForDrops;
      private boolean isRandomlyTicking;
      private float friction = 0.6F;
      private float speedFactor = 1.0F;
      private float jumpFactor = 1.0F;
      private float bounceRestitution;
      private @Nullable ResourceKey<Block> id;
      private boolean canOcclude = true;
      private boolean isAir;
      private boolean ignitedByLava;
      @Deprecated
      private boolean liquid;
      @Deprecated
      private boolean forceSolidOff;
      private boolean forceSolidOn;
      private boolean spawnTerrainParticles = true;
      private NoteBlockInstrument instrument = NoteBlock.DEFAULT_INSTRUMENT;
      private boolean replaceable;
      private BlockBehaviour.StatePredicate isRedstoneConductor = BlockBehaviour.BlockStateBase::isCollisionShapeFullBlock;
      private BlockBehaviour.StatePredicate isSuffocating = (state, level, pos) -> state.is(BlockTags.CAUSES_SUFFOCATION)
         && state.isCollisionShapeFullBlock(level, pos);
      private BlockBehaviour.StateArgumentPredicate<AABB> isViewBlocking = (state, level, pos, var4) -> this.isSuffocating.test(state, level, pos);
      private BlockBehaviour.PostProcess postProcess = (var0, var1, var2) -> null;
      private Predicate<BlockState> emissiveRendering = var0 -> false;
      private boolean dynamicShape;
      private BlockBehaviour.@Nullable OffsetFunction offsetFunction;
      private float fallDistanceReduction;

      private Properties() {
      }

      public static BlockBehaviour.Properties of() {
         return new BlockBehaviour.Properties();
      }

      public static BlockBehaviour.Properties ofFullCopy(final BlockBehaviour block) {
         BlockBehaviour.Properties copyTo = ofLegacyCopy(block);
         BlockBehaviour.Properties copyFrom = block.properties;
         copyTo.jumpFactor = copyFrom.jumpFactor;
         copyTo.isRedstoneConductor = copyFrom.isRedstoneConductor;
         copyTo.postProcess = copyFrom.postProcess;
         copyTo.isSuffocating = copyFrom.isSuffocating;
         copyTo.isViewBlocking = copyFrom.isViewBlocking;
         return copyTo;
      }

      @Deprecated
      public static BlockBehaviour.Properties ofLegacyCopy(final BlockBehaviour block) {
         BlockBehaviour.Properties copyTo = new BlockBehaviour.Properties();
         BlockBehaviour.Properties copyFrom = block.properties;
         copyTo.destroyTime = copyFrom.destroyTime;
         copyTo.explosionResistance = copyFrom.explosionResistance;
         copyTo.hasCollision = copyFrom.hasCollision;
         copyTo.isRandomlyTicking = copyFrom.isRandomlyTicking;
         copyTo.lightEmission = copyFrom.lightEmission;
         copyTo.friction = copyFrom.friction;
         copyTo.speedFactor = copyFrom.speedFactor;
         copyTo.bounceRestitution = copyFrom.bounceRestitution;
         copyTo.dynamicShape = copyFrom.dynamicShape;
         copyTo.canOcclude = copyFrom.canOcclude;
         copyTo.isAir = copyFrom.isAir;
         copyTo.ignitedByLava = copyFrom.ignitedByLava;
         copyTo.liquid = copyFrom.liquid;
         copyTo.forceSolidOff = copyFrom.forceSolidOff;
         copyTo.forceSolidOn = copyFrom.forceSolidOn;
         copyTo.requiresCorrectToolForDrops = copyFrom.requiresCorrectToolForDrops;
         copyTo.offsetFunction = copyFrom.offsetFunction;
         copyTo.spawnTerrainParticles = copyFrom.spawnTerrainParticles;
         copyTo.emissiveRendering = copyFrom.emissiveRendering;
         copyTo.instrument = copyFrom.instrument;
         copyTo.replaceable = copyFrom.replaceable;
         return copyTo;
      }

      public BlockBehaviour.Properties noCollision() {
         this.hasCollision = false;
         this.canOcclude = false;
         return this;
      }

      public BlockBehaviour.Properties noOcclusion() {
         this.canOcclude = false;
         return this;
      }

      public BlockBehaviour.Properties friction(final float friction) {
         this.friction = friction;
         return this;
      }

      public BlockBehaviour.Properties speedFactor(final float speedFactor) {
         this.speedFactor = speedFactor;
         return this;
      }

      public BlockBehaviour.Properties jumpFactor(final float jumpFactor) {
         this.jumpFactor = jumpFactor;
         return this;
      }

      public BlockBehaviour.Properties bounceRestitution(final float bounceRestitution) {
         this.bounceRestitution = bounceRestitution;
         return this;
      }

      public BlockBehaviour.Properties fallDistanceReduction(final float fallDistanceReduction) {
         this.fallDistanceReduction = fallDistanceReduction;
         return this;
      }

      public BlockBehaviour.Properties noSound() {
         return this;
      }

      public BlockBehaviour.Properties lightLevel(final ToIntFunction<BlockState> lightEmission) {
         this.lightEmission = lightEmission;
         return this;
      }

      public BlockBehaviour.Properties strength(final float destroyTime, final float explosionResistance) {
         return this.destroyTime(destroyTime).explosionResistance(explosionResistance);
      }

      public BlockBehaviour.Properties instabreak() {
         return this.strength(0.0F);
      }

      public BlockBehaviour.Properties strength(final float destroyTime) {
         this.strength(destroyTime, destroyTime);
         return this;
      }

      public BlockBehaviour.Properties randomTicks() {
         this.isRandomlyTicking = true;
         return this;
      }

      public BlockBehaviour.Properties dynamicShape() {
         this.dynamicShape = true;
         return this;
      }

      public BlockBehaviour.Properties noLootTable() {
         return this;
      }

      public BlockBehaviour.Properties ignitedByLava() {
         this.ignitedByLava = true;
         return this;
      }

      public BlockBehaviour.Properties liquid() {
         this.liquid = true;
         return this;
      }

      public BlockBehaviour.Properties forceSolidOn() {
         this.forceSolidOn = true;
         return this;
      }

      @Deprecated
      public BlockBehaviour.Properties forceSolidOff() {
         this.forceSolidOff = true;
         return this;
      }

      public BlockBehaviour.Properties air() {
         this.isAir = true;
         return this;
      }

      public BlockBehaviour.Properties isRedstoneConductor(final BlockBehaviour.StatePredicate isRedstoneConductor) {
         this.isRedstoneConductor = isRedstoneConductor;
         return this;
      }

      public BlockBehaviour.Properties isSuffocating(final BlockBehaviour.StatePredicate isSuffocating) {
         this.isSuffocating = isSuffocating;
         return this;
      }

      public BlockBehaviour.Properties isViewBlocking(final BlockBehaviour.StateArgumentPredicate<AABB> isViewBlocking) {
         this.isViewBlocking = isViewBlocking;
         return this;
      }

      public BlockBehaviour.Properties postProcess(final BlockBehaviour.PostProcess postProcess) {
         this.postProcess = postProcess;
         return this;
      }

      public BlockBehaviour.Properties emissiveRendering(final Predicate<BlockState> emissiveRendering) {
         this.emissiveRendering = emissiveRendering;
         return this;
      }

      public BlockBehaviour.Properties requiresCorrectToolForDrops() {
         this.requiresCorrectToolForDrops = true;
         return this;
      }

      public BlockBehaviour.Properties destroyTime(final float destroyTime) {
         this.destroyTime = destroyTime;
         return this;
      }

      public BlockBehaviour.Properties explosionResistance(final float explosionResistance) {
         this.explosionResistance = Math.max(0.0F, explosionResistance);
         return this;
      }

      public BlockBehaviour.Properties offsetType(final BlockBehaviour.OffsetType offsetType) {
         this.offsetFunction = switch (offsetType) {
            case NONE -> null;
            case XZ -> (state, pos) -> {
               Block block = state.getBlock();
               long seed = Mth.getSeed(pos.getX(), 0, pos.getZ());
               float maxHorizontalOffset = block.getMaxHorizontalOffset();
               double x = Math.clamp(((float)(seed & 15L) / 15.0F - 0.5) * 0.5, -maxHorizontalOffset, maxHorizontalOffset);
               double z = Math.clamp(((float)(seed >> 8 & 15L) / 15.0F - 0.5) * 0.5, -maxHorizontalOffset, maxHorizontalOffset);
               return new Vec3(x, 0.0, z);
            };
            case XYZ -> (state, pos) -> {
               Block block = state.getBlock();
               long seed = Mth.getSeed(pos.getX(), 0, pos.getZ());
               double y = ((float)(seed >> 4 & 15L) / 15.0F - 1.0) * block.getMaxVerticalOffset();
               float maxHorizontalOffset = block.getMaxHorizontalOffset();
               double x = Math.clamp(((float)(seed & 15L) / 15.0F - 0.5) * 0.5, -maxHorizontalOffset, maxHorizontalOffset);
               double z = Math.clamp(((float)(seed >> 8 & 15L) / 15.0F - 0.5) * 0.5, -maxHorizontalOffset, maxHorizontalOffset);
               return new Vec3(x, y, z);
            };
         };
         return this;
      }

      public BlockBehaviour.Properties noTerrainParticles() {
         this.spawnTerrainParticles = false;
         return this;
      }

      public BlockBehaviour.Properties instrument(final NoteBlockInstrument instrument) {
         this.instrument = instrument;
         return this;
      }

      public BlockBehaviour.Properties replaceable() {
         this.replaceable = true;
         return this;
      }

      public BlockBehaviour.Properties setId(final ResourceKey<Block> id) {
         this.id = id;
         return this;
      }
   }

   @FunctionalInterface
   public interface StateArgumentPredicate<A> {
      boolean test(BlockState state, BlockGetter level, BlockPos pos, A a);
   }

   @FunctionalInterface
   public interface StatePredicate {
      boolean test(BlockState state, BlockGetter level, BlockPos pos);
   }
}
