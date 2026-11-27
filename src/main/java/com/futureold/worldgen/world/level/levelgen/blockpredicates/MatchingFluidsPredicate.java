// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.MatchingFluidsPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;

public class MatchingFluidsPredicate extends StateTestingPredicate {
   public static final MapCodec<MatchingFluidsPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> stateTestingCodec(i)
         .and(RegistryCodecs.holderSet(Registries.FLUID).fieldOf("fluids").forGetter(c -> c.fluids))
         .apply(i, MatchingFluidsPredicate::new)
   );
   private final HolderSet<Fluid> fluids;

   public MatchingFluidsPredicate(final Vec3i offset, final HolderSet<Fluid> fluids) {
      super(offset);
      this.fluids = fluids;
   }

   @Override
   protected boolean test(final BlockState state) {
      return state.getFluidState().is(this.fluids);
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.MATCHING_FLUIDS;
   }
}
