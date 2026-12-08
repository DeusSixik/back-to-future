// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.Iterator;
import java.util.Map;

import com.futureold.worldgen.fastutil.objects.ObjectIterator;

public final class Int2ObjectMaps {

    private Int2ObjectMaps() {}

    /** The entries of the map, as fastutil's entries. */
    public static <V> FastIterable<V> fastIterable(final Int2ObjectMap<V> map) {
        return () -> {
            Iterator<Map.Entry<Integer, V>> it = map.entrySet().iterator();
            return ObjectIterator.of(new Iterator<Int2ObjectMap.Entry<V>>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Int2ObjectMap.Entry<V> next() {
                    Map.Entry<Integer, V> e = it.next();
                    return new Int2ObjectMap.Entry<V>() {

                        @Override
                        public Integer getKey() {
                            return e.getKey();
                        }

                        @Override
                        public V getValue() {
                            return e.getValue();
                        }

                        @Override
                        public V setValue(final V value) {
                            return e.setValue(value);
                        }
                    };
                }

                @Override
                public void remove() {
                    it.remove();
                }
            });
        };
    }

    public interface FastIterable<V> extends Iterable<Int2ObjectMap.Entry<V>> {

        @Override
        ObjectIterator<Int2ObjectMap.Entry<V>> iterator();
    }
}
