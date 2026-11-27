// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.HashMap;

public class Int2ObjectOpenHashMap<V> extends HashMap<Integer, V> implements Int2ObjectMap<V> {

    public Int2ObjectOpenHashMap() {}

    public Int2ObjectOpenHashMap(int expected) {
        super(expected);
    }

    public Int2ObjectOpenHashMap(java.util.Map<? extends Integer, ? extends V> map) {
        super(map);
    }
}
