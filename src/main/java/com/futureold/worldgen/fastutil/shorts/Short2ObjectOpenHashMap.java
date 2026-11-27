// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.shorts;

import java.util.HashMap;

public class Short2ObjectOpenHashMap<V> implements Short2ObjectMap<V> {

    private final HashMap<Short, V> map = new HashMap<>();

    @Override
    public V computeIfAbsent(short key, ShortFunction<? extends V> mapping) {
        V v = map.get(key);
        if (v == null) {
            v = mapping.apply(key);
            map.put(key, v);
        }
        return v;
    }
}
