// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.longs;

import java.util.Iterator;
import java.util.LinkedHashMap;

public class Long2FloatLinkedOpenHashMap {

    private final LinkedHashMap<Long, Float> map;
    private float defaultReturnValue;

    public Long2FloatLinkedOpenHashMap(int expected, float loadFactor) {
        this.map = new LinkedHashMap<>(expected, 0.75F);
    }

    protected void rehash(int newN) {}

    public void defaultReturnValue(float value) {
        this.defaultReturnValue = value;
    }

    public float get(long key) {
        Float v = map.get(key);
        return v == null ? defaultReturnValue : v;
    }

    public float put(long key, float value) {
        Float old = map.put(key, value);
        return old == null ? defaultReturnValue : old;
    }

    public float removeFirstFloat() {
        Iterator<Float> it = map.values().iterator();
        float v = it.next();
        it.remove();
        return v;
    }

    public int size() {
        return map.size();
    }
}
