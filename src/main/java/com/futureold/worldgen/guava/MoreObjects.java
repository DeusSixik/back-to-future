package com.futureold.worldgen.guava;

/** Shim of Guava's {@code MoreObjects} (newer than 1.7.10's Guava 17, where it is {@code Objects}). */
public final class MoreObjects {

    private MoreObjects() {}

    public static com.google.common.base.Objects.ToStringHelper toStringHelper(Object self) {
        return com.google.common.base.Objects.toStringHelper(self);
    }

    public static <T> T firstNonNull(T first, T second) {
        return first != null ? first : second;
    }
}
