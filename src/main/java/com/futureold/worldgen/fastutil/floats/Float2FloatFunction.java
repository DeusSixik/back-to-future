// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.floats;

import java.util.function.Function;

@FunctionalInterface
public interface Float2FloatFunction extends Function<Float, Float> {

    float get(float key);

    @Override
    default Float apply(Float key) {
        return get(key);
    }

    static Float2FloatFunction identity() {
        return k -> k;
    }
}
