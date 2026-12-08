package com.futureold.worldgen.nbt;

import java.util.Arrays;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Shim of 26.3's {@code ByteArrayTag}. */
public final class ByteArrayTag implements Tag {

    private final byte[] data;

    public ByteArrayTag(final byte[] data) {
        this.data = data;
    }

    public byte[] getAsByteArray() {
        return this.data;
    }

    public int size() {
        return this.data.length;
    }

    @Override
    public byte getId() {
        return TAG_BYTE_ARRAY;
    }

    @Override
    public Tag copy() {
        return new ByteArrayTag(this.data.clone());
    }

    @Override
    public JsonElement toJson() {
        JsonArray out = new JsonArray();
        for (byte v : this.data) {
            out.add(new JsonPrimitive(v));
        }
        return out;
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof ByteArrayTag t && Arrays.equals(t.data, this.data);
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
