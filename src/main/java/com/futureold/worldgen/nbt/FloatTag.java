package com.futureold.worldgen.nbt;

/** Shim of 26.3's {@code FloatTag}. */
public final class FloatTag extends NumericTag {

    private final float value;

    private FloatTag(final float value) {
        this.value = value;
    }

    public static FloatTag valueOf(final float value) {
        return new FloatTag(value);
    }

    public float value() {
        return this.value;
    }

    @Override
    public Number box() {
        return this.value;
    }

    @Override
    public byte getId() {
        return TAG_FLOAT;
    }
}
