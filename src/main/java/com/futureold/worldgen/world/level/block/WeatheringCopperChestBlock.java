// Ported from Minecraft 26.4: net.minecraft.world.level.block.WeatheringCopperChestBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class WeatheringCopperChestBlock extends CopperChestBlock implements WeatheringCopper {
   public WeatheringCopperChestBlock(final WeatheringCopper.WeatherState weatherState, final BlockBehaviour.Properties properties) {
      super(weatherState, properties);
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return WeatheringCopper.getNext(state.getBlock()).isPresent();
   }

   public WeatheringCopper.WeatherState getAge() {
      return this.getState();
   }

   @Override
   public boolean isWaxed() {
      return false;
   }
}
