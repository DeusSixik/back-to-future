// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.doubles;

import java.util.ArrayList;
import java.util.Collection;

public class DoubleArrayList extends ArrayList<Double> implements DoubleList {

    public DoubleArrayList() {}

    public DoubleArrayList(int capacity) {
        super(capacity);
    }

    public DoubleArrayList(Collection<? extends Double> values) {
        super(values);
    }
}
