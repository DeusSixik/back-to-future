package com.futureold.worldgen.nbt;

/** Shim of 26.3's {@code ByteTag}. */
public final class ByteTag extends NumericTag {

    private final byte value;

    private ByteTag(final byte value) {
        this.value = value;
    }

    public static ByteTag valueOf(final byte value) {
        return new ByteTag(value);
    }

    public byte value() {
        return this.value;
    }

    @Override
    public Number box() {
        return this.value;
    }

    @Override
    public byte getId() {
        return TAG_BYTE;
    }
}
