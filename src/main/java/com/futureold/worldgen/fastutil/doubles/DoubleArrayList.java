// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.doubles;

import java.util.ArrayList;
import java.util.Collection;

public class DoubleArrayList extends ArrayList<Double> implements DoubleList {

    public DoubleArrayList() {}

    public DoubleArrayList(double[] values) {
        this(values, values.length);
    }

    private DoubleArrayList(double[] values, int length) {
        super(length);
        for (int i = 0; i < length; i++) {
            add(values[i]);
        }
    }

    public static DoubleArrayList wrap(double[] values) {
        return new DoubleArrayList(values);
    }

    public static DoubleArrayList wrap(double[] values, int length) {
        return new DoubleArrayList(values, length);
    }

    public DoubleArrayList(int capacity) {
        super(capacity);
    }

    public DoubleArrayList(Collection<? extends Double> values) {
        super(values);
    }
}
