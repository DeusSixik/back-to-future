// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.stateproviders.DualNoiseProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.google.common.collect.Lists;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.LegacyRandomSource;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.synth.Noise;
import com.futureold.worldgen.world.level.levelgen.synth.NormalNoise;

public class DualNoiseProvider extends NoiseProvider {
   public static final MapCodec<DualNoiseProvider> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            InclusiveRange.codec(Codec.INT, 1, 64).fieldOf("variety").forGetter(p -> p.variety),
            NormalNoise.DIRECT_CODEC.fieldOf("slow_noise").forGetter(p -> p.slowNoiseParameters),
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("slow_scale").forGetter(p -> p.slowScale)
         )
         .and(noiseProviderCodec(i))
         .apply(i, DualNoiseProvider::new)
   );
   private final InclusiveRange<Integer> variety;
   private final NormalNoise slowNoiseParameters;
   private final float slowScale;
   private final Noise slowNoise;

   public DualNoiseProvider(
      final InclusiveRange<Integer> variety,
      final NormalNoise slowNoiseParameters,
      final float slowScale,
      final long seed,
      final NormalNoise parameters,
      final float scale,
      final List<BlockState> states
   ) {
      super(seed, parameters, scale, states);
      this.variety = variety;
      this.slowNoiseParameters = slowNoiseParameters;
      this.slowScale = slowScale;
      this.slowNoise = slowNoiseParameters.create(new WorldgenRandom(new LegacyRandomSource(seed)));
   }

   @Override
   public MapCodec<DualNoiseProvider> codec() {
      return CODEC;
   }

   @Override
   public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      double varietyNoise = this.getSlowNoiseValue(pos);
      int localVariety = (int)Mth.clampedMap(varietyNoise, -1.0, 1.0, this.variety.minInclusive().intValue(), this.variety.maxInclusive() + 1);
      List<BlockState> possibleStates = Lists.newArrayListWithCapacity(localVariety);

      for (int i = 0; i < localVariety; i++) {
         possibleStates.add(this.getRandomState(this.states, this.getSlowNoiseValue(pos.offset(i * 54545, 0, i * 34234))));
      }

      return this.getRandomState(possibleStates, pos, this.scale);
   }

   protected float getSlowNoiseValue(final BlockPos pos) {
      return this.slowNoise.get(pos.getX() * this.slowScale, pos.getY() * this.slowScale, pos.getZ() * this.slowScale);
   }
}
