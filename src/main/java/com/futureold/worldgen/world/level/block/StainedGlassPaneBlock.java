// Ported from Minecraft 26.4: net.minecraft.world.level.block.StainedGlassPaneBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.CommonColors;
import com.futureold.worldgen.world.item.DyeColor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class StainedGlassPaneBlock extends IronBarsBlock implements BeaconBeamBlock {
   private static final ColorCollection<Integer> BEAM_DYE_COLORS = CommonColors.TEXTURE_TINT_COLORS;
   private final DyeColor color;

   public StainedGlassPaneBlock(final DyeColor color, final BlockBehaviour.Properties properties) {
      super(properties);
      this.color = color;
      this.registerDefaultState(
         this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(WATERLOGGED, false)
      );
   }

   @Override
   public int getColor() {
      return BEAM_DYE_COLORS.pick(this.color);
   }
}
