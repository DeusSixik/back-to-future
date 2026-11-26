package com.futureold.worldgen.serialization;

/** Shim of DataFixerUpper's {@code DynamicOps}: the mod's codecs read JSON only, so this only names the format. */
public interface DynamicOps<T> {

    T createString(String value);
}
