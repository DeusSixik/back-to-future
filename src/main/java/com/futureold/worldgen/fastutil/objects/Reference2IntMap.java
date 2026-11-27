// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

public interface Reference2IntMap<K> {

    void defaultReturnValue(int value);

    int put(K key, int value);

    int getInt(Object key);

    int size();

    int computeIfAbsent(K key, java.util.function.ToIntFunction<? super K> mapping);
}
