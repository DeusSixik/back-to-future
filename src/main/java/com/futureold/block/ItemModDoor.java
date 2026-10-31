package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.futureold.FutureOld;

/** The item of a door: places its two halves, like vanilla's ItemDoor (which only knows the oak and iron doors). */
public class ItemModDoor extends Item {

    private final Block door;

    ItemModDoor(Block door, String sprite) {
        this.door = door;
        setTextureName(FutureOld.MOD_ID + ":" + sprite);
        setMaxStackSize(64);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return this.door.getUnlocalizedName();
    }

    @Override
    public String getUnlocalizedName() {
        return this.door.getUnlocalizedName();
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side != 1) {
            return false;
        }
        y++;
        if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack)
            || !this.door.canPlaceBlockAt(world, x, y, z)) {
            return false;
        }
        int facing = MathHelper.floor_double((player.rotationYaw + 180.0F) * 4.0F / 360.0F - 0.5D) & 3;
        ItemDoor.placeDoorBlock(world, x, y, z, facing, this.door);
        stack.stackSize--;
        return true;
    }

}
