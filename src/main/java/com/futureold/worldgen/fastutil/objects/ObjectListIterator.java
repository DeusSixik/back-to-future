// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.ListIterator;

public interface ObjectListIterator<K> extends ObjectIterator<K>, ListIterator<K> {

    static <K> ObjectListIterator<K> of(final ListIterator<K> it) {
        return new ObjectListIterator<K>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public K next() {
                return it.next();
            }

            @Override
            public boolean hasPrevious() {
                return it.hasPrevious();
            }

            @Override
            public K previous() {
                return it.previous();
            }

            @Override
            public int nextIndex() {
                return it.nextIndex();
            }

            @Override
            public int previousIndex() {
                return it.previousIndex();
            }

            @Override
            public void remove() {
                it.remove();
            }

            @Override
            public void set(final K k) {
                it.set(k);
            }

            @Override
            public void add(final K k) {
                it.add(k);
            }
        };
    }
}
