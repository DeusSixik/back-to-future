package com.futureold;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.futureold.block.BlockGrindstone;
import com.futureold.block.BlockLoom;
import com.futureold.block.BlockModFurnace;
import com.futureold.block.BlockShulkerBox;
import com.futureold.block.BlockStonecutter;

import cpw.mods.fml.common.network.IGuiHandler;

/**
 * The mod's containers with a GUI of their own: the shulker box, the smoker and blast furnace (vanilla's furnace
 * screen), the stonecutter, the grindstone, the loom and the smithing table (their screens are the client proxy's).
 */
public final class Guis implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == BlockShulkerBox.GUI && te instanceof BlockShulkerBox.Tile) {
            return new BlockShulkerBox.ContainerBox(player.inventory, (BlockShulkerBox.Tile) te);
        }
        if (id == BlockModFurnace.GUI && te instanceof BlockModFurnace.Tile) {
            return new ContainerFurnace(player.inventory, (BlockModFurnace.Tile) te);
        }
        if (id == BlockStonecutter.GUI) {
            return new BlockStonecutter.ContainerCutter(player.inventory, world, x, y, z);
        }
        if (id == BlockGrindstone.GUI) {
            return new BlockGrindstone.ContainerGrind(player.inventory, world, x, y, z);
        }
        if (id == BlockLoom.GUI) {
            return new BlockLoom.ContainerLoom(player.inventory, world, x, y, z);
        }
        if (id == com.futureold.block.SmithingTable.GUI) {
            return new com.futureold.block.SmithingTable.ContainerSmithing(player.inventory, world, x, y, z);
        }
        if (id == com.futureold.block.BlockCrafter.GUI && te instanceof com.futureold.block.BlockCrafter.Tile) {
            return new com.futureold.block.BlockCrafter.ContainerCrafter(
                player.inventory,
                (com.futureold.block.BlockCrafter.Tile) te);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == BlockShulkerBox.GUI && te instanceof BlockShulkerBox.Tile) {
            return FutureOld.proxy.shulkerGui(player, (BlockShulkerBox.Tile) te);
        }
        return FutureOld.proxy.stationGui(id, player, world, x, y, z);
    }

}
