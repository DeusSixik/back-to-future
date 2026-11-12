package com.futureold.entity;

import java.util.Random;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.item.ModItems;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's Parched: a skeleton (EntityModSkeleton) of the desert with 16 health that does not burn by day (not in
 * burn_in_daylight), shoots slower (50 ticks between shots on hard, 70 otherwise) and its arrows give weakness for
 * 30 s (Arrow.addEffect: entity/Arrows), and cannot be weakened itself. Its sounds are its own, its texture 26.3's
 * (client/RenderParched). It drops arrows and bones (0 to 2 each, looting adding) and, killed by a player, maybe an
 * arrow of weakness (0 or 1, looting adding, at most 1). 26.3's camel husk is not in the mod: it never rides one.
 */
public class EntityParched extends EntityModSkeleton {

    /** 1.7.10's damage of the splash potion of weakness (the tipped arrow's potion, as the lingering potion's). */
    private static final int WEAKNESS_SPLASH = 16392;

    public EntityParched(World world) {
        super(world);
    }

    /** 26.3's client tracking range: 8 chunks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityParched.class, "parched", 35, mod, 128, 3, true);
    }

    /** createAttributes: AbstractSkeleton's, health 16. */
    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(16.0D);
    }

    @Override
    protected int getHardAttackInterval() {
        return 50;
    }

    @Override
    protected int getAttackInterval() {
        return 70;
    }

    /** getArrow: weakness for 600 ticks. */
    @Override
    protected void modifyArrow(EntityArrow arrow) {
        Arrows.addEffect(arrow, new PotionEffect(Potion.weakness.id, 600));
    }

    /** canBeAffected: not by weakness. */
    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return effect.getPotionID() != Potion.weakness.id && super.isPotionApplicable(effect);
    }

    /** loot_table/entities/parched. */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        Random r = this.rand;
        int arrows = r.nextInt(3) + Math.round(looting * r.nextFloat());
        if (arrows > 0) {
            dropItem(Items.arrow, arrows);
        }
        int bones = r.nextInt(3) + Math.round(looting * r.nextFloat());
        if (bones > 0) {
            dropItem(Items.bone, bones);
        }
        if (recentlyHit) {
            int tipped = Math.min(r.nextInt(2) + Math.round(looting * r.nextFloat()), 1);
            ItemStack s = tipped > 0 ? ModItems.stack("tipped_arrow", tipped) : null;
            if (s != null) {
                s.setItemDamage(WEAKNESS_SPLASH);
                entityDropItem(s, 0.0F);
            }
        }
    }

    @Override
    protected void dropRareDrop(int superRare) {}

    // ------------------------------------------------------------------ sounds

    @Override
    protected String getLivingSound() {
        return FutureOld.MOD_ID + ":entity.parched.ambient";
    }

    @Override
    protected String getHurtSound() {
        return FutureOld.MOD_ID + ":entity.parched.hurt";
    }

    @Override
    protected String getDeathSound() {
        return FutureOld.MOD_ID + ":entity.parched.death";
    }

    @Override
    protected String getStepSound() {
        return FutureOld.MOD_ID + ":entity.parched.step";
    }
}
