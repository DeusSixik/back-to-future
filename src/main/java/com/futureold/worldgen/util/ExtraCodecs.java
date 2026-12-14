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

    /** 26.3's hexColor(8) or the colour as a number. */
    public static final Codec<Integer> STRING_ARGB_COLOR = hexOrInt(8);
    /** 26.3's hexColor(6) or the colour as a number. */
    public static final Codec<Integer> STRING_RGB_COLOR = hexOrInt(6);

    private static Codec<Integer> hexOrInt(final int digits) {
        return json -> {
            if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
                String s = json.getAsString();
                if (s.startsWith("#") && s.length() == digits + 1) {
                    try {
                        return DataResult.success((int) Long.parseLong(s.substring(1), 16));
                    } catch (NumberFormatException e) {
                        return DataResult.error(() -> "Not a colour: " + s);
                    }
                }
                return DataResult.error(() -> "Not a colour: " + s);
            }
            return Codec.INT.decodeJson(json);
        };
    }

    public static <E extends Enum<E>> Codec<E> legacyEnum(final java.util.function.Function<String, E> valueOf) {
        return Codec.STRING.comapFlatMap(key -> {
            try {
                return DataResult.success(valueOf.apply(key));
            } catch (IllegalArgumentException ignored) {
                return DataResult.error(() -> "No value with id: " + key);
            }
        }, Enum::toString);
    }

    public static <T> Codec<com.futureold.worldgen.core.HolderSet<T>> nonEmptyHolderSet(final Codec<com.futureold.worldgen.core.HolderSet<T>> listCodec) {
        return listCodec.validate(list -> list.size() == 0 ? DataResult.error(() -> "List must have contents") : DataResult.success(list));
    }

    public static <T> Codec<List<T>> nonEmptyList(final Codec<List<T>> listCodec) {
        return listCodec.validate(list -> list.isEmpty() ? DataResult.error(() -> "List must have contents") : DataResult.success(list));
    }

    public static Codec<Integer> intRange(final int minInclusive, final int maxInclusive) {
        return intRangeWithMessage(minInclusive, maxInclusive, n -> "Value must be within range [" + minInclusive + ";" + maxInclusive + "]: " + n);
    }

    /** 26.4's: an object of one field, its key choosing the value's codec (read only, as the shim). */
    public static <K, V> Codec<V> singleKeyDispatch(final Codec<K> keyCodec, final Function<V, K> keyGetter, final Function<K, Codec<V>> valueCodecGetter) {
        return input -> {
            if (input == null || !input.isJsonObject()) {
                return DataResult.error(() -> "Not a map: " + input);
            }
            java.util.Set<java.util.Map.Entry<String, com.google.gson.JsonElement>> entries = input.getAsJsonObject().entrySet();
            if (entries.size() != 1) {
                return DataResult.error(() -> "Expected one field, got " + entries.size() + " in " + input);
            }
            java.util.Map.Entry<String, com.google.gson.JsonElement> entry = entries.iterator().next();
            return keyCodec.decodeJson(new com.google.gson.JsonPrimitive(entry.getKey()))
                .flatMap(key -> valueCodecGetter.apply(key).decodeJson(entry.getValue()));
        };
    }

    public static Codec<Float> floatRange(final float minInclusive, final float maxInclusive) {
        return floatRangeMinInclusiveWithMessage(minInclusive, maxInclusive, n -> "Value must be within range [" + minInclusive + ";" + maxInclusive + "]: " + n);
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
