// Ported from Minecraft 26.4: net.minecraft.world.level.block.state.properties.WoodType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.resources.ResourceKey;

public record WoodType(String name, BlockSetType setType) {
   public static final WoodType OAK = new WoodType("oak", BlockSetType.DEFAULT_WOOD);
   public static final WoodType SPRUCE = new WoodType("spruce", BlockSetType.DEFAULT_WOOD);
   public static final WoodType BIRCH = new WoodType("birch", BlockSetType.DEFAULT_WOOD);
   public static final WoodType ACACIA = new WoodType("acacia", BlockSetType.DEFAULT_WOOD);
   public static final WoodType CHERRY = new WoodType("cherry", BlockSetType.CHERRY);
   public static final WoodType JUNGLE = new WoodType("jungle", BlockSetType.DEFAULT_WOOD);
   public static final WoodType DARK_OAK = new WoodType("dark_oak", BlockSetType.DEFAULT_WOOD);
   public static final WoodType PALE_OAK = new WoodType("pale_oak", BlockSetType.DEFAULT_WOOD);
   public static final WoodType POPLAR = new WoodType("poplar", BlockSetType.DEFAULT_WOOD);
   public static final WoodType CRIMSON = new WoodType("crimson", BlockSetType.CRIMSON);
   public static final WoodType WARPED = new WoodType("warped", BlockSetType.WARPED);
   public static final WoodType MANGROVE = new WoodType("mangrove", BlockSetType.DEFAULT_WOOD);
   public static final WoodType BAMBOO = new WoodType("bamboo", BlockSetType.BAMBOO);

}
