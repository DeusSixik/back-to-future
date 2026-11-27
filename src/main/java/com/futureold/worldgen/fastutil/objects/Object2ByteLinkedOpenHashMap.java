// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.LinkedHashMap;
import java.util.Map;

/** A map in access order: the first is the one used last. */
public class Object2ByteLinkedOpenHashMap<K> {

    private final LinkedHashMap<K, Byte> map;
    private byte defaultReturnValue;

    public Object2ByteLinkedOpenHashMap(int expected) {
        this(expected, 0.75F);
    }

    public Object2ByteLinkedOpenHashMap(int expected, float loadFactor) {
        this.map = new LinkedHashMap<>(expected, 0.75F, true);
    }

    protected void rehash(int newN) {}

    public void defaultReturnValue(byte value) {
        this.defaultReturnValue = value;
    }

    public byte getAndMoveToFirst(K key) {
        Byte v = map.get(key);
        return v == null ? defaultReturnValue : v;
    }

    public byte putAndMoveToFirst(K key, byte value) {
        Byte old = map.put(key, value);
        return old == null ? defaultReturnValue : old;
    }

    public byte removeLastByte() {
        Map.Entry<K, Byte> eldest = map.entrySet().iterator().next();
        map.remove(eldest.getKey());
        return eldest.getValue();
    }

    public int size() {
        return map.size();
    }
}
