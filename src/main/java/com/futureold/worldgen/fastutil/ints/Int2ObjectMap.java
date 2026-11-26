// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.Map;
import java.util.function.IntFunction;

public interface Int2ObjectMap<V> extends Map<Integer, V>, IntFunction<V> {

    @Override
    default V apply(int key) {
        return get(key);
    }
}
