package com.futureold.worldgen.nbt;

/** Shim of 26.3's {@code ShortTag}. */
public final class ShortTag extends NumericTag {

    private final short value;

    private ShortTag(final short value) {
        this.value = value;
    }

    public static ShortTag valueOf(final short value) {
        return new ShortTag(value);
    }

    public short value() {
        return this.value;
    }

    @Override
    public Number box() {
        return this.value;
    }

    @Override
    public byte getId() {
        return TAG_SHORT;
    }
}
