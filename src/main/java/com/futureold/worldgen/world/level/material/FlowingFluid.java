// Ported from Minecraft 26.3: net.minecraft.world.level.material.FlowingFluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.google.common.collect.Maps;
import com.futureold.worldgen.fastutil.objects.Object2ByteLinkedOpenHashMap;
import com.futureold.worldgen.fastutil.shorts.Short2BooleanMap;
import com.futureold.worldgen.fastutil.shorts.Short2BooleanOpenHashMap;
import com.futureold.worldgen.fastutil.shorts.Short2ObjectMap;
import com.futureold.worldgen.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import com.futureold.worldgen.SharedConstants;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.IceBlock;
import com.futureold.worldgen.world.level.block.LiquidBlockContainer;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.phys.Vec3;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public abstract class FlowingFluid extends Fluid {
   public static final BooleanProperty FALLING = BlockStateProperties.FALLING;
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_FLOWING;
   private static final int CACHE_SIZE = 200;
   private static final ThreadLocal<Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
      Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey> map = new Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey>(200) {
         protected void rehash(final int newN) {
         }
      };
      map.defaultReturnValue((byte)127);
      return map;
   });
   private final Map<FluidState, VoxelShape> shapes = Maps.newIdentityHashMap();

   @Override
   protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
      builder.add(FALLING);
   }

   @Override
   public Vec3 getFlow(final BlockGetter level, final BlockPos pos, final FluidState fluidState) {
      double flowX = 0.0;
      double flowZ = 0.0;
      BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         blockPos.setWithOffset(pos, direction);
         FluidState neighbourFluid = level.getFluidState(blockPos);
         if (this.affectsFlow(neighbourFluid)) {
            float neighborHeight = neighbourFluid.getOwnHeight();
            float distance = 0.0F;
            if (neighborHeight == 0.0F) {
               if (!level.getBlockState(blockPos).is(BlockTags.BLOCKS_FLUID_FLOW)) {
                  BlockPos neighborPos = blockPos.below();
                  FluidState belowNeighborState = level.getFluidState(neighborPos);
                  if (this.affectsFlow(belowNeighborState)) {
                     neighborHeight = belowNeighborState.getOwnHeight();
                     if (neighborHeight > 0.0F) {
                        distance = fluidState.getOwnHeight() - (neighborHeight - 0.8888889F);
                     }
                  }
               }
            } else if (neighborHeight > 0.0F) {
               distance = fluidState.getOwnHeight() - neighborHeight;
            }

            if (distance != 0.0F) {
               flowX += direction.getStepX() * distance;
               flowZ += direction.getStepZ() * distance;
            }
         }
      }

      Vec3 flow = new Vec3(flowX, 0.0, flowZ);
      if (fluidState.getValue(FALLING)) {
         for (Direction direction : Direction.Plane.HORIZONTAL) {
            blockPos.setWithOffset(pos, direction);
            if (this.isSolidFace(level, blockPos, direction) || this.isSolidFace(level, blockPos.above(), direction)) {
               flow = flow.normalize().add(0.0, -6.0, 0.0);
               break;
            }
         }
      }

      return flow.normalize();
   }

   private boolean affectsFlow(final FluidState neighbourFluid) {
      return neighbourFluid.isEmpty() || neighbourFluid.getType().isSame(this);
   }

   protected boolean isSolidFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
      BlockState state = level.getBlockState(pos);
      FluidState fluidState = level.getFluidState(pos);
      if (fluidState.getType().isSame(this)) {
         return false;
      } else if (direction == Direction.UP) {
         return true;
      } else {
         return state.getBlock() instanceof IceBlock ? false : state.isFaceSturdy(level, pos, direction);
      }
   }

   private static boolean canPassThroughWall(
      final Direction direction,
      final BlockGetter level,
      final BlockPos sourcePos,
      final BlockState sourceState,
      final BlockPos targetPos,
      final BlockState targetState
   ) {
      if (!SharedConstants.DEBUG_DISABLE_LIQUID_SPREADING && (!SharedConstants.DEBUG_ONLY_GENERATE_HALF_THE_WORLD || targetPos.getZ() >= 0)) {
         VoxelShape targetShape = targetState.getCollisionShape(level, targetPos);
         if (targetShape == Shapes.block()) {
            return false;
         }

         VoxelShape sourceShape = sourceState.getCollisionShape(level, sourcePos);
         if (sourceShape == Shapes.block()) {
            return false;
         }

         if (sourceShape == Shapes.empty() && targetShape == Shapes.empty()) {
            return true;
         }

         Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey> cache;
         if (!sourceState.getBlock().hasDynamicShape() && !targetState.getBlock().hasDynamicShape()) {
            cache = OCCLUSION_CACHE.get();
         } else {
            cache = null;
         }

         FlowingFluid.BlockStatePairKey key;
         if (cache != null) {
            key = new FlowingFluid.BlockStatePairKey(sourceState, targetState, direction);
            byte cached = cache.getAndMoveToFirst(key);
            if (cached != 127) {
               return cached != 0;
            }
         } else {
            key = null;
         }

         boolean result = !Shapes.mergedFaceOccludes(sourceShape, targetShape, direction);
         if (cache != null) {
            if (cache.size() == 200) {
               cache.removeLastByte();
            }

            cache.putAndMoveToFirst(key, (byte)(result ? 1 : 0));
         }

         return result;
      } else {
         return false;
      }
   }

   public abstract Fluid getFlowing();

   public FluidState getFlowing(final int amount, final boolean falling) {
      return this.getFlowing().defaultFluidState().setValue(LEVEL, amount).setValue(FALLING, falling);
   }

   public abstract Fluid getSource();

   public FluidState getSource(final boolean falling) {
      return this.getSource().defaultFluidState().setValue(FALLING, falling);
   }

   protected void spreadTo(final LevelAccessor level, final BlockPos pos, final BlockState state, final Direction direction, final FluidState target) {
      if (state.getBlock() instanceof LiquidBlockContainer container) {
         container.placeLiquid(level, pos, state, target);
      } else {
         if (!state.isAir()) {
            this.beforeDestroyingBlock(level, pos, state);
         }

         level.setBlockAndUpdate(pos, target.createLegacyBlock());
      }
   }

   protected abstract void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state);

   protected int getSlopeDistance(
      final LevelReader level, final BlockPos pos, final int pass, final Direction from, final BlockState state, final FlowingFluid.SpreadContext context
   ) {
      int lowest = 1000;

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         if (direction != from) {
            BlockPos testPos = pos.relative(direction);
            BlockState testState = context.getBlockState(testPos);
            FluidState testFluidState = testState.getFluidState();
            if (this.canPassThrough(level, this.getFlowing(), pos, state, direction, testPos, testState, testFluidState)) {
               if (context.isHole(testPos)) {
                  return pass;
               }

               if (pass < this.getSlopeFindDistance(level)) {
                  int v = this.getSlopeDistance(level, testPos, pass + 1, direction.getOpposite(), testState, context);
                  if (v < lowest) {
                     lowest = v;
                  }
               }
            }
         }
      }

      return lowest;
   }

   private boolean isWaterHole(
      final BlockGetter level, final BlockPos topPos, final BlockState topState, final BlockPos bottomPos, final BlockState bottomState
   ) {
      if (!canPassThroughWall(Direction.DOWN, level, topPos, topState, bottomPos, bottomState)) {
         return false;
      } else {
         return bottomState.getFluidState().getType().isSame(this) ? true : canHoldFluid(level, bottomPos, bottomState, this.getFlowing());
      }
   }

   private boolean canPassThrough(
      final BlockGetter level,
      final Fluid fluid,
      final BlockPos sourcePos,
      final BlockState sourceState,
      final Direction direction,
      final BlockPos testPos,
      final BlockState testState,
      final FluidState testFluidState
   ) {
      return this.canMaybePassThrough(level, sourcePos, sourceState, direction, testPos, testState, testFluidState)
         && canHoldSpecificFluid(level, testPos, testState, fluid);
   }

   private boolean canMaybePassThrough(
      final BlockGetter level,
      final BlockPos sourcePos,
      final BlockState sourceState,
      final Direction direction,
      final BlockPos testPos,
      final BlockState testState,
      final FluidState testFluidState
   ) {
      return !this.isSourceBlockOfThisType(testFluidState)
         && canHoldAnyFluid(testState)
         && canPassThroughWall(direction, level, sourcePos, sourceState, testPos, testState);
   }

   private boolean isSourceBlockOfThisType(final FluidState state) {
      return state.getType().isSame(this) && state.isSource();
   }

   protected abstract int getSlopeFindDistance(LevelReader level);

   private int sourceNeighborCount(final LevelReader level, final BlockPos pos) {
      int count = 0;

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         BlockPos testPos = pos.relative(direction);
         FluidState testFluidState = level.getFluidState(testPos);
         if (this.isSourceBlockOfThisType(testFluidState)) {
            count++;
         }
      }

      return count;
   }

   private static boolean canHoldAnyFluid(final BlockState state) {
      Block block = state.getBlock();
      return block instanceof LiquidBlockContainer ? true : state.is(BlockTags.WASHED_AWAY_BY_FLUIDS);
   }

   private static boolean canHoldFluid(final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid newFluid) {
      return canHoldAnyFluid(state) && canHoldSpecificFluid(level, pos, state, newFluid);
   }

   private static boolean canHoldSpecificFluid(final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid newFluid) {
      return state.getBlock() instanceof LiquidBlockContainer container ? container.canPlaceLiquid(level, pos, state, newFluid) : true;
   }

   protected abstract int getDropOff(LevelReader level);

   protected static int getLegacyLevel(final FluidState fluidState) {
      return fluidState.isSource() ? 0 : 8 - Math.min(fluidState.getAmount(), 8) + (fluidState.getValue(FALLING) ? 8 : 0);
   }

   private static boolean hasSameAbove(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
      return fluidState.getType().isSame(level.getFluidState(pos.above()).getType());
   }

   @Override
   public float getHeight(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
      return hasSameAbove(fluidState, level, pos) ? 1.0F : fluidState.getOwnHeight();
   }

   @Override
   public float getOwnHeight(final FluidState fluidState) {
      return fluidState.getAmount() / 9.0F;
   }

   @Override
   public abstract int getAmount(final FluidState fluidState);

   @Override
   public VoxelShape getShape(final FluidState state, final BlockGetter level, final BlockPos pos) {
      return state.getAmount() == 9 && hasSameAbove(state, level, pos)
         ? Shapes.block()
         : this.shapes.computeIfAbsent(state, fluidState -> Shapes.box(0.0, 0.0, 0.0, 1.0, fluidState.getHeight(level, pos), 1.0));
   }

   private record BlockStatePairKey(BlockState first, BlockState second, Direction direction) {
      @Override
      public boolean equals(final Object o) {
         return o instanceof FlowingFluid.BlockStatePairKey that && this.first == that.first && this.second == that.second && this.direction == that.direction;
      }

      @Override
      public int hashCode() {
         int result = System.identityHashCode(this.first);
         result = 31 * result + System.identityHashCode(this.second);
         return 31 * result + this.direction.hashCode();
      }
   }

   protected class SpreadContext {
      private final BlockGetter level;
      private final BlockPos origin;
      private final Short2ObjectMap<BlockState> stateCache = new Short2ObjectOpenHashMap();
      private final Short2BooleanMap holeCache = new Short2BooleanOpenHashMap();

      private SpreadContext(final BlockGetter level, final BlockPos origin) {
         this.level = level;
         this.origin = origin;
      }

      public BlockState getBlockState(final BlockPos pos) {
         return this.getBlockState(pos, this.getCacheKey(pos));
      }

      private BlockState getBlockState(final BlockPos pos, final short key) {
         return (BlockState)this.stateCache.computeIfAbsent(key, k -> this.level.getBlockState(pos));
      }

      public boolean isHole(final BlockPos pos) {
         return this.holeCache.computeIfAbsent(this.getCacheKey(pos), key -> {
            BlockState state = this.getBlockState(pos, key);
            BlockPos below = pos.below();
            BlockState belowState = this.level.getBlockState(below);
            return FlowingFluid.this.isWaterHole(this.level, pos, state, below, belowState);
         });
      }

      private short getCacheKey(final BlockPos pos) {
         int relativeX = pos.getX() - this.origin.getX();
         int relativeZ = pos.getZ() - this.origin.getZ();
         return (short)((relativeX + 128 & 0xFF) << 8 | relativeZ + 128 & 0xFF);
      }
   }
}
