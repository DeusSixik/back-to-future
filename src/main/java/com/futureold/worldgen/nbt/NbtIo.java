package com.futureold.worldgen.nbt;

import java.io.BufferedInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

/** Shim of 26.3's {@code NbtIo}: reads a gzipped named compound (a structure template's .nbt file). */
public final class NbtIo {

    private NbtIo() {}

    public static CompoundTag readCompressed(final InputStream in) throws IOException {
        DataInputStream input = new DataInputStream(new BufferedInputStream(new GZIPInputStream(in)));
        byte type = input.readByte();
        if (type != Tag.TAG_COMPOUND) {
            throw new IOException("Root tag must be a named compound tag");
        }
        input.readUTF();
        return (CompoundTag) read(input, type, 0);
    }

    private static Tag read(final DataInput in, final byte type, final int depth) throws IOException {
        if (depth > 512) {
            throw new IOException("Tried to read NBT tag with too high complexity, depth > 512");
        }
        switch (type) {
            case Tag.TAG_BYTE:
                return ByteTag.valueOf(in.readByte());
            case Tag.TAG_SHORT:
                return ShortTag.valueOf(in.readShort());
            case Tag.TAG_INT:
                return IntTag.valueOf(in.readInt());
            case Tag.TAG_LONG:
                return LongTag.valueOf(in.readLong());
            case Tag.TAG_FLOAT:
                return FloatTag.valueOf(in.readFloat());
            case Tag.TAG_DOUBLE:
                return DoubleTag.valueOf(in.readDouble());
            case Tag.TAG_BYTE_ARRAY: {
                byte[] data = new byte[in.readInt()];
                in.readFully(data);
                return new ByteArrayTag(data);
            }
            case Tag.TAG_STRING:
                return StringTag.valueOf(in.readUTF());
            case Tag.TAG_LIST: {
                byte elementType = in.readByte();
                int count = in.readInt();
                ListTag list = new ListTag();
                for (int i = 0; i < count; i++) {
                    list.add(read(in, elementType, depth + 1));
                }
                return list;
            }
            case Tag.TAG_COMPOUND: {
                CompoundTag compound = new CompoundTag();
                byte t;
                while ((t = in.readByte()) != Tag.TAG_END) {
                    String name = in.readUTF();
                    compound.put(name, read(in, t, depth + 1));
                }
                return compound;
            }
            case Tag.TAG_INT_ARRAY: {
                int[] data = new int[in.readInt()];
                for (int i = 0; i < data.length; i++) {
                    data[i] = in.readInt();
                }
                return new IntArrayTag(data);
            }
            case Tag.TAG_LONG_ARRAY: {
                long[] data = new long[in.readInt()];
                for (int i = 0; i < data.length; i++) {
                    data[i] = in.readLong();
                }
                return new LongArrayTag(data);
            }
            default:
                throw new IOException("Invalid tag id: " + type);
        }
    }
}
