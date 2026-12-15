// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.VerticalAnchor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.StringRepresentable;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelHeightAccessor;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.dimension.DimensionType;

public record VerticalAnchor(VerticalAnchor.Type type, int offset) {
   private static final Codec<Integer> OFFSET_CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y);
   public static final Codec<VerticalAnchor> CODEC = ExtraCodecs.singleKeyDispatch(
      VerticalAnchor.Type.CODEC,
      VerticalAnchor::type,
      Util.memoize(type -> OFFSET_CODEC.xmap(offset -> new VerticalAnchor(type, offset), VerticalAnchor::offset))
   );
   private static final VerticalAnchor BOTTOM = aboveBottom(0);
   private static final VerticalAnchor TOP = belowTop(0);

   public static VerticalAnchor absolute(final int value) {
      return new VerticalAnchor(VerticalAnchor.Type.ABSOLUTE, value);
   }

   public static VerticalAnchor aboveBottom(final int offset) {
      return new VerticalAnchor(VerticalAnchor.Type.ABOVE_BOTTOM, offset);
   }

   public static VerticalAnchor belowTop(final int offset) {
      return new VerticalAnchor(VerticalAnchor.Type.BELOW_TOP, offset);
   }

   public static VerticalAnchor bottom() {
      return BOTTOM;
   }

   public static VerticalAnchor top() {
      return TOP;
   }

   public static VerticalAnchor relativeToSeaLevel(final int offset) {
      return new VerticalAnchor(VerticalAnchor.Type.RELATIVE_TO_SEA_LEVEL, offset);
   }

   public static VerticalAnchor seaLevel() {
      return relativeToSeaLevel(0);
   }

   public int resolveY(final VerticalAnchor.Context context) {
      return switch (this.type) {
         case ABSOLUTE -> this.offset;
         case ABOVE_BOTTOM -> context.minY() + this.offset;
         case BELOW_TOP -> context.maxY() - this.offset;
         case RELATIVE_TO_SEA_LEVEL -> context.seaLevel() + this.offset;
      };
   }

   @Override
   public String toString() {
      return this.offset + " " + this.type.getSerializedName();
   }

   public record Context(int minY, int height, int seaLevel, boolean low) {
      // futureold: low - 26.4's heights, laid into a world of 0…255 (platform/LowWorld)
      public Context(final int minY, final int height, final int seaLevel) {
         this(minY, height, seaLevel, false);
      }

      /** futureold: the context a height is picked in (a feature's, a carver's, a structure's): lay it by {@link #y}. */
      public static VerticalAnchor.Context placing(final ChunkGenerator generator, final LevelHeightAccessor heightAccessor) {
         return generator.isLow() ? com.futureold.worldgen.platform.LowWorld.anchors(generator.getSeaLevel()) : from(generator, heightAccessor);
      }

      /** futureold: the height picked, in the world. */
      public int y(final int picked) {
         return this.low ? com.futureold.worldgen.platform.LowWorld.y(picked) : picked;
      }

      public static VerticalAnchor.Context from(final LevelAccessor level) {
         return level instanceof WorldGenLevel worldGenLevel
            ? from(worldGenLevel.getLevel().getChunkSource().getGenerator(), level)
            : new VerticalAnchor.Context(level.getMinY(), level.getHeight(), level.getSeaLevel());
      }

      public static VerticalAnchor.Context from(final ChunkGenerator generator, final LevelHeightAccessor heightAccessor) {
         return new VerticalAnchor.Context(
            Math.max(heightAccessor.getMinY(), generator.getMinY()), Math.min(heightAccessor.getHeight(), generator.getGenDepth()), generator.getSeaLevel()
         );
      }

      public int maxY() {
         return this.minY + this.height - 1;
      }
   }

   public enum Type implements StringRepresentable {
      ABSOLUTE("absolute"),
      ABOVE_BOTTOM("above_bottom"),
      BELOW_TOP("below_top"),
      RELATIVE_TO_SEA_LEVEL("relative_to_sea_level");

      public static final Codec<VerticalAnchor.Type> CODEC = StringRepresentable.fromEnum(VerticalAnchor.Type::values);
      private final String name;

      Type(final String name) {
         this.name = name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
