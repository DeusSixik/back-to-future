// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.ArrayList;
import java.util.Collection;

public class ObjectArrayList<K> extends ArrayList<K> {

    public ObjectArrayList() {}

    public ObjectArrayList(int capacity) {
        super(capacity);
    }

    public ObjectArrayList(Collection<? extends K> values) {
        super(values);
    }

    @Override
    public ObjectListIterator<K> iterator() {
        return ObjectListIterator.of(super.listIterator());
    }

    @Override
    public ObjectListIterator<K> listIterator() {
        return ObjectListIterator.of(super.listIterator());
    }

    @Override
    public ObjectListIterator<K> listIterator(int index) {
        return ObjectListIterator.of(super.listIterator(index));
    }
}
