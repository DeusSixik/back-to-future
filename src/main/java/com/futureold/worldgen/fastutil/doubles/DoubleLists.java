// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.doubles;

import java.util.Collections;

public final class DoubleLists {

    private DoubleLists() {}

    public static DoubleList unmodifiable(DoubleList list) {
        return new AbstractDoubleList() {

            @Override
            public double getDouble(int index) {
                return list.getDouble(index);
            }

            @Override
            public int size() {
                return list.size();
            }
        };
    }

    public static DoubleList emptyList() {
        return new DoubleArrayList(Collections.<Double>emptyList());
    }
}
