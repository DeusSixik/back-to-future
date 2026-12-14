// Ported from Minecraft 26.4: net.minecraft.world.level.material.Fluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import java.util.OptionalDouble;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.IdMapper;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.phys.AABB;
import com.futureold.worldgen.world.phys.Vec3;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.annotations.Nullable;

public abstract class Fluid {
   public static final IdMapper<FluidState> FLUID_STATE_REGISTRY = new IdMapper<>();
   protected final StateDefinition<Fluid, FluidState> stateDefinition;
   private final float explosionResistance;
   private final boolean randomTicking;
   private FluidState defaultFluidState;
   private final Holder.Reference<Fluid> builtInRegistryHolder = BuiltInRegistries.FLUID.createIntrusiveHolder(this);
   private final float drag;
   private final boolean useCameraPositionForFogDetection;
   private final float fallDistanceMultiplier;
   private final OptionalDouble dripstoneTransferProbability;
   private final boolean pathfindable;

   protected Fluid(final Fluid.Properties properties) {
      StateDefinition.Builder<Fluid, FluidState> builder = new StateDefinition.Builder<>(this);
      this.createFluidStateDefinition(builder);
      this.stateDefinition = builder.create(Fluid::defaultFluidState, FluidState::new);
      this.registerDefaultState(this.makeDefaultState(this.stateDefinition.any()));
      this.explosionResistance = properties.explosionResistance;
      this.randomTicking = properties.randomTicking;
      this.drag = properties.drag;
      this.useCameraPositionForFogDetection = properties.useCameraPositionForFogDetection;
      this.fallDistanceMultiplier = properties.fallDistanceMultiplier;
      this.dripstoneTransferProbability = properties.dripstoneTransferProbability;
      this.pathfindable = properties.pathfindable;
   }

   protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
   }

   protected FluidState makeDefaultState(final FluidState state) {
      return state;
   }

   public StateDefinition<Fluid, FluidState> getStateDefinition() {
      return this.stateDefinition;
   }

   protected final void registerDefaultState(final FluidState state) {
      this.defaultFluidState = state;
   }

   public final FluidState defaultFluidState() {
      return this.defaultFluidState;
   }

   public float getFallDistanceMultiplier() {
      return this.fallDistanceMultiplier;
   }

   protected abstract boolean canBeReplacedWith(FluidState state, final BlockGetter level, final BlockPos pos, FluidState other, Direction direction);

   protected abstract Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState fluidState);

   public abstract int getTickDelay(LevelReader level);

   protected boolean isRandomlyTicking() {
      return this.randomTicking;
   }

   protected boolean isEmpty() {
      return false;
   }

   protected float getExplosionResistance() {
      return this.explosionResistance;
   }

   public abstract float getHeight(FluidState fluidState, final BlockGetter level, final BlockPos pos);

   public abstract float getOwnHeight(FluidState fluidState);

   protected abstract BlockState createLegacyBlock(FluidState fluidState);

   public abstract boolean isSource(FluidState fluidState);

   public abstract boolean isFalling(final FluidState fluidState);

   public abstract int getAmount(FluidState fluidState);

   public abstract VoxelShape getShape(final FluidState state, final BlockGetter level, final BlockPos pos);

   public @Nullable AABB getAABB(final FluidState state, final BlockGetter level, final BlockPos pos) {
      if (this.isEmpty()) {
         return null;
      }

      float height = state.getHeight(level, pos);
      return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, pos.getY() + height, pos.getZ() + 1.0);
   }

   @Deprecated
   public Holder.Reference<Fluid> builtInRegistryHolder() {
      return this.builtInRegistryHolder;
   }

   public float getDrag() {
      return this.drag;
   }

   public boolean getUseCameraPositionForFogDetection() {
      return this.useCameraPositionForFogDetection;
   }

   public OptionalDouble dripstoneTransferProbability() {
      return this.dripstoneTransferProbability;
   }

   public boolean isPathfindable() {
      return this.pathfindable;
   }

   public static class Properties {
      private float explosionResistance;
      private boolean randomTicking;
      private float drag = 1.0F;
      private boolean useCameraPositionForFogDetection;
      private float fallDistanceMultiplier;
      private boolean pathfindable;
      private OptionalDouble dripstoneTransferProbability = OptionalDouble.empty();

      private Properties() {
      }

      public static Fluid.Properties of() {
         return new Fluid.Properties();
      }

      public Fluid.Properties explosionResistance(final float explosionResistance) {
         this.explosionResistance = explosionResistance;
         return this;
      }

      public Fluid.Properties randomTicking() {
         this.randomTicking = true;
         return this;
      }

      public Fluid.Properties drag(final float drag) {
         this.drag = drag;
         return this;
      }

      public Fluid.Properties useCameraPositionForFogDetection() {
         this.useCameraPositionForFogDetection = true;
         return this;
      }

      public Fluid.Properties fallDistanceMultiplier(final float fallDistanceMultiplier) {
         this.fallDistanceMultiplier = fallDistanceMultiplier;
         return this;
      }

      public Fluid.Properties dripstoneTransferProbability(final double dripstoneTransferProbability) {
         this.dripstoneTransferProbability = OptionalDouble.of(dripstoneTransferProbability);
         return this;
      }

      public Fluid.Properties pathfindable() {
         this.pathfindable = true;
         return this;
      }
   }
}
