// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.shorts;

public interface Short2ObjectMap<V> {

    V computeIfAbsent(short key, ShortFunction<? extends V> mapping);

    @FunctionalInterface
    interface ShortFunction<V> {

        V apply(short key);
    }
}
