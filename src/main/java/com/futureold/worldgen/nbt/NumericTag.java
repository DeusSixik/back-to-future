package com.futureold.worldgen.nbt;

import java.util.Optional;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Shim of 26.3's {@code NumericTag}: a number tag. */
public abstract class NumericTag implements Tag {

    public abstract Number box();

    public byte byteValue() {
        return box().byteValue();
    }

    public short shortValue() {
        return box().shortValue();
    }

    public int intValue() {
        return box().intValue();
    }

    public long longValue() {
        return box().longValue();
    }

    public float floatValue() {
        return box().floatValue();
    }

    public double doubleValue() {
        return box().doubleValue();
    }

    @Override
    public Optional<Number> asNumber() {
        return Optional.of(box());
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(box());
    }

    @Override
    public Tag copy() {
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        return o != null && o.getClass() == getClass() && ((NumericTag) o).box().equals(box());
    }

    @Override
    public int hashCode() {
        return box().hashCode();
    }

    @Override
    public String toString() {
        return String.valueOf(box());
    }
}
