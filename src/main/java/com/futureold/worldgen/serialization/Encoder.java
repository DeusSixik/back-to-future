package com.futureold.worldgen.serialization;

/** Shim of DataFixerUpper's {@code Encoder}: named by codecs made of two halves; the mod's codecs only read. */
@FunctionalInterface
public interface Encoder<A> {

    <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix);
}
