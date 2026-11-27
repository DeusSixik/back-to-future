// Ported from Minecraft 26.3: net.minecraft.world.level.block.state.properties.BlockSetType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.stream.Stream;

public record BlockSetType(String name, boolean canOpenByHand, boolean canOpenByWindCharge, boolean canButtonBeActivatedByArrows, BlockSetType.PressurePlateSensitivity pressurePlateSensitivity) {
   private static final Map<String, BlockSetType> TYPES = new Object2ObjectArrayMap();
   public static final Codec<BlockSetType> CODEC = Codec.stringResolver(BlockSetType::name, TYPES::get);
   public static final BlockSetType IRON = register(
      new BlockSetType("iron", false, false, false, BlockSetType.PressurePlateSensitivity.EVERYTHING)
   );
   public static final BlockSetType COPPER = register(
      new BlockSetType("copper", true, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING)
   );
   public static final BlockSetType GOLD = register(
      new BlockSetType("gold", false, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING)
   );
   public static final BlockSetType STONE = register(
      new BlockSetType("stone", true, true, false, BlockSetType.PressurePlateSensitivity.MOBS)
   );
   public static final BlockSetType POLISHED_BLACKSTONE = register(
      new BlockSetType("polished_blackstone", true, true, false, BlockSetType.PressurePlateSensitivity.MOBS)
   );
   public static final BlockSetType OAK = register(new BlockSetType("oak"));
   public static final BlockSetType SPRUCE = register(new BlockSetType("spruce"));
   public static final BlockSetType BIRCH = register(new BlockSetType("birch"));
   public static final BlockSetType ACACIA = register(new BlockSetType("acacia"));
   public static final BlockSetType CHERRY = register(
      new BlockSetType("cherry", true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING)
   );
   public static final BlockSetType JUNGLE = register(new BlockSetType("jungle"));
   public static final BlockSetType DARK_OAK = register(new BlockSetType("dark_oak"));
   public static final BlockSetType PALE_OAK = register(new BlockSetType("pale_oak"));
   public static final BlockSetType POPLAR = register(new BlockSetType("poplar"));
   public static final BlockSetType CRIMSON = register(
      new BlockSetType("crimson", true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING)
   );
   public static final BlockSetType WARPED = register(
      new BlockSetType("warped", true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING)
   );
   public static final BlockSetType MANGROVE = register(new BlockSetType("mangrove"));
   public static final BlockSetType BAMBOO = register(
      new BlockSetType("bamboo", true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING)
   );

   public BlockSetType(final String name) {
      this(name, true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   }

   private static BlockSetType register(final BlockSetType type) {
      TYPES.put(type.name, type);
      return type;
   }

   public static Stream<BlockSetType> values() {
      return TYPES.values().stream();
   }

   public enum PressurePlateSensitivity {
      EVERYTHING,
      MOBS;
   }
}
