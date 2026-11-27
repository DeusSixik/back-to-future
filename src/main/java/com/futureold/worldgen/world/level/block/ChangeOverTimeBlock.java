// Ported from Minecraft 26.3: net.minecraft.world.level.block.ChangeOverTimeBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Optional;
import com.futureold.worldgen.world.level.block.state.BlockState;

public interface ChangeOverTimeBlock<T extends Enum<T>> {
   int SCAN_DISTANCE = 4;

   Optional<BlockState> getNext(BlockState state);

   float getChanceModifier();

   T getAge();

   private boolean isSameAgeingType(final BlockState state) {
      return state.getBlock() instanceof ChangeOverTimeBlock<?> neighborBlock && this.getAge().getClass() == neighborBlock.getAge().getClass();
   }
}
