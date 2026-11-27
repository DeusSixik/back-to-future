// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

public interface IntStack {

    void push(int value);

    int popInt();

    int topInt();

    boolean isEmpty();
}
