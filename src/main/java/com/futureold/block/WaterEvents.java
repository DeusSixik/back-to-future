package com.futureold.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.UseHoeEvent;

import com.futureold.FutureOld;
import com.futureold.compat.Height;
import com.futureold.content.Refs;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Water mechanics of 26.3 that need hooks: bubble columns (over soul sand they lift, over magma they pull down; air
 * does not run out in them), concrete powder falling into water, a water bottle turning dirt into mud, and buckets
 * not taking the water out of kelp and seagrass.
 */
public final class WaterEvents {

    // ------------------------------------------------------------------ bubble columns

    /**
     * The column through the water source at (x, y, z): 1 up (soul sand under the sources), -1 down (magma), 0 none.
     */
    public static int column(World world, int x, int y, int z) {
        for (int yy = y, bottom = Height.minY(world); yy >= bottom && yy > y - 256; yy--) {
            if (Water.isSource(world, x, yy, z)) {
                continue;
            }
            Block b = world.getBlock(x, yy, z);
            if (b == Blocks.soul_sand) {
                return 1;
            }
            if (b instanceof BlockCube && ((BlockCube) b).isMagma(world.getBlockMetadata(x, yy, z))) {
                return -1;
            }
            return 0;
        }
        return 0;
    }

    /**
     * 26.3's onInsideBubbleColumn and onAboveBubbleColumn: pushed up or down, harder in the top block under air;
     * falls are forgiven.
     */
    public static void push(Entity e) {
        World world = e.worldObj;
        int x = MathHelper.floor_double(e.posX);
        int z = MathHelper.floor_double(e.posZ);
        int y0 = MathHelper.floor_double(e.boundingBox.minY);
        int y1 = MathHelper.floor_double(e.boundingBox.maxY);
        for (int y = y0; y <= y1; y++) {
            if (!Water.isSource(world, x, y, z)) {
                continue;
            }
            int c = column(world, x, y, z);
            if (c == 0) {
                continue;
            }
            boolean top = world.isAirBlock(x, y + 1, z);
            if (c < 0) {
                e.motionY = Math.max(top ? -0.9D : -0.3D, e.motionY - 0.03D);
            } else {
                e.motionY = top ? Math.min(1.8D, e.motionY + 0.1D) : Math.min(0.7D, e.motionY + 0.06D);
            }
            e.fallDistance = 0.0F;
            return;
        }
    }

