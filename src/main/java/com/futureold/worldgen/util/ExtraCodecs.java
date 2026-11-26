package com.futureold.worldgen.util;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.datafixers.util.Pair;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.ImmutableList;

/** Shim of 26.3's {@code ExtraCodecs}: the members the ported classes use, copied as they are. */
public final class ExtraCodecs {

    public static final Codec<Integer> NON_NEGATIVE_INT = intRangeWithMessage(0, Integer.MAX_VALUE, n -> "Value must be non-negative: " + n);
    public static final Codec<Integer> POSITIVE_INT = intRangeWithMessage(1, Integer.MAX_VALUE, n -> "Value must be positive: " + n);
    public static final Codec<Float> NON_NEGATIVE_FLOAT = floatRangeMinInclusiveWithMessage(0.0F, Float.MAX_VALUE, n -> "Value must be non-negative: " + n);
    public static final Codec<Float> POSITIVE_FLOAT = floatRangeMinExclusiveWithMessage(0.0F, Float.MAX_VALUE, n -> "Value must be positive: " + n);

    private ExtraCodecs() {}

    public static <P, I> Codec<I> intervalCodec(
        final Codec<P> pointCodec,
        final String lowerBoundName,
        final String upperBoundName,
        final BiFunction<P, P, DataResult<I>> makeInterval,
        final Function<I, P> getMin,
        final Function<I, P> getMax
    ) {
        Codec<I> arrayCodec = Codec.list(pointCodec).comapFlatMap(list -> Util.fixedSize(list, 2).flatMap(l -> {
            P min = (P) l.get(0);
            P max = (P) l.get(1);
            return makeInterval.apply(min, max);
        }), p -> ImmutableList.of(getMin.apply((I) p), getMax.apply((I) p)));
        Codec<I> objectCodec = RecordCodecBuilder.<Pair<P, P>>create(
                i -> i.group(pointCodec.fieldOf(lowerBoundName).forGetter(Pair::getFirst), pointCodec.fieldOf(upperBoundName).forGetter(Pair::getSecond))
                    .apply(i, Pair::of)
            )
            .comapFlatMap(p -> makeInterval.apply((P) p.getFirst(), (P) p.getSecond()), i -> Pair.of(getMin.apply((I) i), getMax.apply((I) i)));
        Codec<I> arrayOrObjectCodec = Codec.withAlternative(arrayCodec, objectCodec);
        return Codec.either(pointCodec, arrayOrObjectCodec)
            .comapFlatMap(either -> (DataResult<I>) either.map(min -> makeInterval.apply((P) min, (P) min), DataResult::success), p -> {
                P min = getMin.apply((I) p);
                P max = getMax.apply((I) p);
                return Objects.equals(min, max) ? Either.left(min) : Either.right(p);
            });
    }

    public static <E> Codec<E> idResolverCodec(final ToIntFunction<E> toInt, final IntFunction<@Nullable E> fromInt, final int unknownId) {
        return Codec.INT
            .flatXmap(
                id -> Optional.ofNullable(fromInt.apply(id))
                    .<DataResult<E>>map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown element id: " + id)),
                e -> {
                    int id = toInt.applyAsInt((E) e);
                    return id == unknownId ? DataResult.error(() -> "Element with unknown id: " + e) : DataResult.success(id);
                }
            );
    }

    /** 26.3 reads a compressed form for compressed (network) maps; data files are never compressed. */
    public static <E> Codec<E> orCompressed(final Codec<E> normal, final Codec<E> compressed) {
        return normal;
    }

    public static <E> MapCodec<E> orCompressed(final MapCodec<E> normal, final MapCodec<E> compressed) {
        return normal;
    }

    public static <T> Codec<List<T>> nonEmptyList(final Codec<List<T>> listCodec) {
        return listCodec.validate(list -> list.isEmpty() ? DataResult.error(() -> "List must have contents") : DataResult.success(list));
    }

    private static Codec<Integer> intRangeWithMessage(final int minInclusive, final int maxInclusive, final Function<Integer, String> error) {
        return Codec.INT
            .validate(
                value -> value.compareTo(minInclusive) >= 0 && value.compareTo(maxInclusive) <= 0
                    ? DataResult.success(value)
                    : DataResult.error(() -> error.apply(value))
            );
    }

    private static Codec<Float> floatRangeMinInclusiveWithMessage(final float minInclusive, final float maxInclusive, final Function<Float, String> error) {
        return Codec.FLOAT
            .validate(
                value -> value.compareTo(minInclusive) >= 0 && value.compareTo(maxInclusive) <= 0
                    ? DataResult.success(value)
                    : DataResult.error(() -> error.apply(value))
            );
    }

    private static Codec<Float> floatRangeMinExclusiveWithMessage(final float minExclusive, final float maxInclusive, final Function<Float, String> error) {
        return Codec.FLOAT
            .validate(
                value -> value.compareTo(minExclusive) > 0 && value.compareTo(maxInclusive) <= 0
                    ? DataResult.success(value)
                    : DataResult.error(() -> error.apply(value))
            );
    }
}
