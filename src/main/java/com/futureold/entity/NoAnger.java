package com.futureold.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import com.futureold.mixins.early.AccessorEntityLivingBase;

/**
 * Damage that angers no one (26.3's LivingEntity.resolveMobResponsibleForDamage skipping DamageTypeTags.NO_ANGER, as a
 * goat's ram, and a wind charge's for no_anger_from_wind_charge mobs): 1.7.10 always takes the source's entity for the
 * last attacker (and a creature's target), so what the hurt one had is put back. Its own code that hears of the hurt
 * (a hoglin's brain, a piglin's) still does, as in 26.3.
 */
public final class NoAnger {

    private NoAnger() {}

    /** Hurts the target without making the source's entity its last attacker; whether it was hurt. */
    public static boolean hurt(Entity target, DamageSource source, float damage) {
        if (!(target instanceof EntityLivingBase)) {
            return target.attackEntityFrom(source, damage);
        }
        EntityLivingBase living = (EntityLivingBase) target;
        AccessorEntityLivingBase a = (AccessorEntityLivingBase) target;
        EntityLivingBase revenge = living.getAITarget();
        int revengeTimer = a.futureold$revengeTimer();
        Entity creatureTarget = target instanceof EntityCreature ? ((EntityCreature) target).getEntityToAttack() : null;
        boolean hurt = target.attackEntityFrom(source, damage);
        a.futureold$setRevengeTarget(revenge);
        a.futureold$setRevengeTimer(revengeTimer);
        if (target instanceof EntityCreature) {
            ((EntityCreature) target).setTarget(creatureTarget);
        }
        return hurt;
    }
}
