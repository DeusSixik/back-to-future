package com.futureold.mixins.early.spectator;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.spectator.Spectators;

/** A spectator pushes no one (26.3's isPushable) and climbs nothing: a ladder does not slow it (onClimbable). */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase {

    @Inject(method = "collideWithNearbyEntities", at = @At("HEAD"), cancellable = true)
    private void futureold$spectatorPushesNone(CallbackInfo ci) {
        if (Spectators.is((Entity) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "isOnLadder", at = @At("HEAD"), cancellable = true)
    private void futureold$spectatorClimbsNothing(CallbackInfoReturnable<Boolean> cir) {
        if (Spectators.is((Entity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
