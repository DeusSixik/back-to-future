package com.futureold.worldgen.nbt;

/** Shim of 26.3's {@code LongTag}. */
public final class LongTag extends NumericTag {

    private final long value;

    private LongTag(final long value) {
        this.value = value;
    }

    public static LongTag valueOf(final long value) {
        return new LongTag(value);
    }

    public long value() {
        return this.value;
    }

    @Override
    public Number box() {
        return this.value;
    }

    @Override
    public byte getId() {
        return TAG_LONG;
    }
}
