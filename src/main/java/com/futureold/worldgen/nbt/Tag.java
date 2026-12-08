package com.futureold.worldgen.nbt;

import java.util.Optional;

import com.google.gson.JsonElement;

/**
 * Shim of 26.3's {@code Tag}: the named binary tags of a structure template (26.3's .nbt files, read by
 * {@link NbtIo}) and of what generation writes into a block entity or a mob. Its members are 26.3's; {@link #toJson} is
 * the shim's, for the codecs that only read JSON.
 */
public interface Tag {

    byte TAG_END = 0;
    byte TAG_BYTE = 1;
    byte TAG_SHORT = 2;
    byte TAG_INT = 3;
    byte TAG_LONG = 4;
    byte TAG_FLOAT = 5;
    byte TAG_DOUBLE = 6;
    byte TAG_BYTE_ARRAY = 7;
    byte TAG_STRING = 8;
    byte TAG_LIST = 9;
    byte TAG_COMPOUND = 10;
    byte TAG_INT_ARRAY = 11;
    byte TAG_LONG_ARRAY = 12;

    byte getId();

    Tag copy();

    /** The tag as the JSON a codec of the shim reads (numbers, strings, lists, objects). */
    JsonElement toJson();

    default Optional<Number> asNumber() {
        return Optional.empty();
    }

    default Optional<Byte> asByte() {
        return asNumber().map(Number::byteValue);
    }

    default Optional<Short> asShort() {
        return asNumber().map(Number::shortValue);
    }

    default Optional<Integer> asInt() {
        return asNumber().map(Number::intValue);
    }

    default Optional<Long> asLong() {
        return asNumber().map(Number::longValue);
    }

    default Optional<Float> asFloat() {
        return asNumber().map(Number::floatValue);
    }

    default Optional<Double> asDouble() {
        return asNumber().map(Number::doubleValue);
    }

    default Optional<Boolean> asBoolean() {
        return asByte().map(b -> b != 0);
    }

    default Optional<String> asString() {
        return Optional.empty();
    }

    default Optional<CompoundTag> asCompound() {
        return Optional.empty();
    }

    default Optional<ListTag> asList() {
        return Optional.empty();
    }
}
