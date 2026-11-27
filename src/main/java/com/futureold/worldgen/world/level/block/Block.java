// Ported from Minecraft 26.3: net.minecraft.world.level.block.Block (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableMap;
import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.fastutil.objects.Object2ByteLinkedOpenHashMap;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import com.futureold.worldgen.SharedConstants;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.IdMapper;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.ItemLike;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.StateHolder;
import com.futureold.worldgen.world.level.block.state.properties.Property;
import com.futureold.worldgen.world.phys.shapes.BooleanOp;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.logging.Logger;

public class Block extends BlockBehaviour implements ItemLike {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Holder.Reference<Block> builtInRegistryHolder = BuiltInRegistries.BLOCK.createIntrusiveHolder(this);
   public static final IdMapper<BlockState> BLOCK_STATE_REGISTRY = new IdMapper<>();
   private static final LoadingCache<VoxelShape, Boolean> SHAPE_FULL_BLOCK_CACHE = CacheBuilder.newBuilder()
      .maximumSize(512L)
      .weakKeys()
      .build(new CacheLoader<VoxelShape, Boolean>() {
         public Boolean load(final VoxelShape shape) {
            return !Shapes.joinIsNotEmpty(Shapes.block(), shape, BooleanOp.NOT_SAME);
         }
      });
   public static final int UPDATE_NEIGHBORS = 1;
   public static final int UPDATE_CLIENTS = 2;
   public static final int UPDATE_INVISIBLE = 4;
   public static final int UPDATE_IMMEDIATE = 8;
   public static final int UPDATE_KNOWN_SHAPE = 16;
   public static final int UPDATE_SUPPRESS_DROPS = 32;
   public static final int UPDATE_MOVE_BY_PISTON = 64;
   public static final int UPDATE_SKIP_SHAPE_UPDATE_ON_WIRE = 128;
   public static final int UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS = 256;
   public static final int UPDATE_SKIP_ON_PLACE = 512;
   public static final @Block.UpdateFlags int UPDATE_NONE = 260;
   public static final @Block.UpdateFlags int UPDATE_ALL = 3;
   public static final @Block.UpdateFlags int UPDATE_ALL_IMMEDIATE = 11;
   public static final @Block.UpdateFlags int UPDATE_SKIP_ALL_SIDEEFFECTS = 816;
   public static final float INDESTRUCTIBLE = -1.0F;
   public static final float INSTANT = 0.0F;
   public static final int UPDATE_LIMIT = 512;
   protected final StateDefinition<Block, BlockState> stateDefinition;
   private BlockState defaultBlockState;
   private static final int CACHE_SIZE = 256;
   private static final ThreadLocal<Object2ByteLinkedOpenHashMap<Block.ShapePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
      Object2ByteLinkedOpenHashMap<Block.ShapePairKey> map = new Object2ByteLinkedOpenHashMap<Block.ShapePairKey>(256, 0.25F) {
         protected void rehash(final int newN) {
         }
      };
      map.defaultReturnValue((byte)127);
      return map;
   });

   public static int getId(final @Nullable BlockState blockState) {
      if (blockState == null) {
         return 0;
      }

      int id = BLOCK_STATE_REGISTRY.getId(blockState);
      return id == -1 ? 0 : id;
   }

   public static BlockState stateById(final int idWithData) {
      BlockState state = BLOCK_STATE_REGISTRY.byId(idWithData);
      return state == null ? Blocks.AIR.defaultBlockState() : state;
   }



   public static BlockState pushEntitiesUp(final BlockState state, final BlockState newState, final LevelAccessor level, final BlockPos pos) {
      VoxelShape offsetShape = Shapes.joinUnoptimized(state.getCollisionShape(level, pos), newState.getCollisionShape(level, pos), BooleanOp.ONLY_SECOND)
         .move(pos);
      if (offsetShape.isEmpty()) {
         return newState;
      }

      return newState;
   }

   public static VoxelShape box(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ) {
      return Shapes.box(minX / 16.0, minY / 16.0, minZ / 16.0, maxX / 16.0, maxY / 16.0, maxZ / 16.0);
   }

   public static VoxelShape[] boxes(final int endInclusive, final IntFunction<VoxelShape> voxelShapeFactory) {
      return IntStream.rangeClosed(0, endInclusive).mapToObj(voxelShapeFactory).toArray(VoxelShape[]::new);
   }

   public static VoxelShape cube(final double size) {
      return cube(size, size, size);
   }

   public static VoxelShape cube(final double sizeX, final double sizeY, final double sizeZ) {
      double halfY = sizeY / 2.0;
      return column(sizeX, sizeZ, 8.0 - halfY, 8.0 + halfY);
   }

   public static VoxelShape column(final double sizeXZ, final double minY, final double maxY) {
      return column(sizeXZ, sizeXZ, minY, maxY);
   }

   public static VoxelShape column(final double sizeX, final double sizeZ, final double minY, final double maxY) {
      double halfX = sizeX / 2.0;
      double halfZ = sizeZ / 2.0;
      return box(8.0 - halfX, minY, 8.0 - halfZ, 8.0 + halfX, maxY, 8.0 + halfZ);
   }

   public static VoxelShape boxZ(final double sizeXY, final double minZ, final double maxZ) {
      return boxZ(sizeXY, sizeXY, minZ, maxZ);
   }

   public static VoxelShape boxZ(final double sizeX, final double sizeY, final double minZ, final double maxZ) {
      double halfY = sizeY / 2.0;
      return boxZ(sizeX, 8.0 - halfY, 8.0 + halfY, minZ, maxZ);
   }

   public static VoxelShape boxZ(final double sizeX, final double minY, final double maxY, final double minZ, final double maxZ) {
      double halfX = sizeX / 2.0;
      return box(8.0 - halfX, minY, minZ, 8.0 + halfX, maxY, maxZ);
   }

   public static BlockState updateFromNeighbourShapes(final BlockState state, final LevelAccessor level, final BlockPos pos) {
      BlockState newState = state;
      BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();

      for (Direction direction : UPDATE_SHAPE_ORDER) {
         neighbourPos.setWithOffset(pos, direction);
         newState = newState.updateShape(level, level, pos, direction, neighbourPos, level.getBlockState(neighbourPos), level.getRandom());
      }

      return newState;
   }

   public static void updateOrDestroy(
      final BlockState blockState, final BlockState newState, final LevelAccessor level, final BlockPos blockPos, final @Block.UpdateFlags int updateFlags
   ) {
      updateOrDestroy(blockState, newState, level, blockPos, updateFlags, 512);
   }

   public static void updateOrDestroy(
      final BlockState blockState,
      final BlockState newState,
      final LevelAccessor level,
      final BlockPos blockPos,
      final @Block.UpdateFlags int updateFlags,
      final int updateLimit
   ) {
      if (newState != blockState) {
         if (newState.isAir()) {
            if (!level.isClientSide()) {
               level.destroyBlock(blockPos, (updateFlags & 32) == 0, null, updateLimit);
            }
         } else {
            level.setBlock(blockPos, newState, updateFlags & -33, updateLimit);
         }
      }
   }

   public Block(final BlockBehaviour.Properties properties) {
      super(properties);
      StateDefinition.Builder<Block, BlockState> builder = new StateDefinition.Builder<>(this);
      this.createBlockStateDefinition(builder);
      this.stateDefinition = builder.create(Block::defaultBlockState, BlockState::new);
      this.registerDefaultState(this.stateDefinition.any());
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         String className = this.getClass().getSimpleName();
         if (!className.endsWith("Block")) {
            LOGGER.error("Block classes should end with Block and {} doesn't.", className);
         }
      }
   }

   public static boolean isExceptionForConnection(final BlockState state) {
      return state.getBlock() instanceof LeavesBlock
         || state.is(Blocks.BARRIER)
         || state.is(Blocks.CARVED_PUMPKIN)
         || state.is(Blocks.JACK_O_LANTERN)
         || state.is(Blocks.MELON)
         || state.is(Blocks.PUMPKIN)
         || state.is(BlockTags.SHULKER_BOXES);
   }

   public static boolean shouldRenderFace(final BlockState state, final BlockState neighborState, final Direction direction) {
      VoxelShape occluder = neighborState.getFaceOcclusionShape(direction.getOpposite());
      if (occluder == Shapes.block()) {
         return false;
      }

      if (state.skipRendering(neighborState, direction)) {
         return false;
      }

      if (occluder == Shapes.empty()) {
         return true;
      }

      VoxelShape shape = state.getFaceOcclusionShape(direction);
      if (shape == Shapes.empty()) {
         return true;
      }

      Block.ShapePairKey key = new Block.ShapePairKey(shape, occluder);
      Object2ByteLinkedOpenHashMap<Block.ShapePairKey> cache = OCCLUSION_CACHE.get();
      byte cached = cache.getAndMoveToFirst(key);
      if (cached != 127) {
         return cached != 0;
      }

      boolean result = Shapes.joinIsNotEmpty(shape, occluder, BooleanOp.ONLY_FIRST);
      if (cache.size() == 256) {
         cache.removeLastByte();
      }

      cache.putAndMoveToFirst(key, (byte)(result ? 1 : 0));
      return result;
   }

   public static boolean canSupportRigidBlock(final BlockGetter level, final BlockPos below) {
      return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP, SupportType.RIGID);
   }

   public static boolean canSupportCenter(final LevelReader level, final BlockPos belowPos, final Direction direction) {
      BlockState state = level.getBlockState(belowPos);
      return direction == Direction.DOWN && state.is(BlockTags.UNSTABLE_BOTTOM_CENTER)
         ? false
         : state.isFaceSturdy(level, belowPos, direction, SupportType.CENTER);
   }

   public static boolean isFaceFull(final VoxelShape shape, final Direction direction) {
      VoxelShape faceShape = shape.getFaceShape(direction);
      return isShapeFullBlock(faceShape);
   }

   public static boolean isShapeFullBlock(final VoxelShape shape) {
      return (Boolean)SHAPE_FULL_BLOCK_CACHE.getUnchecked(shape);
   }

   public void destroy(final LevelAccessor level, final BlockPos pos, final BlockState state) {
   }

   public float getExplosionResistance() {
      return this.explosionResistance;
   }

   public boolean isPossibleToRespawnInThis(final BlockState state) {
      return !state.isSolid() && !state.liquid();
   }

   public float getBounceRestitution() {
      return this.bounceRestitution;
   }

   public float getFallDistanceReduction() {
      return this.fallDistanceReduction;
   }

   public float getFriction() {
      return this.friction;
   }

   public float getSpeedFactor() {
      return this.speedFactor;
   }

   public float getJumpFactor() {
      return this.jumpFactor;
   }

   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
   }

   public StateDefinition<Block, BlockState> getStateDefinition() {
      return this.stateDefinition;
   }

   protected final void registerDefaultState(final BlockState state) {
      this.defaultBlockState = state;
   }

   public final BlockState defaultBlockState() {
      return this.defaultBlockState;
   }

   public final BlockState withPropertiesOf(final BlockState source) {
      BlockState result = this.defaultBlockState();

      for (Property<?> property : source.getBlock().getStateDefinition().getProperties()) {
         result = BlockBehaviour.BlockStateBase.copyProperty(source, result, property);
      }

      return result;
   }

   public boolean hasDynamicShape() {
      return this.dynamicShape;
   }

   @Override
   public String toString() {
      return "Block{" + BuiltInRegistries.BLOCK.wrapAsHolder(this).getRegisteredName() + "}";
   }

   @Override
   protected Block asBlock() {
      return this;
   }

   protected Function<BlockState, VoxelShape> getShapeForEachState(final Function<BlockState, VoxelShape> shapeCalculator) {
      return this.stateDefinition.getPossibleStates().stream().collect(com.futureold.worldgen.guava.ImmutableCollectors.toImmutableMap(Function.identity(), shapeCalculator))::get;
   }

   protected Function<BlockState, VoxelShape> getShapeForEachState(
      final Function<BlockState, VoxelShape> shapeCalculator, final Property<?>... ignoredProperties
   ) {
      Map<? extends Property<?>, Object> defaults = Arrays.stream(ignoredProperties).collect(Collectors.toMap(k -> k, k -> k.getPossibleValues().getFirst()));
      ImmutableMap<BlockState, VoxelShape> map = this.stateDefinition
         .getPossibleStates()
         .stream()
         .filter(state -> defaults.entrySet().stream().allMatch(entry -> state.getValue((Property<?>)entry.getKey()) == entry.getValue()))
         .collect(com.futureold.worldgen.guava.ImmutableCollectors.toImmutableMap(Function.identity(), shapeCalculator));
      return blockState -> {
         for (Entry<? extends Property<?>, Object> entry : defaults.entrySet()) {
            blockState = setValueHelper(blockState, (Property<?>)entry.getKey(), entry.getValue());
         }

         return (VoxelShape)map.get(blockState);
      };
   }

   private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(final S state, final Property<T> property, final Object value) {
      return state.setValue(property, (T) value); // futureold: typed cast
   }

   @Deprecated
   public Holder.Reference<Block> builtInRegistryHolder() {
      return this.builtInRegistryHolder;
   }

   private record ShapePairKey(VoxelShape first, VoxelShape second) {
      @Override
      public boolean equals(final Object o) {
         return o instanceof Block.ShapePairKey that && this.first == that.first && this.second == that.second;
      }

      @Override
      public int hashCode() {
         return System.identityHashCode(this.first) * 31 + System.identityHashCode(this.second);
      }
   }

   @Retention(RetentionPolicy.CLASS)
   @Target(ElementType.TYPE_USE)
   public @interface UpdateFlags {
   }
}
