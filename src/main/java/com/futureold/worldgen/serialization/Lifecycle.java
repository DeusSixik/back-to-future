package com.futureold.worldgen.serialization;

/** Shim of DataFixerUpper's {@code Lifecycle}: the mod reads only stable data, so it says nothing. */
public final class Lifecycle {

    private static final Lifecycle STABLE = new Lifecycle();

    private Lifecycle() {}

    public static Lifecycle stable() {
        return STABLE;
    }

    public static Lifecycle experimental() {
        return STABLE;
    }

    public static Lifecycle deprecated(int since) {
        return STABLE;
    }

    public Lifecycle add(Lifecycle other) {
        return STABLE;
    }
}
