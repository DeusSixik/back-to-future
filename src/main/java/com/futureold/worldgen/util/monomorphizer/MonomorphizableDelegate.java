package com.futureold.worldgen.util.monomorphizer;

import java.lang.invoke.MethodHandles.Lookup;

/**
 * Shim of 26.4's {@code MonomorphizableDelegate}: the delegate itself, as 26.4 with
 * {@code DEBUG_DISABLE_RUNTIME_MONOMORPHIZATION} (its generated hidden classes are only a speed-up, and need Java 15).
 */
public abstract class MonomorphizableDelegate<Interface, Target extends Interface> {
    protected final Target target;

    protected MonomorphizableDelegate(final Target target) {
        this.target = target;
    }

    @SuppressWarnings("unchecked")
    public Interface asInterface() {
        return (Interface) this;
    }

    public Interface makeMonomorphic(final Lookup lookup) {
        return this.asInterface();
    }

    @Override
    public final boolean equals(final Object obj) {
        return super.equals(obj);
    }

    @Override
    public final int hashCode() {
        return super.hashCode();
    }

    @Override
    public final String toString() {
        return "MonomorphizableDelegate[" + this.target + "]";
    }
}
