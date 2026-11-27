// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.heightproviders.HeightProviderType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.heightproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.registries.BuiltInRegistries;

public interface HeightProviderType<P extends HeightProvider> {
   HeightProviderType<ConstantHeight> CONSTANT = register("constant", ConstantHeight.CODEC);
   HeightProviderType<UniformHeight> UNIFORM = register("uniform", UniformHeight.CODEC);
   HeightProviderType<BiasedToBottomHeight> BIASED_TO_BOTTOM = register("biased_to_bottom", BiasedToBottomHeight.CODEC);
   HeightProviderType<VeryBiasedToBottomHeight> VERY_BIASED_TO_BOTTOM = register("very_biased_to_bottom", VeryBiasedToBottomHeight.CODEC);
   HeightProviderType<TrapezoidHeight> TRAPEZOID = register("trapezoid", TrapezoidHeight.CODEC);
   HeightProviderType<WeightedListHeight> WEIGHTED_LIST = register("weighted_list", WeightedListHeight.CODEC);

   MapCodec<P> codec();

   private static <P extends HeightProvider> HeightProviderType<P> register(final String id, final MapCodec<P> codec) {
      return Registry.register(BuiltInRegistries.HEIGHT_PROVIDER_TYPE, id, () -> codec);
   }
}
