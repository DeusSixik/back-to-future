// Ported from Minecraft 26.4: net.minecraft.world.level.material.FluidState (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.TypedInstance;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateHolder;
import com.futureold.worldgen.world.level.block.state.properties.Property;
import com.futureold.worldgen.world.phys.AABB;
import com.futureold.worldgen.world.phys.Vec3;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.annotations.Nullable;

public final class FluidState extends StateHolder<Fluid, FluidState> implements TypedInstance<Fluid> {
   public static final Codec<FluidState> CODEC = codec(BuiltInRegistries.FLUID.byNameCodec(), Fluid::defaultFluidState, Fluid::getStateDefinition).stable();
   public static final int AMOUNT_MAX = 9;
   public static final int AMOUNT_FULL = 8;

   public FluidState(final Fluid owner, final Property<?>[] propertyKeys, final Comparable<?>[] propertyValues) {
      super(owner, propertyKeys, propertyValues);
   }

   public Fluid getType() {
      return this.owner;
   }

   public boolean isSource() {
      return this.getType().isSource(this);
   }

   public boolean isSourceOfType(final Fluid fluidType) {
      return this.owner == fluidType && this.owner.isSource(this);
   }

   public boolean isSourceOfType(final TagKey<Fluid> fluidTag) {
      return this.owner.builtInRegistryHolder().is(fluidTag) && this.owner.isSource(this);
   }

   public boolean isFalling() {
      return this.owner.isFalling(this);
   }

   public boolean isEmpty() {
      return this.getType().isEmpty();
   }

   public float getHeight(final BlockGetter level, final BlockPos pos) {
      return this.getType().getHeight(this, level, pos);
   }

   public float getHeightForCamera(final BlockGetter level, final BlockPos pos) {
      if (this.isSource()) {
         BlockPos posAbove = pos.above();
         if (level.getBlockState(posAbove).isFaceSturdy(level, posAbove, Direction.DOWN)) {
            return 1.0F;
         }
      }

      return this.getHeight(level, pos);
   }

   public float getOwnHeight() {
      return this.getType().getOwnHeight(this);
   }

   public boolean isFull() {
      return this.getAmount() == 8;
   }

   public int getAmount() {
      return this.getType().getAmount(this);
   }

   public boolean shouldRenderBackwardUpFace(final BlockGetter level, final BlockPos above) {
      for (int ox = -1; ox <= 1; ox++) {
         for (int oz = -1; oz <= 1; oz++) {
            BlockPos offset = above.offset(ox, 0, oz);
            FluidState fluidState = level.getFluidState(offset);
            if (!fluidState.is(this.getType()) && !level.getBlockState(offset).isSolidRender()) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean isRandomlyTicking() {
      return this.getType().isRandomlyTicking();
   }

   public Vec3 getFlow(final BlockGetter level, final BlockPos pos) {
      return this.getType().getFlow(level, pos, this);
   }

   public BlockState createLegacyBlock() {
      return this.getType().createLegacyBlock(this);
   }

   @Override
   public Holder<Fluid> typeHolder() {
      return this.getType().builtInRegistryHolder();
   }

   public float getExplosionResistance() {
      return this.getType().getExplosionResistance();
   }

   public boolean canBeReplacedWith(final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
      return this.getType().canBeReplacedWith(this, level, pos, other, direction);
   }

   public VoxelShape getShape(final BlockGetter level, final BlockPos pos) {
      return this.getType().getShape(this, level, pos);
   }

   public @Nullable AABB getAABB(final BlockGetter level, final BlockPos pos) {
      return this.getType().getAABB(this, level, pos);
   }
}
