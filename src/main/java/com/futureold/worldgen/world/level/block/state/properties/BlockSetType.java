// Ported from Minecraft 26.4: net.minecraft.world.level.block.state.properties.BlockSetType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.resources.ResourceKey;

public record BlockSetType(boolean canOpenByHand, boolean canOpenByWindCharge, boolean canButtonBeActivatedByArrows, BlockSetType.PressurePlateSensitivity pressurePlateSensitivity) {
   public static final BlockSetType DEFAULT_WOOD = new BlockSetType(true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   public static final BlockSetType IRON = new BlockSetType(false, false, false, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   public static final BlockSetType COPPER = new BlockSetType(true, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   public static final BlockSetType GOLD = new BlockSetType(false, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   public static final BlockSetType STONE = new BlockSetType(true, true, false, BlockSetType.PressurePlateSensitivity.MOBS);
   public static final BlockSetType POLISHED_BLACKSTONE = new BlockSetType(true, true, false, BlockSetType.PressurePlateSensitivity.MOBS);
   public static final BlockSetType CHERRY = new BlockSetType(true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   public static final BlockSetType CRIMSON = new BlockSetType(true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   public static final BlockSetType WARPED = new BlockSetType(true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING);
   public static final BlockSetType BAMBOO = new BlockSetType(true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING);

   public enum PressurePlateSensitivity {
      EVERYTHING,
      MOBS;
   }
}
