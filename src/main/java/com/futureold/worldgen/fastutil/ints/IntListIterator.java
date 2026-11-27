// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.Iterator;

public interface IntListIterator extends Iterator<Integer> {

    default int nextInt() {
        return next();
    }
}
