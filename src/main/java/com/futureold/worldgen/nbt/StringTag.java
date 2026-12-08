package com.futureold.worldgen.nbt;

import java.util.Optional;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Shim of 26.3's {@code StringTag}. */
public record StringTag(String value) implements Tag {

    public static StringTag valueOf(final String value) {
        return new StringTag(value);
    }

    @Override
    public byte getId() {
        return TAG_STRING;
    }

    @Override
    public Tag copy() {
        return this;
    }

    @Override
    public Optional<String> asString() {
        return Optional.of(this.value);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value);
    }

    @Override
    public String toString() {
        return '"' + this.value + '"';
    }
}
