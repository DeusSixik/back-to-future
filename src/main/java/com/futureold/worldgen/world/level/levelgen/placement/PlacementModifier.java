// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.PlacementModifier (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Consumer;
import java.util.function.Function;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;

public interface PlacementModifier {
   Codec<PlacementModifier> CODEC = BuiltInRegistries.PLACEMENT_MODIFIER_TYPE.byNameCodec().dispatch(PlacementModifier::codec, Function.identity());

   void modify(PlacementContext context, RandomSource random, BlockPos origin, Consumer<BlockPos> output);

   InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain);

   MapCodec<? extends PlacementModifier> codec();
}
