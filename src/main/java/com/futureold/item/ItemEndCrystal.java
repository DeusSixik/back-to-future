package com.futureold.item;

import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.futureold.block.Vibrations;
import com.futureold.entity.DragonFight;
import com.futureold.entity.EndCrystal;

/**
 * 26.3's EndCrystalItem: put on obsidian or bedrock with room over it (no block, no entity within the two blocks
 * over), a crystal without its base; in the End it may start the dragon's respawn (entity/DragonFight). It glints.
 */
public class ItemEndCrystal extends Item {

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.getBlock(x, y, z) != Blocks.obsidian && world.getBlock(x, y, z) != Blocks.bedrock) {
            return false;
        }
        if (!world.isAirBlock(x, y + 1, z)) {
            return false;
        }
        if (!world.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 3, z + 1))
            .isEmpty()) {
            return false;
        }
        if (!world.isRemote) {
            EntityEnderCrystal crystal = EndCrystal.at(world, x, y, z, 0.0F);
            EndCrystal.of(crystal)
                .futureold$setShowBottom(false);
            world.spawnEntityInWorld(crystal);
            Vibrations.emit(world, x + 0.5D, y + 1.5D, z + 0.5D, 14, player);
            DragonFight.tryRespawn(world);
        }
        stack.stackSize--;
        return true;
    }

    /** ENCHANTMENT_GLINT_OVERRIDE. */
    @Override
    public boolean hasEffect(ItemStack stack, int pass) {
        return true;
    }
}
