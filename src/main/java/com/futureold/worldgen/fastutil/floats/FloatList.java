// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.floats;

import java.util.List;

public interface FloatList extends List<Float> {

    default float getFloat(int index) {
        return get(index);
    }

    default float[] toFloatArray() {
        float[] out = new float[size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = get(i);
        }
        return out;
    }

    static FloatList of(float... values) {
        FloatArrayList list = new FloatArrayList(values.length);
        for (float v : values) {
            list.add(v);
        }
        return list;
    }
}
