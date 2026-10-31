package com.futureold.block;

import java.util.Random;

import net.minecraft.block.BlockCauldron;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.futureold.FutureOld;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The cauldron of lava, as 26.3's LavaCauldronBlock: full of lava (light 15 from its spec, 3 to a comparator), it burns
 * what is in
 * the lava; an empty bucket takes the lava, a lava bucket fills an empty cauldron (vanilla's, handled here). Drawn as
 * vanilla's cauldron with lava in it by the client.
 */
public class BlockLavaCauldron extends BlockCauldron {

    /** Render type of the client's renderer (set by the client). */
    public static int renderType = -1;

    public BlockLavaCauldron() {
        setBlockTextureName("cauldron");
    }

    @Override
    public int getRenderType() {
        return renderType;
    }

    /** The lava's level, 1 to 3 (meta 1, 2; 0 is full, as cauldrons of lava were before they had levels). */
    public static int level(int meta) {
        return meta == 1 || meta == 2 ? meta : 3;
    }

    /** The meta of a level. */
    public static int metaOf(int level) {
        return level >= 3 ? 0 : level;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getCurrentEquippedItem();
        // A bucket takes the lava of a full cauldron only
        if (held == null || held.getItem() != Items.bucket || level(world.getBlockMetadata(x, y, z)) < 3) {
            return true;
        }
        if (!world.isRemote) {
            world.setBlock(x, y, z, Blocks.cauldron, 0, 3);
            world
                .playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FutureOld.MOD_ID + ":item.bucket.fill_lava", 1.0F, 1.0F);
            if (!player.capabilities.isCreativeMode) {
                if (--held.stackSize <= 0) {
                    player.inventory
                        .setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.lava_bucket));
                } else if (!player.inventory.addItemStackToInventory(new ItemStack(Items.lava_bucket))) {
                    player.dropPlayerItemWithRandomChoice(new ItemStack(Items.lava_bucket), false);
                }
            }
        }
        return true;
    }

    /** In the lava (15 pixels deep): set on fire and hurt, as 26.3's lavaHurt. */
    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity e) {
        double top = y + (6.0D + 3.0D * level(world.getBlockMetadata(x, y, z))) / 16;
        if (!world.isRemote && e.boundingBox.minY < top && !e.isImmuneToFire()) {
            e.setFire(15);
            e.attackEntityFrom(DamageSource.lava, 4.0F);
        }
    }

    @Override
    public void fillWithRain(World world, int x, int y, int z) {}

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return level(world.getBlockMetadata(x, y, z));
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Items.cauldron;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Items.cauldron;
    }

    /** The client's click on a cauldron that took the lava: the use of the bucket in the air that follows is not. */
    private static boolean poured;

    /** A lava bucket on an empty cauldron. */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        World world = event.world;
        // 1.7.10 uses the item in the air after a cancelled click on a block: the bucket would pour beside the cauldron
        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_AIR && world.isRemote && poured) {
            poured = false;
            event.setCanceled(true);
            return;
        }
        // 26.3: an empty bucket takes the water of a full cauldron (1.7.10's cannot)
        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK && held != null
            && held.getItem() == Items.bucket
            && world.getBlock(event.x, event.y, event.z) == Blocks.cauldron
            && world.getBlockMetadata(event.x, event.y, event.z) == 3) {
            event.setCanceled(true);
            if (world.isRemote) {
                poured = true;
                FutureOld.proxy.sendClick(event);
                return;
            }
            world.setBlockMetadataWithNotify(event.x, event.y, event.z, 0, 2);
            world.func_147453_f(event.x, event.y, event.z, Blocks.cauldron);
            world.playSoundEffect(
                event.x + 0.5D,
                event.y + 0.5D,
                event.z + 0.5D,
                FutureOld.MOD_ID + ":item.bucket.fill",
                1.0F,
                1.0F);
            if (!event.entityPlayer.capabilities.isCreativeMode) {
                ItemStack water = new ItemStack(Items.water_bucket);
                if (--held.stackSize <= 0) {
                    event.entityPlayer.inventory
                        .setInventorySlotContents(event.entityPlayer.inventory.currentItem, water);
                } else if (!event.entityPlayer.inventory.addItemStackToInventory(water)) {
                    event.entityPlayer.dropPlayerItemWithRandomChoice(water, false);
                }
            }
            return;
        }
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || held == null
            || held.getItem() != Items.lava_bucket
            || world.getBlock(event.x, event.y, event.z) != Blocks.cauldron
            || world.getBlockMetadata(event.x, event.y, event.z) != 0) {
            return;
        }
        event.setCanceled(true);
        if (world.isRemote) {
            poured = true;
            FutureOld.proxy.sendClick(event);
        } else {
            world.setBlock(event.x, event.y, event.z, this, 0, 3);
            world.playSoundEffect(
                event.x + 0.5D,
                event.y + 0.5D,
                event.z + 0.5D,
                FutureOld.MOD_ID + ":item.bucket.empty_lava",
                1.0F,
                1.0F);
            if (!event.entityPlayer.capabilities.isCreativeMode) {
                event.entityPlayer.inventory
                    .setInventorySlotContents(event.entityPlayer.inventory.currentItem, new ItemStack(Items.bucket));
            }
        }
    }

}
