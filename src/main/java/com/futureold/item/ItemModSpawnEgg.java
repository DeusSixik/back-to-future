package com.futureold.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * A spawn egg of vanilla 1.7.10's creatures that had none, with 26.3's sprite: the iron and snow golems, the ender
 * dragon, the wither, and the kinds of 1.7.10's horses and skeletons that are their own creatures in 26.3 (donkey,
 * mule, skeleton and zombie horses; the wither skeleton). Used on a block it puts the creature on it, as vanilla's.
 */
public class ItemModSpawnEgg extends Item {

    /** 1.7.10's entity name, and the kind of horse (1 donkey, 2 mule, 3 zombie, 4 skeleton) or skeleton (1 wither). */
    private final String entity;
    private final int type;

    public ItemModSpawnEgg(String id26) {
        String m = id26.substring(0, id26.length() - "_spawn_egg".length());
        switch (m) {
            case "bee":
                this.entity = com.futureold.FutureOld.MOD_ID + ".bee";
                this.type = 0;
                break;
            case "iron_golem":
                this.entity = "VillagerGolem";
                this.type = 0;
                break;
            case "snow_golem":
                this.entity = "SnowMan";
                this.type = 0;
                break;
            case "ender_dragon":
                this.entity = "EnderDragon";
                this.type = 0;
                break;
            case "wither":
                this.entity = "WitherBoss";
                this.type = 0;
                break;
            case "donkey":
                this.entity = "EntityHorse";
                this.type = 1;
                break;
            case "mule":
                this.entity = "EntityHorse";
                this.type = 2;
                break;
            case "zombie_horse":
                this.entity = "EntityHorse";
                this.type = 3;
                break;
            case "skeleton_horse":
                this.entity = "EntityHorse";
                this.type = 4;
                break;
            default:
                this.entity = "Skeleton";
                this.type = 1;
                break;
        }
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        if (world.isRemote) {
            return true;
        }
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];
        double dy = side == 1 && world.getBlock(x, y - 1, z)
            .getRenderType() == 11 ? 0.5D : 0.0D;
        Entity e = EntityList.createEntityByName(this.entity, world);
        if (!(e instanceof EntityLiving)) {
            return true;
        }
        EntityLiving living = (EntityLiving) e;
        e.setLocationAndAngles(
            x + 0.5D,
            y + dy,
            z + 0.5D,
            MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0F),
            0.0F);
        living.rotationYawHead = living.rotationYaw;
        living.renderYawOffset = living.rotationYaw;
        living.onSpawnWithEgg(null);
        if (e instanceof EntityHorse && this.type > 0) {
            ((EntityHorse) e).setHorseType(this.type);
        } else if (e instanceof EntitySkeleton && this.type == 1) {
            EntitySkeleton s = (EntitySkeleton) e;
            s.setSkeletonType(1);
            s.setCurrentItemOrArmor(0, new ItemStack(Items.stone_sword));
        }
        world.spawnEntityInWorld(e);
        living.playLivingSound();
        if (stack.hasDisplayName()) {
            living.setCustomNameTag(stack.getDisplayName());
        }
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        return true;
    }

}
