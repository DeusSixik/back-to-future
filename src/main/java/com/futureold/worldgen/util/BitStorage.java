// Ported from Minecraft 26.3: net.minecraft.util.BitStorage (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util;

import java.util.function.IntConsumer;

public interface BitStorage {
   int getAndSet(int index, int value);

   void set(int index, int value);

   void fill(int value);

   int get(int index);

   long[] getRaw();

   int getSize();

   int getBits();

   void getAll(IntConsumer output);

   void unpack(int[] output);

   BitStorage copy();
}
