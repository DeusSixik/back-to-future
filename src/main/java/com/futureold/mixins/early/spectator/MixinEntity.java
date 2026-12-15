package com.futureold.mixins.early.spectator;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.spectator.Spectators;

/** A spectator enters water without a splash (26.3's doWaterSplashEffect): as if it had been in it already. */
@Mixin(Entity.class)
public abstract class MixinEntity {

    @Shadow
    protected boolean inWater;

    @Inject(method = "handleWaterMovement", at = @At("HEAD"))
    private void futureold$spectatorNoSplash(CallbackInfoReturnable<Boolean> cir) {
        if (Spectators.is((Entity) (Object) this)) {
            this.inWater = true;
        }
    }
}
