// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.floats;

import java.util.ArrayList;
import java.util.Collection;

public class FloatArrayList extends ArrayList<Float> implements FloatList {

    public FloatArrayList() {}

    public FloatArrayList(int capacity) {
        super(capacity);
    }

    public FloatArrayList(Collection<? extends Float> values) {
        super(values);
    }
}
