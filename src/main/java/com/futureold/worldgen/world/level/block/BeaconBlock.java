// Ported from Minecraft 26.3: net.minecraft.world.level.block.BeaconBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.item.DyeColor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class BeaconBlock extends BaseEntityBlock implements BeaconBeamBlock {
   public BeaconBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   public DyeColor getColor() {
      return DyeColor.WHITE;
   }
}
