// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.stateproviders.NoiseBasedStateProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.datafixers.Products.P3;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Instance;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Mu;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.world.level.levelgen.LegacyRandomSource;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.synth.Noise;
import com.futureold.worldgen.world.level.levelgen.synth.NormalNoise;

public abstract class NoiseBasedStateProvider implements BlockStateProvider {
   protected final long seed;
   protected final NormalNoise parameters;
   protected final float scale;
   protected final Noise noise;

   protected static <P extends NoiseBasedStateProvider> P3<Mu<P>, Long, NormalNoise, Float> noiseCodec(final Instance<P> instance) {
      return instance.group(
         Codec.LONG.fieldOf("seed").forGetter(p -> p.seed),
         NormalNoise.DIRECT_CODEC.fieldOf("noise").forGetter(p -> p.parameters),
         ExtraCodecs.POSITIVE_FLOAT.fieldOf("scale").forGetter(p -> p.scale)
      );
   }

   @Override
   public abstract MapCodec<? extends NoiseBasedStateProvider> codec();

   protected NoiseBasedStateProvider(final long seed, final NormalNoise parameters, final float scale) {
      this.seed = seed;
      this.parameters = parameters;
      this.scale = scale;
      this.noise = parameters.create(new WorldgenRandom(new LegacyRandomSource(seed)));
   }

   protected float getNoiseValue(final BlockPos pos, final double scale) {
      return this.noise.get(pos.getX() * scale, pos.getY() * scale, pos.getZ() * scale);
   }
}
