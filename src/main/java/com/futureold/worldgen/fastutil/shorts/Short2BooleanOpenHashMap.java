// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.shorts;

import java.util.HashMap;

public class Short2BooleanOpenHashMap implements Short2BooleanMap {

    private final HashMap<Short, Boolean> map = new HashMap<>();

    @Override
    public boolean computeIfAbsent(short key, ShortPredicate mapping) {
        Boolean v = map.get(key);
        if (v == null) {
            v = mapping.test(key);
            map.put(key, v);
        }
        return v;
    }
}
