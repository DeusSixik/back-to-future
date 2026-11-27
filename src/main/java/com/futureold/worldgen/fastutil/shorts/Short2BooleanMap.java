// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.shorts;

public interface Short2BooleanMap {

    boolean computeIfAbsent(short key, ShortPredicate mapping);

    @FunctionalInterface
    interface ShortPredicate {

        boolean test(short key);
    }
}
