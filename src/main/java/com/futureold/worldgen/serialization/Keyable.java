package com.futureold.worldgen.serialization;

import java.util.stream.Stream;

/** Shim of DataFixerUpper's {@code Keyable}. */
public interface Keyable {

    <T> Stream<T> keys(DynamicOps<T> ops);
}
