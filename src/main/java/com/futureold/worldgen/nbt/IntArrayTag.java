package com.futureold.worldgen.nbt;

import java.util.Arrays;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Shim of 26.3's {@code IntArrayTag}. */
public final class IntArrayTag implements Tag {

    private final int[] data;

    public IntArrayTag(final int[] data) {
        this.data = data;
    }

    public int[] getAsIntArray() {
        return this.data;
    }

    public int size() {
        return this.data.length;
    }

    @Override
    public byte getId() {
        return TAG_INT_ARRAY;
    }

    @Override
    public Tag copy() {
        return new IntArrayTag(this.data.clone());
    }

    @Override
    public JsonElement toJson() {
        JsonArray out = new JsonArray();
        for (int v : this.data) {
            out.add(new JsonPrimitive(v));
        }
        return out;
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof IntArrayTag t && Arrays.equals(t.data, this.data);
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
