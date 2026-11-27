// Ported from Minecraft 26.3: net.minecraft.world.item.DyeColor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.item;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import com.futureold.worldgen.util.ARGB;
import com.futureold.worldgen.util.ByIdMap;
import com.futureold.worldgen.util.StringRepresentable;
import com.futureold.worldgen.annotations.Nullable;

public enum DyeColor implements StringRepresentable {
   WHITE(0, "white", 16383998, 15790320, 16777215),
   ORANGE(1, "orange", 16351261, 15435844, 16738335),
   MAGENTA(2, "magenta", 13061821, 12801229, 16711935),
   LIGHT_BLUE(3, "light_blue", 3847130, 6719955, 10141901),
   YELLOW(4, "yellow", 16701501, 14602026, 16776960),
   LIME(5, "lime", 8439583, 4312372, 12582656),
   PINK(6, "pink", 15961002, 14188952, 16738740),
   GRAY(7, "gray", 4673362, 4408131, 8421504),
   LIGHT_GRAY(8, "light_gray", 10329495, 11250603, 13882323),
   CYAN(9, "cyan", 1481884, 2651799, 65535),
   PURPLE(10, "purple", 8991416, 8073150, 10494192),
   BLUE(11, "blue", 3949738, 2437522, 255),
   BROWN(12, "brown", 8606770, 5320730, 9127187),
   GREEN(13, "green", 6192150, 3887386, 65280),
   RED(14, "red", 11546150, 11743532, 16711680),
   BLACK(15, "black", 1908001, 1973019, 0);

   public static final List<DyeColor> VALUES = List.of(values());
   private static final IntFunction<DyeColor> BY_ID = ByIdMap.continuous(DyeColor::getId, VALUES.toArray(DyeColor[]::new), ByIdMap.OutOfBoundsStrategy.ZERO);
   private static final Int2ObjectOpenHashMap<DyeColor> BY_FIREWORK_COLOR = new Int2ObjectOpenHashMap(
      VALUES.stream().collect(Collectors.toMap(v -> v.fireworkColor, v -> (DyeColor)v))
   );
   public static final StringRepresentable.EnumCodec<DyeColor> CODEC = StringRepresentable.fromEnum(DyeColor::values);
   @Deprecated
   public static final Codec<DyeColor> LEGACY_ID_CODEC = Codec.BYTE.xmap(DyeColor::byId, color -> (byte)color.id);
   private final int id;
   private final String name;
   private final int textureDiffuseColor;
   private final int fireworkColor;
   private final int textColor;

   DyeColor(final int id, final String name, final int textureDiffuseColor, final int fireworkColor, final int textColor) {
      this.id = id;
      this.name = name;
      this.textColor = ARGB.opaque(textColor);
      this.textureDiffuseColor = ARGB.opaque(textureDiffuseColor);
      this.fireworkColor = fireworkColor;
   }

   public int getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public int getTextureDiffuseColor() {
      return this.textureDiffuseColor;
   }

   public int getFireworkColor() {
      return this.fireworkColor;
   }

   public int getTextColor() {
      return this.textColor;
   }

   public static DyeColor byId(final int id) {
      return BY_ID.apply(id);
   }

   public static @Nullable DyeColor byName(final String name, final @Nullable DyeColor def) {
      DyeColor result = CODEC.byName(name);
      return result != null ? result : def;
   }

   public static @Nullable DyeColor byFireworkColor(final int color) {
      return (DyeColor)BY_FIREWORK_COLOR.get(color);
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