    /** Whether the eyes of a living thing are in a bubble column: its air does not run out there. */
    private static boolean breathes(EntityLivingBase e) {
        int x = MathHelper.floor_double(e.posX);
        int y = MathHelper.floor_double(e.posY + e.getEyeHeight());
        int z = MathHelper.floor_double(e.posZ);
        return Water.isSource(e.worldObj, x, y, z) && column(e.worldObj, x, y, z) != 0;
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.world.isRemote) {
            return;
        }
        World world = event.world;
        List<Entity> falling = new ArrayList<>();
        for (Object o : new ArrayList<Object>(world.loadedEntityList)) {
            Entity e = (Entity) o;
            if (e instanceof EntityFallingBlock
                && ((EntityFallingBlock) e).func_145805_f() instanceof BlockFallingCube) {
                falling.add(e);
            }
            if (!e.isInWater()) {
                continue;
            }
            // Players move on their client
            if (!(e instanceof EntityPlayer)) {
                push(e);
            }
            // The tick takes 1 air away next: in a column it grows by 4 a tick, as 26.3
            if (e instanceof EntityLivingBase && breathes((EntityLivingBase) e)) {
                e.setAir(Math.min(300, e.getAir() + 5));
            }
        }
        for (Entity e : falling) {
            setConcrete((EntityFallingBlock) e);
        }
    }

    /** 26.3: falling concrete powder that reaches water lands there as concrete. */
    private static void setConcrete(EntityFallingBlock e) {
        World world = e.worldObj;
        int x = MathHelper.floor_double(e.posX);
        int y = MathHelper.floor_double(e.posY);
        int z = MathHelper.floor_double(e.posZ);
        if (!Water.has(world, x, y, z)) {
            return;
        }
        BlockFallingCube powder = (BlockFallingCube) e.func_145805_f();
        String concrete = powder.variants()
            .get(e.field_145814_a).concrete;
        if (concrete != null) {
            world.setBlock(x, y, z, Refs.block(concrete), Refs.meta(concrete), 3);
            e.setDead();
        }
    }

    // ------------------------------------------------------------------ mud, buckets

    /** 26.3's PotionItem.useOn: a water bottle on dirt, coarse dirt or rooted dirt (not from below) makes mud. */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.face == 0
            || held == null
            || held.getItem() != Items.potionitem
            || held.getItemDamage() != 0) {
            return;
        }
        World world = event.world;
        Block b = world.getBlock(event.x, event.y, event.z);
        int meta = world.getBlockMetadata(event.x, event.y, event.z);
        boolean dirt = b == Blocks.dirt && meta <= 1
            || b == ModBlocks.get("rooted_dirt") && meta == ModBlocks.metaOf("rooted_dirt");
        if (!dirt) {
            return;
        }
        event.setCanceled(true);
        EntityPlayer player = event.entityPlayer;
        player.swingItem();
        if (world.isRemote) {
            FutureOld.proxy.sendClick(event);
            for (int i = 0; i < 5; i++) {
                world.spawnParticle(
                    "splash",
                    event.x + world.rand.nextDouble(),
                    event.y + 1,
                    event.z + world.rand.nextDouble(),
                    0.0D,
                    0.0D,
                    0.0D);
            }
            return;
        }
        world.setBlock(event.x, event.y, event.z, ModBlocks.get("mud"), ModBlocks.metaOf("mud"), 3);
        world.playSoundEffect(
            event.x + 0.5D,
            event.y + 0.5D,
            event.z + 0.5D,
            FutureOld.MOD_ID + ":item.bottle.empty",
            1.0F,
            1.0F);
        if (!player.capabilities.isCreativeMode) {
            ItemStack bottle = new ItemStack(Items.glass_bottle);
            if (--held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, bottle);
            } else if (!player.inventory.addItemStackToInventory(bottle)) {
                player.dropPlayerItemWithRandomChoice(bottle, false);
            }
        }
    }

    /** 26.3's HoeItem on rooted dirt: it turns into dirt and gives its hanging roots. */
    @SubscribeEvent
    public void onHoe(UseHoeEvent event) {
        World world = event.world;
        int x = event.x;
        int y = event.y;
        int z = event.z;
        if (world.getBlock(x, y, z) != ModBlocks.get("rooted_dirt")
            || world.getBlockMetadata(x, y, z) != ModBlocks.metaOf("rooted_dirt")) {
            return;
        }
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FutureOld.MOD_ID + ":item.hoe.till", 1.0F, 1.0F);
        if (!world.isRemote) {
            world.setBlock(x, y, z, Blocks.dirt, 0, 3);
            EntityItem roots = new EntityItem(
                world,
                x + 0.5D,
                y + 1.1D,
                z + 0.5D,
                new ItemStack(Item.getItemFromBlock(ModBlocks.get("hanging_roots"))));
            roots.delayBeforeCanPickup = 10;
            world.spawnEntityInWorld(roots);
        }
        event.setResult(Event.Result.ALLOW);
    }

    /** Kelp and seagrass keep their water: a bucket takes none of it (before the Waterlogging mod's handler). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onFillBucket(FillBucketEvent event) {
        MovingObjectPosition hit = event.target;
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
            && event.world.getBlock(hit.blockX, hit.blockY, hit.blockZ) instanceof BlockSeaPlant) {
            event.setCanceled(true);
        }
    }

}
