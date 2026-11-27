// Shim of Commons Lang 3.12's TriFunction (1.7.10 has 3.3.2).
package com.futureold.worldgen.commons;

@FunctionalInterface
public interface TriFunction<T, U, V, R> {

    R apply(T t, U u, V v);
}
