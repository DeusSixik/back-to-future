// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.featuresize;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.OptionalInt;
import com.futureold.worldgen.core.registries.BuiltInRegistries;

public abstract class FeatureSize {
   public static final Codec<FeatureSize> CODEC = BuiltInRegistries.FEATURE_SIZE_TYPE.byNameCodec().dispatch(FeatureSize::type, FeatureSizeType::codec);
   protected static final int MAX_WIDTH = 16;
   protected final OptionalInt minClippedHeight;

   protected static <S extends FeatureSize> RecordCodecBuilder<S, OptionalInt> minClippedHeightCodec() {
      return Codec.intRange(0, 80)
         .optionalFieldOf("min_clipped_height")
         .xmap(o -> o.map(OptionalInt::of).orElse(OptionalInt.empty()), o -> o.isPresent() ? Optional.of(o.getAsInt()) : Optional.empty())
         .forGetter(f -> f.minClippedHeight);
   }

   public FeatureSize(final OptionalInt minClippedHeight) {
      this.minClippedHeight = minClippedHeight;
   }

   protected abstract FeatureSizeType<?> type();

   public abstract int getSizeAtHeight(final int treeHeight, final int yo);

   public OptionalInt minClippedHeight() {
      return this.minClippedHeight;
   }
}
