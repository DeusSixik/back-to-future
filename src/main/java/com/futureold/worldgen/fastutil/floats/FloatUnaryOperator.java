// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.floats;

@FunctionalInterface
public interface FloatUnaryOperator {

    float apply(float x);
}
