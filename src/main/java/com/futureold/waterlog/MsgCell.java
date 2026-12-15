package com.futureold.waterlog;

import net.minecraftforge.fluids.Fluid;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/** Server to client: one cell was waterlogged (fluid name) or emptied (empty name). */
public class MsgCell implements IMessage {

    public int x;
    public int y;
    public int z;
    /** Client key after decoding, -1: not waterlogged. */
    public int key;

    public MsgCell() {}

    public MsgCell(int x, int y, int z, int key) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.key = key;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        Fluid fluid = FluidKeys.fluid(this.key);
        ByteBufUtils.writeUTF8String(buf, fluid == null ? "" : fluid.getName());
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        String name = ByteBufUtils.readUTF8String(buf);
        this.key = name.isEmpty() ? -1 : FluidKeys.keyOf(name);
    }
}
