// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.Iterator;

public interface ObjectIterator<K> extends Iterator<K> {

    static <K> ObjectIterator<K> of(final Iterator<K> it) {
        return new ObjectIterator<K>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public K next() {
                return it.next();
            }

            @Override
            public void remove() {
                it.remove();
            }
        };
    }
}
