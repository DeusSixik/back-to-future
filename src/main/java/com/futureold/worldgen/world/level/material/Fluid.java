// Ported from Minecraft 26.3: net.minecraft.world.level.material.Fluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.IdMapper;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.tags.TagKey;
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
   private FluidState defaultFluidState;
   private final Holder.Reference<Fluid> builtInRegistryHolder = BuiltInRegistries.FLUID.createIntrusiveHolder(this);

   protected Fluid() {
      StateDefinition.Builder<Fluid, FluidState> builder = new StateDefinition.Builder<>(this);
      this.createFluidStateDefinition(builder);
      this.stateDefinition = builder.create(Fluid::defaultFluidState, FluidState::new);
      this.registerDefaultState(this.stateDefinition.any());
   }

   protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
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

   protected abstract boolean canBeReplacedWith(FluidState state, final BlockGetter level, final BlockPos pos, Fluid other, Direction direction);

   protected abstract Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState fluidState);

   public abstract int getTickDelay(LevelReader level);

   protected boolean isRandomlyTicking() {
      return false;
   }

   protected boolean isEmpty() {
      return false;
   }

   protected abstract float getExplosionResistance();

   public abstract float getHeight(FluidState fluidState, final BlockGetter level, final BlockPos pos);

   public abstract float getOwnHeight(FluidState fluidState);

   protected abstract BlockState createLegacyBlock(FluidState fluidState);

   public abstract boolean isSource(FluidState fluidState);

   public abstract int getAmount(FluidState fluidState);

   public boolean isSame(final Fluid other) {
      return other == this;
   }

   @Deprecated
   public boolean is(final TagKey<Fluid> tag) {
      return this.builtInRegistryHolder.is(tag);
   }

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
}
