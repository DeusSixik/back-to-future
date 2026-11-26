// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.doubles;

import java.util.List;

public interface DoubleList extends List<Double> {

    default double getDouble(int index) {
        return get(index);
    }

    static DoubleList of(double... values) {
        DoubleArrayList list = new DoubleArrayList(values.length);
        for (double v : values) {
            list.add(v);
        }
        return list;
    }
}
