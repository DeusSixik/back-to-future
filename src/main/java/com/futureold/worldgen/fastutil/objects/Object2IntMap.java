// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.function.BiFunction;

public interface Object2IntMap<K> {

    void defaultReturnValue(int value);

    int put(K key, int value);

    int getInt(Object key);

    boolean containsKey(Object key);

    int size();

    int computeInt(K key, BiFunction<? super K, ? super Integer, ? extends Integer> remapping);

    /** The entries, in the order of the map (fastutil's own order is its hash table's). */
    ObjectSet<Entry<K>> object2IntEntrySet();

    interface Entry<K> {

        K getKey();

        int getIntValue();
    }
}
