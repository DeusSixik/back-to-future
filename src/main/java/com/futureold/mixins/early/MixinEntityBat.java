package com.futureold.mixins.early;

import net.minecraft.entity.passive.EntityBat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.AnimationState;
import com.futureold.entity.BatAnimations;

/** 26.3's Bat.setupAnimationStates at the end of its tick, on the client (entity/BatAnimations). */
@Mixin(EntityBat.class)
public abstract class MixinEntityBat implements BatAnimations {

    @Unique
    private final AnimationState futureold$fly = new AnimationState();
    @Unique
    private final AnimationState futureold$rest = new AnimationState();

    @Override
    public AnimationState futureold$flyAnimationState() {
        return this.futureold$fly;
    }

    @Override
    public AnimationState futureold$restAnimationState() {
        return this.futureold$rest;
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void futureold$animationStates(CallbackInfo ci) {
        EntityBat bat = (EntityBat) (Object) this;
        if (!bat.worldObj.isRemote) {
            return;
        }
        if (bat.getIsBatHanging()) {
            this.futureold$fly.stop();
            this.futureold$rest.startIfStopped(bat.ticksExisted);
        } else {
            this.futureold$rest.stop();
            this.futureold$fly.startIfStopped(bat.ticksExisted);
        }
    }
}
