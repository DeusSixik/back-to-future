// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.longs;

import java.util.function.LongToIntFunction;

public interface Long2IntMap {

    int put(long key, int value);

    int get(long key);

    boolean containsKey(long key);

    int computeIfAbsent(long key, LongToIntFunction function);

    int size();
}
