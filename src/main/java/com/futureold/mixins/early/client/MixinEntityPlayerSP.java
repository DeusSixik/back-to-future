package com.futureold.mixins.early.client;

import net.minecraft.client.entity.EntityPlayerSP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.Elytra;

/**
 * Jump pressed in the air starts gliding on elytra (LocalPlayer.aiStep): checked after the creative flight's toggle
 * (right before the horse's jump), with the jump key and the flight as they were at the start of the tick.
 */
@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP {

    @Unique
    private boolean futureold$wasJumping;
    @Unique
    private boolean futureold$wasFlying;

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void futureold$before(CallbackInfo ci) {
        EntityPlayerSP self = (EntityPlayerSP) (Object) this;
        this.futureold$wasJumping = self.movementInput != null && self.movementInput.jump;
        this.futureold$wasFlying = self.capabilities.isFlying;
    }

    @Inject(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isRidingHorse()Z"))
    private void futureold$glide(CallbackInfo ci) {
        EntityPlayerSP self = (EntityPlayerSP) (Object) this;
        Elytra.clientJump(
            self,
            this.futureold$wasJumping,
            self.movementInput.jump,
            this.futureold$wasFlying != self.capabilities.isFlying);
    }
}
