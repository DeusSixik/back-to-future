package com.futureold.worldgen.guava;

import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

/** Guava 21's collectors (ImmutableList.toImmutableList and the like), for 1.7.10's Guava 17. */
public final class ImmutableCollectors {

    private ImmutableCollectors() {}

    public static <E> Collector<E, ?, ImmutableList<E>> toImmutableList() {
        return Collectors.collectingAndThen(Collectors.toList(), ImmutableList::copyOf);
    }

    public static <E> Collector<E, ?, ImmutableSet<E>> toImmutableSet() {
        return Collectors.collectingAndThen(Collectors.toList(), ImmutableSet::copyOf);
    }

    public static <T, K, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableMap(Function<? super T, ? extends K> key,
        Function<? super T, ? extends V> value) {
        return Collectors.collectingAndThen(Collectors.toMap(key, value, (a, b) -> {
            throw new IllegalArgumentException("Duplicate key");
        }, java.util.LinkedHashMap::new), ImmutableMap::copyOf);
    }
}
