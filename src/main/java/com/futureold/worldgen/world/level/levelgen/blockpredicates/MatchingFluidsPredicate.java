// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.MatchingFluidsPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.advancements.predicates.StatePropertiesPredicate;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.FluidState;

public class MatchingFluidsPredicate extends StateTestingPredicate {
   public static final MapCodec<MatchingFluidsPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> stateTestingCodec(i)
         .and(
            i.group(
               RegistryCodecs.holderSet(Registries.FLUID).fieldOf("fluids").forGetter(c -> c.fluids),
               StatePropertiesPredicate.CODEC.optionalFieldOf("state", StatePropertiesPredicate.EMPTY).forGetter(c -> c.statePredicate)
            )
         )
         .apply(i, MatchingFluidsPredicate::new)
   );
   private final HolderSet<Fluid> fluids;
   private final StatePropertiesPredicate statePredicate;

   public MatchingFluidsPredicate(final Vec3i offset, final HolderSet<Fluid> fluids, final StatePropertiesPredicate statePredicate) {
      super(offset);
      this.fluids = fluids;
      this.statePredicate = statePredicate;
   }

   @Override
   protected boolean test(final BlockState state) {
      FluidState fluidState = state.getFluidState();
      return !fluidState.is(this.fluids) ? false : this.statePredicate.matches(fluidState);
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.MATCHING_FLUIDS;
   }
}
