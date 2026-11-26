package com.futureold.worldgen.datafixers.util;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/** Shim of DataFixerUpper's {@code Either}. */
public abstract class Either<L, R> {

    private Either() {}

    public static <L, R> Either<L, R> left(L value) {
        return new Left<>(value);
    }

    public static <L, R> Either<L, R> right(R value) {
        return new Right<>(value);
    }

    public static <U> U unwrap(Either<? extends U, ? extends U> either) {
        return either.map(Function.identity(), Function.identity());
    }

    public abstract <C> C map(Function<? super L, ? extends C> l, Function<? super R, ? extends C> r);

    public abstract Optional<L> left();

    public abstract Optional<R> right();

    public <C, D> Either<C, D> mapBoth(Function<? super L, ? extends C> l, Function<? super R, ? extends D> r) {
        return map(a -> Either.left(l.apply(a)), b -> Either.right(r.apply(b)));
    }

    public <C> Either<C, R> mapLeft(Function<? super L, ? extends C> l) {
        return map(a -> Either.left(l.apply(a)), Either::right);
    }

    public <C> Either<L, C> mapRight(Function<? super R, ? extends C> r) {
        return map(Either::left, b -> Either.right(r.apply(b)));
    }

    public Either<L, R> ifLeft(Consumer<? super L> consumer) {
        left().ifPresent(consumer);
        return this;
    }

    public Either<L, R> ifRight(Consumer<? super R> consumer) {
        right().ifPresent(consumer);
        return this;
    }

    public Either<R, L> swap() {
        return map(Either::right, Either::left);
    }

    public L orThrow() {
        return left().orElseThrow(() -> new IllegalStateException("Right: " + right().get()));
    }

    private static final class Left<L, R> extends Either<L, R> {

        private final L value;

        Left(L value) {
            this.value = value;
        }

        @Override
        public <C> C map(Function<? super L, ? extends C> l, Function<? super R, ? extends C> r) {
            return l.apply(value);
        }

        @Override
        public Optional<L> left() {
            return Optional.of(value);
        }

        @Override
        public Optional<R> right() {
            return Optional.empty();
        }
    }

    private static final class Right<L, R> extends Either<L, R> {

        private final R value;

        Right(R value) {
            this.value = value;
        }

        @Override
        public <C> C map(Function<? super L, ? extends C> l, Function<? super R, ? extends C> r) {
            return r.apply(value);
        }

        @Override
        public Optional<L> left() {
            return Optional.empty();
        }

        @Override
        public Optional<R> right() {
            return Optional.of(value);
        }
    }
}
