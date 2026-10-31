package com.futureold;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.futureold.block.BlockShulkerBox;

import cpw.mods.fml.common.network.IGuiHandler;

/** The mod's containers with a GUI of their own: the shulker box (its screen is the client proxy's). */
public final class Guis implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == BlockShulkerBox.GUI && te instanceof BlockShulkerBox.Tile) {
            return new BlockShulkerBox.ContainerBox(player.inventory, (BlockShulkerBox.Tile) te);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == BlockShulkerBox.GUI && te instanceof BlockShulkerBox.Tile) {
            return FutureOld.proxy.shulkerGui(player, (BlockShulkerBox.Tile) te);
        }
        return null;
    }

}
