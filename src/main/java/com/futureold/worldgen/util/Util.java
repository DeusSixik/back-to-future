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

    public static <T extends Throwable> T pauseInIde(final T t) {
        return t;
    }

    public static void logAndPauseIfInIde(final String message) {
        LogUtils.getLogger().error(message);
    }

    public static void logAndPauseIfInIde(final String message, final Throwable throwable) {
        LogUtils.getLogger().error(message, throwable);
    }

    public static <K, V> java.util.stream.Collector<Map.Entry<? extends K, ? extends V>, ?, Map<K, V>> toMap() {
        return java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue);
    }

    public static <K extends Enum<K>, V> Map<K, V> makeEnumMap(final Class<K> keyType, final java.util.function.Function<K, V> function) {
        java.util.EnumMap<K, V> map = new java.util.EnumMap<>(keyType);
        for (K key : keyType.getEnumConstants()) {
            map.put(key, function.apply(key));
        }
        return map;
    }

    public static <K, V1, V2> Map<K, V2> mapValues(final Map<K, V1> map, final java.util.function.Function<? super V1, V2> valueMapper) {
        return map.entrySet().stream().collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, e -> valueMapper.apply(e.getValue())));
    }

    public static <T> List<T> toShuffledList(final java.util.stream.Stream<T> stream, final RandomSource random) {
        ObjectArrayList<T> result = new ObjectArrayList<>(stream.collect(java.util.stream.Collectors.toList()));
        shuffle(result, random);
        return result;
    }

    public static com.futureold.worldgen.fastutil.ints.IntArrayList toShuffledList(final IntStream stream, final RandomSource random) {
        com.futureold.worldgen.fastutil.ints.IntArrayList result = com.futureold.worldgen.fastutil.ints.IntArrayList.wrap(stream.toArray());
        int size = result.size();
        for (int i = size; i > 1; i--) {
            int swapTo = random.nextInt(i);
            result.set(i - 1, result.set(swapTo, result.getInt(i - 1)));
        }
        return result;
    }

    public static Consumer<String> prefix(final String prefix, final Consumer<String> consumer) {
        return s -> consumer.accept(prefix + s);
    }

    public static <T> ToIntFunction<T> createIndexIdentityLookup(final List<T> values) {
        int size = values.size();
        if (size < 8) {
            return values::indexOf;
        }
        java.util.IdentityHashMap<T, Integer> lookup = new java.util.IdentityHashMap<>(size);
        for (int i = 0; i < size; i++) {
            lookup.put(values.get(i), i);
        }
        return t -> {
            Integer i = lookup.get(t);
            return i == null ? -1 : i;
        };
    }

    public static <K, V> List<V> valuesOf(Map<K, V> map) {
        return new ArrayList<>(map.values());
    }
}
