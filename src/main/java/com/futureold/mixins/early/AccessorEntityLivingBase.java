package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * EntityLivingBase's last hurt-by mob and its time (26.3's lastHurtByMob and lastHurtByMobTimestamp): a wind charge's
 * hit puts them back for the mobs that take no anger from it (entity/WindCharges, no_anger_from_wind_charge).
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
