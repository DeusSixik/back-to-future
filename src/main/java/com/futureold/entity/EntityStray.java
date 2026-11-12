package com.futureold.entity;

import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.block.BlockPowderSnow;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's Stray: a skeleton (EntityModSkeleton, 20 health) of the snowy biomes that burns by day (burn_in_daylight) and
 * whose arrows give slowness for 30 s (Arrow.addEffect: entity/Arrows); it does not freeze
 * (freeze_immune_entity_types: block/BlockPowderSnow). Naturally it spawns where it sees the sky above any powder snow
 * over it (checkStraySpawnRules; spawners skip the sky); a skeleton kept in powder snow becomes one (entity/
 * StrayConversion). Its sounds are its own, its texture and clothes 26.3's (client/RenderModMonster with the
 * clothing layer). It drops arrows and bones (0 to 2 each, looting adding) and, killed by a player, maybe an arrow of
 * slowness (0 or 1, looting adding, at most 1).
 */
public class EntityStray extends EntityModSkeleton {

    /** 1.7.10's damage of the splash potion of slowness (the tipped arrow's potion, as the lingering potion's). */
    private static final int SLOWNESS_SPLASH = 16394;

    public EntityStray(World world) {
        super(world);
    }

    /** 26.3's client tracking range: 8 chunks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityStray.class, "stray", 47, mod, 128, 3, true);
    }

    @Override
    protected boolean burnsInDaylight() {
        return true;
    }

    /** getArrow: slowness for 600 ticks. */
    @Override
    protected void modifyArrow(EntityArrow arrow) {
        Arrows.addEffect(arrow, new PotionEffect(Potion.moveSlowdown.id, 600));
    }

    /** checkStraySpawnRules: the sky seen from the highest powder snow above its place (or the place). */
    @Override
    protected boolean seesSkyToSpawn() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        int check = y;
        do {
            check++;
        } while (this.worldObj.getBlock(x, check, z) instanceof BlockPowderSnow);
        return this.worldObj.canBlockSeeTheSky(x, check - 1, z);
    }

    /** loot_table/entities/stray: with an arrow of slowness. */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        dropSkeletonLoot(recentlyHit, looting, SLOWNESS_SPLASH);
    }

    // ------------------------------------------------------------------ sounds

    @Override
    protected String getLivingSound() {
        return FutureOld.MOD_ID + ":entity.stray.ambient";
    }

    @Override
    protected String getHurtSound() {
        return FutureOld.MOD_ID + ":entity.stray.hurt";
    }

    @Override
    protected String getDeathSound() {
        return FutureOld.MOD_ID + ":entity.stray.death";
    }

    @Override
    protected String getStepSound() {
        return FutureOld.MOD_ID + ":entity.stray.step";
    }
}
