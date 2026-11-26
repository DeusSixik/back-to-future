package com.futureold.worldgen.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

import com.futureold.worldgen.fastutil.objects.ObjectArrayList;
import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.serialization.DataResult;

/** Shim of 26.3's {@code Util}: the members the ported classes call, copied as they are. */
public final class Util {

    private Util() {}

    public static <T> T make(final Supplier<T> factory) {
        return factory.get();
    }

    public static <T> T make(final T t, final Consumer<? super T> consumer) {
        consumer.accept(t);
        return t;
    }

    public static <T> T getRandom(final T[] array, final RandomSource random) {
        return array[random.nextInt(array.length)];
    }

    public static int getRandom(final int[] array, final RandomSource random) {
        return array[random.nextInt(array.length)];
    }

    public static <T> T getRandom(final List<T> list, final RandomSource random) {
        return list.get(random.nextInt(list.size()));
    }

    public static <T> List<T> shuffledCopy(final T[] array, final RandomSource random) {
        ObjectArrayList<T> copy = new ObjectArrayList<>(Arrays.asList(array));
        shuffle(copy, random);
        return copy;
    }

    public static <T> List<T> shuffledCopy(final ObjectArrayList<T> list, final RandomSource random) {
        ObjectArrayList<T> copy = new ObjectArrayList<>(list);
        shuffle(copy, random);
        return copy;
    }

    public static <T> void shuffle(final List<T> list, final RandomSource random) {
        int length = list.size();

        for (int i = length; i > 1; i--) {
            int swapTo = random.nextInt(i);
            list.set(i - 1, list.set(swapTo, list.get(i - 1)));
        }
    }

    public static DataResult<int[]> fixedSize(final IntStream stream, final int size) {
        int[] ints = stream.limit(size + 1).toArray();
        if (ints.length != size) {
            Supplier<String> message = () -> "Input is not a list of " + size + " ints";
            return ints.length >= size ? DataResult.error(message, Arrays.copyOf(ints, size)) : DataResult.error(message);
        } else {
            return DataResult.success(ints);
        }
    }

    public static DataResult<long[]> fixedSize(final LongStream stream, final int size) {
        long[] longs = stream.limit(size + 1).toArray();
        if (longs.length != size) {
            Supplier<String> message = () -> "Input is not a list of " + size + " longs";
            return longs.length >= size ? DataResult.error(message, Arrays.copyOf(longs, size)) : DataResult.error(message);
        } else {
            return DataResult.success(longs);
        }
    }

    public static <T> DataResult<List<T>> fixedSize(final List<T> list, final int size) {
        if (list.size() != size) {
            Supplier<String> message = () -> "Input is not a list of " + size + " elements";
            return list.size() >= size ? DataResult.error(message, list.subList(0, size)) : DataResult.error(message);
        } else {
            return DataResult.success(list);
        }
    }

    public static <T> ToIntFunction<T> createIndexLookup(final List<T> values) {
        int size = values.size();
        if (size < 8) {
            return values::indexOf;
        }

        Map<T, Integer> lookup = new HashMap<>(size);

        for (int i = 0; i < size; i++) {
            lookup.put(values.get(i), i);
        }

        return v -> lookup.getOrDefault(v, -1);
    }

    public static void logAndPauseIfInIde(final String message) {
        LogUtils.getLogger().error(message);
    }

    public static void logAndPauseIfInIde(final String message, final Throwable throwable) {
        LogUtils.getLogger().error(message, throwable);
    }

    public static <K, V> List<V> valuesOf(Map<K, V> map) {
        return new ArrayList<>(map.values());
    }
}
