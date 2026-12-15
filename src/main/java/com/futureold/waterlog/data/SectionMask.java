package com.futureold.waterlog.data;

/**
 * The waterlogged cells of one 16x16x16 chunk section: one bit per cell (index {@code y << 8 | z << 4 | x}, the layout
 * of the vanilla block arrays) and, only when a cell holds a fluid other than the default one, a byte per cell with
 * the fluid key (0 is the default fluid, water).
 * <p>
 * Written on one thread (the server thread, or the client thread), read by others (the chunk meshing threads of
 * Angelica): the arrays are never shrunk or replaced while in use, a reader sees either the old or the new bit.
 */
public final class SectionMask {

    public static final int CELLS = 4096;
    public static final int WORDS = CELLS / 64;
    /** Largest fluid key a cell can hold. */
    public static final int MAX_KEY = 255;

    private final long[] bits;
    private volatile byte[] keys;
    private int count;

    public SectionMask() {
        this.bits = new long[WORDS];
    }

    /** From serialized data; {@code keys} may be null (all cells hold the default fluid). */
    public SectionMask(long[] bits, byte[] keys) {
        if (bits.length != WORDS || keys != null && keys.length != CELLS) {
            throw new IllegalArgumentException("Bad section data: " + bits.length + " words");
        }
        this.bits = bits.clone();
        this.keys = keys == null ? null : keys.clone();
        int n = 0;
        for (long word : this.bits) {
            n += Long.bitCount(word);
        }
        this.count = n;
    }

    public static int index(int x, int y, int z) {
        return (y & 15) << 8 | (z & 15) << 4 | x & 15;
    }

    public boolean contains(int index) {
        return (this.bits[index >>> 6] & 1L << index) != 0;
    }

    /** The fluid key of a waterlogged cell, -1 if the cell is not waterlogged. */
    public int get(int index) {
        if (!contains(index)) {
            return -1;
        }
        byte[] k = this.keys;
        return k == null ? 0 : k[index] & 0xFF;
    }

    /** Sets a cell (key 0..255) or clears it (key -1). Returns whether anything changed. */
    public boolean set(int index, int key) {
        if (key > MAX_KEY || key < -1) {
            throw new IllegalArgumentException("Fluid key out of range: " + key);
        }
        int old = get(index);
        if (old == key) {
            return false;
        }
        int word = index >>> 6;
        long bit = 1L << index;
        if (key < 0) {
            this.bits[word] &= ~bit;
            this.count--;
            if (this.keys != null) {
                this.keys[index] = 0;
            }
            return true;
        }
        if (key != 0 && this.keys == null) {
            this.keys = new byte[CELLS];
        }
        if (this.keys != null) {
            this.keys[index] = (byte) key;
        }
        if (old < 0) {
            this.count++;
        }
        this.bits[word] |= bit;
        return true;
    }

    public int count() {
        return this.count;
    }

    public boolean isEmpty() {
        return this.count == 0;
    }

    /** A copy of the bit words. */
    public long[] bits() {
        return this.bits.clone();
    }

    /** A copy of the per-cell fluid keys, or null if every set cell holds the default fluid. */
    public byte[] keys() {
        byte[] k = this.keys;
        if (k == null) {
            return null;
        }
        for (int i = 0; i < CELLS; i++) {
            if (k[i] != 0 && contains(i)) {
                return k.clone();
            }
        }
        return null;
    }
}
