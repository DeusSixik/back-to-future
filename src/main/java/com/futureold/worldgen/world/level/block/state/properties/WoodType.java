// Ported from Minecraft 26.3: net.minecraft.world.level.block.state.properties.WoodType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.stream.Stream;

public record WoodType(String name, BlockSetType setType) {
   private static final Map<String, WoodType> TYPES = new Object2ObjectArrayMap();
   public static final Codec<WoodType> CODEC = Codec.stringResolver(WoodType::name, TYPES::get);
   public static final WoodType OAK = register(new WoodType("oak", BlockSetType.OAK));
   public static final WoodType SPRUCE = register(new WoodType("spruce", BlockSetType.SPRUCE));
   public static final WoodType BIRCH = register(new WoodType("birch", BlockSetType.BIRCH));
   public static final WoodType ACACIA = register(new WoodType("acacia", BlockSetType.ACACIA));
   public static final WoodType CHERRY = register(
      new WoodType("cherry", BlockSetType.CHERRY)
   );
   public static final WoodType JUNGLE = register(new WoodType("jungle", BlockSetType.JUNGLE));
   public static final WoodType DARK_OAK = register(new WoodType("dark_oak", BlockSetType.DARK_OAK));
   public static final WoodType PALE_OAK = register(new WoodType("pale_oak", BlockSetType.PALE_OAK));
   public static final WoodType POPLAR = register(new WoodType("poplar", BlockSetType.POPLAR));
   public static final WoodType CRIMSON = register(
      new WoodType("crimson", BlockSetType.CRIMSON)
   );
   public static final WoodType WARPED = register(
      new WoodType("warped", BlockSetType.WARPED)
   );
   public static final WoodType MANGROVE = register(new WoodType("mangrove", BlockSetType.MANGROVE));
   public static final WoodType BAMBOO = register(
      new WoodType("bamboo", BlockSetType.BAMBOO)
   );


   private static WoodType register(final WoodType type) {
      TYPES.put(type.name(), type);
      return type;
   }

   public static Stream<WoodType> values() {
      return TYPES.values().stream();
   }
}
