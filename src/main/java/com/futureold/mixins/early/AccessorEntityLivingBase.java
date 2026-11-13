package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * EntityLivingBase's last hurt-by mob and its time (26.3's lastHurtByMob and lastHurtByMobTimestamp): damage that
 * angers no one puts them back (entity/NoAnger: a goat's ram, a wind charge's for no_anger_from_wind_charge mobs).
 */
@Mixin(EntityLivingBase.class)
public interface AccessorEntityLivingBase {

    @Accessor("entityLivingToAttack")
    void futureold$setRevengeTarget(EntityLivingBase target);

    @Accessor("revengeTimer")
    int futureold$revengeTimer();

    @Accessor("revengeTimer")
    void futureold$setRevengeTimer(int time);
}
