package com.futureold.worldgen.guava;

import java.util.function.Supplier;

/** Shim of Guava's {@code Suppliers} with java.util.function (1.7.10's Guava 17 has its own Supplier). */
public final class Suppliers {

    private Suppliers() {}

    public static <T> Supplier<T> memoize(Supplier<T> delegate) {
        Object[] memo = new Object[1];
        boolean[] done = new boolean[1];
        return () -> {
            synchronized (memo) {
                if (!done[0]) {
                    memo[0] = delegate.get();
                    done[0] = true;
                }
                @SuppressWarnings("unchecked")
                T t = (T) memo[0];
                return t;
            }
        };
    }

    public static <T> Supplier<T> ofInstance(T value) {
        return () -> value;
    }
}
