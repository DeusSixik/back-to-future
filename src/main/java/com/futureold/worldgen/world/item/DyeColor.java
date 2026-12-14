// Ported from Minecraft 26.4: net.minecraft.world.item.DyeColor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.item;

import java.util.List;
import com.futureold.worldgen.util.StringRepresentable;
import com.futureold.worldgen.annotations.Nullable;

public enum DyeColor implements StringRepresentable {
   WHITE(0, "white"),
   ORANGE(1, "orange"),
   MAGENTA(2, "magenta"),
   LIGHT_BLUE(3, "light_blue"),
   YELLOW(4, "yellow"),
   LIME(5, "lime"),
   PINK(6, "pink"),
   GRAY(7, "gray"),
   LIGHT_GRAY(8, "light_gray"),
   CYAN(9, "cyan"),
   PURPLE(10, "purple"),
   BLUE(11, "blue"),
   BROWN(12, "brown"),
   GREEN(13, "green"),
   RED(14, "red"),
   BLACK(15, "black");

   public static final List<DyeColor> VALUES = List.of(values());
   public static final StringRepresentable.EnumCodec<DyeColor> CODEC = StringRepresentable.fromEnum(DyeColor::values);
   private final int id;
   private final String name;

   DyeColor(final int id, final String name) {
      this.id = id;
      this.name = name;
   }

   public int getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public static @Nullable DyeColor byName(final String name, final @Nullable DyeColor def) {
      DyeColor result = CODEC.byName(name);
      return result != null ? result : def;
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
