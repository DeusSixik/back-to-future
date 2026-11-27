// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

public interface Object2IntMap<K> {

    void defaultReturnValue(int value);

    int put(K key, int value);

    int getInt(Object key);

    boolean containsKey(Object key);

    int size();
}
