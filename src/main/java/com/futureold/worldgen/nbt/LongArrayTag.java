package com.futureold.worldgen.nbt;

import java.util.Arrays;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Shim of 26.3's {@code LongArrayTag}. */
public final class LongArrayTag implements Tag {

    private final long[] data;

    public LongArrayTag(final long[] data) {
        this.data = data;
    }

    public long[] getAsLongArray() {
        return this.data;
    }

    public int size() {
        return this.data.length;
    }

    @Override
    public byte getId() {
        return TAG_LONG_ARRAY;
    }

    @Override
    public Tag copy() {
        return new LongArrayTag(this.data.clone());
    }

    @Override
    public JsonElement toJson() {
        JsonArray out = new JsonArray();
        for (long v : this.data) {
            out.add(new JsonPrimitive(v));
        }
        return out;
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof LongArrayTag t && Arrays.equals(t.data, this.data);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.data);
    }

    @Override
    public String toString() {
        return Arrays.toString(this.data);
    }
}
