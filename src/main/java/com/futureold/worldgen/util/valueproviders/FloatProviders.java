// Ported from Minecraft 26.4: net.minecraft.util.valueproviders.FloatProviders (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.WritableRegistry;
import com.futureold.worldgen.core.registries.BuiltInRegistries;

public class FloatProviders {
   private static final Codec<Either<Float, FloatProvider>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(
      Codec.FLOAT, BuiltInRegistries.FLOAT_PROVIDER_TYPE.byNameCodec().dispatch(FloatProvider::codec, t -> t)
   );
   public static final Codec<FloatProvider> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(
      either -> (FloatProvider)either.map(ConstantFloat::of, f -> f),
      f -> f instanceof ConstantFloat constantFloat ? Either.left(constantFloat.value()) : Either.right(f)
   );

   public static Codec<FloatProvider> codec(final float minValue, final float maxValue) {
      return CODEC.validate(
         value -> {
            if (value.min() < minValue) {
               return DataResult.error(() -> "Value provider too low: " + minValue + " [" + value.min() + "-" + value.max() + "]");
            } else {
               return value.max() > maxValue
                  ? DataResult.error(() -> "Value provider too high: " + maxValue + " [" + value.min() + "-" + value.max() + "]")
                  : DataResult.success(value);
            }
         }
      );
   }

   public static Codec<FloatProvider> codec(final float minValue) {
      return CODEC.validate(
         value -> value.min() < minValue
            ? DataResult.error(() -> "Value provider too low: " + minValue + " [" + value.min() + "-" + value.max() + "]")
            : DataResult.success(value)
      );
   }

   public static void bootstrap(final WritableRegistry<MapCodec<? extends FloatProvider>> registry) {
      Registry.register(registry, "constant", ConstantFloat.MAP_CODEC);
      Registry.register(registry, "uniform", UniformFloat.MAP_CODEC);
      Registry.register(registry, "clamped_normal", ClampedNormalFloat.MAP_CODEC);
      Registry.register(registry, "trapezoid", TrapezoidFloat.MAP_CODEC);
   }
}
