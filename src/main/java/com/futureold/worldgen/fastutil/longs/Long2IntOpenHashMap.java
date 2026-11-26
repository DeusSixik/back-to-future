// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.longs;

import java.util.HashMap;
import java.util.function.LongToIntFunction;

public class Long2IntOpenHashMap implements Long2IntMap {

    private final HashMap<Long, Integer> map = new HashMap<>();

    @Override
    public int put(long key, int value) {
        Integer old = map.put(key, value);
        return old == null ? 0 : old;
    }

    @Override
    public int get(long key) {
        Integer v = map.get(key);
        return v == null ? 0 : v;
    }

    @Override
    public boolean containsKey(long key) {
        return map.containsKey(key);
    }

    @Override
    public int computeIfAbsent(long key, LongToIntFunction function) {
        Integer v = map.get(key);
        if (v == null) {
            v = function.applyAsInt(key);
            map.put(key, v);
        }
        return v;
    }

    @Override
    public int size() {
        return map.size();
    }
}
