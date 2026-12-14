// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.longs;

import java.util.HashMap;

public class Long2ObjectOpenHashMap<V> extends HashMap<Long, V> {

    public Long2ObjectOpenHashMap() {}

    public Long2ObjectOpenHashMap(int expected) {
        super(expected);
    }
}
