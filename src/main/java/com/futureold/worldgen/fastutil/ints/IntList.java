// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.List;

public interface IntList extends List<Integer> {

    default int getInt(int index) {
        return get(index);
    }

    default int removeInt(int index) {
        return remove(index);
    }

    default IntIterator intIterator() {
        java.util.Iterator<Integer> it = iterator();
        return new IntIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Integer next() {
                return it.next();
            }
        };
    }
}
