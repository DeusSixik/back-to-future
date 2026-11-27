// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.datafixers.Products.P4;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Instance;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.synth.NormalNoise;

public class NoiseProvider extends NoiseBasedStateProvider {
   public static final MapCodec<NoiseProvider> CODEC = RecordCodecBuilder.mapCodec(i -> noiseProviderCodec(i).apply(i, NoiseProvider::new));
   protected final List<BlockState> states;

   protected static <P extends NoiseProvider> P4<Mu<P>, Long, NormalNoise, Float, List<BlockState>> noiseProviderCodec(final Instance<P> instance) {
      return noiseCodec(instance).and(ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("states").forGetter(p -> p.states));
   }

   public NoiseProvider(final long seed, final NormalNoise parameters, final float scale, final List<BlockState> states) {
      super(seed, parameters, scale);
      this.states = states;
   }

   @Override
   public MapCodec<? extends NoiseProvider> codec() {
      return CODEC;
   }

   @Override
   public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      return this.getRandomState(this.states, pos, this.scale);
   }

   protected BlockState getRandomState(final List<BlockState> states, final BlockPos pos, final double scale) {
      float noiseValue = this.getNoiseValue(pos, scale);
      return this.getRandomState(states, noiseValue);
   }

   protected BlockState getRandomState(final List<BlockState> states, final float noiseValue) {
      float placementValue = Mth.clamp((1.0F + noiseValue) / 2.0F, 0.0F, 0.9999F);
      return states.get((int)(placementValue * states.size()));
   }
}
