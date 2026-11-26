package com.futureold.worldgen.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.util.RandomSource;

/** Shim of 26.3's {@code HolderSet}: entries given directly, or a registry's tag (resolved on first use). */
public abstract class HolderSet<T> implements Iterable<Holder<T>> {

    public abstract List<Holder<T>> contents();

    public abstract Either<TagKey<T>, List<Holder<T>>> unwrap();

    public Optional<TagKey<T>> unwrapKey() {
        return Optional.empty();
    }

    public Stream<Holder<T>> stream() {
        return contents().stream();
    }

    public int size() {
        return contents().size();
    }

    public Holder<T> get(int index) {
        return contents().get(index);
    }

    public Optional<Holder<T>> getRandomElement(RandomSource random) {
        List<Holder<T>> c = contents();
        return c.isEmpty() ? Optional.empty() : Optional.of(c.get(random.nextInt(c.size())));
    }

    /** The entries by identity and by key, made on first use (contents do not change). */
    private volatile java.util.Set<Object> lookup;

    public boolean contains(Holder<T> holder) {
        java.util.Set<Object> l = lookup;
        if (l == null) {
            l = new java.util.HashSet<>();
            java.util.Set<Object> identity = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (Holder<T> h : contents()) {
                identity.add(h);
                h.unwrapKey().ifPresent(l::add);
            }
            l.add(identity);
            lookup = l;
        }
        for (Object o : l) {
            if (o instanceof java.util.Set && ((java.util.Set<?>) o).contains(holder)) {
                return true;
            }
        }
        return holder.unwrapKey().map(l::contains).orElse(false);
    }

    @Override
    public Iterator<Holder<T>> iterator() {
        return contents().iterator();
    }

    @SafeVarargs
    public static <T> Direct<T> direct(Holder<T>... values) {
        return new Direct<>(Arrays.asList(values));
    }

    public static <T> Direct<T> direct(List<? extends Holder<T>> values) {
        return new Direct<>(new ArrayList<>(values));
    }

    @SafeVarargs
    public static <E, T> Direct<T> direct(Function<E, Holder<T>> holderGetter, E... values) {
        return direct(Stream.of(values).map(holderGetter).collect(Collectors.toList()));
    }

    public static <E, T> Direct<T> direct(Function<E, Holder<T>> holderGetter, Collection<E> values) {
        return direct(values.stream().map(holderGetter).collect(Collectors.toList()));
    }

    public static <T> HolderSet<T> empty() {
        return new Direct<>(Collections.emptyList());
    }

    public static final class Direct<T> extends HolderSet<T> {

        private final List<Holder<T>> contents;

        Direct(List<Holder<T>> contents) {
            this.contents = Collections.unmodifiableList(contents);
        }

        @Override
        public List<Holder<T>> contents() {
            return contents;
        }

        @Override
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.right(contents);
        }
    }

    public static final class Named<T> extends HolderSet<T> {

        private final TagKey<T> key;
        private final Supplier<List<Holder<T>>> contents;

        public Named(TagKey<T> key, Supplier<List<Holder<T>>> contents) {
            this.key = key;
            this.contents = memoize(contents);
        }

        public TagKey<T> key() {
            return key;
        }

        @Override
        public List<Holder<T>> contents() {
            return contents.get();
        }

        @Override
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.left(key);
        }

        private static <V> Supplier<V> memoize(Supplier<V> source) {
            Object[] memo = new Object[1];
            return () -> {
                synchronized (memo) {
                    if (memo[0] == null) {
                        memo[0] = source.get();
                    }
                    return (V) memo[0];
                }
            };
        }

        @Override
        public Optional<TagKey<T>> unwrapKey() {
            return Optional.of(key);
        }
    }
}
