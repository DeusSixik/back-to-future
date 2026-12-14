// Ported from Minecraft 26.4: net.minecraft.world.level.block.Group (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public interface Group<T> {
   List<T> asList();

   void forEach(final Consumer<T> consumer);

   <U> Group<U> map(final Function<T, U> mapper);
}
