package com.futureold.worldgen.nbt;

/** Shim of 26.3's {@code IntTag}. */
public final class IntTag extends NumericTag {

    private final int value;

    private IntTag(final int value) {
        this.value = value;
    }

    public static IntTag valueOf(final int value) {
        return new IntTag(value);
    }

    public int value() {
        return this.value;
    }

    @Override
    public Number box() {
        return this.value;
    }

    @Override
    public byte getId() {
        return TAG_INT;
    }
}
