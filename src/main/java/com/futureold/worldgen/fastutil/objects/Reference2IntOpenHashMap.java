// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.IdentityHashMap;

public class Reference2IntOpenHashMap<K> implements Reference2IntMap<K> {

    private final IdentityHashMap<K, Integer> map;
    private int defaultReturnValue;

    public Reference2IntOpenHashMap() {
        this.map = new IdentityHashMap<>();
    }

    public Reference2IntOpenHashMap(int expected) {
        this.map = new IdentityHashMap<>(expected);
    }

    @Override
    public void defaultReturnValue(int value) {
        this.defaultReturnValue = value;
    }

    @Override
    public int put(K key, int value) {
        Integer old = map.put(key, value);
        return old == null ? defaultReturnValue : old;
    }

    @Override
    public int getInt(Object key) {
        Integer v = map.get(key);
        return v == null ? defaultReturnValue : v;
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public int computeIfAbsent(K key, java.util.function.ToIntFunction<? super K> mapping) {
        Integer v = map.get(key);
        if (v == null) {
            v = mapping.applyAsInt(key);
            map.put(key, v);
        }
        return v;
    }
}
