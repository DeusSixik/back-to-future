// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.heightproviders.ConstantHeight (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.heightproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.WorldGenerationContext;

public class ConstantHeight extends HeightProvider {
   public static final ConstantHeight ZERO = new ConstantHeight(VerticalAnchor.absolute(0));
   public static final MapCodec<ConstantHeight> CODEC = VerticalAnchor.CODEC.fieldOf("value").xmap(ConstantHeight::new, ConstantHeight::getValue);
   private final VerticalAnchor value;

   public static ConstantHeight of(final VerticalAnchor value) {
      return new ConstantHeight(value);
   }

   private ConstantHeight(final VerticalAnchor value) {
      this.value = value;
   }

   public VerticalAnchor getValue() {
      return this.value;
   }

   @Override
   public int sample(final RandomSource random, final WorldGenerationContext context) {
      return this.value.resolveY(context);
   }

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.CONSTANT;
   }

   @Override
   public String toString() {
      return this.value.toString();
   }
}
