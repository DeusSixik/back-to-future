package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.futureold.FutureOld;
import com.futureold.compat.Waterlog;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's CauldronInteractions on vanilla's cauldron (empty or of water) and the mod's of lava and of powder snow: a
 * lava, water or powder snow bucket fills any cauldron to the full (addDefaultInteractions; lava and powder snow not
 * under water), an empty bucket takes what is in a full one; and the snowfall that fills cauldrons with powder snow
 * (CauldronBlock and LayeredCauldronBlock.handlePrecipitation, called by the world's tick: MixinWorldServer).
 */
public class Cauldrons {

    /** The mod's powder snow bucket. */
    public static Item powderSnowBucket() {
        return (Item) Item.itemRegistry.getObject(FutureOld.MOD_ID + ":powder_snow_bucket");
    }

    /**
     * CauldronInteractions.addDefaultInteractions on a cauldron of the mod: a water bucket makes it one of water, a
     * lava or a powder snow bucket one of lava or of powder snow (not with water above), all full. Whether the bucket
     * took the click.
     */
    public static boolean fillWithBucket(World world, int x, int y, int z, EntityPlayer player, ItemStack held) {
        Item item = held.getItem();
        if (item == Items.water_bucket) {
            emptyBucket(world, x, y, z, player, held, Blocks.cauldron, 3, "item.bucket.empty");
            return true;
        }
        if (item == Items.lava_bucket) {
            if (!underWater(world, x, y, z)) {
                emptyBucket(
                    world,
                    x,
                    y,
                    z,
                    player,
                    held,
                    ModBlocks.get("lava_cauldron"),
                    BlockLavaCauldron.metaOf(3),
                    "item.bucket.empty_lava");
            }
            return true;
        }
        if (item == powderSnowBucket()) {
            if (!underWater(world, x, y, z)) {
                emptyBucket(
                    world,
                    x,
                    y,
                    z,
                    player,
                    held,
                    ModBlocks.get("powder_snow_cauldron"),
                    3,
                    "item.bucket.empty_powder_snow");
            }
            return true;
        }
        return false;
    }

    /** CauldronInteractions.emptyBucket: the bucket's content into the cauldron, the empty bucket back. */
    public static void emptyBucket(World world, int x, int y, int z, EntityPlayer player, ItemStack held, Block block,
        int meta, String sound) {
        if (world.isRemote) {
            return;
        }
        giveFilled(player, held, new ItemStack(Items.bucket));
        world.setBlock(x, y, z, block, meta, 3);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FutureOld.MOD_ID + ":" + sound, 1.0F, 1.0F);
    }

    /** CauldronInteractions.fillBucket: the cauldron's content into an empty bucket, the cauldron emptied. */
    public static void fillBucket(World world, int x, int y, int z, EntityPlayer player, ItemStack held,
        ItemStack result, String sound) {
        if (world.isRemote) {
            return;
        }
        giveFilled(player, held, result);
        world.setBlock(x, y, z, Blocks.cauldron, 0, 3);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FutureOld.MOD_ID + ":" + sound, 1.0F, 1.0F);
    }

    /**
     * ItemUtils.createFilledResult: one of the held stack becomes the result; in creative mode the stack stays, and the
     * result is added if the inventory has none of it.
     */
    private static void giveFilled(EntityPlayer player, ItemStack held, ItemStack result) {
        if (player.capabilities.isCreativeMode) {
            if (!player.inventory.hasItem(result.getItem())) {
                player.inventory.addItemStackToInventory(result);
            }
            return;
        }
        if (--held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, result);
        } else if (!player.inventory.addItemStackToInventory(result)) {
            player.dropPlayerItemWithRandomChoice(result, false);
        }
    }

    /** CauldronInteractions.isUnderWater: water (or a waterlogged block) above. */
    public static boolean underWater(World world, int x, int y, int z) {
        return world.getBlock(x, y + 1, z)
            .getMaterial() == Material.water || Waterlog.LOADED && Waterlog.isWaterlogged(world, x, y + 1, z);
    }

    /**
     * Whether an entity in a cauldron's place is inside its content of a level (LayeredCauldronBlock's FILLED_SHAPES:
     * the cauldron with its inside filled from 4 pixels up to 6 and 3 more a level): below the content's top, or over
     * the walls (outside the inside's 12 pixels).
     */
    public static boolean inContent(Entity e, int x, int y, int z, int level) {
        AxisAlignedBB b = e.boundingBox;
        double in = 2.0D / 16;
        double out = 14.0D / 16;
        return b.minY < y + (6.0D + 3.0D * level) / 16 || b.minX < x + in
            || b.maxX > x + out
            || b.minZ < z + in
            || b.maxZ > z + out;
    }

    /**
     * Entity.mayInteract: a player where it may build (spawn protection), a projectile as its owner (no owner: yes,
     * a mob: the mobGriefing rule; the projectiles with an owner are 1.7.10's arrows, thrown things and fireballs),
     * anything else always.
     */
    public static boolean mayInteract(World world, Entity e, int x, int y, int z) {
        Entity owner;
        if (e instanceof EntityArrow) {
            owner = ((EntityArrow) e).shootingEntity;
        } else if (e instanceof EntityThrowable) {
            owner = ((EntityThrowable) e).getThrower();
        } else if (e instanceof EntityFireball) {
            owner = ((EntityFireball) e).shootingEntity;
        } else {
            return !(e instanceof EntityPlayer) || world.canMineBlock((EntityPlayer) e, x, y, z);
        }
        if (owner instanceof EntityPlayer) {
            return world.canMineBlock((EntityPlayer) owner, x, y, z);
        }
        return owner == null || world.getGameRules()
            .getGameRuleBooleanValue("mobGriefing");
    }

    /**
     * The world's tick on the block under the precipitation (ServerLevel.tickPrecipitation; 1.7.10 calls fillWithRain
     * only where its biome rains, MixinWorldServer also where it snows). Cauldrons by 26.3's Biome.getPrecipitationAt:
     * snow below a temperature of 0.15 at the height, rain above; others by 1.7.10's rain only.
     */
    public static void precipitation(Block block, World world, int x, int y, int z) {
        BiomeGenBase biome = com.futureold.worldgen.platform.Biomes3D.point(world, x, y, z);
        Block powder = ModBlocks.get("powder_snow_cauldron");
        if (block != Blocks.cauldron && block != powder) {
            if (biome.canSpawnLightningBolt()) {
                block.fillWithRain(world, x, y, z);
            }
            return;
        }
        if (biome.getFloatTemperature(x, y, z) >= 0.15F) {
            // Rain: 1.7.10's cauldron gets a level more of water by 1 in 20 (26.3: 0.05), the powder snow's nothing
            block.fillWithRain(world, x, y, z);
            return;
        }
        // Snow, by 0.1 (shouldHandlePrecipitation): an empty cauldron gets a level of powder snow, the powder snow's a
        // level more; one of water nothing
        if (world.rand.nextFloat() >= 0.1F) {
            return;
        }
        int meta = world.getBlockMetadata(x, y, z);
        if (block == powder) {
            int level = BlockPowderSnowCauldron.level(meta);
            if (level < 3) {
                world.setBlockMetadataWithNotify(x, y, z, level + 1, 3);
            }
        } else if (meta == 0) {
            world.setBlock(x, y, z, powder, 1, 3);
        }
    }

    /** The client's click on a cauldron that took the bucket: the use of the bucket in the air that follows is not. */
    private static boolean poured;

    /** Buckets on vanilla's cauldron (its own water bucket stays vanilla's). */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        World world = event.world;
        // 1.7.10 uses the item in the air after a cancelled click on a block: the bucket would pour beside the cauldron
        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_AIR && world.isRemote && poured) {
            poured = false;
            event.setCanceled(true);
            return;
        }
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getCurrentEquippedItem();
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || held == null
            || player.isSneaking()
            || world.getBlock(event.x, event.y, event.z) != Blocks.cauldron) {
            return;
        }
        Item item = held.getItem();
        int meta = world.getBlockMetadata(event.x, event.y, event.z);
        // 26.3: an empty bucket takes the water of a full cauldron (1.7.10's cannot); a lava or a powder snow bucket
        // fills a cauldron of water too (1.7.10's: none)
        if (!(item == Items.bucket && meta == 3 || item == Items.lava_bucket || item == powderSnowBucket())) {
            return;
        }
        event.setCanceled(true);
        if (world.isRemote) {
            poured = true;
            FutureOld.proxy.sendClick(event);
            return;
        }
        if (item == Items.bucket) {
            fillBucket(
                world,
                event.x,
                event.y,
                event.z,
                player,
                held,
                new ItemStack(Items.water_bucket),
                "item.bucket.fill");
        } else {
            fillWithBucket(world, event.x, event.y, event.z, player, held);
        }
    }
}
