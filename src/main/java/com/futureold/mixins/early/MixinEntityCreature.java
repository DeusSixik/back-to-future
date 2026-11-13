package com.futureold.mixins.early;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntitySpider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EntityArmadillo;
import com.futureold.entity.Leashes;

/**
 * Leashable.tickLeash of a mob with 26.3's elastic lead (entity/Leashes.Elastic, the happy ghast): after 1.7.10's own
 * (which keeps or drops a lead whose holder is gone), the spring of 26.3 instead of 1.7.10's pull (past 6, broken past
 * 10, its home at the holder and its path to it). The old AI of spiders (and cave spiders) gives way to 26.3's flight
 * from armadillos (entity/EntityArmadillo.SpiderAvoid) while it runs.
 */
@Mixin(EntityCreature.class)
public abstract class MixinEntityCreature {

    @Inject(
        method = "updateLeashedState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLiving;updateLeashedState()V",
            shift = At.Shift.AFTER),
        cancellable = true)
    private void futureold$elasticLead(CallbackInfo ci) {
        if (this instanceof Leashes.Elastic) {
            Leashes.tickElastic((EntityLiving) (Object) this);
            ci.cancel();
        }
    }

    @Inject(method = "updateEntityActionState", at = @At("HEAD"), cancellable = true)
    private void futureold$avoidArmadillos(CallbackInfo ci) {
        if ((Object) this instanceof EntitySpider && EntityArmadillo.SpiderAvoid.tick((EntitySpider) (Object) this)) {
            ci.cancel();
        }
    }
}
