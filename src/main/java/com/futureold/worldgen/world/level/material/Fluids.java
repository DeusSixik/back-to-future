// Ported from Minecraft 26.3: net.minecraft.world.level.material.Fluids (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.google.common.collect.UnmodifiableIterator;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.resources.ResourceKey;

public class Fluids {
   public static final Fluid EMPTY = register(FluidIds.EMPTY, new EmptyFluid());
   public static final FlowingFluid FLOWING_WATER = register(FluidIds.FLOWING_WATER, new WaterFluid.Flowing());
   public static final FlowingFluid WATER = register(FluidIds.WATER, new WaterFluid.Source());
   public static final FlowingFluid FLOWING_LAVA = register(FluidIds.FLOWING_LAVA, new LavaFluid.Flowing());
   public static final FlowingFluid LAVA = register(FluidIds.LAVA, new LavaFluid.Source());

   private static <T extends Fluid> T register(final ResourceKey<Fluid> id, final T fluid) {
      return Registry.register(BuiltInRegistries.FLUID, id, fluid);
   }

   static {
      for (Fluid fluid : BuiltInRegistries.FLUID) {
         UnmodifiableIterator var2 = fluid.getStateDefinition().getPossibleStates().iterator();

         while (var2.hasNext()) {
            FluidState state = (FluidState)var2.next();
            Fluid.FLUID_STATE_REGISTRY.add(state);
         }
      }
   }
}
