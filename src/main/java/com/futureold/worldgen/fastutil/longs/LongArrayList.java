// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.longs;

import java.util.ArrayList;

public class LongArrayList extends ArrayList<Long> {

    public LongArrayList() {}

    public LongArrayList(int capacity) {
        super(capacity);
    }

    /** As fastutil's stack: on top (at the end). */
    public void push(long value) {
        add(value);
    }

    /** As fastutil's stack: the top (the last element), removed. */
    public long popLong() {
        return remove(size() - 1);
    }
}
