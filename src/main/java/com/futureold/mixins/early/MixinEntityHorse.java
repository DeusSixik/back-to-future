package com.futureold.mixins.early;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ZombieHorse.canBeLeashed (skeleton horses alike): the undead too, when tame or not ridden by a mob. */
@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse {

    @Inject(method = "allowLeashing", at = @At("HEAD"), cancellable = true)
    private void futureold$undead(CallbackInfoReturnable<Boolean> cir) {
        EntityHorse horse = (EntityHorse) (Object) this;
        if (horse.func_110256_cu()) {
            cir.setReturnValue(
                !horse.getLeashed() && (horse.isTame() || !(horse.riddenByEntity instanceof EntityLiving)));
        }
    }
}
