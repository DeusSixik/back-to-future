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

    @Override
    public int computeInt(K key, java.util.function.BiFunction<? super K, ? super Integer, ? extends Integer> remapping) {
        Integer v = map.compute(key, remapping);
        return v == null ? defaultReturnValue : v;
    }

    @Override
    public EntrySet<K> object2IntEntrySet() {
        return new EntrySet<>(map);
    }

    /** The map's entries; its iterator is fastutil's type. */
    public static final class EntrySet<K> implements ObjectSet<Object2IntMap.Entry<K>> {

        private final HashMap<K, Integer> map;

        EntrySet(HashMap<K, Integer> map) {
            this.map = map;
        }

        @Override
        public ObjectIterator<Object2IntMap.Entry<K>> iterator() {
            java.util.Iterator<java.util.Map.Entry<K, Integer>> it = map.entrySet().iterator();
            return ObjectIterator.of(new java.util.Iterator<Object2IntMap.Entry<K>>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Object2IntMap.Entry<K> next() {
                    java.util.Map.Entry<K, Integer> e = it.next();
                    return new Object2IntMap.Entry<K>() {

                        @Override
                        public K getKey() {
                            return e.getKey();
                        }

                        @Override
                        public int getIntValue() {
                            return e.getValue();
                        }
                    };
                }
            });
        }
    }
}
