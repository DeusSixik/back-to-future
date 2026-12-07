// Ported from Minecraft 26.3: net.minecraft.world.level.block.Mirror (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.math.OctahedralGroup;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.StringRepresentable;

public enum Mirror implements StringRepresentable {
   NONE("none", OctahedralGroup.IDENTITY),
   LEFT_RIGHT("left_right", OctahedralGroup.INVERT_Z),
   FRONT_BACK("front_back", OctahedralGroup.INVERT_X);

   public static final Codec<Mirror> CODEC = StringRepresentable.fromEnum(Mirror::values);
   @Deprecated
   public static final Codec<Mirror> LEGACY_CODEC = ExtraCodecs.legacyEnum(Mirror::valueOf);
   private final String id;
   private final OctahedralGroup rotation;

   Mirror(final String id, final OctahedralGroup rotation) {
      this.id = id;
      this.rotation = rotation;
   }

   public int mirror(final int rotation, final int steps) {
      int halfSteps = steps / 2;
      int correctedRotation = rotation > halfSteps ? rotation - steps : rotation;

      return switch (this) {
         case LEFT_RIGHT -> (halfSteps - correctedRotation + steps) % steps;
         case FRONT_BACK -> (steps - correctedRotation) % steps;
         default -> rotation;
      };
   }

   public Rotation getRotation(final Direction value) {
      Direction.Axis axis = value.getAxis();
      return (this != LEFT_RIGHT || axis != Direction.Axis.Z) && (this != FRONT_BACK || axis != Direction.Axis.X) ? Rotation.NONE : Rotation.CLOCKWISE_180;
   }

   public Direction mirror(final Direction direction) {
      if (this == FRONT_BACK && direction.getAxis() == Direction.Axis.X) {
         return direction.getOpposite();
      } else {
         return this == LEFT_RIGHT && direction.getAxis() == Direction.Axis.Z ? direction.getOpposite() : direction;
      }
   }

   public OctahedralGroup rotation() {
      return this.rotation;
   }

   @Override
   public String getSerializedName() {
      return this.id;
   }
}
