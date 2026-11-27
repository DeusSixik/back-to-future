// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.HashMap;

public class Object2IntOpenHashMap<K> implements Object2IntMap<K> {

    final HashMap<K, Integer> map = new HashMap<>();
    private int defaultReturnValue;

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
    public boolean containsKey(Object key) {
        return map.containsKey(key);
    }

    @Override
    public int size() {
        return map.size();
    }
}
