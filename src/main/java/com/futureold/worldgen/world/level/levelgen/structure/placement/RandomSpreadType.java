// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.StringRepresentable;

public enum RandomSpreadType implements StringRepresentable {
   LINEAR("linear"),
   TRIANGULAR("triangular");

   public static final Codec<RandomSpreadType> CODEC = StringRepresentable.fromEnum(RandomSpreadType::values);
   private final String id;

   RandomSpreadType(final String id) {
      this.id = id;
   }

   @Override
   public String getSerializedName() {
      return this.id;
   }

   public int evaluate(final RandomSource random, final int limit) {
      return switch (this) {
         case LINEAR -> random.nextInt(limit);
         case TRIANGULAR -> (random.nextInt(limit) + random.nextInt(limit)) / 2;
      };
   }
}
