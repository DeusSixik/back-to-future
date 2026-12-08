package com.futureold.worldgen.nbt;

/** Shim of 26.3's {@code DoubleTag}. */
public final class DoubleTag extends NumericTag {

    private final double value;

    private DoubleTag(final double value) {
        this.value = value;
    }

    public static DoubleTag valueOf(final double value) {
        return new DoubleTag(value);
    }

    public double value() {
        return this.value;
    }

    @Override
    public Number box() {
        return this.value;
    }

    @Override
    public byte getId() {
        return TAG_DOUBLE;
    }
}
