// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.AbstractList;
import java.util.stream.IntStream;

public final class IntImmutableList extends AbstractList<Integer> {

    private final int[] values;

    private IntImmutableList(int[] values) {
        this.values = values;
    }

    public static IntImmutableList toList(IntStream stream) {
        return new IntImmutableList(stream.toArray());
    }

    public int getInt(int index) {
        return values[index];
    }

    @Override
    public Integer get(int index) {
        return values[index];
    }

    @Override
    public int size() {
        return values.length;
    }
}
