// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.ArrayList;
import java.util.Collection;

public class IntArrayList extends ArrayList<Integer> implements IntList, IntStack {

    public IntArrayList() {}

    public IntArrayList(int capacity) {
        super(capacity);
    }

    public IntArrayList(Collection<? extends Integer> values) {
        super(values);
    }

    @Override
    public void push(int value) {
        add(value);
    }

    @Override
    public int popInt() {
        return remove(size() - 1);
    }

    @Override
    public int topInt() {
        return get(size() - 1);
    }

    public static IntArrayList wrap(int[] values) {
        IntArrayList list = new IntArrayList(values.length);
        for (int v : values) {
            list.add(v);
        }
        return list;
    }

    public int[] toIntArray() {
        int[] out = new int[size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = get(i);
        }
        return out;
    }
}
